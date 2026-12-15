package com.stepincollege.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {
    private final JdbcTemplate jdbc;
    private final RestClient razorpay;
    private final ObjectMapper json;
    private final String keyId;
    private final String keySecret;
    private final String webhookSecret;

    public PaymentService(JdbcTemplate jdbc, ObjectMapper json,
            @Value("${payment.razorpay.key-id:}") String keyId,
            @Value("${payment.razorpay.key-secret:}") String keySecret,
            @Value("${payment.razorpay.webhook-secret:}") String webhookSecret) {
        this.jdbc=jdbc; this.json=json; this.keyId=keyId; this.keySecret=keySecret; this.webhookSecret=webhookSecret;
        this.razorpay=RestClient.builder().baseUrl("https://api.razorpay.com/v1").defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE).build();
    }

    @Transactional
    public OrderView createWalletOrder(Long studentId, long amountPaise) {
        requireConfigured();
        if (amountPaise < 10000 || amountPaise > 500000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"recharge_must_be_100_to_5000_inr");
        String internalId=UUID.randomUUID().toString();
        JsonNode response;
        try {
            response=razorpay.post().uri("/orders").headers(h -> h.setBasicAuth(keyId,keySecret))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("amount",amountPaise,"currency","INR","receipt","sic-"+internalId.substring(0,24),"notes",Map.of("purpose","student consultation credits")))
                    .retrieve().body(JsonNode.class);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"razorpay_order_creation_failed");
        }
        String gatewayOrder=response==null?null:response.path("id").asText(null);
        if(gatewayOrder==null||gatewayOrder.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"razorpay_order_creation_failed");
        jdbc.update("INSERT INTO razorpay_orders(id,student_id,gateway_order_id,amount_paise,currency,status) VALUES (?,?,?,?,'INR','CREATED')",internalId,studentId,gatewayOrder,amountPaise);
        return new OrderView(gatewayOrder,keyId,amountPaise,"INR","CREATED");
    }

    @Transactional
    public WalletView verifyCheckout(Long studentId, String gatewayOrderId, String paymentId, String signature) {
        requireConfigured();
        Map<String,Object> order=findOrder(gatewayOrderId,studentId);
        if(!validCheckoutSignature(gatewayOrderId,paymentId,signature)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"payment_signature_invalid");
        JsonNode payment;
        try { payment=razorpay.get().uri("/payments/{id}",paymentId).headers(h->h.setBasicAuth(keyId,keySecret)).retrieve().body(JsonNode.class); }
        catch(Exception e) { throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"razorpay_payment_verification_failed"); }
        if(payment==null || !gatewayOrderId.equals(payment.path("order_id").asText()) || payment.path("amount").asLong(-1)!=((Number)order.get("amount_paise")).longValue() || !"INR".equals(payment.path("currency").asText()) || !"captured".equals(payment.path("status").asText()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"payment_not_captured_or_order_mismatch");
        creditCapturedOrder(gatewayOrderId,paymentId);
        return wallet(studentId);
    }

    @Transactional
    public boolean acceptWebhook(byte[] rawBody, String signature, String eventId) {
        if(webhookSecret.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"razorpay_webhook_not_configured");
        if(eventId==null||eventId.isBlank()||eventId.length()>100||!constantTimeEquals(hmacHex(webhookSecret,rawBody),signature))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"webhook_signature_invalid");
        JsonNode event;
        try { event=json.readTree(rawBody); }
        catch(Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"webhook_body_invalid"); }
        String eventType=event.path("event").asText();
        try { jdbc.update("INSERT INTO razorpay_webhook_events(event_id,event_type) VALUES (?,?)",eventId,eventType); }
        catch(org.springframework.dao.DuplicateKeyException duplicate) { return true; }
        if("payment.captured".equals(eventType)) {
            JsonNode entity=event.path("payload").path("payment").path("entity");
            String orderId=entity.path("order_id").asText(null), paymentId=entity.path("id").asText(null);
            if(orderId!=null&&paymentId!=null) {
                Map<String,Object> order=findOrderOrNull(orderId);
                if(order!=null && entity.path("amount").asLong(-1)==((Number)order.get("amount_paise")).longValue() && "INR".equals(entity.path("currency").asText())) creditCapturedOrder(orderId,paymentId);
            }
        }
        return true;
    }

    @Transactional
    public WalletView wallet(Long studentId) {
        jdbc.update("INSERT INTO student_wallets(student_id) VALUES (?) ON DUPLICATE KEY UPDATE student_id=VALUES(student_id)",studentId);
        Map<String,Object> row=jdbc.queryForMap("SELECT balance_paise,total_recharged_paise,total_spent_paise FROM student_wallets WHERE student_id=?",studentId);
        return new WalletView(((Number)row.get("balance_paise")).longValue(),((Number)row.get("total_recharged_paise")).longValue(),((Number)row.get("total_spent_paise")).longValue());
    }

    @Transactional(readOnly=true)
    public List<WalletTransactionView> transactions(Long studentId) {
        return jdbc.query("SELECT id,type,status,amount_paise,description,consultation_id,payment_order_id,created_at FROM wallet_transactions WHERE student_id=? ORDER BY id DESC LIMIT 200",
                (rs,row)->new WalletTransactionView(rs.getLong("id"),rs.getString("type"),rs.getString("status"),rs.getLong("amount_paise"),rs.getString("description"),rs.getString("consultation_id"),rs.getString("payment_order_id"),instant(rs.getTimestamp("created_at"))),studentId);
    }

    private void creditCapturedOrder(String gatewayOrderId,String paymentId) {
        Map<String,Object> order=findOrderOrNull(gatewayOrderId); if(order==null)return;
        String internalId=String.valueOf(order.get("id")); Long studentId=((Number)order.get("student_id")).longValue(); long amount=((Number)order.get("amount_paise")).longValue();
        Map<String,Object> locked=jdbc.queryForMap("SELECT status FROM razorpay_orders WHERE id=? FOR UPDATE",internalId);
        if("CAPTURED".equals(locked.get("status")))return;
        jdbc.update("INSERT INTO student_wallets(student_id) VALUES (?) ON DUPLICATE KEY UPDATE student_id=VALUES(student_id)",studentId);
        jdbc.update("UPDATE student_wallets SET balance_paise=balance_paise+?,total_recharged_paise=total_recharged_paise+? WHERE student_id=?",amount,amount,studentId);
        jdbc.update("INSERT INTO wallet_transactions(student_id,payment_order_id,idempotency_key,type,status,amount_paise,description) VALUES (?,?,?,'WALLET_RECHARGE','COMPLETED',?,'Razorpay consultation credit recharge')",
                studentId,internalId,"razorpay-order:"+gatewayOrderId,amount);
        jdbc.update("UPDATE razorpay_orders SET status='CAPTURED',gateway_payment_id=?,captured_at=UTC_TIMESTAMP(3) WHERE id=?",paymentId,internalId);
    }

    private Map<String,Object> findOrder(String gatewayOrderId,Long studentId) {
        try{return jdbc.queryForMap("SELECT * FROM razorpay_orders WHERE gateway_order_id=? AND student_id=?",gatewayOrderId,studentId);}
        catch(org.springframework.dao.EmptyResultDataAccessException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"payment_order_not_found");}
    }
    private Map<String,Object> findOrderOrNull(String gatewayOrderId) {
        try{return jdbc.queryForMap("SELECT * FROM razorpay_orders WHERE gateway_order_id=?",gatewayOrderId);}
        catch(org.springframework.dao.EmptyResultDataAccessException e){return null;}
    }
    private boolean validCheckoutSignature(String orderId,String paymentId,String signature) {
        return signature!=null && constantTimeEquals(hmacHex(keySecret, (orderId+"|"+paymentId).getBytes(StandardCharsets.UTF_8)),signature);
    }
    private static String hmacHex(String secret,byte[] data) {
        try { Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256")); return HexFormat.of().formatHex(mac.doFinal(data)); }
        catch(Exception e){throw new IllegalStateException("HMAC-SHA256 unavailable",e);}
    }
    private static boolean constantTimeEquals(String expected,String supplied) {
        if(expected==null||supplied==null)return false;
        try{return MessageDigest.isEqual(HexFormat.of().parseHex(expected),HexFormat.of().parseHex(supplied));}
        catch(IllegalArgumentException e){return false;}
    }
    private void requireConfigured() {
        if(keyId.isBlank()||keySecret.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"razorpay_not_configured");
    }
    private static Instant instant(Timestamp ts){return ts==null?null:ts.toInstant();}

    public record OrderView(String orderId,String keyId,long amount,String currency,String status) {}
    public record WalletView(long balancePaise,long totalRechargedPaise,long totalSpentPaise) {}
    public record WalletTransactionView(long id,String type,String status,long amountPaise,String description,String consultationId,String paymentOrderId,Instant createdAt) {}
}
