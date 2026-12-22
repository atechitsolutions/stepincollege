import React, { useEffect, useMemo, useState } from 'react';
import { motion, useReducedMotion } from 'framer-motion';
import {
  ArrowLeft,
  ArrowRight,
  Bookmark,
  CalendarDays,
  Check,
  Clock3,
  Eye,
  Heart,
  Mail,
  Moon,
  Search,
  Share2,
  Sun,
  TrendingUp,
} from 'lucide-react';
import { newsArticles, newsCategories, scholarshipUpdates, upcomingUpdates } from './newsData.js';
import { useCmsCollection } from './cms.js';
import { trackConversion, updatePageMetadata } from './seo.js';
import './news.css';

const defaultNewsCategoryItems = newsCategories.slice(1).map((title) => ({ title }));

function readStoredArray(key) {
  try {
    const value = JSON.parse(window.localStorage.getItem(key) || '[]');
    return Array.isArray(value) ? value : [];
  } catch (error) {
    console.error(`Unable to read ${key} from local storage.`, error);
    return [];
  }
}

function readStoredObject(key) {
  try {
    const value = JSON.parse(window.localStorage.getItem(key) || '{}');
    return value && typeof value === 'object' && !Array.isArray(value) ? value : {};
  } catch (error) {
    console.error(`Unable to read ${key} from local storage.`, error);
    return {};
  }
}

function persistArray(key, value, toast) {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
  } catch (error) {
    console.error(`Unable to save ${key} to local storage.`, error);
    toast('Your changes could not be saved in this browser.');
  }
}

function articleFromUrl(articles = newsArticles) {
  const slug = new URLSearchParams(window.location.search).get('article');
  return articles.find((article) => article.slug === slug) || null;
}

function formatDate(value) {
  if (value === null || value === undefined || String(value).trim() === '') return 'Date unavailable';
  const date = value instanceof Date ? value : new Date(typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value.trim()) ? `${value.trim()}T12:00:00` : value);
  if (!Number.isFinite(date.getTime())) return 'Date unavailable';
  return new Intl.DateTimeFormat('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  }).format(date);
}

function articleHref(article) {
  return `/?article=${encodeURIComponent(article.slug)}#news`;
}

function followArticleLink(event, article, onOpen) {
  if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
  event.preventDefault();
  onOpen(article);
}

function ArticleImage({ article, className = '' }) {
  return (
    <img
      className={className}
      src={article.featuredImage}
      alt={article.imageAlt}
      loading="lazy"
    />
  );
}

