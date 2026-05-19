type TicketStatus = "OPEN" | "IN_PROGRESS" | "RESOLVED" | "CLOSED";
type TicketPriority = "LOW" | "MEDIUM" | "HIGH" | "URGENT";

interface DashboardSummary {
    totalTickets: number;
    openTickets: number;
    inProgressTickets: number;
    resolvedTickets: number;
    closedTickets: number;
    highPriorityTickets: number;
    urgentPriorityTickets: number;
    totalComments: number;
    totalDepartments: number;
    totalUsers: number;
}

interface Ticket {
    id: number;
    title: string;
    description: string;
    status: TicketStatus;
    priority: TicketPriority;
    createdById: number;
    createdByName: string;
    assignedToId?: number;
    assignedToName?: string;
    departmentId?: number;
    departmentName?: string;
    createdAt?: string;
    updatedAt?: string;
}

interface CommentItem {
    id: number;
    ticketId: number;
    authorId: number;
    authorName: string;
    content: string;
    createdAt: string;
}

interface HistoryItem {
    id: number;
    ticketId: number;
    previousStatus: TicketStatus;
    newStatus: TicketStatus;
    changedById: number;
    changedByName: string;
    changedAt: string;
    note?: string;
}

const viewRoot = document.querySelector<HTMLElement>("#view-root")!;
const pageTitle = document.querySelector<HTMLElement>("#page-title")!;
const alertRegion = document.querySelector<HTMLElement>("#alert-region")!;
const sidebar = document.querySelector<HTMLElement>(".sidebar")!;

const statuses: TicketStatus[] = ["OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"];
const priorities: TicketPriority[] = ["LOW", "MEDIUM", "HIGH", "URGENT"];

document.querySelector("#mobile-menu-button")?.addEventListener("click", () => {
    sidebar.classList.toggle("open");
});

window.addEventListener("hashchange", renderRoute);
document.addEventListener("DOMContentLoaded", renderRoute);

async function api<T>(url: string, options?: RequestInit): Promise<T> {
    const response = await fetch(url, {
        headers: {"Content-Type": "application/json", ...(options?.headers ?? {})},
        ...options
    });

    if (!response.ok) {
        const body = await response.json().catch(() => null);
        throw new Error(body?.message || `Request failed with status ${response.status}`);
    }

    if (response.status === 204) {
        return undefined as T;
    }

    return response.json() as Promise<T>;
}

function renderRoute(): void {
    const hash = window.location.hash || "#dashboard";
    const [route, id] = hash.replace("#", "").split("/");

    document.querySelectorAll(".nav-link").forEach(link => {
        link.classList.toggle("active", link.getAttribute("data-route") === route);
    });
    sidebar.classList.remove("open");
    clearAlert();

    if (route === "tickets" && id) {
        renderTicketDetail(Number(id));
        return;
    }

    if (route === "tickets") {
        renderTickets();
        return;
    }

    if (route === "create") {
        renderCreateTicket();
        return;
    }

    renderDashboard();
}

async function renderDashboard(): Promise<void> {
    pageTitle.textContent = "Dashboard";
    viewRoot.innerHTML = loading();

    try {
        const summary = await api<DashboardSummary>("/api/dashboard/summary");
        const cards = [
            ["Total Tickets", summary.totalTickets],
            ["Open", summary.openTickets],
            ["In Progress", summary.inProgressTickets],
            ["Resolved", summary.resolvedTickets],
            ["Closed", summary.closedTickets],
            ["High Priority", summary.highPriorityTickets],
            ["Urgent Priority", summary.urgentPriorityTickets],
            ["Comments", summary.totalComments],
            ["Departments", summary.totalDepartments],
            ["Users", summary.totalUsers]
        ];

        viewRoot.innerHTML = `
            <div class="grid summary-grid">
                ${cards.map(([label, value]) => `
                    <article class="card metric-card">
                        <p class="metric-label">${label}</p>
                        <div class="metric-value">${value}</div>
                    </article>
                `).join("")}
            </div>
        `;
    } catch (error) {
        showError(error);
        viewRoot.innerHTML = emptyState("Dashboard summary is not available.");
    }
}

