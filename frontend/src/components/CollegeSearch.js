import { getRecommendedColleges, searchColleges } from "../services/admissionPartnerService.js";

let nextId = 0;
const selectionHandlers = new Map();

const escapeHtml = (value) =>
    String(value ?? "").replace(
        /[&<>"']/g,
        (character) =>
            ({
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;",
            })[character],
    );

const collegeLabel = (college) =>
    [college.name, [college.city, college.state].filter(Boolean).join(", ")]
        .filter(Boolean)
        .join(" · ");

const collegeApiError = (error) =>
    error.status === 404
        ? "College search API not found. Restart the updated backend and try again."
        : error.message || "Could not load colleges. Please try again.";

export function CollegeSearch({
    value = "",
    onSelect = null,
    placeholder = "Search colleges and universities",
    required = false,
    name = "collegeSearch",
    label = "College or university",
    allowCustom = false,
    multiple = false,
} = {}) {
    const id = `college-search-${++nextId}`;
    if (typeof onSelect === "function") selectionHandlers.set(id, onSelect);
    return `
        <div class="college-search" data-college-search="${id}" data-allow-custom="${allowCustom}" data-multiple="${multiple}">
            ${multiple ? `<div class="college-search-selected" data-college-selected-list role="list" aria-label="Selected colleges"></div>` : ""}
            <input
                type="search"
                name="${escapeHtml(name)}"
                value="${multiple ? "" : escapeHtml(value)}"
                placeholder="${escapeHtml(placeholder)}"
                aria-label="${escapeHtml(label)}"
                aria-autocomplete="list"
                aria-haspopup="listbox"
                aria-expanded="false"
                aria-controls="${id}-list"
                role="combobox"
                autocomplete="off"
                ${required && !multiple ? "required" : ""}
                ${required ? 'aria-required="true"' : ""}
            >
            <div class="college-search-menu" hidden>
                <p class="college-search-heading" data-college-heading>Recommended colleges</p>
                <div id="${id}-list" class="college-search-options" role="listbox" aria-label="College suggestions"></div>
                <button class="college-search-view-all" type="button" data-college-view-all>View all colleges</button>
            </div>
            <div class="college-search-modal" data-college-modal hidden>
                <div class="college-search-dialog" role="dialog" aria-modal="true" aria-labelledby="${id}-dialog-title">
                    <div class="college-search-dialog-head">
                        <div><p class="college-search-eyebrow">COLLEGE DIRECTORY</p><h2 id="${id}-dialog-title">View all colleges</h2></div>
                        <button class="college-search-close" type="button" data-college-close aria-label="Close college directory">×</button>
                    </div>
                    <input type="search" class="college-search-all-input" aria-label="Search all colleges" placeholder="Search by college, city or state">
                    <p class="college-search-modal-status" data-college-modal-status role="status" aria-live="polite"></p>
                    <div class="college-search-options college-search-all-options" data-college-all-list role="listbox" aria-label="All colleges"></div>
                    <div class="college-search-pagination">
                        <button type="button" data-college-previous>Previous</button>
                        <span data-college-page aria-live="polite"></span>
                        <button type="button" data-college-next>Next</button>
                    </div>
                </div>
            </div>
        </div>`;
}

export function initCollegeSearch(root = document) {
    root.querySelectorAll("[data-college-search]:not([data-college-ready])").forEach((widget) => {
        widget.dataset.collegeReady = "true";
        const id = widget.dataset.collegeSearch;
        const input = widget.querySelector('input[type="search"]:not(.college-search-all-input)');
        const menu = widget.querySelector(".college-search-menu");
        const list = widget.querySelector(".college-search-options:not(.college-search-all-options)");
        const heading = widget.querySelector("[data-college-heading]");
        const modal = widget.querySelector("[data-college-modal]");
        const modalSearch = widget.querySelector(".college-search-all-input");
        const modalList = widget.querySelector("[data-college-all-list]");
        const modalStatus = widget.querySelector("[data-college-modal-status]");
        const pageLabel = widget.querySelector("[data-college-page]");
        const previousButton = widget.querySelector("[data-college-previous]");
        const nextButton = widget.querySelector("[data-college-next]");
        const selectedList = widget.querySelector("[data-college-selected-list]");
        const multiple = widget.dataset.multiple === "true";
        let activeIndex = -1;
        let suggestions = [];
        let dropdownRequest = 0;
        let modalRequest = 0;
        let modalPage = 0;
        let modalPages = 0;
        let searchTimer;
        let modalTimer;

        const closeMenu = () => {
            menu.hidden = true;
            input.setAttribute("aria-expanded", "false");
            input.removeAttribute("aria-activedescendant");
            activeIndex = -1;
        };
        const currentQuery = () =>
            !multiple && widget.dataset.selectedCollege ? "" : input.value.trim();
        const openMenu = () => {
            menu.hidden = false;
            input.setAttribute("aria-expanded", "true");
        };
        const selectedColleges = () => {
            try {
                return JSON.parse(widget.dataset.selectedColleges || "[]");
            } catch {
                return [];
            }
        };
        const renderSelected = () => {
            if (!selectedList) return;
            const selected = selectedColleges();
            selectedList.innerHTML = selected
                .map(
                    (college, index) => `
                        <span class="college-search-chip" role="listitem">
                            <span>${escapeHtml(collegeLabel(college))}</span>
                            <button type="button" data-remove-college="${index}" aria-label="Remove ${escapeHtml(collegeLabel(college))}">×</button>
                        </span>`,
                )
                .join("");
            selectedList.querySelectorAll("[data-remove-college]").forEach((button) => {
                button.addEventListener("click", () => {
                    const next = selectedColleges();
                    next.splice(Number(button.dataset.removeCollege), 1);
                    widget.dataset.selectedColleges = JSON.stringify(next);
                    renderSelected();
                    input.dispatchEvent(new Event("input", { bubbles: true }));
                    input.focus();
                });
            });
        };
        const isSelected = (college) =>
            selectedColleges().some((selected) =>
                college.id != null && selected.id != null
                    ? String(college.id) === String(selected.id)
                    : collegeLabel(selected).toLocaleLowerCase() === collegeLabel(college).toLocaleLowerCase(),
            );
        const selectCollege = (college, fromModal = false) => {
            if (multiple) {
                if (!isSelected(college)) {
                    widget.dataset.selectedColleges = JSON.stringify([...selectedColleges(), college]);
                    renderSelected();
                }
                input.value = "";
                input.setCustomValidity("");
                selectionHandlers.get(id)?.(college);
                if (fromModal) {
                    loadAll(modalPage, modalSearch.value);
                    modalSearch.focus();
                } else {
                    closeMenu();
                    loadSuggestions("");
                    input.focus();
                }
                return;
            }
            input.value = collegeLabel(college);
            widget.dataset.selectedCollegeId = college.id == null ? "" : String(college.id);
            widget.dataset.selectedCollege = JSON.stringify(college);
            input.setCustomValidity("");
            closeMenu();
            modal.hidden = true;
            selectionHandlers.get(id)?.(college);
            input.focus();
        };
        const renderOptions = (target, colleges, prefix) => {
            target.innerHTML = colleges
                .map(
                    (college, index) => `
                        <button
                            type="button"
                            id="${id}-${prefix}-option-${index}"
                            class="college-search-option"
                            role="option"
                            aria-selected="false"
                            ${multiple && isSelected(college) ? 'aria-disabled="true" disabled' : ""}
                            data-college-option="${index}"
                        >
                            <span>${escapeHtml(college.name)}</span>
                            <small>${escapeHtml([college.city, college.state].filter(Boolean).join(", "))}</small>
                        </button>`,
                )
                .join("");
            target.querySelectorAll("[data-college-option]").forEach((button) => {
                button.addEventListener("click", () =>
                    selectCollege(colleges[Number(button.dataset.collegeOption)], target === modalList),
                );
            });
        };
        const showMessage = (target, message, className = "college-search-message") => {
            target.innerHTML = `<p class="${className}" role="status">${escapeHtml(message)}</p>`;
        };
        const loadSuggestions = async (query) => {
            const requestId = ++dropdownRequest;
            suggestions = [];
            activeIndex = -1;
            heading.textContent = query ? "Matching colleges" : "Recommended colleges";
            showMessage(list, "Loading colleges…");
            openMenu();
            try {
                const colleges = query ? (await searchColleges(query, 0, 6)).content : await getRecommendedColleges();
                if (requestId !== dropdownRequest) return;
                suggestions = colleges || [];
                activeIndex = -1;
                if (!suggestions.length) {
                    if (widget.dataset.allowCustom === "true" && query) {
                        list.innerHTML = `<button type="button" class="college-search-option college-search-custom" role="option" aria-selected="false" data-college-custom></button>`;
                        list.querySelector("[data-college-custom]").textContent = `Use “${query}” as a custom college`;
                        list.querySelector("[data-college-custom]").addEventListener("click", () =>
                            selectCollege({ id: null, name: query, city: "", state: "", type: "CUSTOM" }),
                        );
                    } else {
                        showMessage(list, "No college found");
                    }
                    return;
                }
                renderOptions(list, suggestions, "suggestion");
            } catch (error) {
                if (requestId !== dropdownRequest) return;
                suggestions = [];
                showMessage(list, collegeApiError(error), "college-search-message is-error");
            }
        };
        const loadAll = async (page = 0, query = modalSearch.value.trim()) => {
            const requestId = ++modalRequest;
            modalStatus.textContent = "Loading colleges…";
            modalList.innerHTML = "";
            previousButton.disabled = true;
            nextButton.disabled = true;
            try {
                const result = await searchColleges(query, page, 12);
                if (requestId !== modalRequest) return;
                modalPage = result.number || 0;
                modalPages = result.totalPages || 0;
                renderOptions(modalList, result.content || [], "all");
                modalStatus.textContent = result.totalElements
                    ? `${result.totalElements} colleges and universities`
                    : "No college found";
                pageLabel.textContent = modalPages ? `Page ${modalPage + 1} of ${modalPages}` : "No pages";
                previousButton.disabled = modalPage <= 0;
                nextButton.disabled = modalPage + 1 >= modalPages;
            } catch (error) {
                if (requestId !== modalRequest) return;
                modalStatus.textContent = collegeApiError(error);
                modalList.innerHTML = "";
                pageLabel.textContent = "";
            }
        };
        const openAll = () => {
            closeMenu();
            modal.hidden = false;
            const selected = widget.dataset.selectedCollege
                ? JSON.parse(widget.dataset.selectedCollege)
                : null;
            modalSearch.value = selected?.name || input.value.trim();
            loadAll(0, modalSearch.value);
            modalSearch.focus();
        };

        input.addEventListener("focus", () => loadSuggestions(currentQuery()));
        input.addEventListener("click", () => {
            if (menu.hidden) loadSuggestions(currentQuery());
        });
        input.addEventListener("input", () => {
            if (!multiple) {
                delete widget.dataset.selectedCollegeId;
                delete widget.dataset.selectedCollege;
            }
            input.setCustomValidity("");
            clearTimeout(searchTimer);
            const query = input.value.trim();
            if (!query) {
                loadSuggestions("");
                return;
            }
            searchTimer = setTimeout(() => loadSuggestions(query), 300);
        });
        input.addEventListener("keydown", (event) => {
            if (event.key === "Escape") {
                closeMenu();
                modal.hidden = true;
                return;
            }
            if (event.key === "ArrowDown" || event.key === "ArrowUp") {
                event.preventDefault();
                if (menu.hidden) loadSuggestions(input.value.trim());
                if (!suggestions.length) return;
                activeIndex =
                    event.key === "ArrowDown"
                        ? (activeIndex + 1) % suggestions.length
                        : (activeIndex - 1 + suggestions.length) % suggestions.length;
                list.querySelectorAll('[role="option"]').forEach((option, index) => {
                    option.setAttribute("aria-selected", String(index === activeIndex));
                });
                input.setAttribute("aria-activedescendant", `${id}-suggestion-option-${activeIndex}`);
                list.querySelector(`#${id}-suggestion-option-${activeIndex}`)?.scrollIntoView({ block: "nearest" });
                return;
            }
            if (event.key === "Enter" && !menu.hidden && activeIndex >= 0) {
                event.preventDefault();
                selectCollege(suggestions[activeIndex]);
            }
        });
        widget.querySelector("[data-college-view-all]").addEventListener("click", openAll);
        widget.querySelector("[data-college-close]").addEventListener("click", () => {
            modal.hidden = true;
            input.focus();
        });
        modal.addEventListener("click", (event) => {
            if (event.target === modal) modal.hidden = true;
        });
        modalSearch.addEventListener("input", () => {
            clearTimeout(modalTimer);
            modalTimer = setTimeout(() => loadAll(0), 300);
        });
        previousButton.addEventListener("click", () => loadAll(modalPage - 1));
        nextButton.addEventListener("click", () => loadAll(modalPage + 1));
        document.addEventListener("click", (event) => {
            if (!widget.contains(event.target)) closeMenu();
        });
        modal.addEventListener("keydown", (event) => {
            if (event.key === "Escape") {
                modal.hidden = true;
                input.focus();
                return;
            }
            if (event.key === "Tab") {
                const focusable = [
                    ...modal.querySelectorAll(
                        'button:not(:disabled), input:not(:disabled), [tabindex]:not([tabindex="-1"])',
                    ),
                ];
                const first = focusable[0];
                const last = focusable[focusable.length - 1];
                if (event.shiftKey && document.activeElement === first) {
                    event.preventDefault();
                    last?.focus();
                } else if (!event.shiftKey && document.activeElement === last) {
                    event.preventDefault();
                    first?.focus();
                }
            }
        });
    });
}

export function getCollegeSelection(widget) {
    const root = widget?.matches?.("[data-college-search]")
        ? widget
        : widget?.querySelector?.("[data-college-search]");
    if (!root?.dataset.selectedCollege) return null;
    return JSON.parse(root.dataset.selectedCollege);
}

export function getCollegeSelections(widget) {
    const root = widget?.matches?.("[data-college-search]")
        ? widget
        : widget?.querySelector?.("[data-college-search]");
    if (!root || root.dataset.multiple !== "true") return [];
    try {
        return JSON.parse(root.dataset.selectedColleges || "[]");
    } catch {
        return [];
    }
}
