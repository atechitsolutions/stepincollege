package com.stepincollege.news;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;
import org.hibernate.annotations.JdbcTypeCode;

@Entity
@Table(name = "news_articles")
public class NewsArticle {
    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(nullable = false, length = 240)
    private String title;

    @Column(nullable = false, unique = true, length = 280)
    private String slug;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @JdbcTypeCode(Types.LONGVARCHAR)
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(name = "featured_image", nullable = false, length = 1000)
    private String featuredImage;

    @Column(nullable = false, length = 240)
    private String university;

    @Column(nullable = false, length = 180)
    private String author;

    @Column(name = "read_time", nullable = false, length = 32)
    private String readTime;

    @Column(nullable = false)
    private long views;

    @Column(nullable = false)
    private long likes;

    @Column(name = "publish_date", nullable = false)
    private LocalDate publishDate;

    @Column(nullable = false)
    private boolean featured;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "news_article_tags", joinColumns = @JoinColumn(name = "article_id"))
    @Column(name = "tag", nullable = false, length = 100)
    private List<String> tags = new ArrayList<>();

    public NewsArticle() {}

    public String getId() { return id; }
    public void setId(String value) { id = value; }
    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }
    public String getSlug() { return slug; }
    public void setSlug(String value) { slug = value; }
    public String getSummary() { return summary; }
    public void setSummary(String value) { summary = value; }
    public String getContent() { return content; }
    public void setContent(String value) { content = value; }
    public String getCategory() { return category; }
    public void setCategory(String value) { category = value; }
    public String getFeaturedImage() { return featuredImage; }
    public void setFeaturedImage(String value) { featuredImage = value; }
    public String getUniversity() { return university; }
    public void setUniversity(String value) { university = value; }
    public String getAuthor() { return author; }
    public void setAuthor(String value) { author = value; }
    public String getReadTime() { return readTime; }
    public void setReadTime(String value) { readTime = value; }
    public long getViews() { return views; }
    public void setViews(long value) { views = value; }
    public long getLikes() { return likes; }
    public void setLikes(long value) { likes = value; }
    public LocalDate getPublishDate() { return publishDate; }
    public void setPublishDate(LocalDate value) { publishDate = value; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean value) { featured = value; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> value) { tags = value == null ? new ArrayList<>() : new ArrayList<>(value); }
}
