const state = {
    token: sessionStorage.getItem("priceGuardToken"),
    user: readStoredUser(),
    subscriptions: [],
    alerts: [],
    page: "overview",
    authMode: "login",
    editingSubscriptionId: null,
    billingSubscriptionId: null,
    pendingDeleteId: null
};

const elements = {
    authScreen: document.querySelector("#authScreen"),
    appScreen: document.querySelector("#appScreen"),
    authForm: document.querySelector("#authForm"),
    authMessage: document.querySelector("#authMessage"),
    authTitle: document.querySelector("#authTitle"),
    authEyebrow: document.querySelector("#authEyebrow"),
    authDescription: document.querySelector("#authDescription"),
    authSubmit: document.querySelector("#authSubmit"),
    authModeToggle: document.querySelector("#authModeToggle"),
    authSwitchText: document.querySelector("#authSwitchText"),
    nameField: document.querySelector("#nameField"),
    userName: document.querySelector("#userName"),
    userEmail: document.querySelector("#userEmail"),
    userInitial: document.querySelector("#userInitial"),
    logoutButton: document.querySelector("#logoutButton"),
    pageHeading: document.querySelector("#pageHeading"),
    pageEyebrow: document.querySelector("#pageEyebrow"),
    pageNotice: document.querySelector("#pageNotice"),
    addSubscriptionButton: document.querySelector("#addSubscriptionButton"),
    subscriptionNavCount: document.querySelector("#subscriptionNavCount"),
    alertNavCount: document.querySelector("#alertNavCount"),
    monthlyTotal: document.querySelector("#monthlyTotal"),
    activeCount: document.querySelector("#activeCount"),
    upcomingList: document.querySelector("#upcomingList"),
    overviewSubscriptionList: document.querySelector("#overviewSubscriptionList"),
    subscriptionList: document.querySelector("#subscriptionList"),
    subscriptionSearch: document.querySelector("#subscriptionSearch"),
    alertList: document.querySelector("#alertList"),
    unreadSummary: document.querySelector("#unreadSummary"),
    subscriptionDialog: document.querySelector("#subscriptionDialog"),
    subscriptionForm: document.querySelector("#subscriptionForm"),
    subscriptionDialogTitle: document.querySelector("#subscriptionDialogTitle"),
    subscriptionFormError: document.querySelector("#subscriptionFormError"),
    saveSubscriptionButton: document.querySelector("#saveSubscriptionButton"),
    dateEditHint: document.querySelector("#dateEditHint"),
    billingDialog: document.querySelector("#billingDialog"),
    billingDialogTitle: document.querySelector("#billingDialogTitle"),
    billingHistory: document.querySelector("#billingHistory"),
    billingForm: document.querySelector("#billingForm"),
    billingFormError: document.querySelector("#billingFormError"),
    confirmDialog: document.querySelector("#confirmDialog"),
    confirmForm: document.querySelector("#confirmForm"),
    confirmDeleteButton: document.querySelector("#confirmDeleteButton")
};

const pages = {
    overview: document.querySelector("#overviewPage"),
    subscriptions: document.querySelector("#subscriptionsPage"),
    alerts: document.querySelector("#alertsPage")
};

const pageDetails = {
    overview: { heading: "Overview", eyebrow: "Your finances, at a glance" },
    subscriptions: { heading: "Subscriptions", eyebrow: "Recurring costs, in one place" },
    alerts: { heading: "Alerts", eyebrow: "Changes and reminders" }
};

