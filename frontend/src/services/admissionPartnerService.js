import { API_BASE_URL } from "../config/api.js";

async function request(path, options = {}) {
    const { partnerSession = false, ...fetchOptions } = options;
    const headers = { "Content-Type": "application/json", ...(fetchOptions.headers || {}) };
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 15000);
    let response;
    try {
        response = await fetch(`${API_BASE_URL}/api${path}`, {
            ...fetchOptions,
            headers,
            credentials: "include",
            signal: controller.signal,
        });
    } catch (cause) {
        const error = new Error(
            cause?.name === "AbortError"
                ? "The server took too long to respond. " +
                      "Check that the StepInStudents backend " +
                      "and database are running, then retry."
                : "Could not reach the StepInCollege " +
                      "server. Check that the backend is " +
                      "running, then retry.",
        );
        error.cause = cause;
        throw error;
    } finally {
        clearTimeout(timeout);
    }
    const body = response.status === 204 ? null : await response.json().catch(() => ({}));
    if (!response.ok) {
        const error = new Error(
            body?.message || body?.detail || body?.error || `Request failed (${response.status}).`,
        );
        error.status = response.status;
        throw error;
    }
    return body;
}

export const submitPartnerInterest = (data) =>
    request("/admission-partners/register", { method: "POST", body: JSON.stringify(data) });
export const registerPartner = (data) =>
    request("/partners/register", { method: "POST", body: JSON.stringify(data) });
export const loginPartner = (data) =>
    request("/partners/login", {
        method: "POST",
        body: JSON.stringify(data),
        partnerSession: true,
    });
export const logoutPartner = () => request("/partners/logout", { method: "POST", partnerSession: true });
export const getAdmissionPartnerDashboard = () =>
    request("/admission-partners/me", { partnerSession: true });
export const submitAuthenticatedPartnerReferral = (data) =>
    request("/referrals", {
        method: "POST",
        body: JSON.stringify(data),
        partnerSession: true,
    });
export const getRecommendedColleges = () => request("/v1/colleges?size=12&page=0&sort=name,asc");
export const searchColleges = (query = "", page = 0, size = 12) =>
    request(`/v1/colleges?q=${encodeURIComponent(query)}&page=${page}&size=${size}&sort=name,asc`);
export const getAdminCollegeCommissionPrices = () => request("/v1/admin/colleges/commission-prices");
export const updateAdminCollegeCommissionPrice = (id, commissionAmount) =>
    request(`/v1/admin/colleges/${id}/commission-price`, {
        method: "PUT",
        body: JSON.stringify({ commissionAmount }),
    });
export const submitPartnerReferral = (code, data) =>
    request(`/admission-partners/referrals?code=${encodeURIComponent(code)}`, {
        method: "POST",
        body: JSON.stringify(data),
    });
export const validatePartnerReferralCode = (code) =>
    request(`/admission-partners/referrals/validate?code=${encodeURIComponent(code)}`);
export const inviteSubpartner = (data) =>
    request("/admission-partners/me/subpartners", { method: "POST", body: JSON.stringify(data) });
export const getAdminAdmissionPartners = () => request("/admin/admission-partners");
export const getAdminAdmissionLeads = () => request("/admin/admission-partners/leads");
export const getAdminReferralAudit = () => request("/admin/admission-partners/audit");
export const decideAdmissionPartner = (id, data) =>
    request(`/admin/admission-partners/${id}`, { method: "PATCH", body: JSON.stringify(data) });
export const updateAdminPartnerCommissionTerms = (id, data) =>
    request(`/admin/admission-partners/${id}/commission-terms`, {
        method: "PATCH",
        body: JSON.stringify(data),
    });
export const updateReferralAdmission = (id, status) =>
    request(`/admin/admission-partners/leads/${id}/admission`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
    });
export const getAdminReferralLedger = () => request("/admin/admission-partners/commissions");
export const postReferralCommission = (data) =>
    request("/admin/admission-partners/commissions", {
        method: "POST",
        body: JSON.stringify(data),
    });
export const reconcileReferralCommission = (id, status, remittanceReference) =>
    request(`/admin/admission-partners/commissions/${id}`, {
        method: "PATCH",
        body: JSON.stringify({ status, remittanceReference }),
    });
