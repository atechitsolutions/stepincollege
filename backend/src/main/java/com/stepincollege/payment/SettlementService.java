package com.stepincollege.payment;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class SettlementService {
    private final JdbcTemplate jdbc;
    public SettlementService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly=true)
    public EarningsSummary earnings(long facultyId) {
        Map<String,Object> r=jdbc.queryForMap("SELECT COALESCE(SUM(gross_paise),0) gross,COALESCE(SUM(commission_paise),0) commission,COALESCE(SUM(net_paise),0) net,COALESCE(SUM(CASE WHEN status='AVAILABLE' THEN net_paise ELSE 0 END),0) available,COALESCE(SUM(CASE WHEN status='REQUESTED' THEN net_paise ELSE 0 END),0) requested,COALESCE(SUM(CASE WHEN status='PAID' THEN net_paise ELSE 0 END),0) paid,COUNT(*) consultations FROM faculty_earnings WHERE faculty_id=?",facultyId);
        return new EarningsSummary(n(r,"gross"),n(r,"commission"),n(r,"net"),n(r,"available"),n(r,"requested"),n(r,"paid"),n(r,"consultations"));
    }

    @Transactional(readOnly=true)
    public List<SettlementView> facultySettlements(long facultyId) {
        return jdbc.query("SELECT id,faculty_id,amount_paise,status,payment_reference,admin_note,requested_at,updated_at FROM faculty_settlements WHERE faculty_id=? ORDER BY id DESC LIMIT 100",SettlementService::map,facultyId);
    }

    @Transactional
    public SettlementView request(long facultyId) {
        List<Long> earningIds=jdbc.query("SELECT id FROM faculty_earnings WHERE faculty_id=? AND status='AVAILABLE' ORDER BY id FOR UPDATE",(rs,row)->rs.getLong(1),facultyId);
        if(earningIds.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT,"no_available_earnings");
        long amount=jdbc.queryForObject("SELECT COALESCE(SUM(net_paise),0) FROM faculty_earnings WHERE faculty_id=? AND status='AVAILABLE'",Long.class,facultyId);
        jdbc.update("INSERT INTO faculty_settlements(faculty_id,amount_paise,status) VALUES (?,?,'REQUESTED')",facultyId,amount);
        Long id=jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
        jdbc.update("UPDATE faculty_earnings SET status='REQUESTED',settlement_id=? WHERE faculty_id=? AND status='AVAILABLE'",id,facultyId);
        return get(id);
    }

    @Transactional(readOnly=true)
    public List<SettlementView> adminQueue(String status) {
        if(status==null||status.isBlank()) return jdbc.query("SELECT id,faculty_id,amount_paise,status,payment_reference,admin_note,requested_at,updated_at FROM faculty_settlements ORDER BY id DESC LIMIT 500",SettlementService::map);
        return jdbc.query("SELECT id,faculty_id,amount_paise,status,payment_reference,admin_note,requested_at,updated_at FROM faculty_settlements WHERE status=? ORDER BY id DESC LIMIT 500",SettlementService::map,status);
    }

    @Transactional
    public SettlementView review(long adminId,long settlementId,String next,String reference,String note) {
        Map<String,Object> current;
        try { current=jdbc.queryForMap("SELECT faculty_id,status FROM faculty_settlements WHERE id=? FOR UPDATE",settlementId); }
        catch(org.springframework.dao.EmptyResultDataAccessException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"settlement_not_found");}
        String previous=String.valueOf(current.get("status"));
        boolean allowed=switch(previous){case "REQUESTED"->List.of("APPROVED","REJECTED").contains(next);case "APPROVED"->List.of("PROCESSING","REJECTED").contains(next);case "PROCESSING"->List.of("PAID","REJECTED").contains(next);default->false;};
        if(!allowed) throw new ResponseStatusException(HttpStatus.CONFLICT,"invalid_settlement_transition");
        if("PAID".equals(next)&&(reference==null||reference.isBlank())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"payment_reference_required");
        jdbc.update("UPDATE faculty_settlements SET status=?,payment_reference=COALESCE(?,payment_reference),admin_note=COALESCE(?,admin_note),updated_at=UTC_TIMESTAMP(3) WHERE id=?",next,blankToNull(reference),blankToNull(note),settlementId);
        long facultyId=((Number)current.get("faculty_id")).longValue();
        if("PAID".equals(next)) jdbc.update("UPDATE faculty_earnings SET status='PAID' WHERE settlement_id=? AND status='REQUESTED'",settlementId);
        if("REJECTED".equals(next)) jdbc.update("UPDATE faculty_earnings SET status='AVAILABLE',settlement_id=NULL WHERE settlement_id=? AND status='REQUESTED'",settlementId);
        jdbc.update("INSERT INTO admin_audit_logs(actor_id,event_type,entity_type,entity_id,details) VALUES (?,?,?,?,?)",adminId,"SETTLEMENT_"+next,"FACULTY_SETTLEMENT",String.valueOf(settlementId),"previous="+previous+"; faculty="+facultyId+"; amount="+jdbc.queryForObject("SELECT amount_paise FROM faculty_settlements WHERE id=?",Long.class,settlementId)+" paise; reference="+reference);
        return get(settlementId);
    }

    private SettlementView get(long id){return jdbc.queryForObject("SELECT id,faculty_id,amount_paise,status,payment_reference,admin_note,requested_at,updated_at FROM faculty_settlements WHERE id=?",SettlementService::map,id);}
    private static SettlementView map(java.sql.ResultSet rs,int row)throws java.sql.SQLException{return new SettlementView(rs.getLong("id"),rs.getLong("faculty_id"),rs.getLong("amount_paise"),rs.getString("status"),rs.getString("payment_reference"),rs.getString("admin_note"),instant(rs.getTimestamp("requested_at")),instant(rs.getTimestamp("updated_at")));}
    private static long n(Map<String,Object> r,String k){return ((Number)r.get(k)).longValue();}
    private static Instant instant(Timestamp t){return t==null?null:t.toInstant();}
    private static String blankToNull(String v){return v==null||v.isBlank()?null:v.trim();}
    public record EarningsSummary(long grossPaise,long commissionPaise,long netPaise,long availablePaise,long requestedPaise,long paidPaise,long paidConsultations){}
    public record SettlementView(long id,long facultyId,long amountPaise,String status,String paymentReference,String adminNote,Instant requestedAt,Instant updatedAt){}
}
