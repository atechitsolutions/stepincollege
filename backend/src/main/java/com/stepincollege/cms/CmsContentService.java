package com.stepincollege.cms;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class CmsContentService {
    private static final Pattern SECTION = Pattern.compile("[a-z0-9-]{1,48}");
    private static final TypeReference<Map<String, Object>> PAYLOAD_TYPE = new TypeReference<>() {};

    private final CmsContentRepository content;
    private final CmsSeededSectionRepository seededSections;
    private final ObjectMapper objectMapper;

    public CmsContentService(CmsContentRepository content, CmsSeededSectionRepository seededSections, ObjectMapper objectMapper) {
        this.content = content;
        this.seededSections = seededSections;
        this.objectMapper = objectMapper;
    }

    public List<ContentItem> listPublic(String section) {
        validateSection(section);
        return content.findBySectionAndPublishedTrueOrderBySortOrderAscTitleAsc(section)
                .stream().map(this::toItem).toList();
    }

    public PublicCollection getPublicCollection(String section) {
        validateSection(section);
        return new PublicCollection(seededSections.existsById(section), listPublic(section));
    }

    public List<ContentItem> listAdmin(String section) {
        validateSection(section);
        return content.findBySectionOrderBySortOrderAscTitleAsc(section)
                .stream().map(this::toItem).toList();
    }

    @Transactional(readOnly = true)
    public List<String> seededSections() {
        return seededSections.findAll().stream().map(CmsSeededSection::getSection).sorted().toList();
    }

    @Transactional
    public ContentItem create(String section, ContentDraft draft) {
        validateSection(section);
        validateDraft(draft);
        if (content.existsBySectionAndSlug(section, draft.slug().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An item with this slug already exists in the section");
        }
        return toItem(content.save(new CmsContent(section, draft.slug().trim(), draft.title().trim(),
                serialize(draft.data()), draft.sortOrder() == null ? 0 : draft.sortOrder(),
                draft.published() == null || draft.published())));
    }

    @Transactional
    public ContentItem update(String section, String id, ContentDraft draft) {
        validateSection(section);
        validateDraft(draft);
        CmsContent item = content.findByIdAndSection(id, section)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Content item not found"));
        String slug = draft.slug().trim();
        if (content.existsBySectionAndSlugAndIdNot(section, slug, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An item with this slug already exists in the section");
        }
        item.update(slug, draft.title().trim(), serialize(draft.data()),
                draft.sortOrder() == null ? 0 : draft.sortOrder(),
                draft.published() == null || draft.published());
        return toItem(content.save(item));
    }

    @Transactional
    public void delete(String section, String id) {
        validateSection(section);
        CmsContent item = content.findByIdAndSection(id, section)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Content item not found"));
        content.delete(item);
    }

    @Transactional
    public List<String> seedOnce(Map<String, List<ContentDraft>> defaults) {
        if (defaults == null || defaults.size() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid content defaults");
        }
        for (Map.Entry<String, List<ContentDraft>> sectionDefaults : defaults.entrySet()) {
            String section = sectionDefaults.getKey();
            validateSection(section);
            List<ContentDraft> drafts = sectionDefaults.getValue();
            if (drafts == null || drafts.size() > 500) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid defaults for section " + section);
            }
            if (seededSections.existsById(section)) continue;
            for (ContentDraft draft : drafts) {
                validateDraft(draft);
                String slug = draft.slug().trim();
                if (!content.existsBySectionAndSlug(section, slug)) {
                    content.save(new CmsContent(section, slug, draft.title().trim(), serialize(draft.data()),
                            draft.sortOrder() == null ? 0 : draft.sortOrder(),
                            draft.published() == null || draft.published()));
                }
            }
            seededSections.save(new CmsSeededSection(section));
        }
        return defaults.keySet().stream().sorted().toList();
    }

    private ContentItem toItem(CmsContent item) {
        try {
            return new ContentItem(item.getId(), item.getSection(), item.getSlug(), item.getTitle(),
                    objectMapper.readValue(item.getPayload(), PAYLOAD_TYPE), item.getSortOrder(), item.isPublished(),
                    item.getCreatedAt(), item.getUpdatedAt());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored CMS content is not valid JSON for item " + item.getId(), e);
        }
    }

    private String serialize(Map<String, Object> data) {
        try {
            String payload = objectMapper.writeValueAsString(data);
            if (payload.length() > 1_000_000) {
                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Content fields exceed the 1 MB limit");
            }
            return payload;
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content fields must be valid JSON", e);
        }
    }

    private static void validateSection(String section) {
        if (section == null || !SECTION.matcher(section).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid content section");
        }
    }

    private static void validateDraft(ContentDraft draft) {
        if (draft == null || draft.slug() == null || draft.slug().isBlank() || draft.slug().length() > 180
                || draft.title() == null || draft.title().isBlank() || draft.title().length() > 255
                || draft.data() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Slug, title, and content fields are required");
        }
    }

    public record ContentDraft(String slug, String title, Map<String, Object> data, Integer sortOrder, Boolean published) {}
    public record ContentItem(String id, String section, String slug, String title, Map<String, Object> data,
                              int sortOrder, boolean published, java.time.Instant createdAt, java.time.Instant updatedAt) {}
    public record PublicCollection(boolean initialized, List<ContentItem> items) {}
}
