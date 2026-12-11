document.addEventListener('DOMContentLoaded', async () => {
    if (!requireAuth()) return;
    renderNavbar('notifications');
    await loadNotifications();
});

async function loadNotifications() {
    const container = document.getElementById('notifications-list');
    try {
        const notifications = await apiRequest('/api/notifications');
        if (!notifications || notifications.length === 0) {
            container.innerHTML = '<div class="alert alert-secondary">Você não possui notificações no momento.</div>';
            updateUnreadNotificationsBadge();
            return;
        }

        container.innerHTML = `
            <div class="list-group shadow-sm">
                ${notifications.map(n => `
                    <div class="list-group-item ${n.read ? '' : 'notification-unread'}">
                        <div class="d-flex justify-content-between align-items-start gap-3">
                            <div>
                                <div class="d-flex align-items-center gap-2 mb-1">
                                    <strong>${escapeHtml(n.title)}</strong>
                                    ${!n.read ? '<span class="badge bg-primary">Nova</span>' : ''}
                                </div>
                                <p class="mb-1 small">${escapeHtml(n.message)}</p>
                                <small class="text-muted">${formatDate(n.createdAt)}</small>
                            </div>
                            ${!n.read ? `
                                <button class="btn btn-outline-primary btn-sm text-nowrap" onclick="markOneRead(${n.id})">
                                    Marcar lida
                                </button>
                            ` : '<span class="small text-muted">Lida</span>'}
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
        updateUnreadNotificationsBadge();
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function markOneRead(id) {
    try {
        await apiRequest(`/api/notifications/${id}/read`, { method: 'PATCH' });
        await loadNotifications();
    } catch (err) {
        showError(err.message);
    }
}

async function markAllRead() {
    try {
        await apiRequest('/api/notifications/read-all', { method: 'PATCH' });
        await loadNotifications();
    } catch (err) {
        showError(err.message);
    }
}
