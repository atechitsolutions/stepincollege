package com.stepincollege.news;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, String> {
    Optional<NewsArticle> findBySlug(String slug);
}
