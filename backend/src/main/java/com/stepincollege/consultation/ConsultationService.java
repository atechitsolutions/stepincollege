package com.stepincollege.consultation;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ConsultationService {
    private final JdbcTemplate jdbc;
    private final AuthService auth;
    private final int freeSeconds;
    private final int commissionPercent;

    public ConsultationService(JdbcTemplate jdbc, AuthService auth,
            @Value("${consultation.free-seconds:180}") int freeSeconds,
            @Value("${platform.commission-percent:30}") int commissionPercent) {
        this.jdbc = jdbc;
        this.auth = auth;
        this.freeSeconds = Math.max(30, Math.min(freeSeconds, 600));
        this.commissionPercent = Math.max(0, Math.min(commissionPercent, 100));
    }

    @Transactional
    public ConsultationView request(Long studentId, Long facultyId, String topic) {
        if (studentId.equals(facultyId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot_consult_your_own_profile");
        Map<String, Object> faculty = jdbc.query("SELECT consultation_rate_paise, verification_status FROM faculty_profiles WHERE user_id=?", rs -> {
            if (!rs.next()) return null;
            return Map.of("rate", rs.getLong("consultation_rate_paise"), "status", rs.getString("verification_status"));
        }, facultyId);
        if (faculty == null || !"APPROVED".equals(faculty.get("status")) || ((Number) faculty.get("rate")).longValue() < 1000)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "approved_faculty_not_found");
        Integer trialUsed=jdbc.queryForObject("SELECT COUNT(*) FROM free_trial_records WHERE student_id=? AND faculty_id=?",Integer.class,studentId,facultyId);
        if(trialUsed!=null&&trialUsed>0) throw new ResponseStatusException(HttpStatus.CONFLICT,"free_trial_already_used_for_faculty");
        Integer active = jdbc.queryForObject("SELECT COUNT(*) FROM consultation_sessions WHERE student_id=? AND faculty_id=? AND status IN ('REQUESTED','ACTIVE_FREE','ACTIVE_PAID','PAYMENT_REQUIRED')", Integer.class, studentId, facultyId);
        if (active != null && active > 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "consultation_already_open");
        String id = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO consultation_sessions(id,student_id,faculty_id,status,topic,rate_paise) VALUES (?,?,?,'REQUESTED',?,?)",
                id, studentId, facultyId, topic.trim(), ((Number) faculty.get("rate")).longValue());
        return find(id);
    }

    @Transactional
    public ConsultationView accept(Long facultyId, String id) {
        Map<String, Object> session = lock(id);
        if (!facultyId.equals(number(session,"facultyId","faculty_id"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "consultation_participant_required");
        if (!"REQUESTED".equals(value(session,"status","status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "consultation_not_waiting");
        int claimed;
        try {
            claimed = jdbc.update("INSERT INTO free_trial_records(student_id,faculty_id,consultation_id) VALUES (?,?,?)",
                    value(session,"studentId","student_id"), facultyId, id);
        } catch (org.springframework.dao.DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "free_trial_already_used_for_faculty");
        }
        if (claimed != 1) throw new IllegalStateException("Free consultation eligibility could not be recorded");
        jdbc.update("UPDATE consultation_sessions SET status='ACTIVE_FREE', accepted_at=UTC_TIMESTAMP(3), free_ends_at=DATE_ADD(UTC_TIMESTAMP(3), INTERVAL ? SECOND) WHERE id=?",
                freeSeconds, id);
        return find(id);
    }

    @Transactional
    public ConsultationView continuePaid(Long studentId, String id, boolean consent) {
        if (!consent) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "paid_consent_required");
        Map<String, Object> session = lock(id);
        if (!studentId.equals(number(session,"studentId","student_id"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "consultation_participant_required");
        String status = String.valueOf(value(session,"status","status"));
        if (!List.of("PAYMENT_REQUIRED", "ACTIVE_PAID").contains(status)) throw new ResponseStatusException(HttpStatus.CONFLICT, "consultation_not_ready_for_paid_time");
        long amount = number(session,"ratePaise","rate_paise");
        jdbc.update("INSERT INTO student_wallets(student_id) VALUES (?) ON DUPLICATE KEY UPDATE student_id=VALUES(student_id)", studentId);
        Long balance = jdbc.queryForObject("SELECT balance_paise FROM student_wallets WHERE student_id=? FOR UPDATE", Long.class, studentId);
        if (balance == null || balance < amount) throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "wallet_balance_too_low");
        int block = (int) number(session,"paidBlocks","paid_blocks") + 1;
        jdbc.update("UPDATE student_wallets SET balance_paise=balance_paise-?, total_spent_paise=total_spent_paise+? WHERE student_id=?", amount, amount, studentId);
        jdbc.update("INSERT INTO wallet_transactions(student_id,consultation_id,idempotency_key,type,status,amount_paise,description) VALUES (?,?,?,'CONSULTATION_DEBIT','COMPLETED',?,'15-minute consultation block')",
                studentId, id, "consult:" + id + ":block:" + block, amount);
        jdbc.update("UPDATE consultation_sessions SET status='ACTIVE_PAID', paid_blocks=?, billed_paise=billed_paise+?, paid_until=DATE_ADD(GREATEST(COALESCE(paid_until,UTC_TIMESTAMP(3)),UTC_TIMESTAMP(3)), INTERVAL 15 MINUTE) WHERE id=?",
                block, amount, id);
        return find(id);
    }

    @Transactional
    public ConsultationView end(Long callerId, String id) {
        Map<String, Object> session = lock(id);
        requireParticipant(session, callerId);
        String status = String.valueOf(value(session,"status","status"));
        if (List.of("COMPLETED", "CANCELLED", "EXPIRED", "FAILED").contains(status)) return find(id);
        long billed = number(session,"billedPaise","billed_paise");
        CommissionCalculator.Split split = CommissionCalculator.split(billed, commissionPercent);
        long commission = split.commissionPaise();
        long earnings = split.facultyPaise();
        jdbc.update("UPDATE consultation_sessions SET status='COMPLETED', ended_at=UTC_TIMESTAMP(3), platform_commission_paise=?, faculty_earnings_paise=? WHERE id=?",
                commission, earnings, id);
        if (billed > 0) jdbc.update("INSERT IGNORE INTO faculty_earnings(consultation_id,faculty_id,gross_paise,commission_paise,net_paise) VALUES (?,?,?,?,?)",
                id, value(session,"facultyId","faculty_id"), billed, commission, earnings);
        return find(id);
    }

    @Transactional
    public ConsultationView get(String id, Long viewerId) {
        transitionIfExpired(id);
        Map<String, Object> session = findMap(id);
        requireParticipant(session, viewerId);
        return toView(session);
    }

    @Transactional(readOnly = true)
    public boolean canAccess(String id, Long userId) {
        try {
            Map<String, Object> session = findMap(id);
            requireParticipant(session, userId);
            return true;
        } catch (ResponseStatusException e) { return false; }
    }

    @Transactional(readOnly = true)
    public List<ConsultationView> messagesHistory(Long userId) {
        return jdbc.query("SELECT c.*, s.full_name student_name, f.full_name faculty_name FROM consultation_sessions c JOIN users s ON s.id=c.student_id JOIN users f ON f.id=c.faculty_id WHERE c.student_id=? OR c.faculty_id=? ORDER BY c.requested_at DESC LIMIT 100",
                (rs, row) -> toView(rs), userId, userId);
    }

    @Transactional(readOnly = true)
    public List<ConsultationView> facultyRequests(Long facultyId) {
        return jdbc.query("SELECT c.*, s.full_name student_name, f.full_name faculty_name FROM consultation_sessions c JOIN users s ON s.id=c.student_id JOIN users f ON f.id=c.faculty_id WHERE c.faculty_id=? AND c.status='REQUESTED' ORDER BY c.requested_at ASC",
                (rs, row) -> toView(rs), facultyId);
    }

    @Transactional(readOnly = true)
    public List<MessageView> messages(String id, Long viewerId) {
        ConsultationView session = get(id, viewerId);
        return jdbc.query("SELECT m.id,m.sender_id,u.full_name,m.client_message_id,m.body,m.sent_at,m.delivered_at,m.read_at FROM consultation_messages m JOIN users u ON u.id=m.sender_id WHERE m.consultation_id=? ORDER BY m.id ASC LIMIT 500",
                (rs, row) -> new MessageView(rs.getLong("id"), rs.getLong("sender_id"), rs.getString("full_name"), rs.getString("client_message_id"), rs.getString("body"), instant(rs, "sent_at"), instant(rs, "delivered_at"), instant(rs, "read_at")), id);
    }

    @Transactional
    public MessageView saveMessage(String id, Long senderId, String clientMessageId, String body) {
        transitionIfExpired(id);
        Map<String, Object> session = findMap(id);
        requireParticipant(session, senderId);
        if (!List.of("ACTIVE_FREE", "ACTIVE_PAID").contains(value(session,"status","status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "consultation_is_not_active");
        String clean = body == null ? "" : body.trim();
        if (clean.isBlank() || clean.length() > 4000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message_length_invalid");
        if (clientMessageId == null || clientMessageId.isBlank() || clientMessageId.length() > 80) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "client_message_id_required");
        try {
            jdbc.update("INSERT INTO consultation_messages(consultation_id,sender_id,client_message_id,body) VALUES (?,?,?,?)", id, senderId, clientMessageId, clean);
        } catch (org.springframework.dao.DuplicateKeyException ignored) { }
        return jdbc.queryForObject("SELECT m.id,m.sender_id,u.full_name,m.client_message_id,m.body,m.sent_at,m.delivered_at,m.read_at FROM consultation_messages m JOIN users u ON u.id=m.sender_id WHERE m.consultation_id=? AND m.sender_id=? AND m.client_message_id=?",
                (rs, row) -> new MessageView(rs.getLong("id"), rs.getLong("sender_id"), rs.getString("full_name"), rs.getString("client_message_id"), rs.getString("body"), instant(rs, "sent_at"), instant(rs, "delivered_at"), instant(rs, "read_at")), id, senderId, clientMessageId);
    }

    @Transactional
    public void markDelivered(String id, Long viewerId, long messageId) {
        Map<String, Object> session = findMap(id); requireParticipant(session, viewerId);
        jdbc.update("UPDATE consultation_messages SET delivered_at=COALESCE(delivered_at,UTC_TIMESTAMP(3)) WHERE id=? AND consultation_id=? AND sender_id<>?", messageId, id, viewerId);
    }

    @Transactional
    public void markRead(String id, Long viewerId, long messageId) {
        Map<String, Object> session = findMap(id); requireParticipant(session, viewerId);
        jdbc.update("UPDATE consultation_messages SET read_at=COALESCE(read_at,UTC_TIMESTAMP(3)), delivered_at=COALESCE(delivered_at,UTC_TIMESTAMP(3)) WHERE id=? AND consultation_id=? AND sender_id<>?", messageId, id, viewerId);
    }

    private void transitionIfExpired(String id) {
        jdbc.update("UPDATE consultation_sessions SET status='PAYMENT_REQUIRED' WHERE id=? AND ((status='ACTIVE_FREE' AND free_ends_at<=UTC_TIMESTAMP(3)) OR (status='ACTIVE_PAID' AND paid_until<=UTC_TIMESTAMP(3)))", id);
    }

    private Map<String, Object> lock(String id) {
        try { return jdbc.queryForMap("SELECT c.*, c.student_id AS studentId, c.faculty_id AS facultyId, c.rate_paise AS ratePaise, c.paid_blocks AS paidBlocks, c.billed_paise AS billedPaise FROM consultation_sessions c WHERE c.id=? FOR UPDATE", id); }
        catch (org.springframework.dao.EmptyResultDataAccessException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "consultation_not_found"); }
    }

    private ConsultationView find(String id) { return toView(findMap(id)); }
    private Map<String, Object> findMap(String id) {
        try { return jdbc.queryForMap("SELECT c.*, c.student_id AS studentId, c.faculty_id AS facultyId, c.rate_paise AS ratePaise, c.paid_blocks AS paidBlocks, c.billed_paise AS billedPaise, c.platform_commission_paise AS platformCommissionPaise, c.faculty_earnings_paise AS facultyEarningsPaise, c.requested_at AS requestedAt, c.accepted_at AS acceptedAt, c.free_ends_at AS freeEndsAt, c.paid_until AS paidUntil, c.ended_at AS endedAt, s.full_name AS studentName,f.full_name AS facultyName FROM consultation_sessions c JOIN users s ON s.id=c.student_id JOIN users f ON f.id=c.faculty_id WHERE c.id=?", id); }
        catch (org.springframework.dao.EmptyResultDataAccessException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "consultation_not_found"); }
    }

    private static void requireParticipant(Map<String,Object> session, Long userId) {
        if (!userId.equals(number(session,"studentId","student_id")) && !userId.equals(number(session,"facultyId","faculty_id")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "consultation_participant_required");
    }

    private static ConsultationView toView(Map<String,Object> row) {
        return new ConsultationView(String.valueOf(value(row,"id","id")), number(row,"studentId","student_id"), String.valueOf(value(row,"studentName","student_name")),
                number(row,"facultyId","faculty_id"), String.valueOf(value(row,"facultyName","faculty_name")), String.valueOf(value(row,"status","status")), String.valueOf(value(row,"topic","topic")),
                number(row,"ratePaise","rate_paise"), time(value(row,"requestedAt","requested_at")), time(value(row,"acceptedAt","accepted_at")), time(value(row,"freeEndsAt","free_ends_at")), time(value(row,"paidUntil","paid_until")),
                time(value(row,"endedAt","ended_at")), (int)number(row,"paidBlocks","paid_blocks"), number(row,"billedPaise","billed_paise"),
                number(row,"platformCommissionPaise","platform_commission_paise"), number(row,"facultyEarningsPaise","faculty_earnings_paise"));
    }

    private static ConsultationView toView(ResultSet rs) throws SQLException {
        return new ConsultationView(rs.getString("id"), rs.getLong("student_id"), rs.getString("student_name"), rs.getLong("faculty_id"), rs.getString("faculty_name"), rs.getString("status"), rs.getString("topic"), rs.getLong("rate_paise"), instant(rs,"requested_at"), instant(rs,"accepted_at"), instant(rs,"free_ends_at"), instant(rs,"paid_until"), instant(rs,"ended_at"), rs.getInt("paid_blocks"), rs.getLong("billed_paise"), rs.getLong("platform_commission_paise"), rs.getLong("faculty_earnings_paise"));
    }

    private static Instant time(Object value) { return value instanceof Timestamp t ? t.toInstant() : null; }
    private static Object value(Map<String,Object> row, String camel, String snake) { return row.containsKey(camel) ? row.get(camel) : row.get(snake); }
    private static long number(Map<String,Object> row, String camel, String snake) { Object n=value(row,camel,snake); return n instanceof Number v ? v.longValue() : 0L; }
    private static Instant instant(ResultSet rs, String field) throws SQLException { Timestamp t = rs.getTimestamp(field); return t == null ? null : t.toInstant(); }

    public record ConsultationView(String id, Long studentId, String studentName, Long facultyId, String facultyName, String status, String topic,
            long ratePaise, Instant requestedAt, Instant acceptedAt, Instant freeEndsAt, Instant paidUntil, Instant endedAt, int paidBlocks,
            long billedPaise, long platformCommissionPaise, long facultyEarningsPaise) {}
    public record MessageView(long id, Long senderId, String senderName, String clientMessageId, String body, Instant sentAt, Instant deliveredAt, Instant readAt) {}
}
