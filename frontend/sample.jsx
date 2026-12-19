import React, { useState } from 'react';
import './App.css';

const HERO_SLIDES = [
  {
    img: 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=1600&q=85',
    top: 'HIGH',
    bottom: 'Fashion',
  },
  {
    img: 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=1600&q=85',
    top: 'STUDIO',
    bottom: 'Portrait',
  },
  {
    img: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=1600&q=85',
    top: 'TIMELESS',
    bottom: 'Elegance',
  },
  {
    img: 'https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=1600&q=85',
    top: 'MODERN',
    bottom: 'Editorial',
  },
  {
    img: 'https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=1600&q=85',
    top: 'CREATIVE',
    bottom: 'Vision',
  },
  {
    img: 'https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=1600&q=85',
    top: 'CLASSIC',
    bottom: 'Portraiture',
  },
];

const INTRO_IMAGES = [
  'https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=700&q=85',
  'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=700&q=85',
  'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=700&q=85',
  'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=700&q=85',
];

const SERVICES = [
  {
    badge: '$3000 LKR',
    isQuote: false,
    img: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=600&q=80',
    title: 'Individual Portraits',
  },
  {
    badge: '$3000 LKR',
    isQuote: false,
    img: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=600&q=80',
    title: 'Special Individual Portrait Package',
  },
  {
    badge: '$3000 LKR',
    isQuote: false,
    img: 'https://images.unsplash.com/photo-1519741497674-611481863552?auto=format&fit=crop&w=600&q=80',
    title: 'Couple Portraits',
  },
  {
    badge: '$3000 LKR',
    isQuote: false,
    img: 'https://images.unsplash.com/photo-1511895426328-dc8714191300?auto=format&fit=crop&w=600&q=80',
    title: 'Group / Family Portraits',
  },
  {
    badge: 'GET QUOTE',
    isQuote: true,
    img: 'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=600&q=80',
    title: 'Creative Portraits',
  },
  {
    badge: 'GET QUOTE',
    isQuote: true,
    img: 'https://images.unsplash.com/photo-1529139574466-a303027c1d8b?auto=format&fit=crop&w=600&q=80',
    title: 'Fashion Shoots',
  },
];

const WHY_ITEMS = [
  {
    num: '01',
    title: 'Creative Vision',
    text: 'Our talented photographers bring a unique perspective to every portrait, ensuring a creative and visually striking result.',
  },
  {
    num: '02',
    title: 'Professionalism',
    text: 'From the moment you walk into our Colombo studio, our team maintains the highest standard of professionalism and attention to detail.',
  },
  {
    num: '03',
    title: 'Personalized Approach',
    text: 'Every session is tailored to your personality, style, and story, ensuring your portraits feel authentically yours.',
  },
  {
    num: '04',
    title: 'High-Quality Images',
    text: 'Using cinema-grade lighting and medium-format cameras, we deliver crisp, colour-accurate, gallery-ready portraits.',
  },
  {
    num: '05',
    title: 'Excellent Customer Service',
    text: 'We guide you through wardrobe, posing, and retouching with warm hospitality and clear communication at every step.',
  },
  {
    num: '06',
    title: 'Innovative Techniques',
    text: 'We continuously blend modern editorial lighting, creative backdrops, and refined retouching to keep your portraits timeless.',
  },
];

const PORTFOLIO_ITEMS = [
  {
    category: 'individual',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=700&q=80',
    alt: 'Award portrait',
    watermark: false,
  },
  {
    category: 'fashion',
    tint: '',
    img: 'https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=700&q=80',
    alt: 'Fashion pink portrait',
    watermark: false,
  },
  {
    category: 'family',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1476703993599-0035a21b17a9?auto=format&fit=crop&w=700&q=80',
    alt: 'Family studio portrait',
    watermark: true,
  },
  {
    category: 'graduation',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=700&q=80',
    alt: 'Graduation portrait',
    watermark: false,
  },
  {
    category: 'family',
    tint: 'tint-red',
    img: 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac?auto=format&fit=crop&w=700&q=80',
    alt: 'Festive group portrait',
    watermark: false,
  },
  {
    category: 'creative',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=700&q=80',
    alt: 'Guitarist studio portrait',
    watermark: true,
  },
  {
    category: 'creative',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=700&q=80',
    alt: 'Cultural portrait 1',
    watermark: true,
  },
  {
    category: 'creative',
    tint: 'tint-dark',
    img: 'https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=700&q=80',
    alt: 'Cultural portrait 2',
    watermark: true,
  },
];