async function renderTickets(): Promise<void> {
    pageTitle.textContent = "Tickets";
    viewRoot.innerHTML = loading();

    try {
        const tickets = await api<Ticket[]>("/api/tickets");
        viewRoot.innerHTML = `
            <div class="toolbar">
                <div class="muted">${tickets.length} tickets</div>
                <a class="button" href="#create">Create Ticket</a>
            </div>
            <section class="card">
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Title</th>
                                <th>Status</th>
                                <th>Priority</th>
                                <th>Department</th>
                                <th>Assigned To</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            ${tickets.map(ticket => `
                                <tr>
                                    <td>#${ticket.id}</td>
                                    <td><span class="ticket-title">${escapeHtml(ticket.title)}</span></td>
                                    <td>${statusBadge(ticket.status)}</td>
                                    <td>${priorityBadge(ticket.priority)}</td>
                                    <td>${escapeHtml(ticket.departmentName || "-")}</td>
                                    <td>${escapeHtml(ticket.assignedToName || "-")}</td>
                                    <td><a class="button secondary" href="#tickets/${ticket.id}">View</a></td>
                                </tr>
                            `).join("")}
                        </tbody>
                    </table>
                </div>
            </section>
        `;
    } catch (error) {
        showError(error);
        viewRoot.innerHTML = emptyState("Tickets are not available.");
    }
}

function renderCreateTicket(): void {
    pageTitle.textContent = "Create Ticket";
    viewRoot.innerHTML = ticketForm();
    document.querySelector<HTMLFormElement>("#ticket-form")?.addEventListener("submit", handleCreateTicket);
}

async function renderTicketDetail(ticketId: number): Promise<void> {
    pageTitle.textContent = `Ticket #${ticketId}`;
    viewRoot.innerHTML = loading();

    try {
        const [ticket, comments, history] = await Promise.all([
            api<Ticket>(`/api/tickets/${ticketId}`),
            api<CommentItem[]>(`/api/tickets/${ticketId}/comments`),
            api<HistoryItem[]>(`/api/tickets/${ticketId}/history`)
        ]);

        viewRoot.innerHTML = `
            <div class="grid detail-grid">
                <div class="grid">
                    <section class="card">
                        <div class="card-header">
                            <h2 class="card-title">${escapeHtml(ticket.title)}</h2>
                            <div>${statusBadge(ticket.status)} ${priorityBadge(ticket.priority)}</div>
                        </div>
                        <div class="card-body">
                            <dl class="info-list">
                                ${infoRow("Description", escapeHtml(ticket.description))}
                                ${infoRow("Created By", escapeHtml(ticket.createdByName || `User ${ticket.createdById}`))}
                                ${infoRow("Assigned To", escapeHtml(ticket.assignedToName || "-"))}
                                ${infoRow("Department", escapeHtml(ticket.departmentName || "-"))}
                                ${infoRow("Created", formatDate(ticket.createdAt))}
                                ${infoRow("Updated", formatDate(ticket.updatedAt))}
                            </dl>
                        </div>
                    </section>
                    <section class="card">
                        <div class="card-header"><h2 class="card-title">Status Update</h2></div>
                        <div class="card-body">
                            ${ticketForm(ticket)}
                        </div>
                    </section>
                </div>
                <div class="grid">
                    <section class="card">
                        <div class="card-header"><h2 class="card-title">Comments</h2></div>
                        <div class="card-body">
                            <form id="comment-form" class="grid">
                                <div class="form-field">
                                    <label for="authorId">Author ID</label>
                                    <input id="authorId" name="authorId" type="number" min="1" value="2" required>
                                </div>
                                <div class="form-field">
                                    <label for="content">Comment</label>
                                    <textarea id="content" name="content" required></textarea>
                                </div>
                                <button class="button" type="submit">Add Comment</button>
                            </form>
                            <div class="activity-list" style="margin-top: 16px;">
                                ${comments.length ? comments.map(commentItem).join("") : `<p class="muted">No comments yet.</p>`}
                            </div>
                        </div>
                    </section>
                    <section class="card">
                        <div class="card-header"><h2 class="card-title">History</h2></div>
                        <div class="card-body">
                            <div class="activity-list">
                                ${history.length ? history.map(historyItem).join("") : `<p class="muted">No status changes yet.</p>`}
                            </div>
                        </div>
                    </section>
                </div>
            </div>
        `;

        document.querySelector<HTMLFormElement>("#ticket-form")?.addEventListener("submit", event => handleUpdateTicket(event, ticket.id));
        document.querySelector<HTMLFormElement>("#comment-form")?.addEventListener("submit", event => handleAddComment(event, ticket.id));
    } catch (error) {
        showError(error);
        viewRoot.innerHTML = emptyState("Ticket details are not available.");
    }
}

