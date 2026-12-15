package com.stepincollege.payment;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SettlementController {
    private final SettlementService settlements;
    private final AuthService auth;
    public SettlementController(SettlementService settlements,AuthService auth){this.settlements=settlements;this.auth=auth;}

    @GetMapping("/api/v1/faculty/earnings")
    public SettlementService.EarningsSummary earnings(HttpServletRequest request){return settlements.earnings(auth.requireRole(request,"FACULTY"));}
    @GetMapping("/api/v1/faculty/settlements")
    public List<SettlementService.SettlementView> own(HttpServletRequest request){return settlements.facultySettlements(auth.requireRole(request,"FACULTY"));}
    @PostMapping("/api/v1/faculty/settlements")
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementService.SettlementView request(HttpServletRequest request){return settlements.request(auth.requireRole(request,"FACULTY"));}
    @GetMapping("/api/v1/admin/settlements")
    public List<SettlementService.SettlementView> adminQueue(@RequestParam(required=false) String status,HttpServletRequest request){auth.requireRole(request,"ADMIN");return settlements.adminQueue(status);}
    @PostMapping("/api/v1/admin/settlements/{id}/review")
    public SettlementService.SettlementView review(@PathVariable long id,@Valid @RequestBody ReviewDraft body,HttpServletRequest request){return settlements.review(auth.requireRole(request,"ADMIN"),id,body.status(),body.paymentReference(),body.note());}
    public record ReviewDraft(@NotBlank String status,@Size(max=120) String paymentReference,@Size(max=1000) String note){}
}
