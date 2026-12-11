document.addEventListener('DOMContentLoaded', async () => {
    if (!requireSeller()) return;
    renderNavbar('seller-orders');
    await loadSellerOrders();
});

async function loadSellerOrders() {
    const container = document.getElementById('seller-orders-list');
    try {
        const orders = await apiRequest('/api/seller/orders');
        if (!orders || orders.length === 0) {
            container.innerHTML = '<div class="alert alert-secondary">Sua loja ainda não recebeu nenhum pedido.</div>';
            return;
        }
        container.innerHTML = orders.map(renderSellerOrderCard).join('');
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

function getNextStatusAction(status) {
    const transitions = {
        CONFIRMADO: { next: 'EM_PREPARACAO', label: 'Iniciar Preparação', btn: 'btn-primary' },
        EM_PREPARACAO: { next: 'ENVIADO', label: 'Marcar como Enviado', btn: 'btn-info' },
        ENVIADO: { next: 'ENTREGUE', label: 'Marcar como Entregue', btn: 'btn-success' }
    };
    return transitions[status] || null;
}

function renderSellerOrderCard(order) {
    const nextAction = getNextStatusAction(order.status);
    const addr = order.shippingAddress;

    return `
        <div class="card shadow-sm mb-3">
            <div class="card-header bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
                <div>
                    <strong>Pedido #${order.id}</strong>
                    <span class="text-muted small ms-2">Cliente: ${escapeHtml(order.buyerName)} · ${formatDate(order.createdAt)}</span>
                </div>
                <div>${formatOrderStatus(order.status)}</div>
            </div>
            <div class="card-body">
                <ul class="list-group list-group-flush border rounded mb-2">
                    ${order.items.map(item => `
                        <li class="list-group-item d-flex justify-content-between small">
                            <span>${item.quantity}x ${escapeHtml(item.productName)} (${formatMoney(item.unitPrice)})</span>
                            <strong>${formatMoney(item.subtotal)}</strong>
                        </li>
                    `).join('')}
                </ul>
                <div class="d-flex flex-wrap justify-content-between align-items-center">
                    <div class="small text-muted">
                        ${addr ? `<strong>Entrega:</strong> ${escapeHtml(addr.rua)}, ${escapeHtml(addr.numero)}, ${escapeHtml(addr.bairro)} — ${escapeHtml(addr.cidade)}/${escapeHtml(addr.estado)} (${escapeHtml(addr.cep)})` : ''}
                    </div>
                    <div class="fs-5 fw-bold text-primary">${formatMoney(order.totalAmount)}</div>
                </div>
            </div>
            <div class="card-footer bg-white d-flex justify-content-end gap-2">
                ${nextAction ? `
                    <button class="btn ${nextAction.btn} btn-sm" onclick="advanceStatus(${order.id}, '${nextAction.next}')">
                        ${nextAction.label}
                    </button>
                ` : ''}
                ${order.canCancel ? `
                    <button class="btn btn-outline-danger btn-sm" onclick="cancelSellerOrder(${order.id})">
                        Cancelar Pedido
                    </button>
                ` : ''}
            </div>
        </div>
    `;
}

async function advanceStatus(orderId, nextStatus) {
    try {
        await apiRequest(`/api/seller/orders/${orderId}/status`, {
            method: 'PATCH',
            body: JSON.stringify({ status: nextStatus })
        });
        await loadSellerOrders();
        showSuccess('Status do pedido atualizado!');
    } catch (err) {
        showError(err.message);
    }
}

async function cancelSellerOrder(orderId) {
    const confirm = await Swal.fire({
        icon: 'warning',
        title: `Cancelar Pedido #${orderId}?`,
        text: 'O cliente será notificado, o estoque será devolvido e o pagamento aprovado será estornado simuladamente.',
        showCancelButton: true,
        confirmButtonText: 'Sim, cancelar',
        cancelButtonText: 'Voltar'
    });
    if (!confirm.isConfirmed) return;

    try {
        await apiRequest(`/api/orders/${orderId}/cancel`, { method: 'POST' });
        await showSuccess('Pedido cancelado com sucesso!');
        await loadSellerOrders();
        updateUnreadNotificationsBadge();
    } catch (err) {
        showError(err.message);
    }
}
