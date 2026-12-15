package com.stepincollege.consultation;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/consultations")
public class ConsultationController {
    private final ConsultationService consultations;
    private final AuthService auth;

    public ConsultationController(ConsultationService consultations, AuthService auth) {
        this.consultations = consultations;
        this.auth = auth;
    }

    @PostMapping("/request")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultationService.ConsultationView request(@Valid @RequestBody RequestDraft body, HttpServletRequest request) {
        Long student = auth.requireRole(request, "STUDENT");
        return consultations.request(student, body.facultyId(), body.topic());
    }

    @PostMapping("/{id}/accept")
    public ConsultationService.ConsultationView accept(@PathVariable String id, HttpServletRequest request) {
        return consultations.accept(auth.requireRole(request, "FACULTY"), id);
    }

    @PostMapping("/{id}/continue-paid")
    public ConsultationService.ConsultationView continuePaid(@PathVariable String id, @Valid @RequestBody PaidConsent body, HttpServletRequest request) {
        return consultations.continuePaid(auth.requireRole(request, "STUDENT"), id, body.consent());
    }

    @PostMapping("/{id}/end")
    public ConsultationService.ConsultationView end(@PathVariable String id, HttpServletRequest request) {
        return consultations.end(auth.requireUserId(request), id);
    }

    @GetMapping("/history")
    public List<ConsultationService.ConsultationView> history(HttpServletRequest request) {
        return consultations.messagesHistory(auth.requireUserId(request));
    }

    @GetMapping("/{id}")
    public ConsultationService.ConsultationView get(@PathVariable String id, HttpServletRequest request) {
        return consultations.get(id, auth.requireUserId(request));
    }

    @GetMapping("/{id}/messages")
    public List<ConsultationService.MessageView> messages(@PathVariable String id, HttpServletRequest request) {
        return consultations.messages(id, auth.requireUserId(request));
    }

    @PostMapping("/{id}/messages/{messageId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable String id, @PathVariable long messageId, HttpServletRequest request) {
        consultations.markRead(id, auth.requireUserId(request), messageId);
    }

    public record RequestDraft(@NotNull Long facultyId, @NotBlank @Size(max=180) String topic) {}
    public record PaidConsent(boolean consent) {}
}
