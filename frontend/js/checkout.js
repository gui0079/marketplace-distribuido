document.addEventListener('DOMContentLoaded', async () => {
    if (!requireAuth()) return;
    renderNavbar('cart');

    const params = new URLSearchParams(window.location.search);
    const checkoutId = params.get('checkoutId');

    if (checkoutId) {
        await loadExistingCheckout(checkoutId);
    } else {
        await loadCheckoutPreview();
    }
});

async function loadCheckoutPreview() {
    const container = document.getElementById('checkout-container');
    try {
        const [user, cart] = await Promise.all([
            refreshUserProfile(),
            apiRequest('/api/cart')
        ]);

        if (!cart.sellerGroups || cart.sellerGroups.length === 0) {
            container.innerHTML = `
                <div class="alert alert-warning">
                    Seu carrinho está vazio. <a href="/">Voltar ao catálogo</a>
                </div>
            `;
            return;
        }

        const addr = user ? user.address : null;
        const hasAddress = Boolean(addr);

        container.innerHTML = `
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="card shadow-sm mb-3">
                        <div class="card-header bg-white fw-semibold">
                            <i class="bi bi-geo-alt me-1"></i>Endereço de Entrega
                        </div>
                        <div class="card-body">
                            ${hasAddress ? `
                                <p class="mb-1">${escapeHtml(addr.rua)}, ${escapeHtml(addr.numero)} ${addr.complemento ? '- ' + escapeHtml(addr.complemento) : ''}</p>
                                <p class="mb-1">${escapeHtml(addr.bairro)} — ${escapeHtml(addr.cidade)}/${escapeHtml(addr.estado)}</p>
                                <p class="mb-0 text-muted small">CEP: ${escapeHtml(addr.cep)}</p>
                                <a href="/profile" class="small">Alterar endereço no perfil</a>
                            ` : `
                                <div class="alert alert-warning mb-0">
                                    Você ainda não cadastrou seu endereço.
                                    <a href="/profile" class="alert-link">Cadastrar endereço agora</a>.
                                </div>
                            `}
                        </div>
                    </div>

                    ${cart.issues && cart.issues.length > 0 ? `
                        <div class="alert alert-danger">
                            <strong>Não é possível concluir o checkout:</strong>
                            <ul class="mb-0 mt-1">
                                ${cart.issues.map(i => `<li>${escapeHtml(i)}</li>`).join('')}
                            </ul>
                        </div>
                    ` : ''}

                    ${cart.sellerGroups.map((group, idx) => `
                        <div class="card shadow-sm mb-3">
                            <div class="card-header bg-white d-flex justify-content-between">
                                <span><strong>Pedido ${idx + 1}:</strong> ${escapeHtml(group.storeName)}</span>
                                <strong>${formatMoney(group.subtotal)}</strong>
                            </div>
                            <ul class="list-group list-group-flush">
                                ${group.items.map(item => `
                                    <li class="list-group-item d-flex justify-content-between">
                                        <span>${item.quantity}x ${escapeHtml(item.productName)} (${formatMoney(item.currentUnitPrice)})</span>
                                        <span>${formatMoney(item.subtotal)}</span>
                                    </li>
                                `).join('')}
                            </ul>
                        </div>
                    `).join('')}
                </div>

                <div class="col-lg-4">
                    <div class="card shadow-sm">
                        <div class="card-body">
                            <h2 class="h5 mb-3">Resumo da Compra</h2>
                            <p class="small text-muted">
                                Esta compra gerará <strong>${cart.sellerGroups.length} pedido(s) independente(s)</strong> vinculados a um único pagamento.
                            </p>
                            <hr>
                            <div class="d-flex justify-content-between fs-5 fw-bold mb-3">
                                <span>Total a pagar:</span>
                                <span class="text-primary">${formatMoney(cart.totalAmount)}</span>
                            </div>
                            <button id="confirm-checkout-btn" class="btn btn-primary w-100"
                                    onclick="confirmCheckout()"
                                    ${(!hasAddress || !cart.canCheckout) ? 'disabled' : ''}>
                                Confirmar Pedido e Prosseguir ao Pagamento
                            </button>
                            <a href="/cart" class="btn btn-outline-secondary w-100 mt-2">Voltar ao Carrinho</a>
                        </div>
                    </div>
                </div>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function confirmCheckout() {
    const btn = document.getElementById('confirm-checkout-btn');
    btn.disabled = true;
    btn.textContent = 'Gerando pedidos...';

    try {
        const checkout = await apiRequest('/api/checkout', { method: 'POST' });
        window.history.replaceState({}, '', `/checkout?checkoutId=${checkout.checkoutId}`);
        renderCheckoutPayment(checkout);
    } catch (err) {
        btn.disabled = false;
        btn.textContent = 'Confirmar Pedido e Prosseguir ao Pagamento';
        showError(err.message);
    }
}

async function loadExistingCheckout(checkoutId) {
    const container = document.getElementById('checkout-container');
    try {
        const checkout = await apiRequest(`/api/checkout/${checkoutId}`);
        renderCheckoutPayment(checkout);
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

function renderCheckoutPayment(checkout) {
    const container = document.getElementById('checkout-container');
    const payment = checkout.payment;
    const isPending = payment.status === 'PENDENTE';

    container.innerHTML = `
        <div class="row g-4">
            <div class="col-lg-7">
                <div class="card shadow-sm mb-3">
                    <div class="card-header bg-white fw-semibold">
                        Checkout #${checkout.checkoutId} — Pedidos Gerados (${checkout.orders.length})
                    </div>
                    <div class="list-group list-group-flush">
                        ${checkout.orders.map(order => `
                            <div class="list-group-item">
                                <div class="d-flex justify-content-between align-items-center mb-1">
                                    <strong>Pedido #${order.id} — ${escapeHtml(order.storeName)}</strong>
                                    ${formatOrderStatus(order.status)}
                                </div>
                                <ul class="small mb-1 ps-3">
                                    ${order.items.map(i => `<li>${i.quantity}x ${escapeHtml(i.productName)} — ${formatMoney(i.subtotal)}</li>`).join('')}
                                </ul>
                                <div class="text-end fw-semibold">Total do pedido: ${formatMoney(order.totalAmount)}</div>
                            </div>
                        `).join('')}
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h2 class="h5 mb-3"><i class="bi bi-credit-card me-2"></i>Pagamento Simulado</h2>
                        <p class="mb-1"><strong>Pagamento #${payment.id}</strong></p>
                        <p class="mb-1"><strong>Valor total:</strong> <span class="fs-5 text-primary fw-bold">${formatMoney(payment.originalAmount)}</span></p>
                        <p class="mb-3"><strong>Status atual:</strong> <span class="badge bg-${payment.status === 'APROVADO' ? 'success' : payment.status === 'RECUSADO' ? 'danger' : 'warning text-dark'}">${payment.status}</span></p>

                        ${isPending ? `
                            <div class="alert alert-info small">
                                Escolha abaixo o resultado determinístico do pagamento simulado para demonstração:
                            </div>
                            <div class="d-grid gap-2">
                                <button class="btn btn-success" onclick="simulatePayment(${payment.id}, true)">
                                    <i class="bi bi-check-circle me-1"></i>Simular Pagamento APROVADO
                                </button>
                                <button class="btn btn-danger" onclick="simulatePayment(${payment.id}, false)">
                                    <i class="bi bi-x-circle me-1"></i>Simular Pagamento RECUSADO
                                </button>
                            </div>
                        ` : `
                            <div class="alert alert-${payment.status === 'APROVADO' ? 'success' : 'danger'}">
                                ${payment.status === 'APROVADO'
                                    ? 'Pagamento aprovado! Os pedidos foram enviados para processamento assíncrono.'
                                    : 'Pagamento recusado. Os pedidos foram marcados como Falhou e o estoque foi devolvido.'}
                            </div>
                            <a href="/orders" class="btn btn-primary w-100">Acompanhar Meus Pedidos</a>
                        `}
                    </div>
                </div>
            </div>
        </div>
    `;
}

async function simulatePayment(paymentId, approved) {
    try {
        const result = await apiRequest(`/api/payments/${paymentId}/simulate`, {
            method: 'POST',
            body: JSON.stringify({ approved })
        });
        await showSuccess(
            approved
                ? 'Pagamento aprovado! Seus pedidos foram encaminhados para processamento.'
                : 'Pagamento recusado. Os pedidos foram marcados como Falhou e o estoque devolvido.',
            approved ? 'Pagamento Aprovado' : 'Pagamento Recusado'
        );
        renderCheckoutPayment(result);
        updateUnreadNotificationsBadge();
    } catch (err) {
        showError(err.message);
    }
}