async function handleCreateTicket(event: SubmitEvent): Promise<void> {
    event.preventDefault();
    const payload = formToTicketPayload(event.currentTarget as HTMLFormElement);

    try {
        const ticket = await api<Ticket>("/api/tickets", {method: "POST", body: JSON.stringify(payload)});
        showSuccess("Ticket created.");
        window.location.hash = `#tickets/${ticket.id}`;
    } catch (error) {
        showError(error);
    }
}

async function handleUpdateTicket(event: SubmitEvent, ticketId: number): Promise<void> {
    event.preventDefault();
    const payload = formToTicketPayload(event.currentTarget as HTMLFormElement);

    try {
        await api<Ticket>(`/api/tickets/${ticketId}`, {method: "PUT", body: JSON.stringify(payload)});
        showSuccess("Ticket updated.");
        renderTicketDetail(ticketId);
    } catch (error) {
        showError(error);
    }
}

async function handleAddComment(event: SubmitEvent, ticketId: number): Promise<void> {
    event.preventDefault();
    const form = event.currentTarget as HTMLFormElement;
    const data = new FormData(form);
    const payload = {
        authorId: Number(data.get("authorId")),
        content: String(data.get("content") || "")
    };

    try {
        await api<CommentItem>(`/api/tickets/${ticketId}/comments`, {method: "POST", body: JSON.stringify(payload)});
        showSuccess("Comment added.");
        renderTicketDetail(ticketId);
    } catch (error) {
        showError(error);
    }
}

function ticketForm(ticket?: Ticket): string {
    const standaloneClass = ticket ? "" : "card";
    const bodyClass = ticket ? "" : "card-body";

    return `
        <form id="ticket-form" class="${standaloneClass}">
            <div class="${bodyClass}">
                <div class="form-grid">
                    ${field("Title", "title", "text", ticket?.title || "", true)}
                    <div class="form-field">
                        <label for="priority">Priority</label>
                        <select id="priority" name="priority">
                            ${priorities.map(priority => option(priority, ticket?.priority || "MEDIUM")).join("")}
                        </select>
                    </div>
                    <div class="form-field">
                        <label for="status">Status</label>
                        <select id="status" name="status">
                            ${statuses.map(status => option(status, ticket?.status || "OPEN")).join("")}
                        </select>
                    </div>
                    ${field("Created By ID", "createdById", "number", String(ticket?.createdById || 1), true)}
                    ${field("Assigned To ID", "assignedToId", "number", String(ticket?.assignedToId || 2), false)}
                    ${field("Department ID", "departmentId", "number", String(ticket?.departmentId || 1), false)}
                    ${field("Changed By ID", "changedById", "number", String(ticket?.assignedToId || 2), false)}
                    <div class="form-field full">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" required>${escapeHtml(ticket?.description || "")}</textarea>
                    </div>
                    <div class="form-field full">
                        <label for="statusChangeNote">Status Change Note</label>
                        <textarea id="statusChangeNote" name="statusChangeNote"></textarea>
                    </div>
                </div>
                <div class="actions">
                    <a class="button secondary" href="#tickets">Cancel</a>
                    <button class="button" type="submit">${ticket ? "Update Ticket" : "Create Ticket"}</button>
                </div>
            </div>
        </form>
    `;
}

