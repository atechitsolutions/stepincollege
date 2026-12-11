package com.stepincollege.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;

@Entity
@Table(name = "cms_content")
public class CmsContent {
    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 48)
    private String section;

    @Column(nullable = false, length = 180)
    private String slug;

    @Column(nullable = false, length = 255)
    private String title;

    @JdbcTypeCode(Types.LONGVARCHAR)
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String payload;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean published = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    protected CmsContent() {}

    public CmsContent(String section, String slug, String title, String payload, int sortOrder, boolean published) {
        this.id = java.util.UUID.randomUUID().toString();
        this.section = section;
        this.slug = slug;
        this.title = title;
        this.payload = payload;
        this.sortOrder = sortOrder;
        this.published = published;
    }

    public String getId() { return id; }
    public String getSection() { return section; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getPayload() { return payload; }
    public int getSortOrder() { return sortOrder; }
    public boolean isPublished() { return published; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(String slug, String title, String payload, int sortOrder, boolean published) {
        this.slug = slug;
        this.title = title;
        this.payload = payload;
        this.sortOrder = sortOrder;
        this.published = published;
    }
}
