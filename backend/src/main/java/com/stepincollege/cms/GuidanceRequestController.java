package com.stepincollege.cms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/api/v1")
public class GuidanceRequestController {
    private final GuidanceRequestRepository requests;

    public GuidanceRequestController(GuidanceRequestRepository requests) {
        this.requests = requests;
    }

    @PostMapping("/guidance-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public GuidanceRequest create(@Valid @RequestBody GuidanceRequestDraft draft) {
        return requests.save(new GuidanceRequest(draft.name(), draft.email(), draft.phone(), draft.interest(), draft.pathway()));
    }

    public record GuidanceRequestDraft(
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "[+0-9 ()-]{8,20}") String phone,
            @NotBlank @Size(max = 180) String interest,
            @Size(max = 180) String pathway,
            @Pattern(regexp = "NEW|CONTACTED|CLOSED") String status
    ) {}
}
