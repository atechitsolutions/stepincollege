package com.stepincollege.cms;

import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@Profile("local")
@RequestMapping("/api/v1/admin/guidance-requests")
public class GuidanceRequestAdminController {
    private final GuidanceRequestRepository requests;

    public GuidanceRequestAdminController(GuidanceRequestRepository requests) {
        this.requests = requests;
    }

    @GetMapping
    public List<GuidanceRequest> list() {
        return requests.findAllByOrderByCreatedAtDesc();
    }

    @PutMapping("/{id}")
    public GuidanceRequest update(@PathVariable String id,
                                  @Valid @RequestBody GuidanceRequestController.GuidanceRequestDraft draft) {
        GuidanceRequest request = requests.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
        request.update(draft.name(), draft.email(), draft.phone(), draft.interest(), draft.pathway(), draft.status());
        return requests.save(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        if (!requests.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found");
        requests.deleteById(id);
    }
}
