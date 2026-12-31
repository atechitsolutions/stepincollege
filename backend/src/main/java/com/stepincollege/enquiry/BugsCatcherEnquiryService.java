package com.stepincollege.enquiry;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BugsCatcherEnquiryService {
    private final JdbcTemplate jdbc;
    private final AuthService auth;

    public BugsCatcherEnquiryService(JdbcTemplate jdbc, AuthService auth) {
        this.jdbc = jdbc;
        this.auth = auth;
    }

    @Transactional
    public Map<String, Object> submit(EnquiryRequest body, HttpServletRequest request) {
        if (body.website() != null && !body.website().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to accept this enquiry.");
        }
        String email = body.officialEmail().trim().toLowerCase(java.util.Locale.ROOT);
        String ip = truncate(request.getRemoteAddr(), 45);
        Integer recent = jdbc.queryForObject(
                "SELECT COUNT(*) FROM bugs_catcher_enquiry WHERE created_at >= DATE_SUB(UTC_TIMESTAMP(), INTERVAL 1 HOUR) AND (ip_address=? OR official_email=?)",
                Integer.class, ip, email);
        if (recent != null && recent >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before sending another enquiry.");
        }
        jdbc.update(
                "INSERT INTO bugs_catcher_enquiry(college_name,contact_person_name,official_email,phone_number,message,consent_given,ip_address,user_agent) VALUES(?,?,?,?,?,TRUE,?,?)",
                body.collegeName().trim(), body.contactPersonName().trim(), email, body.phoneNumber().trim(), clean(body.message()), ip, truncate(request.getHeader("User-Agent"), 500));
        return Map.of("submitted", true, "message", "Thank you. Your enquiry has been received.");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(HttpServletRequest request) {
        auth.requireRole(request, "ADMIN");
        return jdbc.queryForList("SELECT id,college_name AS collegeName,contact_person_name AS contactPersonName,official_email AS officialEmail,phone_number AS phoneNumber,message,consent_given AS consentGiven,status,created_at AS createdAt FROM bugs_catcher_enquiry ORDER BY created_at DESC LIMIT 500");
    }

    private static String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private static String truncate(String value, int max) { return value == null ? null : value.substring(0, Math.min(max, value.length())); }

    public record EnquiryRequest(
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 240) String collegeName,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 160) String contactPersonName,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email @jakarta.validation.constraints.Size(max = 254) String officialEmail,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Pattern(regexp = "\\+?[0-9][0-9\\s().-]{7,30}") String phoneNumber,
            @jakarta.validation.constraints.Size(max = 3000) String message,
            @jakarta.validation.constraints.AssertTrue boolean consent,
            @jakarta.validation.constraints.Size(max = 200) String website) {}
}
