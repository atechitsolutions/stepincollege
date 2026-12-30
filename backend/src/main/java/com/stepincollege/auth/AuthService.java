package com.stepincollege.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class AuthService {
    private static final String COOKIE_NAME = "SIC_AUTH";
    private static final Duration SESSION_LIFETIME = Duration.ofDays(30);
    private final UserAccountRepository users;
    private final AuthSessionRepository sessions;
    private final StudentProfileRepository profiles;
    private final JdbcTemplate jdbc;
    private static final int PASSWORD_ITERATIONS = 210_000;
    private static final int PASSWORD_KEY_BITS = 256;
    private final SecureRandom random = new SecureRandom();

    public String createPasswordHash(String password) { return hashPassword(password); }

    public boolean passwordMatchesHash(String password, String encoded) { return passwordMatches(password, encoded); }

    @Transactional
    public UserAccount provisionPartnerAccount(String email, String fullName, String initialPassword, String roleCode) {
        String normalizedEmail = normalizeEmail(email);
        UserAccount user = users.findByEmail(normalizedEmail).orElseGet(() -> {
            UserAccount created=users.saveAndFlush(new UserAccount(normalizedEmail, hashPassword(initialPassword), fullName.trim()));
            jdbc.update("UPDATE users SET status='ACTIVE' WHERE id=?",created.getId());
            return users.findById(created.getId()).orElseThrow();
        });
        Integer roleId = jdbc.queryForObject("SELECT id FROM roles WHERE code=?", Integer.class, roleCode);
        jdbc.update("INSERT IGNORE INTO user_roles(user_id, role_id) VALUES (?, ?)", user.getId(), roleId);
        return user;
    }

    @Transactional
    public void setPartnerPassword(Long userId,String password) {
        UserAccount user=users.findById(userId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"account_not_found"));
        jdbc.update("UPDATE users SET password_hash=? WHERE id=?",hashPassword(password),userId);
        sessions.findAll().stream().filter(s->s.getUserId().equals(userId)&&s.getRevokedAt()==null).forEach(s->s.revoke(Instant.now()));
    }

    @Transactional
    public String loginPartner(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        UserAccount user = users.findByEmail(normalizedEmail).orElse(null);
        if (user == null || !"ACTIVE".equals(user.getStatus()) || !passwordMatches(password, user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_email_or_password");
        Integer assigned = jdbc.queryForObject("SELECT COUNT(*) FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? AND r.code IN ('DIRECT_PARTNER','SUBPARTNER')", Integer.class, user.getId());
        if (assigned == null || assigned == 0) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "partner_role_required");
        return user.getEmail();
    }

    @Transactional(readOnly = true)
    public String currentEmail(Long userId) { return users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "session_expired")).getEmail(); }

    public AuthService(UserAccountRepository users, AuthSessionRepository sessions, StudentProfileRepository profiles, JdbcTemplate jdbc) {
        this.users = users;
        this.sessions = sessions;
        this.profiles = profiles;
        this.jdbc = jdbc;
    }

    @Transactional
    public Long registerFaculty(String fullName, String email, String phone, String password,
                                HttpServletRequest request, HttpServletResponse response) {
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmail(normalizedEmail)) throw new ResponseStatusException(HttpStatus.CONFLICT, "email_already_registered");
        UserAccount user = users.saveAndFlush(new UserAccount(normalizedEmail, hashPassword(password), fullName.trim()));
        Integer roleId = jdbc.queryForObject("SELECT id FROM roles WHERE code='FACULTY'", Integer.class);
        jdbc.update("INSERT INTO user_roles(user_id, role_id) VALUES (?, ?)", user.getId(), roleId);
        issueSession(user, request, response);
        return user.getId();
    }

    @Transactional(readOnly = true)
    public Long requireUserId(HttpServletRequest request) { return userForCookie(request).getId(); }

    @Transactional(readOnly = true)
    public Long requireRole(HttpServletRequest request, String roleCode) {
        Long userId = userForCookie(request).getId();
        Integer assigned = jdbc.queryForObject("SELECT COUNT(*) FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? AND r.code=?", Integer.class, userId, roleCode);
        if (assigned == null || assigned == 0) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "role_required");
        return userId;
    }

    @Transactional(readOnly = true)
    public boolean hasRole(Long userId, String roleCode) {
        Integer assigned=jdbc.queryForObject("SELECT COUNT(*) FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? AND r.code=?",Integer.class,userId,roleCode);
        return assigned != null && assigned > 0;
    }

    @Transactional
    public AccountResponse register(String fullName, String email, String password, String goal,
                                   HttpServletRequest request, HttpServletResponse response) {
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "email_already_registered");
        }
        UserAccount user = users.saveAndFlush(new UserAccount(normalizedEmail, hashPassword(password), fullName.trim()));
        Integer roleId = jdbc.queryForObject("SELECT id FROM roles WHERE code='STUDENT'", Integer.class);
        jdbc.update("INSERT INTO user_roles(user_id, role_id) VALUES (?, ?)", user.getId(), roleId);
        profiles.save(new StudentProfile(user.getId(), goal == null ? null : goal.trim()));
        issueSession(user, request, response);
        return account(user);
    }

    @Transactional
    public AccountResponse login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        String normalizedEmail = normalizeEmail(email);
        UserAccount user = users.findByEmail(normalizedEmail).orElse(null);
        if (user == null || !"ACTIVE".equals(user.getStatus()) || !passwordMatches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_email_or_password");
        }
        user.setLastLoginAt(Instant.now());
        issueSession(user, request, response);
        return account(user);
    }

    @Transactional(readOnly = true)
    public AccountResponse currentAccount(HttpServletRequest request) {
        UserAccount user = userForCookie(request);
        return account(user);
    }

    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String rawToken = authCookie(request);
        if (rawToken != null) {
            sessions.findFirstByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hashToken(rawToken), Instant.now())
                    .ifPresent(session -> session.revoke(Instant.now()));
        }
        response.addHeader(HttpHeaders.SET_COOKIE, expiredCookie(request).toString());
    }

    private UserAccount userForCookie(HttpServletRequest request) {
        String rawToken = authCookie(request);
        if (rawToken == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "sign_in_required");
        AuthSession session = sessions.findFirstByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hashToken(rawToken), Instant.now())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "session_expired"));
        UserAccount user = users.findById(session.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "session_expired"));
        if (!"ACTIVE".equals(user.getStatus())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "account_inactive");
        return user;
    }

    private AccountResponse account(UserAccount user) {
        String goal = profiles.findById(user.getId()).map(StudentProfile::getPreferredFields).orElse("");
        var roles = jdbc.queryForList("SELECT r.code FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? ORDER BY r.code", String.class, user.getId());
        return new AccountResponse(user.getId(), user.getFullName(), user.getEmail(), goal, roles);
    }

    private void issueSession(UserAccount user, HttpServletRequest request, HttpServletResponse response) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String rawToken = HexFormat.of().formatHex(bytes);
        Instant expiresAt = Instant.now().plus(SESSION_LIFETIME);
        sessions.save(new AuthSession(user.getId(), hashToken(rawToken), expiresAt));
        response.addHeader(HttpHeaders.SET_COOKIE, authCookie(rawToken, request).toString());
    }

    private ResponseCookie authCookie(String value, HttpServletRequest request) {
        return ResponseCookie.from(COOKIE_NAME, value).httpOnly(true).secure(request.isSecure())
                .sameSite("Lax").path("/api").maxAge(SESSION_LIFETIME).build();
    }

    private ResponseCookie expiredCookie(HttpServletRequest request) {
        return ResponseCookie.from(COOKIE_NAME, "").httpOnly(true).secure(request.isSecure())
                .sameSite("Lax").path("/api").maxAge(Duration.ZERO).build();
    }

    private static String authCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) if (COOKIE_NAME.equals(cookie.getName())) return cookie.getValue();
        return null;
    }

    private static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private static String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    private String hashPassword(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] derived = derivePassword(password, salt, PASSWORD_ITERATIONS);
        return "pbkdf2-sha256$" + PASSWORD_ITERATIONS + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
                + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(derived);
    }

    private boolean passwordMatches(String password, String encoded) {
        try {
            String[] parts = encoded.split("\\$", -1);
            if (parts.length != 4 || !parts[0].equals("pbkdf2-sha256")) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 100_000 || iterations > 1_000_000) return false;
            byte[] salt = Base64.getUrlDecoder().decode(parts[2]);
            byte[] expected = Base64.getUrlDecoder().decode(parts[3]);
            return MessageDigest.isEqual(expected, derivePassword(password, salt, iterations));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] derivePassword(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, PASSWORD_KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    public record AccountResponse(Long id, String name, String email, String goal, java.util.List<String> roles) {}
}
