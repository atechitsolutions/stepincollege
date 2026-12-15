package com.stepincollege.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "cms_seeded_sections")
public class CmsSeededSection {
    @Id
    @Column(length = 48)
    private String section;

    @Column(name = "seeded_at", insertable = false, updatable = false)
    private Instant seededAt;

    protected CmsSeededSection() {}

    public CmsSeededSection(String section) {
        this.section = section;
    }

    public String getSection() { return section; }
}