function NewsCard({ article, saved, liked, views, likes, onOpen, onSave, onLike, reduceMotion }) {
  return (
    <motion.article
      className="news-card"
      initial={reduceMotion ? false : { opacity: 0, y: 14 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: reduceMotion ? 0 : 0.32 }}
    >
      <div className="news-card-image">
        <ArticleImage article={article} />
        <span className="news-category">{article.category}</span>
        <button
          className={`news-icon-button news-save-button${saved ? ' is-active' : ''}`}
          type="button"
          onClick={() => onSave(article.id)}
          aria-label={saved ? 'Remove bookmark' : 'Bookmark article'}
          aria-pressed={saved}
        >
          <Bookmark size={16} fill={saved ? 'currentColor' : 'none'} />
        </button>
      </div>
      <div className="news-card-content">
        <div className="news-university">{article.university}</div>
        <a className="news-card-title" href={articleHref(article)} onClick={(event) => followArticleLink(event, article, onOpen)}>
          {article.title}
        </a>
        <p>{article.summary}</p>
        <div className="news-card-stats">
          <span><CalendarDays size={13} />{formatDate(article.publishDate)}</span>
          <span><Clock3 size={13} />{article.readTime}</span>
          <span><Eye size={13} />{Number(views).toLocaleString('en-IN')}</span>
        </div>
        <div className="news-card-footer">
          <span className="news-author-avatar" aria-hidden="true">{article.author.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span>
          <span className="news-author-name">{article.author}</span>
          <button
            className={`news-like-button${liked ? ' is-active' : ''}`}
            type="button"
            onClick={() => onLike(article.id)}
            aria-label={liked ? 'Unlike article' : 'Like article'}
            aria-pressed={liked}
          >
            <Heart size={15} fill={liked ? 'currentColor' : 'none'} />
            <span>{Number(likes).toLocaleString('en-IN')}</span>
          </button>
          <a className="news-read-link" href={articleHref(article)} onClick={(event) => followArticleLink(event, article, onOpen)}>
            Read more <ArrowRight size={14} />
          </a>
        </div>
      </div>
    </motion.article>
  );
}

function NewsSkeleton() {
  return (
    <div className="news-grid" aria-label="Loading news articles" aria-busy="true">
      {Array.from({ length: 4 }, (_, index) => (
        <div className="news-skeleton-card" key={index}>
          <div className="news-skeleton-image" />
          <div className="news-skeleton-lines">
            <span />
            <span />
            <span />
          </div>
        </div>
      ))}
    </div>
  );
}

function NewsDiscoveryPanels({ onOpen, articles, upcoming, scholarships }) {
  const trending = [...articles].sort((a, b) => b.likes - a.likes).slice(0, 3);
  const mostRead = [...articles].sort((a, b) => b.views - a.views).slice(0, 3);

  return (
    <aside className="news-discovery-grid" aria-label="Trending and student updates">
      <section className="news-sidebar-panel">
        <div className="news-sidebar-heading"><TrendingUp size={16} /><h3>Trending articles</h3></div>
        {trending.map((article, index) => (
          <a className="news-trending-link" href={articleHref(article)} key={article.id} onClick={(event) => followArticleLink(event, article, onOpen)}>
            <span className="news-trending-index">0{index + 1}</span>
            <span><b>{article.title}</b><small>{article.category} · {article.readTime}</small></span>
          </a>
        ))}
      </section>
      <section className="news-sidebar-panel">
        <div className="news-sidebar-heading"><Eye size={16} /><h3>Most read this week</h3></div>
        {mostRead.map((article) => (
          <button className="news-most-read" type="button" key={article.id} onClick={() => onOpen(article)}>
            <span>{article.title}</span><b>{article.views.toLocaleString('en-IN')} reads</b>
          </button>
        ))}
      </section>
      <section className="news-sidebar-panel news-deadline-panel">
        <div className="news-sidebar-heading"><CalendarDays size={16} /><h3>Upcoming admission deadlines</h3></div>
        {upcoming.map((update) => (
          <a className="news-update-link" href={update.url} target="_blank" rel="noreferrer" key={update.title}>
            <b>{update.title}</b><span>{update.detail}</span>
          </a>
        ))}
        <p className="news-sidebar-note">Dates can change. Always confirm details on the official portal.</p>
      </section>
      <section className="news-sidebar-panel news-scholarship-panel">
        <div className="news-sidebar-heading"><span className="news-scholarship-spark">✦</span><h3>Scholarship alerts</h3></div>
        {scholarships.map((update) => (
          <a className="news-update-link" href={update.url} target="_blank" rel="noreferrer" key={update.title}>
            <b>{update.title}</b><span>{update.detail}</span>
          </a>
        ))}
      </section>
    </aside>
  );
}

function ArticleDetails({ article, related, views, saved, liked, likes, onBack, onOpen, onSave, onLike, onShare }) {
  const sections = article.sections?.length
    ? article.sections
    : article.content.split(/\n{2,}/).map((body, index) => ({ heading: `Section ${index + 1}`, body }));

  return (
    <div className="news-detail">
      <button className="news-back-button" type="button" onClick={onBack}><ArrowLeft size={16} /> Back to all updates</button>
      <div className="news-detail-heading">
        <span className="news-category news-category-detail">{article.category}</span>
        <h1 id="news-title">{article.title}</h1>
        <p>{article.summary}</p>
        <div className="news-detail-byline">
          <span className="news-author-avatar">{article.author.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span>
          <span><b>{article.author}</b><small>{article.university}</small></span>
          <span><CalendarDays size={14} />{formatDate(article.publishDate)}</span>
          <span><Clock3 size={14} />{article.readTime}</span>
          <span><Eye size={14} />{Number(views).toLocaleString('en-IN')} reads</span>
        </div>
      </div>
      <div className="news-detail-hero"><ArticleImage article={article} /></div>
      <div className="news-detail-actions">
        <button className={saved ? 'is-active' : ''} type="button" onClick={() => onSave(article.id)} aria-pressed={saved}>
          <Bookmark size={16} fill={saved ? 'currentColor' : 'none'} />{saved ? 'Saved for later' : 'Save for later'}
        </button>
        <button className={liked ? 'is-active' : ''} type="button" onClick={() => onLike(article.id)} aria-pressed={liked}>
          <Heart size={16} fill={liked ? 'currentColor' : 'none'} />{Number(likes).toLocaleString('en-IN')} likes
        </button>
        <button type="button" onClick={() => onShare(article)}><Share2 size={16} />Share article</button>
        <button type="button" onClick={() => onShare(article, 'linkedin')}>LinkedIn</button>
        <button type="button" onClick={() => onShare(article, 'whatsapp')}>WhatsApp</button>
        <button type="button" onClick={() => onShare(article, 'copy')}>Copy link</button>
      </div>
      <div className="news-detail-layout">
        <article className="news-article-body">
          <p className="news-article-intro">{article.content}</p>
          {sections.map((section, index) => (
            <section id={`news-content-${article.slug}-${index}`} key={section.heading}>
              <h2>{section.heading}</h2>
              <p>{section.body}</p>
            </section>
          ))}
          <p className="news-editorial-note">This article is general student guidance. Confirm current admissions, exam, and funding information with the relevant official institution or authority.</p>
        </article>
        <aside className="news-toc">
          <b>In this article</b>
          {sections.map((section, index) => (
            <a href={`#news-content-${article.slug}-${index}`} key={section.heading}>{section.heading}</a>
          ))}
        </aside>
      </div>
      <section className="news-related">
        <div className="news-related-heading"><div><span className="news-kicker">KEEP EXPLORING</span><h2>Related articles</h2></div><button type="button" onClick={onBack}>All updates <ArrowRight size={14} /></button></div>
        <div className="news-related-grid">
          {related.slice(0, 3).map((relatedArticle) => (
            <a className="news-related-card" href={articleHref(relatedArticle)} onClick={(event) => followArticleLink(event, relatedArticle, onOpen)} key={relatedArticle.id}>
              <ArticleImage article={relatedArticle} />
              <span className="news-category">{relatedArticle.category}</span>
              <b>{relatedArticle.title}</b>
              <small>{relatedArticle.readTime}</small>
            </a>
          ))}
        </div>
      </section>
    </div>
  );
}

export function NewsInsights({ api, toast = () => {} }) {
  const reduceMotion = useReducedMotion();
  const articles = useCmsCollection(api, 'news', newsArticles);
  const categoriesFromCms = useCmsCollection(api, 'news-categories', defaultNewsCategoryItems);
  const upcoming = useCmsCollection(api, 'upcoming-updates', upcomingUpdates);
  const scholarships = useCmsCollection(api, 'scholarship-updates', scholarshipUpdates);
  const categories = ['All', ...categoriesFromCms.map((category) => category.title || category)];
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [activeCategory, setActiveCategory] = useState('All');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [darkMode, setDarkMode] = useState(false);
  const [carouselIndex, setCarouselIndex] = useState(0);
  const [visibleCardCount, setVisibleCardCount] = useState(4);
  const [carouselPaused, setCarouselPaused] = useState(false);
  const [carouselTransition, setCarouselTransition] = useState(true);
  const [savedIds, setSavedIds] = useState(() => readStoredArray('sic.news.saved'));
  const [likedIds, setLikedIds] = useState(() => readStoredArray('sic.news.liked'));
  const [views, setViews] = useState(() => readStoredObject('sic.news.views'));
  const [likes, setLikes] = useState(() => readStoredObject('sic.news.likes'));
  const [newsletterMessage, setNewsletterMessage] = useState('');
  const [newsletterEmail, setNewsletterEmail] = useState('');
  const filteredArticles = useMemo(() => {
    const term = search.trim().toLowerCase();
    return articles.filter((article) => {
      const matchesCategory = activeCategory === 'All' || article.category === activeCategory;
      const searchableText = [article.title, article.summary, article.category, article.university, article.author, ...article.tags].join(' ').toLowerCase();
      return matchesCategory && (!term || searchableText.includes(term));
    });
  }, [activeCategory, articles, search]);

  const carouselArticles = filteredArticles.length > visibleCardCount
    ? [...filteredArticles, ...filteredArticles.slice(0, visibleCardCount)]
    : filteredArticles;
  const relatedArticles = articles.filter((article) => article.id !== selectedArticle?.id && article.category === selectedArticle?.category);
  const articleViews = (article) => Number(views[article.id] ?? article.views);
  const articleLikes = (article) => Number(likes[article.id] ?? article.likes);

  useEffect(() => {
    const timer = window.setTimeout(() => setLoading(false), 420);
    return () => window.clearTimeout(timer);
  }, []);

  useEffect(() => {
    setSelectedArticle(articleFromUrl(articles));
  }, [articles]);

  useEffect(() => {
    const updateVisibleCardCount = () => {
      setVisibleCardCount(window.innerWidth <= 520 ? 1 : window.innerWidth <= 980 ? 2 : 4);
    };
    updateVisibleCardCount();
    window.addEventListener('resize', updateVisibleCardCount);
    return () => window.removeEventListener('resize', updateVisibleCardCount);
  }, []);

  useEffect(() => {
    setCarouselTransition(false);
    setCarouselIndex(0);
    const frame = window.requestAnimationFrame(() => setCarouselTransition(true));
    return () => window.cancelAnimationFrame(frame);
  }, [activeCategory, search, visibleCardCount]);

  useEffect(() => {
    if (loading || selectedArticle || reduceMotion || carouselPaused || filteredArticles.length <= visibleCardCount) return undefined;
    const timer = window.setInterval(() => {
      setCarouselIndex((current) => current + 1);
    }, 1000);
    return () => window.clearInterval(timer);
  }, [carouselPaused, filteredArticles.length, loading, reduceMotion, selectedArticle, visibleCardCount]);

  useEffect(() => {
    const handlePopState = () => setSelectedArticle(articleFromUrl(articles));
    window.addEventListener('popstate', handlePopState);
    return () => window.removeEventListener('popstate', handlePopState);
  }, [articles]);

  useEffect(() => {
    updatePageMetadata(selectedArticle);
  }, [selectedArticle]);

  function setArticleRoute(article, { replace = false } = {}) {
    const url = new URL(window.location.href);
    if (article) url.searchParams.set('article', article.slug);
    else url.searchParams.delete('article');
    url.hash = 'news';
    window.history[replace ? 'replaceState' : 'pushState']({}, '', url);
    setSelectedArticle(article);
  }

  function openArticle(article) {
    setArticleRoute(article);
    setViews((current) => {
      const next = { ...current, [article.id]: Number(current[article.id] ?? article.views) + 1 };
      try {
        window.localStorage.setItem('sic.news.views', JSON.stringify(next));
      } catch (error) {
        console.error('Unable to save news views to local storage.', error);
      }
      return next;
    });
    window.scrollTo({ top: document.getElementById('news')?.offsetTop || 0, behavior: reduceMotion ? 'auto' : 'smooth' });
  }

  function closeArticle() {
    setArticleRoute(null);
    window.scrollTo({ top: document.getElementById('news')?.offsetTop || 0, behavior: reduceMotion ? 'auto' : 'smooth' });
  }

  function toggleSaved(id) {
    const next = savedIds.includes(id) ? savedIds.filter((savedId) => savedId !== id) : [...savedIds, id];
    setSavedIds(next);
    persistArray('sic.news.saved', next, toast);
  }

  function toggleLiked(id) {
    const isLiked = likedIds.includes(id);
    const nextIds = isLiked ? likedIds.filter((likedId) => likedId !== id) : [...likedIds, id];
    setLikedIds(nextIds);
    persistArray('sic.news.liked', nextIds, toast);
    const article = articles.find((item) => item.id === id);
    if (!article) return;
    const nextLikes = { ...likes, [id]: Math.max(0, articleLikes(article) + (isLiked ? -1 : 1)) };
    setLikes(nextLikes);
    try {
      window.localStorage.setItem('sic.news.likes', JSON.stringify(nextLikes));
    } catch (error) {
      console.error('Unable to save news likes to local storage.', error);
      toast('Your like could not be saved in this browser.');
    }
  }

  async function shareArticle(article, destination) {
    const shareData = { title: article.title, text: article.summary, url: new URL(`?article=${encodeURIComponent(article.slug)}#news`, window.location.href).toString() };
    if (destination === 'linkedin') {
      window.open(`https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(shareData.url)}`, '_blank', 'noopener,noreferrer');
      return;
    }
    if (destination === 'whatsapp') {
      trackConversion('whatsapp_click', { article_slug: article.slug });
      window.open(`https://wa.me/?text=${encodeURIComponent(`${shareData.title} ${shareData.url}`)}`, '_blank', 'noopener,noreferrer');
      return;
    }
    if (destination === 'copy') {
      if (!navigator.clipboard?.writeText) {
        window.prompt('Copy this article link:', shareData.url);
        return;
      }
      try {
        await navigator.clipboard.writeText(shareData.url);
        toast('Article link copied.');
      } catch (error) {
        console.error('Unable to copy the article link.', error);
        toast('The article link could not be copied.');
      }
      return;
    }
    if (navigator.share) {
      try {
        await navigator.share(shareData);
      } catch (error) {
        if (error.name !== 'AbortError') {
          console.error('Unable to share the article.', error);
          toast('The article could not be shared.');
        }
      }
      return;
    }
    if (navigator.clipboard?.writeText) {
      try {
        await navigator.clipboard.writeText(shareData.url);
        toast('Article link copied.');
      } catch (error) {
        console.error('Unable to copy the article link.', error);
        toast('The article link could not be copied.');
      }
      return;
    }
    window.prompt('Copy this article link:', shareData.url);
  }

  function submitNewsletter(event) {
    event.preventDefault();
    if (!newsletterEmail.trim()) return;
    setNewsletterMessage('Thanks for your interest. Newsletter signup is not connected yet.');
    setNewsletterEmail('');
  }

  function selectCategory(category) {
    setActiveCategory(category);
    document.getElementById('news-articles')?.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'start' });
  }

  return (
    <section className={`news-section${darkMode ? ' news-dark' : ''}`} id="news" aria-labelledby="news-title">
      <div className="news-shell">
        {selectedArticle ? (
          <ArticleDetails
            article={selectedArticle}
            related={relatedArticles}
            views={articleViews(selectedArticle)}
            likes={articleLikes(selectedArticle)}
            saved={savedIds.includes(selectedArticle.id)}
            liked={likedIds.includes(selectedArticle.id)}
            onBack={closeArticle}
            onOpen={openArticle}
            onSave={toggleSaved}
            onLike={toggleLiked}
            onShare={shareArticle}
          />
        ) : (
          <>
            <motion.div
              className="news-heading"
              initial={reduceMotion ? false : { opacity: 0, y: 12 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: reduceMotion ? 0 : 0.35 }}
            >
              <div>
                <span className="news-kicker"><span />Latest Updates</span>
                <h2 id="news-title">News &amp; Insights for Students</h2>
                <p>Discover admission updates, exam dates, scholarships, placements, and expert guidance from top colleges and universities.</p>
              </div>
              <button
                type="button"
                className="news-theme-toggle"
                onClick={() => setDarkMode((current) => !current)}
                aria-label={`Switch to ${darkMode ? 'light' : 'dark'} mode`}
                aria-pressed={darkMode}
              >
                {darkMode ? <Sun size={16} /> : <Moon size={16} />}
                {darkMode ? 'Light mode' : 'Dark mode'}
              </button>
            </motion.div>

            <NewsDiscoveryPanels onOpen={openArticle} articles={articles} upcoming={upcoming} scholarships={scholarships} />

            <div className="news-feed-heading" id="news-articles">
              <div>
                <span className="news-kicker">THE LATEST</span>
                <h2>Stories for your next step</h2>
              </div>
              <label className="news-search">
                <Search size={17} />
                <input
                  type="search"
                  placeholder="Search news and articles"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  aria-label="Search news and articles"
                />
              </label>
            </div>

            <div className="news-filter-row">
              <div className="news-category-filters" role="group" aria-label="Filter by news category">
                {categories.map((category) => (
                  <button
                    className={activeCategory === category ? 'is-selected' : ''}
                    type="button"
                    key={category}
                    onClick={() => selectCategory(category)}
                    aria-pressed={activeCategory === category}
                  >
                    {category}
                  </button>
                ))}
              </div>
              <span className="news-result-count">{filteredArticles.length} stories</span>
            </div>

            {loading ? (
              <NewsSkeleton />
            ) : filteredArticles.length ? (
              <div
                className="news-carousel"
                role="region"
                aria-label="Student news stories"
                aria-roledescription="carousel"
                onMouseEnter={() => setCarouselPaused(true)}
                onMouseLeave={() => setCarouselPaused(false)}
                onFocusCapture={() => setCarouselPaused(true)}
                onBlurCapture={(event) => {
                  if (!event.currentTarget.contains(event.relatedTarget)) setCarouselPaused(false);
                }}
              >
                <div
                  className={`news-carousel-track${carouselTransition && !reduceMotion ? ' is-animated' : ''}`}
                  style={{ transform: `translateX(-${carouselIndex * (100 / visibleCardCount)}%)` }}
                  onTransitionEnd={(event) => {
                    if (event.target === event.currentTarget
                      && event.propertyName === 'transform'
                      && carouselIndex === filteredArticles.length) {
                      setCarouselTransition(false);
                      setCarouselIndex(0);
                      window.requestAnimationFrame(() => {
                        window.requestAnimationFrame(() => setCarouselTransition(true));
                      });
                    }
                  }}
                >
                  {carouselArticles.map((article, index) => (
                    <div className="news-carousel-slide" key={`${article.id}-${index}`}>
                      <NewsCard
                        article={article}
                        saved={savedIds.includes(article.id)}
                        liked={likedIds.includes(article.id)}
                        views={articleViews(article)}
                        likes={articleLikes(article)}
                        onOpen={openArticle}
                        onSave={toggleSaved}
                        onLike={toggleLiked}
                        reduceMotion={reduceMotion}
                      />
                    </div>
                  ))}
                </div>
              </div>
            ) : (
              <div className="news-empty"><Search size={22} /><b>No matching stories yet</b><span>Try a different search or category.</span></div>
            )}

            <section className="news-newsletter">
              <div className="news-newsletter-icon"><Mail size={20} /></div>
              <div className="news-newsletter-copy"><span className="news-kicker">THE STUDENT BRIEFING</span><h2>Good updates. No noise.</h2><p>Get a concise roundup of admissions, exams, and student opportunities.</p></div>
              <form className="news-newsletter-form" onSubmit={submitNewsletter}>
                <label className="visually-hidden" htmlFor="news-newsletter-email">Email address</label>
                <input id="news-newsletter-email" type="email" placeholder="Your email address" value={newsletterEmail} onChange={(event) => setNewsletterEmail(event.target.value)} required />
                <button type="submit">                {newsletterMessage ? <><Check size={15} /> Got it</> : <>Subscribe <ArrowRight size={15} /></>}</button>
                {newsletterMessage && <span className="news-newsletter-status" role="status">{newsletterMessage}</span>}
              </form>
            </section>

          </>
        )}
      </div>
    </section>
  );
}