function formToTicketPayload(form: HTMLFormElement): Record<string, unknown> {
    const data = new FormData(form);
    return {
        title: String(data.get("title") || ""),
        description: String(data.get("description") || ""),
        priority: data.get("priority"),
        status: data.get("status"),
        createdById: numberOrNull(data.get("createdById")),
        assignedToId: numberOrNull(data.get("assignedToId")),
        departmentId: numberOrNull(data.get("departmentId")),
        changedById: numberOrNull(data.get("changedById")),
        statusChangeNote: String(data.get("statusChangeNote") || "")
    };
}

function numberOrNull(value: FormDataEntryValue | null): number | null {
    const text = String(value || "").trim();
    return text ? Number(text) : null;
}

function field(labelText: string, name: string, type: string, value: string, required: boolean): string {
    return `
        <div class="form-field">
            <label for="${name}">${labelText}</label>
            <input id="${name}" name="${name}" type="${type}" value="${escapeHtml(value)}" ${required ? "required" : ""}>
        </div>
    `;
}

function option(value: string, selected: string): string {
    return `<option value="${value}" ${value === selected ? "selected" : ""}>${value}</option>`;
}

function statusBadge(status: TicketStatus): string {
    return `<span class="badge status-${status.toLowerCase().replace("_", "-")}">${status}</span>`;
}

function priorityBadge(priority: TicketPriority): string {
    return `<span class="badge priority-${priority.toLowerCase()}">${priority}</span>`;
}

function infoRow(labelText: string, value: string): string {
    return `<div class="info-row"><dt>${labelText}</dt><dd>${value}</dd></div>`;
}

function commentItem(comment: CommentItem): string {
    return `
        <div class="activity-item">
            <p>${escapeHtml(comment.content)}</p>
            <span class="muted">${escapeHtml(comment.authorName || `User ${comment.authorId}`)} - ${formatDate(comment.createdAt)}</span>
        </div>
    `;
}

function historyItem(history: HistoryItem): string {
    return `
        <div class="activity-item">
            <p>${statusBadge(history.previousStatus)} to ${statusBadge(history.newStatus)}</p>
            <span class="muted">${escapeHtml(history.changedByName || `User ${history.changedById}`)} - ${formatDate(history.changedAt)}</span>
            ${history.note ? `<p class="muted">${escapeHtml(history.note)}</p>` : ""}
        </div>
    `;
}

function loading(): string {
    return `<section class="card"><div class="card-body muted">Loading...</div></section>`;
}

function emptyState(message: string): string {
    return `<section class="card"><div class="card-body muted">${message}</div></section>`;
}

function showError(error: unknown): void {
    const message = error instanceof Error ? error.message : "Something went wrong.";
    alertRegion.innerHTML = `<div class="alert error">${escapeHtml(message)}</div>`;
}

function showSuccess(message: string): void {
    alertRegion.innerHTML = `<div class="alert success">${escapeHtml(message)}</div>`;
}

function clearAlert(): void {
    alertRegion.innerHTML = "";
}

function formatDate(value?: string): string {
    if (!value) {
        return "-";
    }
    return new Intl.DateTimeFormat(undefined, {
        dateStyle: "medium",
        timeStyle: "short"
    }).format(new Date(value));
}

function escapeHtml(value: string): string {
    const div = document.createElement("div");
    div.textContent = value;
    return div.innerHTML;
}
