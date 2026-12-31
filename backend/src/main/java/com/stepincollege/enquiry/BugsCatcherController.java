package com.stepincollege.enquiry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class BugsCatcherController {
    private final BugsCatcherEnquiryService service;

    public BugsCatcherController(BugsCatcherEnquiryService service) { this.service = service; }

    @PostMapping("/bugs-catcher/enquiries")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> submit(@Valid @RequestBody BugsCatcherEnquiryService.EnquiryRequest body, HttpServletRequest request) {
        return service.submit(body, request);
    }

    @GetMapping("/admin/bugs-catcher-enquiries")
    public List<Map<String, Object>> list(HttpServletRequest request) { return service.list(request); }
}
