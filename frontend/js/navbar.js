async function renderNavbar(activePage = '') {
    const container = document.getElementById('navbar-container');
    if (!container) return;

    const user = getUser();
    const logged = isLoggedIn();
    const seller = isSeller();

    const active = (page) => activePage === page ? 'active fw-semibold' : '';

    container.innerHTML = `
        <nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
            <div class="container">
                <a class="navbar-brand" href="/">
                    <i class="bi bi-shop me-2"></i>Marketplace
                </a>
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNavbar">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="collapse navbar-collapse" id="mainNavbar">
                    <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                        <li class="nav-item">
                            <a class="nav-link ${active('catalog')}" href="/">
                                <i class="bi bi-grid me-1"></i>Catálogo
                            </a>
                        </li>
                        ${logged ? `
                        <li class="nav-item">
                            <a class="nav-link ${active('cart')}" href="/cart">
                                <i class="bi bi-cart3 me-1"></i>Carrinho
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${active('orders')}" href="/orders">
                                <i class="bi bi-bag-check me-1"></i>Meus Pedidos
                            </a>
                        </li>
                        ` : ''}
                        ${seller ? `
                        <li class="nav-item">
                            <a class="nav-link ${active('seller-products')}" href="/seller-products">
                                <i class="bi bi-box-seam me-1"></i>Meus Anúncios
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${active('seller-orders')}" href="/seller-orders">
                                <i class="bi bi-receipt me-1"></i>Vendas
                            </a>
                        </li>
                        ` : ''}
                    </ul>

                    <ul class="navbar-nav ms-auto align-items-lg-center">
                        ${logged ? `
                        <li class="nav-item me-2">
                            <a class="nav-link position-relative ${active('notifications')}" href="/notifications" title="Notificações">
                                <i class="bi bi-bell fs-5"></i>
                                <span id="nav-unread-badge" class="badge rounded-pill bg-danger d-none">0</span>
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${active('profile')}" href="/profile">
                                <i class="bi bi-person-circle me-1"></i>${escapeHtml(user.name)}
                                <span class="badge bg-secondary ms-1">${user.role === 'VENDEDOR' ? 'Vendedor' : 'Cliente'}</span>
                            </a>
                        </li>
                        <li class="nav-item ms-lg-2">
                            <button class="btn btn-outline-light btn-sm" onclick="logout()">
                                <i class="bi bi-box-arrow-right me-1"></i>Sair
                            </button>
                        </li>
                        ` : `
                        <li class="nav-item">
                            <a class="nav-link ${active('login')}" href="/login">Entrar</a>
                        </li>
                        <li class="nav-item ms-lg-2">
                            <a class="btn btn-primary btn-sm" href="/register">Cadastrar</a>
                        </li>
                        `}
                    </ul>
                </div>
            </div>
        </nav>
    `;

    if (logged) {
        updateUnreadNotificationsBadge();
    }
}

async function updateUnreadNotificationsBadge() {
    const badge = document.getElementById('nav-unread-badge');
    if (!badge || !isLoggedIn()) return;
    try {
        const res = await apiRequest('/api/notifications/unread-count');
        const count = res && typeof res.unreadCount === 'number' ? res.unreadCount : 0;
        if (count > 0) {
            badge.textContent = count > 99 ? '99+' : String(count);
            badge.classList.remove('d-none');
        } else {
            badge.classList.add('d-none');
        }
    } catch {
        // Endpoint de notificações será ativado na Fase 8
    }
}
