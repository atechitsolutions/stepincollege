import React from 'react';
import { ArrowUp, ArrowUpRight, Mail, MapPin, Phone } from 'lucide-react';
import { useCmsCollection } from './cms.js';
import { defaultSiteCopy } from './siteContentData.js';

export function SiteFooter({ api }) {
  const siteCopy = useCmsCollection(api, 'site-copy', defaultSiteCopy);
  const footerRecord = siteCopy.find((item) => item.slug === 'footer');
  const footer = footerRecord?.data || footerRecord || {};

  function backToTop() {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  return (
    <footer className="site-footer" aria-label="Site footer">
      <div className="site-footer__main">
        <div className="site-footer__brand">
          <a className="site-footer__logo" href="#home" aria-label="Step In College home">
            <img className="site-footer__logo-image" src="/brand/step-in-college-logo.png" alt="" />
          </a>
          <p>{footer.description}</p>
          <a className="site-footer__text-link" href="#experts">Find your next step <ArrowUpRight size={15} /></a>
        </div>

        <nav className="site-footer__links" aria-label="Explore">
          <h2>Explore</h2>
          <a href="#explore">Colleges</a>
          <a href="#courses">Courses &amp; pathways</a>
          <a href="#news">News &amp; articles</a>
          <a href="#faculty">Faculty profiles</a>
        </nav>

        <nav className="site-footer__links" aria-label="More information">
          <h2>Get support</h2>

          <a href="#experts">Career guidance</a>
          <a href="#institutions">For institutions</a>
          <a href="#brand-consultation">Request a consultation</a>
          <button type="button" onClick={() => window.dispatchEvent(new Event('stepin-open-login'))}>Student sign in <ArrowUpRight size={14} /></button>
        </nav>

        <section className="site-footer__contact" aria-labelledby="footer-contact-title">
          <h2 id="footer-contact-title">Contact Step In College</h2>
          <div className="site-footer__contact-methods">
            <div className="site-footer__contact-item">
              <span className="site-footer__contact-icon"><Phone size={16} /></span>
              <div><span>Call us</span>{(footer.phoneNumbers || []).map((phone) => <a href={`tel:${phone.replace(/[^+0-9]/g, '')}`} onClick={()=>window.gtag?.('event','call_click')} key={phone}>{phone}</a>)}</div>
            </div>
            <div className="site-footer__contact-item">
              <span className="site-footer__contact-icon"><Mail size={16} /></span>
              <div><span>Email us</span>{(footer.emails || []).map((email) => <a href={`mailto:${email}`} key={email}>{email}</a>)}</div>
            </div>
          </div>
          <div className="site-footer__offices">
            <address><MapPin size={15} /><span><b>Jaipur</b>{footer.jaipurAddress}</span></address>
            <address><MapPin size={15} /><span><b>Hyderabad</b>{footer.hyderabadAddress}</span></address>
          </div>
        </section>
      </div>

      <div className="site-footer__bottom">
        <span>© {new Date().getFullYear()} Step In College</span>
        <span className="site-footer__tagline">{footer.tagline}</span>
        <div className="site-footer__legal">
          <details>
            <summary>Privacy</summary>
            <p>{footer.privacy}</p>
          </details>
          <details>
            <summary>Terms</summary>
            <p>{footer.terms}</p>
          </details>
        </div>
        <button className="site-footer__top" type="button" onClick={backToTop} aria-label="Back to top"><ArrowUp size={17} /> <span>Back to top</span></button>
      </div>
    </footer>
  );
}
