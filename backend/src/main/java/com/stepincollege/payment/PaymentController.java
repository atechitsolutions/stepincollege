package com.stepincollege.payment;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class PaymentController {
    private final PaymentService payments;
    private final AuthService auth;
    private final String keyId;
    private final boolean configured;

    public PaymentController(PaymentService payments, AuthService auth,
            @org.springframework.beans.factory.annotation.Value("${payment.razorpay.key-id:}") String keyId,
            @org.springframework.beans.factory.annotation.Value("${payment.razorpay.key-secret:}") String keySecret,
            @org.springframework.beans.factory.annotation.Value("${payment.razorpay.webhook-secret:}") String webhookSecret) {
        this.payments=payments; this.auth=auth; this.keyId=keyId; this.configured=!keyId.isBlank()&&!keySecret.isBlank()&&!webhookSecret.isBlank();
    }

    @GetMapping("/api/v1/payments/config")
    public Map<String,Object> config() { return Map.of("provider","razorpay","configured",configured,"keyId",keyId); }

    @GetMapping("/api/v1/wallet")
    public PaymentService.WalletView wallet(HttpServletRequest request) {
        return payments.wallet(auth.requireRole(request,"STUDENT"));
    }

    @GetMapping("/api/v1/wallet/transactions")
    public List<PaymentService.WalletTransactionView> transactions(HttpServletRequest request) {
        return payments.transactions(auth.requireRole(request,"STUDENT"));
    }

    @PostMapping("/api/v1/wallet/recharge-order")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentService.OrderView createOrder(@Valid @RequestBody RechargeDraft body,HttpServletRequest request) {
        return payments.createWalletOrder(auth.requireRole(request,"STUDENT"),body.amountPaise());
    }

    @PostMapping("/api/v1/wallet/payment/verify")
    public PaymentService.WalletView verify(@Valid @RequestBody VerifyDraft body,HttpServletRequest request) {
        return payments.verifyCheckout(auth.requireRole(request,"STUDENT"),body.orderId(),body.paymentId(),body.signature());
    }

    @PostMapping(value="/api/v1/payments/razorpay/webhook",consumes="application/json")
    public Map<String,Boolean> webhook(@RequestBody byte[] rawBody,
            @RequestHeader(value="X-Razorpay-Signature",required=false) String signature,
            @RequestHeader(value="x-razorpay-event-id",required=false) String eventId) {
        return Map.of("received",payments.acceptWebhook(rawBody,signature,eventId));
    }

    public record RechargeDraft(@Min(10000) @Max(500000) long amountPaise) {}
    public record VerifyDraft(@NotBlank @Size(max=64) String orderId,@NotBlank @Size(max=64) String paymentId,@NotBlank @Size(max=128) String signature) {}
}
