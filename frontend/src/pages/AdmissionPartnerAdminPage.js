import { API_BASE_URL } from "../config/api.js";
import {
    getAdminAdmissionPartners,
    getAdminAdmissionLeads,
    getAdminReferralAudit,
    getAdminCollegeCommissionPrices,
    decideAdmissionPartner,
    updateAdminPartnerCommissionTerms,
    updateAdminCollegeCommissionPrice,
    updateReferralAdmission,
    getAdminReferralLedger,
    postReferralCommission,
    reconcileReferralCommission,
} from "../services/admissionPartnerService.js";
import "../assets/css/admission-partners.css";
import "../assets/css/admission-partner-workspace.css";
import "../assets/css/admission-partner-light.css";
const safe = (v) =>
    String(v ?? "—").replace(
        /[&<>"']/g,
        (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[c],
    );
const money = (v) =>
    new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" }).format(Number(v || 0));

export default function AdmissionPartnerAdminPage() {
    return `<main class="ap-workspace" id="ap-admin-workspace"><header class="ap-workspace-head"><div><p class="ap-eyebrow">StepInStudents · OPERATIONS</p><h1>Admission partner review</h1><p>Review applications, attribute student referrals, confirm admissions and reconcile documented commissions.</p></div><div class="ap-admin-link"><a href="/admin/college-partners">College partner management ↗</a></div></header><p class="ap-form-status" id="ap-admin-status" role="status"></p><section class="ap-workspace-panel ap-table-panel"><p class="ap-eyebrow">APPLICATIONS</p><h2>Partner applicants</h2><div class="ap-table-wrap"><table><thead><tr><th>Applicant</th><th>Contact</th><th>College Name</th><th>Parent</th><th>Status</th><th>Review</th></tr></thead><tbody id="ap-applicants-body"><tr><td colspan="6">Loading applications…</td></tr></tbody></table></div></section><section class="ap-workspace-panel ap-table-panel"><p class="ap-eyebrow">REFERRALS & ADMISSIONS</p><h2>Student referral records</h2><p class="ap-workspace-muted">Mark a lead under review before confirming admission. An admission confirmation is a platform status, not an institutional admission guarantee.</p><div class="ap-table-wrap"><table><thead><tr><th>Lead</th><th>Partner</th><th>Interest</th><th>Status</th><th>Action</th></tr></thead><tbody id="ap-admin-leads-body"><tr><td colspan="5">Loading referrals…</td></tr></tbody></table></div></section><section class="ap-workspace-panel"><p class="ap-eyebrow">RECORD ELIGIBLE COMMISSION</p><h2>Institution remittance record</h2><p class="ap-workspace-muted">Enter the institutional amount and the written partner share. These values are snapshotted in a unique ledger entry; no amount is inferred from an admission alone.</p><form class="ap-form" id="ap-commission-form"><label>Confirmed referral lead ID<input name="leadId" type="number" min="1" step="1" required></label><label>Eligible institutional commission (₹)<input name="institutionalAmount" type="number" min="0" step="0.01" required></label><label>Partner share (%)<input name="partnerSharePercent" type="number" min="0" max="100" step="0.01" required></label><label>Direct partner share (%) for subpartner referral<input name="directPartnerSharePercent" type="number" min="0" max="100" step="0.01" value="0" required></label><label>Institution remittance reference<input name="institutionReference" maxlength="120" required></label><label>Unique transaction key<input name="idempotencyKey" maxlength="80" required></label><button class="ap-button ap-button-primary" type="submit">Record pending commission</button><p id="ap-commission-status" class="ap-form-status" role="status"></p></form></section><section class="ap-workspace-panel ap-table-panel"><p class="ap-eyebrow">FINANCE CONTROL</p><h2>Commission ledger</h2><div class="ap-table-wrap"><table><thead><tr><th>Partner</th><th>Referral</th><th>Institution</th><th>Partner share</th><th>Platform share</th><th>Status</th><th>Reconcile</th></tr></thead><tbody id="ap-admin-ledger-body"><tr><td colspan="7">Loading ledger…</td></tr></tbody></table></div></section><section class="ap-workspace-panel ap-table-panel"><p class="ap-eyebrow">ACCOUNTABILITY</p><h2>Recent audit activity</h2><div class="ap-table-wrap"><table><thead><tr><th>Time</th><th>Action</th><th>Record</th><th>Actor</th><th>Details</th></tr></thead><tbody id="ap-audit-body"><tr><td colspan="5">Loading audit log…</td></tr></table></div></section></main>`;
}

export async function initAdmissionPartnerAdminPage() {
    const root = document.querySelector("#ap-admin-workspace");
    if (!root) return;
    let account;
    try { const response=await fetch(`${API_BASE_URL}/api/v1/auth/me`,{credentials:"include"}); account=await response.json(); } catch { account=null; }
    if (!account?.roles?.includes("ADMIN")) { root.innerHTML='<section class="ap-workspace-panel"><h1>Administrator access required</h1><p>Sign in with an administrator account to review admission referral partners.</p><a href="/">Return home</a></section>'; return; }
    const status = document.querySelector("#ap-admin-status");
    const createExpandableTable = (tbody, emptyRow) => {
        let rows = [];
        let renderRow = () => "";
        let expanded = false;
        const button = document.createElement("button");
        button.type = "button";
        button.className = "ap-table-action ap-table-show-more";
        button.textContent = "Show more";
        button.setAttribute("aria-controls", tbody.id);
        button.setAttribute("aria-expanded", "false");
        tbody.closest(".ap-table-wrap").after(button);
        const render = () => {
            tbody.innerHTML = rows.length
                ? rows.slice(0, expanded ? rows.length : 3).map(renderRow).join("")
                : emptyRow;
            button.hidden = rows.length <= 3;
            button.textContent = expanded ? "Show less" : "Show more";
            button.setAttribute("aria-expanded", String(expanded));
        };
        button.addEventListener("click", () => {
            expanded = !expanded;
            render();
        });
        return (nextRows, rowRenderer) => {
            rows = nextRows;
            renderRow = rowRenderer;
            expanded = false;
            render();
        };
    };
    const setApplicantRows = createExpandableTable(
        root.querySelector("#ap-applicants-body"),
        `<tr><td colspan="7">No partner applications have been submitted.</td></tr>`,
    );
    const setReferralRows = createExpandableTable(
        root.querySelector("#ap-admin-leads-body"),
        `<tr><td colspan="5">No student referrals have been submitted.</td></tr>`,
    );
    const setLedgerRows = createExpandableTable(
        root.querySelector("#ap-admin-ledger-body"),
        `<tr><td colspan="7">No commission entries recorded.</td></tr>`,
    );
    const commissionForm = document.querySelector("#ap-commission-form");
    commissionForm.querySelector('[name="institutionalAmount"]').closest("label").remove();
    commissionForm.querySelector('[name="partnerSharePercent"]').closest("label").remove();
    commissionForm.previousElementSibling.textContent =
        "College commission prices are managed in the college price list. Partner share is private and configured for each approved partner.";
    const pricingSection = document.createElement("section");
    pricingSection.className = "ap-workspace-panel ap-table-panel";
    pricingSection.innerHTML =
        '<p class="ap-eyebrow">COLLEGE COMMISSION SETTINGS</p><h2>College commission prices</h2><p class="ap-workspace-muted">Set an explicit positive amount for each college. Unconfigured colleges cannot accrue commission.</p><label class="ap-college-price-search">Search colleges<input type="search" data-college-price-search placeholder="Search by college, city or state" aria-label="Search college commission prices"></label><p class="ap-workspace-muted" data-college-price-status role="status">Loading college prices…</p><div class="ap-table-wrap"><table><thead><tr><th>College / University</th><th>Commission amount (₹)</th><th>Action</th></tr></thead><tbody id="ap-college-price-rows" data-college-price-rows><tr><td colspan="3">Loading colleges…</td></tr></tbody></table></div><button type="button" class="ap-table-action ap-college-price-more" data-college-price-more aria-controls="ap-college-price-rows" aria-expanded="false" hidden>Show more</button>';
    root.insertBefore(pricingSection, root.querySelector("#ap-audit-body").closest("section"));
    const applicantsTable = root.querySelector("#ap-applicants-body").closest("table");
    const shareHeader = document.createElement("th");
    shareHeader.textContent = "Partner Share (%)";
    applicantsTable.tHead.rows[0].insertBefore(shareHeader, applicantsTable.tHead.rows[0].lastElementChild);
    root.querySelector("#ap-applicants-body tr td").colSpan = 7;
    const auditBody = root.querySelector("#ap-audit-body");
    const auditMoreButton = document.createElement("button");
    auditMoreButton.type = "button";
    auditMoreButton.className = "ap-table-action ap-audit-more";
    auditMoreButton.textContent = "Show more";
    auditMoreButton.setAttribute("aria-controls", "ap-audit-body");
    auditMoreButton.setAttribute("aria-expanded", "false");
    auditMoreButton.hidden = true;
    auditBody.closest(".ap-table-wrap").after(auditMoreButton);
    let auditEntries = [];
    let showAllAudit = false;
    const renderAudit = () => {
        const displayedEntries = showAllAudit ? auditEntries : auditEntries.slice(0, 3);
        auditBody.innerHTML = auditEntries.length
            ? displayedEntries
                  .map(
                      (entry) =>
                          `<tr><td>${safe(new Date(entry.createdAt).toLocaleString())}</td><td>${safe(entry.action)}</td><td>${safe(entry.entityType)} · ${safe(entry.entityId)}</td><td>${safe(entry.actor)}</td><td>${safe(entry.details)}</td></tr>`,
                  )
                  .join("")
            : `<tr><td colspan="5">No audit activity recorded.</td></tr>`;
        auditMoreButton.hidden = auditEntries.length <= 3;
        auditMoreButton.textContent = showAllAudit ? "Show less" : "Show more";
        auditMoreButton.setAttribute("aria-expanded", String(showAllAudit));
    };
    auditMoreButton.addEventListener("click", () => {
        showAllAudit = !showAllAudit;
        renderAudit();
    });
    let collegePrices = [];
    let showAllCollegePrices = false;
    const renderCollegePrices = (query = "") => {
        const normalizedQuery = query.trim().toLowerCase();
        const visiblePrices = collegePrices.filter((college) =>
            [college.name, college.city, college.state].join(" ").toLowerCase().includes(normalizedQuery),
        );
        const displayedPrices = showAllCollegePrices ? visiblePrices : visiblePrices.slice(0, 3);
        pricingSection.querySelector("[data-college-price-rows]").innerHTML = displayedPrices.length
            ? visiblePrices
                  .slice(0, showAllCollegePrices ? visiblePrices.length : 3)
                  .map(
                      (college) =>
                          `<tr data-college-price-search-row><td>${safe(college.name)}<small>${safe([college.city, college.state].filter(Boolean).join(", "))}</small></td><td><input type="number" min="0" step="0.01" required value="${safe(college.commissionAmount)}" aria-label="Commission amount for ${safe(college.name)}" data-college-price-input></td><td><button type="button" class="ap-table-action" data-save-college-price="${college.id}">Save price</button></td></tr>`,
                  )
                  .join("")
            : '<tr><td colspan="3">No colleges match your search.</td></tr>';
        pricingSection.querySelector("[data-college-price-status]").textContent =
            `Showing ${displayedPrices.length} of ${visiblePrices.length} matching colleges (${collegePrices.length} total).`;
        const moreButton = pricingSection.querySelector("[data-college-price-more]");
        moreButton.hidden = visiblePrices.length <= 3;
        moreButton.setAttribute("aria-expanded", String(showAllCollegePrices));
        moreButton.textContent = showAllCollegePrices ? "Show less" : "Show more";
    };
    pricingSection
        .querySelector("[data-college-price-search]")
        .addEventListener("input", (event) => {
            showAllCollegePrices = false;
            renderCollegePrices(event.target.value);
        });
    pricingSection.addEventListener("click", async (event) => {
        if (event.target.closest("[data-college-price-more]")) {
            showAllCollegePrices = !showAllCollegePrices;
            renderCollegePrices(pricingSection.querySelector("[data-college-price-search]").value);
            return;
        }
        const button = event.target.closest("[data-save-college-price]");
        if (!button) return;
        const input = button.closest("tr").querySelector("[data-college-price-input]");
        const amount = Number(input.value);
        const priceStatus = pricingSection.querySelector("[data-college-price-status]");
        if (!input.value.trim() || !Number.isFinite(amount) || amount <= 0) {
            priceStatus.textContent = "Enter a positive commission amount.";
            return;
        }
        button.disabled = true;
        try {
            const updated = await updateAdminCollegeCommissionPrice(
                Number(button.dataset.saveCollegePrice),
                amount,
            );
            collegePrices = collegePrices.map((college) =>
                college.id === updated.id ? updated : college,
            );
            renderCollegePrices(pricingSection.querySelector("[data-college-price-search]").value);
            priceStatus.textContent = `Saved commission price for ${updated.name}.`;
        } catch (error) {
            priceStatus.textContent = error.message;
        } finally {
            button.disabled = false;
        }
    });
    const esc = (event) => event.target.closest("[data-admin-action]");
    const load = async () => {
        try {
            const [partners, allLeads, ledger, audit, prices] = await Promise.all([
                getAdminAdmissionPartners(),
                getAdminAdmissionLeads(),
                getAdminReferralLedger(),
                getAdminReferralAudit(),
                getAdminCollegeCommissionPrices(),
            ]);
            collegePrices = prices;
            renderCollegePrices();
            setApplicantRows(
                partners,
                (p) =>
                        `<tr><td>${safe(p.fullName)}</td><td>${safe(p.email)}<small>${safe(p.phone)}</small></td><td>${safe((p.collegeNames || []).join(", ") || p.collegeName)}</td><td>${safe(p.parentId)}</td><td>${safe(p.status)}</td><td>${p.status === "APPROVED" ? `${p.partnerSharePercent == null ? "" : `<span>${safe(p.partnerSharePercent)}%</span>`}<button class="ap-table-action" data-admin-action="terms" data-id="${p.id}" data-share="${safe(p.partnerSharePercent ?? "")}">${p.partnerSharePercent == null ? "Set" : "Edit"}</button>` : "—"}</td><td>${p.status === "PENDING" ? `<button class="ap-table-action" data-admin-action="approve" data-id="${p.id}" data-email="${safe(p.email)}">Approve & link account</button><button class="ap-table-action ap-danger-action" data-admin-action="reject" data-id="${p.id}">Reject</button>` : p.status === "APPROVED" ? `<button class="ap-table-action ap-danger-action" data-admin-action="suspend" data-id="${p.id}">Suspend</button>` : "—"}</td></tr>`,
            );
            setReferralRows(
                allLeads,
                (l) =>
                              `<tr><td>${safe(l.studentName)}<small>${safe(l.studentEmail)} · ID ${l.id}</small></td><td>${safe(l.partnerName)}</td><td>${safe(l.institutionInterest)}<small>${safe(l.courseInterest)}</small></td><td>${safe(l.status)}</td><td>${l.status === "REFERRED" ? `<button data-admin-action="review-lead" data-id="${l.id}" class="ap-table-action">Start review</button>` : l.status === "IN_REVIEW" ? `<button data-admin-action="confirm-lead" data-id="${l.id}" class="ap-table-action">Confirm admission</button>` : "—"}</td></tr>`,
            );
            setLedgerRows(
                ledger,
                (c) =>
                              `<tr><td>${safe(c.partnerName)}<small>${safe(c.partnerEmail)}</small></td><td>${safe(c.leadId)}</td><td>${money(c.institutionalAmount)}</td><td>${money(c.partnerAmount)}</td><td>${money(c.platformAmount)}</td><td>${safe(c.status)}</td><td>${c.status === "PENDING_REMITTANCE" ? `<button data-admin-action="payable" data-id="${c.id}" class="ap-table-action">Confirm remittance</button>` : c.status === "PAYABLE" ? `<button data-admin-action="reverse" data-id="${c.id}" class="ap-table-action ap-danger-action">Reverse</button>` : "Reversed"}</td></tr>`,
            );
            auditEntries = audit;
            showAllAudit = false;
            renderAudit();
        } catch (e) {
            status.textContent = e.message;
            status.classList.add("is-error");
        }
    };
    load();
    root.addEventListener("click", async (event) => {
        const button = esc(event);
        if (!button) return;
        button.disabled = true;
        try {
            const action = button.dataset.adminAction,
                id = Number(button.dataset.id);
            if (action === "approve") {
                const allow = window.confirm(
                    "Does the written institutional " +
                        "agreement explicitly permit this direct " +
                        "partner to invite subpartners?",
                );
                const decision = await decideAdmissionPartner(id, {
                    status: "APPROVED",
                    userEmail: button.dataset.email,
                    subpartnersAllowed: allow,
                });
                if (decision.initialPassword) window.alert(`Share this one-time initial password directly with ${button.dataset.email}:\n\n${decision.initialPassword}\n\nIt will not be shown again.`);
            } else if (action === "terms") {
                const share = window.prompt(
                    "Partner share percentage (0–100):",
                    button.dataset.share || "",
                );
                if (share === null) return;
                const shareValue = Number(share);
                if (
                    share.trim() === "" ||
                    !Number.isFinite(shareValue) ||
                    shareValue < 0 ||
                    shareValue > 100
                ) {
                    status.textContent =
                        "Enter a partner share percentage from 0 to 100.";
                    status.classList.add("is-error");
                    return;
                }
                await updateAdminPartnerCommissionTerms(id, {
                    partnerSharePercent: shareValue,
                });
            } else if (action === "reject")
                await decideAdmissionPartner(id, { status: "REJECTED" });
            else if (action === "suspend")
                await decideAdmissionPartner(id, { status: "SUSPENDED" });
            else if (action === "review-lead") await updateReferralAdmission(id, "IN_REVIEW");
            else if (action === "confirm-lead") {
                if (
                    !window.confirm(
                        "Confirm this admission status? The " +
                            "institution makes the admission " +
                            "decision; confirm only from verified " +
                            "records.",
                    )
                )
                    return;
                await updateReferralAdmission(id, "ADMISSION_CONFIRMED");
            } else if (action === "payable") {
                const reference = window.prompt(
                    "Enter the verified institutional " +
                        "remittance reference before making the " +
                        "partner share payable:",
                );
                if (!reference) return;
                await reconcileReferralCommission(id, "PAYABLE", reference);
            } else if (action === "reverse") {
                if (
                    !window.confirm(
                        "Reverse this ledger entry? Reversed entries cannot be reopened.",
                    )
                )
                    return;
                await reconcileReferralCommission(id, "REVERSED");
            }
            status.classList.remove("is-error");
            status.textContent =
                action === "terms"
                    ? "Partner commission terms updated."
                    : "Record updated. Partner login: registered email and full phone number without the country code.";
            await load();
        } catch (e) {
            status.textContent = e.message;
            status.classList.add("is-error");
        } finally {
            button.disabled = false;
        }
    });
    document.querySelector("#ap-commission-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.currentTarget,
            out = document.querySelector("#ap-commission-status"),
            button = form.querySelector("button");
        button.disabled = true;
        out.textContent = "Recording commission snapshot…";
        try {
            const v = Object.fromEntries(new FormData(form));
            const row = await postReferralCommission({
                leadId: Number(v.leadId),
                directPartnerSharePercent: v.directPartnerSharePercent,
                idempotencyKey: v.idempotencyKey,
                institutionReference: v.institutionReference,
            });
            out.textContent = `Commission recorded. Referrer: ${money(row.partnerAmount)} · Direct partner: ${money(row.directPartnerAmount)} · Platform: ${money(row.platformAmount)} · ${row.status}`;
            form.reset();
            await load();
        } catch (e) {
            out.textContent = e.message;
            out.classList.add("is-error");
        } finally {
            button.disabled = false;
        }
    });
}
