import "../assets/css/admission-partners.css";
import "../assets/css/admission-partner-light.css";
import {
    registerPartner,
    submitPartnerReferral,
    validatePartnerReferralCode,
} from "../services/admissionPartnerService.js";
import { CollegeSearch, getCollegeSelection, getCollegeSelections, initCollegeSearch } from "../components/CollegeSearch.js";

const escapeHtml = (value) =>
    String(value ?? "").replace(
        /[&<>"']/g,
        (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[char],
    );

export default function AdmissionPartnersPage() {
    const referralCode = new URLSearchParams(window.location.search).get("ref") || "";
    return `
        <main class="admission-partners" id="admission-partners">
            <section class="ap-hero" aria-labelledby="ap-title">
                <div class="ap-orbit" aria-hidden="true">
                    <span class="ap-orbit-ring ap-ring-one"></span>
                    <span class="ap-orbit-ring ap-ring-two"></span>
                    <span class="ap-orbit-core">EC</span>
                    <span class="ap-node ap-node-one">UNI</span>
                    <span class="ap-node ap-node-two">YOU</span>
                    <span class="ap-node ap-node-three">STU</span>
                </div>
                <div class="ap-hero-copy">
                    <p class="ap-eyebrow">StepInStudents · ADMISSION REFERRAL NETWORK</p>
                    <h1 id="ap-title">Connect ambition<br><em>with opportunity.</em></h1>
                    <p class="ap-lede">Help prospective students discover education pathways that fit their goals. Make introductions with care, with clear attribution and transparent terms.</p>
                    <div class="ap-actions">
                        <a class="ap-button ap-button-primary" href="#partner-interest">Register as a partner <span aria-hidden="true">↗</span></a>
                        <a class="ap-button ap-button-secondary" href="/partner-login">Login</a>
                        <a class="ap-button ap-button-secondary" href="#how-it-works">How it works</a>
                    </div>
                    <p class="ap-note">Applications are reviewed individually. Registration does not guarantee approval or earnings.</p>
                </div>
            </section>







            ${referralCode ? `<section class="ap-interest" id="student-referral" aria-labelledby="ap-student-referral-title"><div class="ap-interest-copy"><p class="ap-eyebrow">STUDENT ENQUIRY</p><h2 id="ap-student-referral-title">Explore an education pathway.</h2><p>You arrived through a partner referral. Share your details only if you agree to be contacted about your education enquiry.</p></div><form class="ap-form" id="ap-student-referral-form"><label>Full name<input name="studentName" autocomplete="name" maxlength="120" required></label><label>Email address<input name="studentEmail" type="email" autocomplete="email" maxlength="180" required></label><label>Phone number<input name="studentPhone" type="tel" autocomplete="tel" maxlength="40"></label><div class="ap-field-group ap-full-field"><span class="ap-field-label">College / University</span>${CollegeSearch({ name: "collegeSearch", label: "College or university", placeholder: "Search colleges and universities", required: true })}</div><label class="ap-full-field">Course or programme interest<input name="courseInterest" maxlength="160"></label><label class="ap-consent ap-full-field"><input type="checkbox" name="consent" required><span>I consent to StepInCollege contacting me about this education enquiry and recording this partner referral. See <a href="/privacy-policy">privacy information</a>.</span></label><button class="ap-button ap-button-primary" type="submit">Send student enquiry <span aria-hidden="true">↗</span></button><p class="ap-form-status ap-full-field" id="ap-student-referral-status" role="status"></p></form></section>` : ``}

            <section class="ap-interest" id="partner-interest" aria-labelledby="ap-interest-title">
                <div class="ap-interest-copy"><p class="ap-eyebrow">SIMPLE PARTNER REGISTRATION</p><h2 id="ap-interest-title">Know a college? Join as a partner.</h2><p>Tell us who you are and which college you work with. If you are applying as a subpartner, select Subpartner and enter your super partner’s referral code. Subpartner requests may take 24 to 48 hours to review. Once approved, sign in with your registered email and your full phone number without its country code.</p><div class="ap-interest-aside"><span aria-hidden="true">✦</span><p>Partners work independently or manage an approved partner team. Subpartners join through an approved super partner.</p></div></div>
                <form class="ap-form" id="ap-interest-form">
                    <label>Full name<input name="name" autocomplete="name" maxlength="120" required><small class="ap-inline-error" data-error-for="name"></small></label>
                    <label>Email address<input name="email" type="email" autocomplete="email" maxlength="180" required><small class="ap-inline-error" data-error-for="email"></small></label>
                    <label>Phone number<input name="phone" type="tel" inputmode="numeric" autocomplete="tel" maxlength="10" minlength="10" pattern="[0-9]{10}" required aria-describedby="ap-phone-help"><small id="ap-phone-help" class="ap-field-help">Enter your 10-digit phone number.</small><small class="ap-inline-error" data-error-for="phone"></small></label>
                    <div id="ap-college-field" class="ap-field-group"><span class="ap-field-label">Institution Name</span>${CollegeSearch({ name: "collegeName", label: "Institution Name", placeholder: "Search by institution name, city, or state", required: true, allowCustom: true, multiple: true })}<small class="ap-field-help">Choose one or more colleges. Focus the search for recommendations, or choose View all colleges to browse the full list.</small><small class="ap-inline-error" data-error-for="collegeName"></small></div>
                    <label>How would you describe your work?<select name="experience" required><option value="" selected disabled>Select one</option><option>Education consultant</option><option>Community or local representative</option><option>Freelancer</option><option>Student or alumni network</option><option>Other</option><option value="Subpartner">Subpartner</option></select><small class="ap-inline-error" data-error-for="experience"></small></label>
                    <label id="ap-parent-referral-field" class="ap-full-field" hidden>Your super partner’s referral code<input name="parentReferralCode" maxlength="32" autocomplete="off" placeholder="Enter your super partner’s referral code"><small class="ap-inline-error" data-error-for="parentReferralCode"></small></label>
                    <label class="ap-consent"><input type="checkbox" name="consent" required><span>I agree that StepInStudents may contact me about this partner enquiry. I have read the <a href="/privacy-policy">privacy information</a>.</span><small class="ap-inline-error" data-error-for="consent"></small></label>
                    <button class="ap-button ap-button-primary" type="submit">Send registration <span aria-hidden="true">↗</span></button>
                    <p class="ap-form-status" id="ap-form-status" role="status" aria-live="polite"></p>
                </form>
            </section>
            <p class="ap-disclaimer">StepInStudents does not guarantee admission. Universities and colleges make all admission decisions. Partner activity and commission eligibility are subject to verification, written agreements and applicable institutional permissions.</p>
        </main>`;
}

export function initAdmissionPartnersPage() {
    initCollegeSearch();
    const studentForm = document.querySelector("#ap-student-referral-form");
    if (studentForm) {
        const code = new URLSearchParams(window.location.search).get("ref") || "";
        const status = document.querySelector("#ap-student-referral-status");
        validatePartnerReferralCode(code)
            .then((result) => {
                status.textContent = `Referral shared by ${result.partnerName}.`;
            })
            .catch((error) => {
                studentForm.querySelector("button").disabled = true;
                status.textContent = error.message;
            });
        studentForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            if (!studentForm.reportValidity()) return;
            const button = studentForm.querySelector("button");
            const selectedCollege = getCollegeSelection(studentForm.querySelector("[data-college-search]"));
            if (!selectedCollege?.id) { status.textContent = "Choose a college or university from the suggestions."; return; }
            button.disabled = true;
            status.textContent = "Submitting your enquiry…";
            try {
                const values = Object.fromEntries(new FormData(studentForm));
                const result = await submitPartnerReferral(code, { studentName: values.studentName, studentEmail: values.studentEmail, studentPhone: values.studentPhone, institutionInterest: selectedCollege.name, collegeId: Number(selectedCollege.id), courseInterest: values.courseInterest, consent: true });
                studentForm.reset();
                status.textContent = result.message;
            } catch (error) {
                status.textContent = error.message;
                status.classList.add("is-error");
            } finally {
                button.disabled = false;
            }
        });
    }
    const form = document.querySelector("#ap-interest-form");
    if (!form) return;
    const experience = form.querySelector('[name="experience"]');
    const collegeField = document.querySelector("#ap-college-field");
    const parentReferralField = document.querySelector("#ap-parent-referral-field");
    const parentReferralInput = form.querySelector('[name="parentReferralCode"]');
    const collegeWidget = collegeField.querySelector("[data-college-search]");
    const collegeInput = collegeWidget.querySelector('input[type="search"]');
    const syncExperienceFields = () => {
        const isSubpartner = experience.value === "Subpartner";
        collegeField.hidden = isSubpartner;
        collegeInput.required = false;
        parentReferralField.hidden = !isSubpartner;
        parentReferralInput.required = isSubpartner;
    };
    experience.addEventListener("change", syncExperienceFields);
    syncExperienceFields();
    form.addEventListener("input", (event) => {
        const error = form.querySelector(`[data-error-for="${event.target.name}"]`);
        if (error) error.textContent = "";
    });
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const selectedColleges = getCollegeSelections(collegeWidget);
        const collegeNames = selectedColleges.map((college) =>
            [college.name, [college.city, college.state].filter(Boolean).join(", ")]
                .filter(Boolean)
                .join(" · "),
        );
        const errors = {
            name: form.elements.name.value.trim() ? "" : "Enter your full name.",
            email: !form.elements.email.value.trim()
                ? "Enter your email address."
                : form.elements.email.validity.typeMismatch
                  ? "Enter a valid email address."
                  : "",
            phone: /^\d{10}$/.test(form.elements.phone.value.trim())
                ? ""
                : "Enter a valid 10-digit phone number.",
            collegeName:
                !experience.value || experience.value !== "Subpartner"
                    ? collegeNames.length
                        ? ""
                        : "Choose at least one college or enter a custom college name."
                    : "",
            parentReferralCode:
                experience.value === "Subpartner" && !parentReferralInput.value.trim()
                    ? "Enter your super partner referral code."
                    : "",
            experience: experience.value ? "" : "Choose how you describe your work.",
            consent: form.elements.consent.checked ? "" : "Please agree before sending your request.",
        };
        Object.entries(errors).forEach(([name, message]) => {
            const error = form.querySelector(`[data-error-for="${name}"]`);
            if (error) error.textContent = message;
        });
        if (Object.values(errors).some(Boolean) || !form.reportValidity()) return;
        const values = Object.fromEntries(new FormData(form));
        const status = document.querySelector("#ap-form-status");
        const button = form.querySelector("button[type=submit]");
        button.disabled = true;
        status.textContent = "Submitting your enquiry…";
        status.classList.remove("is-error");
        try {
            const isSubpartner = values.experience === "Subpartner";
            const result = await registerPartner({
                fullName: values.name,
                email: values.email,
                phone: values.phone,
                experience: values.experience,
                collegeName: selectedColleges[0]?.name || "",
                collegeNames,
                parentReferralCode: isSubpartner ? values.parentReferralCode.trim() : null,
                consent: true,
            });
            form.reset();
            syncExperienceFields();
            form.querySelectorAll(".ap-inline-error").forEach((error) => (error.textContent = ""));
            status.innerHTML = `${escapeHtml(result.message || "Your enquiry has been submitted for review.")} <a href="/partner-login">Login</a>`;
        } catch (error) {
            status.textContent =
                error.message || "We could not submit the enquiry. Please try again.";
            status.classList.add("is-error");
        } finally {
            button.disabled = false;
        }
    });
}
