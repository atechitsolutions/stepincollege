import "../assets/css/partner-login.css";
import { loginPartner } from "../services/admissionPartnerService.js";

export default function PartnerLoginPage() {
    return `
        <main class="partner-login-page">
            <section class="partner-login-card" aria-labelledby="partner-login-title">
                <p class="ap-eyebrow">STEPINSTUDENTS · PARTNER WORKSPACE</p>
                <h1 id="partner-login-title">Welcome back.</h1>
                <p>Sign in with the email on your approved application and your full registered phone number, without the country code.</p>
                <form id="partner-login-form">
                    <label>Email address<input name="email" type="email" autocomplete="username" maxlength="180" required></label>
                    <label>Password<input name="password" type="password" inputmode="numeric" autocomplete="current-password" minlength="7" maxlength="15" pattern="[0-9]{7,15}" aria-describedby="partner-login-password-help" required><small id="partner-login-password-help">Enter your phone number without the country code (for example, omit +91).</small></label>
                    <button class="ap-button ap-button-primary" type="submit">Login</button>
                    <p id="partner-login-status" role="status" aria-live="polite"></p>
                </form>
                <a href="/admission-partners">Back to admission partners</a>
            </section>
        </main>`;
}

export function initPartnerLoginPage() {
    const form = document.querySelector("#partner-login-form");
    if (!form) return;
    const status = document.querySelector("#partner-login-status");
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!form.reportValidity()) return;
        const button = form.querySelector('button[type="submit"]');
        button.disabled = true;
        status.textContent = "Signing in…";
        status.classList.remove("is-error");
        try {
            const values = Object.fromEntries(new FormData(form));
            await loginPartner({ email: values.email.trim(), password: values.password });
            window.location.assign("/partner-dashboard");
        } catch (error) {
            status.textContent = error.message || "Unable to sign in. Please try again.";
            status.classList.add("is-error");
        } finally {
            button.disabled = false;
        }
    });
}
