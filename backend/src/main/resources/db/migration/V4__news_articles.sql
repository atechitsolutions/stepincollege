CREATE TABLE news_articles (
  id VARCHAR(64) NOT NULL,
  title VARCHAR(240) NOT NULL,
  slug VARCHAR(280) NOT NULL,
  summary TEXT NOT NULL,
  content LONGTEXT NOT NULL,
  category VARCHAR(80) NOT NULL,
  featured_image VARCHAR(1000) NOT NULL,
  university VARCHAR(240) NOT NULL,
  author VARCHAR(180) NOT NULL,
  read_time VARCHAR(32) NOT NULL,
  views BIGINT NOT NULL DEFAULT 0,
  likes BIGINT NOT NULL DEFAULT 0,
  publish_date DATE NOT NULL,
  featured BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id),
  UNIQUE KEY uq_news_article_slug (slug),
  KEY ix_news_article_category_date (category, publish_date),
  KEY ix_news_article_featured_date (featured, publish_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE news_article_tags (
  article_id VARCHAR(64) NOT NULL,
  tag VARCHAR(100) NOT NULL,
  PRIMARY KEY (article_id, tag),
  CONSTRAINT fk_news_article_tags_article FOREIGN KEY (article_id) REFERENCES news_articles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
