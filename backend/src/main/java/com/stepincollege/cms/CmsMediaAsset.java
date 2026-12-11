package com.stepincollege.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;

@Entity
@Table(name = "cms_media_assets")
public class CmsMediaAsset {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "content_type", nullable = false, length = 40)
    private String contentType;

    @Column(name = "byte_size", nullable = false)
    private long byteSize;

    @JdbcTypeCode(Types.LONGVARBINARY)
    @Column(name = "image_data", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected CmsMediaAsset() {}

    public CmsMediaAsset(String originalFilename, String contentType, byte[] imageData) {
        this.id = java.util.UUID.randomUUID().toString();
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.byteSize = imageData.length;
        this.imageData = imageData;
    }

    public String getId() { return id; }
    public String getOriginalFilename() { return originalFilename; }
    public String getContentType() { return contentType; }
    public byte[] getImageData() { return imageData; }
}
