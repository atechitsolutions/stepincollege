package com.stepincollege.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CmsContentRepository extends JpaRepository<CmsContent, String> {
    List<CmsContent> findBySectionAndPublishedTrueOrderBySortOrderAscTitleAsc(String section);
    List<CmsContent> findBySectionOrderBySortOrderAscTitleAsc(String section);
    boolean existsBySection(String section);
    boolean existsBySectionAndSlug(String section, String slug);
    boolean existsBySectionAndSlugAndIdNot(String section, String slug, String id);
    Optional<CmsContent> findByIdAndSection(String id, String section);
}