function readStoredUser() {
    try {
        const user = JSON.parse(sessionStorage.getItem("priceGuardUser") || "null");
        return user && typeof user === "object" ? user : null;
    } catch {
        sessionStorage.removeItem("priceGuardUser");
        return null;
    }
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function formatAmount(value) {
    const amount = Number(value);
    return Number.isFinite(amount)
        ? new Intl.NumberFormat(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(amount)
        : "—";
}

function formatDate(value, options = { month: "short", day: "numeric", year: "numeric" }) {
    if (!value) return "Not set";
    const date = new Date(`${value}T00:00:00`);
    if (Number.isNaN(date.getTime())) return "Not set";
    return new Intl.DateTimeFormat(undefined, options).format(date);
}

function formatTimestamp(value) {
    if (!value) return "Date unavailable";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "Date unavailable";
    return new Intl.DateTimeFormat(undefined, {
        month: "short",
        day: "numeric",
        year: "numeric",
        hour: "numeric",
        minute: "2-digit"
    }).format(date);
}

function todayIso() {
    const now = new Date();
    const localDate = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
    return localDate.toISOString().slice(0, 10);
}

function setFormMessage(element, message = "", kind = "error") {
    element.textContent = message;
    element.hidden = !message;
    element.classList.toggle("is-success", kind === "success");
}

function setNotice(message = "", kind = "info") {
    elements.pageNotice.textContent = message;
    elements.pageNotice.className = `page-notice${kind === "error" ? " is-error" : ""}${kind === "success" ? " is-success" : ""}`;
    elements.pageNotice.hidden = !message;
}

function showAuth(mode = "login", message = "") {
    state.authMode = mode;
    elements.appScreen.hidden = true;
    elements.authScreen.hidden = false;
    elements.authForm.reset();
    setFormMessage(elements.authMessage, message);

    const registering = mode === "register";
    elements.nameField.hidden = !registering;
    elements.nameField.querySelector("input").required = registering;
    elements.authTitle.textContent = registering ? "Create your account" : "Sign in to your account";
    elements.authEyebrow.textContent = registering ? "Start tracking" : "Welcome back";
    elements.authDescription.textContent = registering
        ? "Add your recurring costs and keep upcoming bills in view."
        : "Pick up where you left off.";
    elements.authSubmit.textContent = registering ? "Create account" : "Sign in";
    elements.authSwitchText.textContent = registering ? "Already have an account?" : "New to Price Guard?";
    elements.authModeToggle.textContent = registering ? "Sign in" : "Create an account";
}

function showWorkspace() {
    elements.authScreen.hidden = true;
    elements.appScreen.hidden = false;
    const name = state.user?.name || "Your account";
    elements.userName.textContent = name;
    elements.userEmail.textContent = state.user?.email || "";
    elements.userInitial.textContent = name.trim().charAt(0).toUpperCase() || "P";
    document.querySelector("#todayLabel").textContent = new Intl.DateTimeFormat(undefined, {
        weekday: "short",
        month: "short",
        day: "numeric"
    }).format(new Date());
    setPage(state.page);
    refreshWorkspace();
}

function clearSession() {
    sessionStorage.removeItem("priceGuardToken");
    sessionStorage.removeItem("priceGuardUser");
    state.token = null;
    state.user = null;
    state.subscriptions = [];
    state.alerts = [];
}

async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (options.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }
    if (state.token) {
        headers.set("Authorization", `Bearer ${state.token}`);
    }

    let response;
    try {
        response = await fetch(path, { ...options, headers });
    } catch {
        throw new Error("Could not reach Price Guard. Check your connection and try again.");
    }

    let payload = null;
    if (response.status !== 204) {
        const contentType = response.headers.get("content-type") || "";
        if (contentType.includes("application/json")) {
            payload = await response.json();
        } else {
            const text = await response.text();
            payload = text ? { message: text } : null;
        }
    }

    if (!response.ok) {
        if (response.status === 401 && state.token) {
            clearSession();
            showAuth("login", "Your session has expired. Sign in again to continue.");
        }
        const fieldMessage = payload?.fieldErrors
            ? Object.entries(payload.fieldErrors).map(([field, message]) => `${field}: ${message}`).join(" ")
            : "";
        throw new Error(fieldMessage || payload?.message || payload?.error || `Request failed (${response.status}).`);
    }

    return payload;
}

function handleError(error, target = elements.pageNotice) {
    const message = error instanceof Error ? error.message : "Something went wrong. Please try again.";
    if (target === elements.pageNotice) {
        setNotice(message, "error");
    } else {
        setFormMessage(target, message);
    }
}

async function submitAuth(event) {
    event.preventDefault();
    const formData = new FormData(elements.authForm);
    const isRegister = state.authMode === "register";
    const payload = {
        email: String(formData.get("email")).trim(),
        password: String(formData.get("password"))
    };
    if (isRegister) payload.name = String(formData.get("name")).trim();

    elements.authSubmit.disabled = true;
    setFormMessage(elements.authMessage);
    try {
        const result = await api(`/api/auth/${isRegister ? "register" : "login"}`, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        if (!result?.token || !Number.isFinite(Number(result.userId))) {
            throw new Error("The server returned an incomplete sign-in response.");
        }
        state.token = result.token;
        state.user = { userId: result.userId, email: result.email, name: result.name };
        sessionStorage.setItem("priceGuardToken", state.token);
        sessionStorage.setItem("priceGuardUser", JSON.stringify(state.user));
        state.page = "overview";
        showWorkspace();
    } catch (error) {
        handleError(error, elements.authMessage);
    } finally {
        elements.authSubmit.disabled = false;
    }
}

async function refreshWorkspace() {
    if (!state.user?.userId) {
        clearSession();
        showAuth("login", "Your saved sign-in details are incomplete. Please sign in again.");
        return;
    }
    setNotice("Loading your latest details...");
    try {
        const userId = encodeURIComponent(state.user.userId);
        const [subscriptions, alerts] = await Promise.all([
            api(`/api/subscriptions/user/${userId}`),
            api(`/api/alerts/user/${userId}`)
        ]);
        state.subscriptions = Array.isArray(subscriptions) ? subscriptions : [];
        state.alerts = Array.isArray(alerts) ? alerts : [];
        setNotice();
        renderWorkspace();
    } catch (error) {
        handleError(error);
    }
}

function setPage(page) {
    if (!pages[page]) return;
    state.page = page;
    Object.entries(pages).forEach(([name, section]) => {
        section.hidden = name !== page;
    });
    document.querySelectorAll(".nav-link").forEach(button => {
        const active = button.dataset.page === page;
        button.classList.toggle("is-active", active);
        if (active) button.setAttribute("aria-current", "page");
        else button.removeAttribute("aria-current");
    });
    document.querySelectorAll("[data-page]").forEach(button => {
        if (!button.classList.contains("nav-link")) return;
        button.setAttribute("aria-current", button.dataset.page === page ? "page" : "false");
    });
    elements.pageHeading.textContent = pageDetails[page].heading;
    elements.pageEyebrow.textContent = pageDetails[page].eyebrow;
    elements.addSubscriptionButton.hidden = page === "alerts";
    setNotice();
    renderWorkspace();
}

function renderWorkspace() {
    renderCounts();
    renderOverview();
    renderSubscriptions();
    renderAlerts();
}

function renderCounts() {
    elements.subscriptionNavCount.textContent = String(state.subscriptions.length);
    const unread = state.alerts.filter(alert => !isAlertRead(alert)).length;
    elements.alertNavCount.textContent = String(unread);
    elements.alertNavCount.hidden = unread === 0;
    elements.unreadSummary.textContent = unread === 1 ? "1 unread alert" : `${unread} unread alerts`;
}

function isAlertRead(alert) {
    return Boolean(alert.read ?? alert.isRead);
}

function monthlyEquivalent(subscription) {
    const amount = Number(subscription.currentAmount);
    const divisor = { MONTHLY: 1, QUARTERLY: 3, YEARLY: 12 }[subscription.billingCycle];
    return Number.isFinite(amount) && divisor ? amount / divisor : 0;
}

function getUpcomingSubscriptions() {
    const today = todayIso();
    return state.subscriptions
        .filter(subscription => subscription.status === "ACTIVE" && subscription.nextBillingDate && subscription.nextBillingDate >= today)
        .sort((left, right) => left.nextBillingDate.localeCompare(right.nextBillingDate))
        .slice(0, 4);
}

function renderOverview() {
    const activeSubscriptions = state.subscriptions.filter(subscription => subscription.status === "ACTIVE");
    const monthlyTotal = activeSubscriptions.reduce((total, subscription) => total + monthlyEquivalent(subscription), 0);
    elements.monthlyTotal.textContent = formatAmount(monthlyTotal);
    elements.activeCount.textContent = String(activeSubscriptions.length);

    const upcoming = getUpcomingSubscriptions();
    if (upcoming.length) {
        elements.upcomingList.innerHTML = upcoming.map(subscription => `
            <li class="upcoming-item">
                <span>
                    <span class="upcoming-name">${escapeHtml(subscription.name)}</span>
                    <span class="upcoming-platform">${escapeHtml(subscription.platform)}</span>
                </span>
                <span class="upcoming-date">${escapeHtml(formatDate(subscription.nextBillingDate, { month: "short", day: "numeric" }))}</span>
            </li>
        `).join("");
    } else {
        elements.upcomingList.innerHTML = `
            <li class="empty-state">
                <h3>No upcoming dates</h3>
                <p>Add a next billing date to a subscription to see it here.</p>
            </li>
        `;
    }

    const recent = [...state.subscriptions]
        .sort((left, right) => String(right.updatedAt || right.createdAt || "").localeCompare(String(left.updatedAt || left.createdAt || "")))
        .slice(0, 5);
    elements.overviewSubscriptionList.innerHTML = renderSubscriptionTable(recent, false);
}

function renderSubscriptionTable(subscriptions, showEmptyActions = true) {
    if (!subscriptions.length) {
        return `
            <div class="empty-state">
                <h3>No subscriptions yet</h3>
                <p>Add the services you pay for to keep renewal dates and recurring costs together.</p>
                ${showEmptyActions ? '<button class="button button-primary" type="button" data-action="add">Add your first subscription</button>' : ""}
            </div>
        `;
    }

    const rows = subscriptions.map(subscription => {
        const status = String(subscription.status || "ACTIVE").toLowerCase();
        const id = escapeHtml(subscription.id);
        return `
            <tr>
                <td class="name-cell">
                    <span class="cell-title">${escapeHtml(subscription.name)}</span>
                    <span class="cell-subtitle">${escapeHtml(subscription.platform)}${subscription.plan ? ` · ${escapeHtml(subscription.plan)}` : ""}</span>
                </td>
                <td>${escapeHtml(subscription.billingCycle || "—")}</td>
                <td class="numeric">${escapeHtml(formatAmount(subscription.currentAmount))}</td>
                <td>${escapeHtml(formatDate(subscription.nextBillingDate))}</td>
                <td><span class="status-tag status-${escapeHtml(status)}">${escapeHtml(subscription.status || "Unknown")}</span></td>
                <td>
                    <div class="row-actions">
                        <button class="row-action" type="button" data-action="billing" data-id="${id}">History</button>
                        <button class="row-action" type="button" data-action="edit" data-id="${id}">Edit</button>
                        <button class="row-action is-danger" type="button" data-action="delete" data-id="${id}" aria-label="Remove ${escapeHtml(subscription.name)}">Remove</button>
                    </div>
                </td>
            </tr>
        `;
    }).join("");

    return `
        <table class="data-table">
            <thead>
                <tr>
                    <th scope="col">Subscription</th>
                    <th scope="col">Cycle</th>
                    <th scope="col">Amount</th>
                    <th scope="col">Next bill</th>
                    <th scope="col">Status</th>
                    <th scope="col"><span class="visually-hidden">Actions</span></th>
                </tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}

function renderSubscriptions() {
    const query = elements.subscriptionSearch.value.trim().toLowerCase();
    const matches = state.subscriptions.filter(subscription => [
        subscription.name,
        subscription.platform,
        subscription.plan,
        subscription.category,
        subscription.status
    ].some(value => String(value || "").toLowerCase().includes(query)));
    elements.subscriptionList.innerHTML = renderSubscriptionTable(matches);
}

function renderAlerts() {
    if (!state.alerts.length) {
        elements.alertList.innerHTML = `
            <div class="empty-state">
                <h3>Nothing to review</h3>
                <p>Price changes and renewal reminders will appear here when the backend creates them.</p>
            </div>
        `;
        return;
    }

    elements.alertList.innerHTML = state.alerts.map(alert => {
        const unread = !isAlertRead(alert);
        return `
            <article class="alert-item${unread ? " is-unread" : ""}">
                <span class="alert-marker" aria-hidden="true"></span>
                <div class="alert-copy">
                    <h3>${escapeHtml(alert.subscriptionName || "Subscription update")}</h3>
                    <p>${escapeHtml(alert.message)}</p>
                </div>
                <div class="alert-meta">
                    <span class="alert-type">${escapeHtml(String(alert.alertType || "Notice").replaceAll("_", " "))}</span>
                    <span class="alert-time">${escapeHtml(formatTimestamp(alert.createdAt))}</span>
                    ${unread ? `<button class="row-action" type="button" data-action="read-alert" data-id="${escapeHtml(alert.id)}">Mark read</button>` : '<span class="alert-time">Read</span>'}
                </div>
            </article>
        `;
    }).join("");
}

function openSubscriptionDialog(subscription = null) {
    state.editingSubscriptionId = subscription?.id ?? null;
    elements.subscriptionForm.reset();
    setFormMessage(elements.subscriptionFormError);
    elements.subscriptionDialogTitle.textContent = subscription ? "Edit subscription" : "Add subscription";
    elements.saveSubscriptionButton.textContent = subscription ? "Save changes" : "Save subscription";
    elements.dateEditHint.hidden = !subscription;
    const form = elements.subscriptionForm.elements;
    form.namedItem("id").value = subscription?.id ?? "";
    form.namedItem("name").value = subscription?.name ?? "";
    form.namedItem("platform").value = subscription?.platform ?? "";
    form.namedItem("plan").value = subscription?.plan ?? "";
    form.namedItem("billingCycle").value = subscription?.billingCycle ?? "MONTHLY";
    form.namedItem("currentAmount").value = subscription?.currentAmount ?? "";
    form.namedItem("startDate").value = subscription?.startDate ?? todayIso();
    form.namedItem("nextBillingDate").value = subscription?.nextBillingDate ?? "";
    form.namedItem("category").value = subscription?.category ?? "";
    form.namedItem("autoPayEnabled").checked = subscription ? Boolean(subscription.autoPayEnabled) : true;
    elements.subscriptionDialog.showModal();
}

function openBillingDialog(subscription) {
    state.billingSubscriptionId = subscription.id;
    elements.billingDialogTitle.textContent = `${subscription.name} — billing history`;
    elements.billingHistory.innerHTML = '<p class="muted-copy">Loading billing records...</p>';
    elements.billingForm.reset();
    elements.billingForm.elements.namedItem("date").value = todayIso();
    setFormMessage(elements.billingFormError);
    elements.billingDialog.showModal();
    loadBillingHistory(subscription.id);
}

async function loadBillingHistory(subscriptionId) {
    try {
        const records = await api(`/api/subscriptions/${encodeURIComponent(subscriptionId)}/billing`);
        if (!records?.length) {
            elements.billingHistory.innerHTML = '<p class="muted-copy">No billing records yet.</p>';
            return;
        }
        elements.billingHistory.innerHTML = `
            <table>
                <thead><tr><th scope="col">Billing date</th><th scope="col">Amount</th><th scope="col">Recorded</th></tr></thead>
                <tbody>${records.map(record => `
                    <tr>
                        <td>${escapeHtml(formatDate(record.billingDate))}</td>
                        <td class="numeric">${escapeHtml(formatAmount(record.amount))}</td>
                        <td class="billing-date">${escapeHtml(formatTimestamp(record.createdAt))}</td>
                    </tr>
                `).join("")}</tbody>
            </table>
        `;
    } catch (error) {
        handleError(error, elements.billingFormError);
        elements.billingHistory.innerHTML = "";
    }
}

async function saveSubscription(event) {
    event.preventDefault();
    const form = elements.subscriptionForm.elements;
    const id = state.editingSubscriptionId;
    const request = {
        name: form.namedItem("name").value.trim(),
        platform: form.namedItem("platform").value.trim(),
        plan: form.namedItem("plan").value.trim() || null,
        billingCycle: form.namedItem("billingCycle").value,
        currentAmount: form.namedItem("currentAmount").value,
        startDate: form.namedItem("startDate").value || null,
        nextBillingDate: form.namedItem("nextBillingDate").value || null,
        autoPayEnabled: form.namedItem("autoPayEnabled").checked,
        category: form.namedItem("category").value.trim() || null
    };

    elements.saveSubscriptionButton.disabled = true;
    setFormMessage(elements.subscriptionFormError);
    try {
        await api(id ? `/api/subscriptions/${encodeURIComponent(id)}` : `/api/subscriptions/user/${encodeURIComponent(state.user.userId)}`, {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(request)
        });
        elements.subscriptionDialog.close();
        await refreshWorkspace();
        setNotice(id ? "Subscription updated." : "Subscription added.", "success");
    } catch (error) {
        handleError(error, elements.subscriptionFormError);
    } finally {
        elements.saveSubscriptionButton.disabled = false;
    }
}

async function saveBillingRecord(event) {
    event.preventDefault();
    const form = elements.billingForm.elements;
    const request = {
        amount: form.namedItem("amount").value,
        date: form.namedItem("date").value
    };
    const submit = elements.billingForm.querySelector('button[type="submit"]');
    submit.disabled = true;
    setFormMessage(elements.billingFormError);
    try {
        await api(`/api/subscriptions/${encodeURIComponent(state.billingSubscriptionId)}/billing`, {
            method: "POST",
            body: JSON.stringify(request)
        });
        form.namedItem("amount").value = "";
        await Promise.all([
            loadBillingHistory(state.billingSubscriptionId),
            refreshWorkspace()
        ]);
        setFormMessage(elements.billingFormError, "Billing record added.", "success");
    } catch (error) {
        handleError(error, elements.billingFormError);
    } finally {
        submit.disabled = false;
    }
}

async function removeSubscription(event) {
    event.preventDefault();
    if (!state.pendingDeleteId) return;
    elements.confirmDeleteButton.disabled = true;
    try {
        await api(`/api/subscriptions/${encodeURIComponent(state.pendingDeleteId)}`, { method: "DELETE" });
        elements.confirmDialog.close();
        state.pendingDeleteId = null;
        await refreshWorkspace();
        setNotice("Subscription removed.", "success");
    } catch (error) {
        elements.confirmDialog.close();
        handleError(error);
    } finally {
        elements.confirmDeleteButton.disabled = false;
    }
}

async function markAlertRead(alertId) {
    try {
        await api(`/api/alerts/${encodeURIComponent(alertId)}/read`, { method: "PUT" });
        await refreshWorkspace();
        setNotice("Alert marked as read.", "success");
    } catch (error) {
        handleError(error);
    }
}

function handleWorkspaceClick(event) {
    const pageButton = event.target.closest("[data-page]");
    if (pageButton && pages[pageButton.dataset.page]) {
        setPage(pageButton.dataset.page);
        return;
    }

    const actionButton = event.target.closest("[data-action]");
    if (!actionButton) return;
    const { action, id } = actionButton.dataset;

    if (action === "add") {
        openSubscriptionDialog();
    } else if (action === "edit" || action === "billing" || action === "delete") {
        const subscription = state.subscriptions.find(item => String(item.id) === String(id));
        if (!subscription) {
            setNotice("That subscription is no longer available. Refresh the list and try again.", "error");
        } else if (action === "edit") {
            openSubscriptionDialog(subscription);
        } else if (action === "billing") {
            openBillingDialog(subscription);
        } else {
            state.pendingDeleteId = subscription.id;
            elements.confirmDialog.showModal();
        }
    } else if (action === "read-alert") {
        markAlertRead(id);
    }
}

function signOut() {
    clearSession();
    showAuth("login", "You have signed out.");
}

elements.authForm.addEventListener("submit", submitAuth);
elements.authModeToggle.addEventListener("click", () => {
    showAuth(state.authMode === "login" ? "register" : "login");
});
elements.addSubscriptionButton.addEventListener("click", () => openSubscriptionDialog());
elements.logoutButton.addEventListener("click", signOut);
elements.appScreen.addEventListener("click", handleWorkspaceClick);
elements.subscriptionForm.addEventListener("submit", saveSubscription);
elements.billingForm.addEventListener("submit", saveBillingRecord);
elements.confirmForm.addEventListener("submit", removeSubscription);
elements.subscriptionSearch.addEventListener("input", renderSubscriptions);

document.querySelectorAll("[data-close-dialog]").forEach(button => {
    button.addEventListener("click", () => {
        document.getElementById(button.dataset.closeDialog).close();
    });
});

elements.subscriptionDialog.addEventListener("close", () => {
    state.editingSubscriptionId = null;
});
elements.billingDialog.addEventListener("close", () => {
    state.billingSubscriptionId = null;
});
elements.confirmDialog.addEventListener("close", () => {
    state.pendingDeleteId = null;
});

if (state.token && state.user?.userId) {
    showWorkspace();
} else {
    clearSession();
    showAuth("login");
}