const TESTIMONIALS = [
  {
    avatarBg: 'purple',
    initial: 'T',
    name: 'santhosh bamnusunilagha',
    loc: 'Colombo',
    text: '“Absolutely loved my experience! The photos turned out so beautiful, and every moment was captured so naturally and beautifully. You can really see the thought and effort that went into each shot. What made the experience even more...”',
  },
  {
    avatarBg: 'blue',
    initial: 'U',
    name: 'Udodaha Hadee',
    loc: 'Colombo',
    text: '“I had a wonderful experience with Che Studio. The photos turned out absolutely perfect, and I\'m really happy with the results. The team was very friendly, professional, and made me feel comfortable throughout the photoshoot. They understood...”',
  },
  {
    avatarBg: 'brown',
    initial: 'A',
    name: 'Anushka Gunaweera',
    loc: 'Kuwait',
    text: '“I had a wonderful experience at Che Studio! I first visited about four years ago for my daughter\'s photoshoot, and I was so impressed that I returned again this year. The photography was absolutely beautiful, with such great attention to detail and...”',
  },
];

const FILTERS = [
  'all',
  'individual',
  'couple',
  'family',
  'creative',
  'fashion',
  'graduation',
];

export default function App() {
  // 1. Hero State
  const [heroIdx, setHeroIdx] = useState(0);
  const activeHero = HERO_SLIDES[heroIdx];

  const handleHeroSlide = (idx) => {
    setHeroIdx((idx + HERO_SLIDES.length) % HERO_SLIDES.length);
  };

  // 2. Intro Stacked Cards State
  const [introIdx, setIntroIdx] = useState(0);

  // 3. Why Accordion State
  const [whyIdx, setWhyIdx] = useState(0);
  const activeWhy = WHY_ITEMS[whyIdx];

  const handleWhyStep = (idx) => {
    setWhyIdx((idx + WHY_ITEMS.length) % WHY_ITEMS.length);
  };

  // 4. Portfolio State
  const [portfolioFilter, setPortfolioFilter] = useState('all');
  const [portfolioPage, setPortfolioPage] = useState(1);

  const filteredPortfolio = PORTFOLIO_ITEMS.filter(
    (item) => portfolioFilter === 'all' || item.category === portfolioFilter
  );

  // 5. Testimonials Rotation State
  const [testimonials, setTestimonials] = useState(TESTIMONIALS);

  const rotateNextReview = () => {
    setTestimonials((prev) => {
      const [first, ...rest] = prev;
      return [...rest, first];
    });
  };

  const rotatePrevReview = () => {
    setTestimonials((prev) => {
      const last = prev[prev.length - 1];
      return [last, ...prev.slice(0, -1)];
    });
  };

  return (
    <>
      {/* Floating WhatsApp/Chat Button */}
      <a href="#book" className="floating-chat" aria-label="Chat on WhatsApp">
        <svg
          width="18"
          height="18"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" />
        </svg>
      </a>

      {/* ================= HEADER ================= */}
      <header className="site-header">
        <div className="container header-inner">
          <a href="#" className="brand-logo">
            <div className="brand-logo-text">
              <span className="top">PORTRAITS</span>
              <span className="bottom">BY</span>
            </div>
            <div className="brand-badge">
              <span>CHĒ</span>
              <span>STUDIO</span>
            </div>
          </a>

          <nav className="main-nav" aria-label="Primary navigation">
            <a href="#" className="active">HOME</a>
            <a href="#services">SERVICES</a>
            <a href="#corporate">CORPORATE</a>
            <a href="#vouchers">GIFT VOUCHERS</a>
            <a href="#about">ABOUT</a>
            <a href="#blog">BLOG</a>
            <a href="#contact">CONTACT</a>
          </nav>

          <a href="#book" className="btn-book-top">
            BOOK A SESSION
            <span>→</span>
          </a>
        </div>
      </header>

      {/* ================= HERO ================= */}
      <section className="hero-section">
        <div className="hero-bg-wrap">
          <div className="hero-image-composition">
            <div className="hero-studio-floor" />
            <div className="hero-photo-main">
              <img
                id="heroImage"
                src={activeHero.img}
                alt="High Fashion Studio Portrait"
              />
            </div>

            <div className="hero-fashion-caption">
              <div className="high">{activeHero.top}</div>
              <div className="fashion">{activeHero.bottom}</div>
            </div>
          </div>
        </div>

        <div className="hero-controls">
          <div className="hero-dashes">
            {HERO_SLIDES.map((_, idx) => (
              <span
                key={idx}
                className={`hero-dash ${idx === heroIdx ? 'active' : ''}`}
                onClick={() => handleHeroSlide(idx)}
              />
            ))}
          </div>
          <div className="hero-arrows">
            <button
              className="hero-arrow-btn"
              onClick={() => handleHeroSlide(heroIdx - 1)}
              aria-label="Previous slide"
            >
              ‹
            </button>
            <button
              className="hero-arrow-btn"
              onClick={() => handleHeroSlide(heroIdx + 1)}
              aria-label="Next slide"
            >
              ›
            </button>
          </div>
        </div>
      </section>

      {/* ================= INTRO / ELEGANT PORTRAITS ================= */}
      <section className="intro-section" id="about">
        <div className="container intro-grid">
          <div className="intro-left">
            <h1 className="intro-title">
              ELEGANT PORTRAITS,
              <br />
              TIMELESS MEMORIES
            </h1>
            <p className="intro-desc">
              CHĒ STUDIO is a premier photographic studio in Colombo, Sri Lanka,
              dedicated to creating stunning and timeless portraits that capture
              your true essence.
            </p>
            <a href="#services" className="btn-dark-pill">
              EXPLORE SERVICES
              <span>→</span>
            </a>
          </div>

          <div className="intro-right">
            <div className="stacked-carousel-wrap">
              <div className="stacked-cards">
                <div className="stack-card left" />
                <div className="stack-card right" />
                <div className="stack-card center">
                  <img
                    src={INTRO_IMAGES[introIdx]}
                    alt="Musician studio portrait"
                  />
                  <div className="card-watermark">
                    CHĒ
                    <br />
                    STUDIO
                  </div>
                </div>
              </div>
              <div className="stack-dots">
                {INTRO_IMAGES.map((_, idx) => (
                  <span
                    key={idx}
                    className={`stack-dot ${idx === introIdx ? 'active' : ''}`}
                    onClick={() => setIntroIdx(idx)}
                  />
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ================= STATS & CLIENT LOGOS ================= */}
      <section className="stats-section">
        <div className="container">
          <div className="stats-grid">
            <div className="stat-item">
              <div className="stat-number">150k+</div>
              <div className="stat-label">PORTRAITS CAPTURED</div>
            </div>
            <div className="stat-item">
              <div className="stat-number">150+</div>
              <div className="stat-label">CORPORATE CLIENTS</div>
            </div>
            <div className="stat-item">
              <div className="stat-number">4.8</div>
              <div className="stat-label">GOOGLE RATINGS</div>
            </div>
            <div className="stat-item">
              <div className="stat-number">14</div>
              <div className="stat-label">YEARS IN BUSINESS</div>
            </div>
          </div>

          <div className="logos-strip-wrap">
            <div className="logos-strip">
              <div className="logo-box dole">Dole</div>
              <div className="logo-box heineken">HEINEKEN</div>
              <div className="logo-box serif">ORELŌ</div>
              <div
                className="logo-box"
                style={{ letterSpacing: '0.22em', fontSize: '10px' }}
              >
                PHOENIX
              </div>
              <div className="logo-box" style={{ fontWeight: 500 }}>
                Holcim
              </div>
              <div className="logo-box hnb">
                <span>▲</span>
                <span>HNB</span>
              </div>
              <div className="logo-box unilever">
                <span style={{ fontSize: '15px', lineHeight: 0.8 }}>U</span>
                <span>Unilever</span>
              </div>
              <div className="logo-box serif" style={{ fontWeight: 700 }}>
                MAS
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ================= OUR PORTRAIT SERVICES ================= */}
      <section className="services-section" id="services">
        <div className="container">
          <h2 className="section-title-center">OUR PORTRAIT SERVICES</h2>

          <div className="services-grid">
            {SERVICES.map((service, idx) => (
              <article className="service-card" key={idx}>
                <div className="service-img-box">
                  <span
                    className={`service-badge ${service.isQuote ? 'quote' : ''}`}
                  >
                    {service.badge}
                  </span>
                  <img src={service.img} alt={service.title} />
                </div>
                <h3 className="service-title">{service.title}</h3>
                <a href="#book" className="service-link">
                  DETAILS →
                </a>
              </article>
            ))}
          </div>

          <div className="services-cta-wrap">
            <a href="#services" className="btn-outline-pill">
              VIEW ALL PACKAGES &amp; PRICING
              <span>→</span>
            </a>
          </div>
        </div>
      </section>

      {/* ================= WHY PORTRAITS BY CHĒ ================= */}
      <section className="why-section">
        <div className="container">
          <h2 className="section-title-center">WHY PORTRAITS BY CHĒ</h2>

          <div className="why-grid">
            <div className="why-accordion">
              {WHY_ITEMS.map((item, idx) => (
                <button
                  key={item.num}
                  className={`why-item ${idx === whyIdx ? 'active' : ''}`}
                  onClick={() => setWhyIdx(idx)}
                >
                  <span className="why-item-left">
                    <span className="why-num">{item.num}</span>
                    <span className="why-name">{item.title}</span>
                  </span>
                  <span className="why-chevron">›</span>
                </button>
              ))}
            </div>

            <div className="why-panel">
              <div>
                <h3 className="why-panel-title">{activeWhy.title}</h3>
                <p className="why-panel-text">{activeWhy.text}</p>
              </div>

              <div className="why-panel-footer">
                <span className="why-counter">{whyIdx + 1} of 4</span>
                <div className="circle-arrows">
                  <button
                    className="circle-btn"
                    onClick={() => handleWhyStep(whyIdx - 1)}
                    aria-label="Previous feature"
                  >
                    ‹
                  </button>
                  <button
                    className="circle-btn"
                    onClick={() => handleWhyStep(whyIdx + 1)}
                    aria-label="Next feature"
                  >
                    ›
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ================= PORTFOLIO ================= */}
      <section className="portfolio-section" id="corporate">
        <div className="container">
          <div className="eyebrow">PORTFOLIO</div>
          <h2 className="portfolio-heading">
            A GLIMPSE INTO OUR CAPTIVATING PORTRAITS
          </h2>

          <div className="portfolio-toolbar">
            <div className="filter-pills">
              {FILTERS.map((filter) => (
                <button
                  key={filter}
                  className={`filter-pill ${
                    portfolioFilter === filter ? 'active' : ''
                  }`}
                  onClick={() => setPortfolioFilter(filter)}
                >
                  {filter.toUpperCase()}
                </button>
              ))}
            </div>

            <div className="portfolio-pagination">
              <span>Page {portfolioPage} of 8</span>
              <div className="circle-arrows">
                <button
                  className="circle-btn"
                  onClick={() =>
                    setPortfolioPage((p) => (p > 1 ? p - 1 : 8))
                  }
                  aria-label="Previous page"
                >
                  ‹
                </button>
                <button
                  className="circle-btn"
                  onClick={() =>
                    setPortfolioPage((p) => (p < 8 ? p + 1 : 1))
                  }
                  aria-label="Next page"
                >
                  ›
                </button>
              </div>
            </div>
          </div>

          <div className="portfolio-grid">
            {filteredPortfolio.map((item, idx) => (
              <div
                key={idx}
                className={`portfolio-item ${item.tint}`}
              >
                <img src={item.img} alt={item.alt} />
                {item.watermark && (
                  <span className="portfolio-watermark">CHĒ</span>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ================= TRUSTED BY OUR CLIENTS ================= */}
      <section className="testimonials-section">
        <div className="container">
          <div className="testimonials-header">
            <h2 className="testimonials-title">TRUSTED BY OUR CLIENTS</h2>
            <div className="google-rating-summary">
              <span className="score">4.8</span>
              <span className="stars-inline">★★★★★</span>
              <span className="excellent-tag">EXCELLENT</span>
              <span>Based on 479 reviews on Google</span>
              <a href="#review" className="write-review-link">
                Write a review ↗
              </a>
            </div>
          </div>

          <div className="testimonials-grid">
            {testimonials.map((t) => (
              <article className="testimonial-card" key={t.name}>
                <div>
                  <div className="testimonial-top">
                    <span className="stars-inline">★★★★★</span>
                    <span className="quote-icon">”</span>
                  </div>
                  <p className="testimonial-text">{t.text}</p>
                </div>
                <div className="testimonial-author">
                  <div className={`author-avatar ${t.avatarBg}`}>
                    {t.initial}
                  </div>
                  <div className="author-info">
                    <div className="name">{t.name}</div>
                    <div className="loc">{t.loc}</div>
                  </div>
                </div>
              </article>
            ))}
          </div>

          <div className="testimonials-footer-nav">
            <button
              className="circle-btn"
              onClick={rotatePrevReview}
              aria-label="Previous review"
            >
              ‹
            </button>
            <button
              className="circle-btn"
              onClick={rotateNextReview}
              aria-label="Next review"
            >
              ›
            </button>
          </div>
        </div>
      </section>

      {/* ================= CTA BANNER ================= */}
      <section className="cta-section" id="book">
        <div className="container">
          <div className="cta-banner">
            <h2>Ready to Capture Timeless Moments with CHĒ STUDIO?</h2>
            <a href="#contact" className="btn-white-pill">
              BOOK NOW
              <span className="circle-arrow-dark">→</span>
            </a>
          </div>
        </div>
      </section>

      {/* ================= FOOTER ================= */}
      <footer className="site-footer" id="contact">
        <div className="container">
          <div className="footer-grid">
            <div>
              <a href="#" className="brand-logo">
                <div className="brand-logo-text">
                  <span className="top">PORTRAITS</span>
                  <span className="bottom">BY</span>
                </div>
                <div className="brand-badge">
                  <span>CHĒ</span>
                  <span>STUDIO</span>
                </div>
              </a>
              <p className="footer-brand-desc">
                CHĒ STUDIO is a premier photographic studio in Colombo, Sri
                Lanka, dedicated to creating stunning and timeless portraits
                that capture your true essence.
              </p>
              <div className="footer-socials">
                <a href="#instagram" className="social-icon" aria-label="Instagram">
                  <svg
                    width="13"
                    height="13"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                  >
                    <rect x="2" y="2" width="20" height="20" rx="5" ry="5" />
                    <path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z" />
                    <line x1="17.5" y1="6.5" x2="17.51" y2="6.5" />
                  </svg>
                </a>
                <a href="#facebook" className="social-icon" aria-label="Facebook">
                  <svg
                    width="13"
                    height="13"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                  >
                    <path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z" />
                  </svg>
                </a>
              </div>
            </div>

            <div>
              <h4 className="footer-heading">OUR SERVICES</h4>
              <ul className="footer-links">
                <li><a href="#services">Individual Portraits</a></li>
                <li><a href="#services">Special Individual Portrait Package</a></li>
                <li><a href="#services">Group / Family Portraits</a></li>
                <li><a href="#services">Couple Portraits</a></li>
                <li><a href="#services">Creative Portraits</a></li>
                <li><a href="#services">Fashion Shoots</a></li>
                <li><a href="#services">Corporate Portraits</a></li>
              </ul>
            </div>

            <div>
              <h4 className="footer-heading">STUDIO LOCATION</h4>
              <ul className="footer-contact-list">
                <li>
                  <svg
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                  >
                    <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
                    <circle cx="12" cy="10" r="3" />
                  </svg>
                  <span>
                    405B 1/1, Old Kottawa Road, Udahamulla,
                    <br />
                    Nugegoda, Sri Lanka.
                  </span>
                </li>
                <li>
                  <svg
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                  >
                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z" />
                  </svg>
                  <span>0777 16 40 00</span>
                </li>
                <li>
                  <svg
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                  >
                    <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
                    <polyline points="22,6 12,13 2,6" />
                  </svg>
                  <span>
                    info@studio.lk
                    <br />
                    photography.nadula@gmail.com
                  </span>
                </li>
              </ul>
            </div>

            <div>
              <h4 className="footer-heading">VERIFIED EXCELLENCE</h4>
              <div className="verified-card">
                <div className="verified-score">
                  <span className="star">★</span>
                  <span>4.8 / 5.0</span>
                  <span
                    style={{
                      fontWeight: 500,
                      color: '#6e6c66',
                      fontSize: '10.5px',
                    }}
                  >
                    (479 reviews)
                  </span>
                </div>
                <p>
                  Based on 479 verified Google reviews in Colombo, Sri Lanka.
                </p>
              </div>
              <a href="#corporate" className="corporate-inquiries">
                Corporate Inquiries →
              </a>
            </div>
          </div>

          <div className="footer-bottom">
            <div className="footer-legal-links">
              <a href="#privacy">Privacy Policy</a>
              <a href="#refund">Refund Policy</a>
              <a href="#terms">Terms and Conditions</a>
              <a href="#faqs">FAQs</a>
            </div>
            <div>
              © 2026 Portraits by Che-Studio. All rights reserved. | Designed
              and Developed by werendip.agency
            </div>
          </div>
        </div>
      </footer>
    </>
  );
}