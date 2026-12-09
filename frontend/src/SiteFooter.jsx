import React from 'react';
import { ArrowUp, ArrowUpRight, Mail, MapPin, Phone } from 'lucide-react';

export function SiteFooter() {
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
          <p>Step In College is a Education Discovery Platform for college insights, career pathways, faculty networking, and academic updates.
            Empowering students with informed choices while helping institutions grow through branding, advertising, and marketing solutions.</p>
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
              <div><span>Call us</span><a href="tel:+919799986456">+91 9799986456</a><a href="tel:+919799688845">+91 9799688845</a></div>
            </div>
            <div className="site-footer__contact-item">
              <span className="site-footer__contact-icon"><Mail size={16} /></span>
              <div><span>Email us</span><a href="mailto:info@stepincollege.com">Info@stepincollege.com</a><a href="mailto:enquiry@stepincollege.com">Enquiry@stepincollege.com</a></div>
            </div>
          </div>
          <div className="site-footer__offices">
            <address><MapPin size={15} /><span><b>Jaipur</b>Shop Nos. 1–2, Pashavnath Colony, Om Plaza, Second Floor, near Punjabi Dhabha, Nirman Nagar, Ajmer Road, Jaipur – 302021.</span></address>
            <address><MapPin size={15} /><span><b>Hyderabad</b>Malakpet, Hyderabad – 500036.</span></address>
          </div>
        </section>
      </div>

      <div className="site-footer__bottom">
        <span>© {new Date().getFullYear()} Step In College</span>
        <span className="site-footer__tagline">Made for the choices that matter.</span>
        <div className="site-footer__legal">
          <details>
            <summary>Privacy</summary>
            <p>Some demo preferences, bookmarks, and consultation details may be stored in this browser. Phone and email links open your device’s calling or email app.</p>
          </details>
          <details>
            <summary>Terms</summary>
            <p>Use this site to explore options. Confirm current admissions, exam, and scholarship requirements with official institutions and exam authorities.</p>
          </details>
        </div>
        <button className="site-footer__top" type="button" onClick={backToTop} aria-label="Back to top"><ArrowUp size={17} /> <span>Back to top</span></button>
      </div>
    </footer>
  );
}
