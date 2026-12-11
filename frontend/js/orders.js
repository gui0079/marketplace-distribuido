document.addEventListener('DOMContentLoaded', async () => {
    if (!requireAuth()) return;
    renderNavbar('orders');
    await loadMyOrders();
});

async function loadMyOrders() {
    const container = document.getElementById('orders-list');
    try {
        const orders = await apiRequest('/api/orders/my');
        if (!orders || orders.length === 0) {
            container.innerHTML = `
                <div class="alert alert-secondary">
                    Você ainda não realizou nenhum pedido. <a href="/">Ver catálogo</a>
                </div>
            `;
            return;
        }

        container.innerHTML = orders.map(renderOrderCard).join('');
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

function renderOrderCard(order) {
    const payment = order.payment;
    const addr = order.shippingAddress;

    return `
        <div class="card shadow-sm mb-3">
            <div class="card-header bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
                <div>
                    <strong>Pedido #${order.id}</strong>
                    <span class="text-muted small ms-2">Checkout #${order.checkoutId} · ${formatDate(order.createdAt)}</span>
                </div>
                <div>${formatOrderStatus(order.status)}</div>
            </div>
            <div class="card-body">
                <div class="row g-3">
                    <div class="col-md-7">
                        <div class="small text-muted mb-2">
                            <i class="bi bi-shop me-1"></i>Loja:
                            <a href="/store?id=${order.storeId}" class="text-decoration-none fw-semibold">${escapeHtml(order.storeName)}</a>
                        </div>
                        <ul class="list-group list-group-flush border rounded mb-2">
                            ${order.items.map(item => `
                                <li class="list-group-item d-flex justify-content-between small">
                                    <span>${item.quantity}x ${escapeHtml(item.productName)} (${formatMoney(item.unitPrice)})</span>
                                    <strong>${formatMoney(item.subtotal)}</strong>
                                </li>
                            `).join('')}
                        </ul>
                        <div class="fw-bold">Total deste pedido: <span class="text-primary">${formatMoney(order.totalAmount)}</span></div>
                        ${order.failureReason ? `<div class="alert alert-danger py-2 px-3 small mt-2 mb-0">${escapeHtml(order.failureReason)}</div>` : ''}
                    </div>
                    <div class="col-md-5">
                        ${payment ? `
                            <div class="border rounded p-2 bg-light small mb-2">
                                <div class="fw-semibold mb-1">Pagamento #${payment.id} (${payment.status})</div>
                                <div>Valor pago original: <strong>${formatMoney(payment.originalAmount)}</strong></div>
                                <div>Total estornado: <strong class="${Number(payment.refundedAmount) > 0 ? 'text-danger' : ''}">${formatMoney(payment.refundedAmount)}</strong></div>
                                <div>Valor líquido: <strong class="text-success">${formatMoney(payment.netAmount)}</strong></div>
                            </div>
                        ` : ''}
                        ${addr ? `
                            <div class="small text-muted">
                                <strong>Entrega:</strong> ${escapeHtml(addr.rua)}, ${escapeHtml(addr.numero)}
                                ${addr.complemento ? '- ' + escapeHtml(addr.complemento) : ''},
                                ${escapeHtml(addr.bairro)}, ${escapeHtml(addr.cidade)}/${escapeHtml(addr.estado)} (${escapeHtml(addr.cep)})
                            </div>
                        ` : ''}
                    </div>
                </div>
            </div>
            <div class="card-footer bg-white d-flex justify-content-end gap-2">
                ${order.status === 'AGUARDANDO_PAGAMENTO' ? `
                    <a href="/checkout?checkoutId=${order.checkoutId}" class="btn btn-success btn-sm">
                        <i class="bi bi-credit-card me-1"></i>Simular Pagamento
                    </a>
                ` : ''}
                ${order.canCancel ? `
                    <button class="btn btn-outline-danger btn-sm" onclick="cancelOrder(${order.id})">
                        <i class="bi bi-x-circle me-1"></i>Cancelar Pedido
                    </button>
                ` : ''}
            </div>
        </div>
    `;
}

async function cancelOrder(orderId) {
    const confirm = await Swal.fire({
        icon: 'warning',
        title: `Cancelar Pedido #${orderId}?`,
        text: 'Se o estoque já foi descontado, ele será devolvido. Se o pagamento foi aprovado, será feito estorno simulado.',
        showCancelButton: true,
        confirmButtonText: 'Sim, cancelar',
        cancelButtonText: 'Voltar'
    });
    if (!confirm.isConfirmed) return;

    try {
        await apiRequest(`/api/orders/${orderId}/cancel`, { method: 'POST' });
        await showSuccess('Pedido cancelado com sucesso!');
        await loadMyOrders();
        updateUnreadNotificationsBadge();
    } catch (err) {
        showError(err.message);
    }
}
