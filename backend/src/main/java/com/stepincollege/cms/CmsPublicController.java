package com.stepincollege.cms;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/content")
public class CmsPublicController {
    private final CmsContentService content;

    public CmsPublicController(CmsContentService content) {
        this.content = content;
    }

    @GetMapping("/{section}")
    public CmsContentService.PublicCollection list(@PathVariable String section) {
        return content.getPublicCollection(section);
    }
}
