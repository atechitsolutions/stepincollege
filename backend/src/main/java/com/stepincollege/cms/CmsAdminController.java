package com.stepincollege.cms;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/content")
public class CmsAdminController {
    private final CmsContentService content;
    private final AuthService auth;

    public CmsAdminController(CmsContentService content,AuthService auth) {
        this.content = content;
        this.auth=auth;
    }

    @GetMapping("/{section}")
    public List<CmsContentService.ContentItem> list(@PathVariable String section,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return content.listAdmin(section);
    }

    @GetMapping("/bootstrap")
    public Map<String,List<String>> bootstrapStatus(HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return Map.of("seededSections", content.seededSections());
    }

    @PostMapping("/bootstrap")
    public Map<String, List<String>> bootstrap(@RequestBody Map<String, List<CmsContentService.ContentDraft>> defaults,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return Map.of("seededSections", content.seedOnce(defaults));
    }

    @PostMapping("/{section}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public CmsContentService.ContentItem create(@PathVariable String section,
                                                @RequestBody CmsContentService.ContentDraft draft,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return content.create(section, draft);
    }

    @PutMapping("/{section}/{id}")
    public CmsContentService.ContentItem update(@PathVariable String section, @PathVariable String id,
                                                @RequestBody CmsContentService.ContentDraft draft,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return content.update(section, id, draft);
    }

    @DeleteMapping("/{section}/{id}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String section, @PathVariable String id,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        content.delete(section, id);
    }
}
