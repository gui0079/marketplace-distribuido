document.addEventListener('DOMContentLoaded', async () => {
    if (!requireAuth()) return;
    renderNavbar('cart');
    await loadCart();
});

async function loadCart() {
    const content = document.getElementById('cart-content');
    const issuesEl = document.getElementById('cart-issues');

    try {
        const cart = await apiRequest('/api/cart');

        if (cart.issues && cart.issues.length > 0) {
            issuesEl.innerHTML = `
                <div class="alert alert-danger">
                    <strong>Atenção! Corrija os itens abaixo antes de finalizar o checkout:</strong>
                    <ul class="mb-0 mt-1">
                        ${cart.issues.map(i => `<li>${escapeHtml(i)}</li>`).join('')}
                    </ul>
                </div>
            `;
        } else {
            issuesEl.innerHTML = '';
        }

        if (!cart.sellerGroups || cart.sellerGroups.length === 0) {
            content.innerHTML = `
                <div class="card shadow-sm">
                    <div class="card-body text-center py-5">
                        <p class="text-muted mb-3">Seu carrinho está vazio.</p>
                        <a href="/" class="btn btn-primary">Explorar catálogo</a>
                    </div>
                </div>
            `;
            return;
        }

        const groupsHtml = cart.sellerGroups.map(group => `
            <div class="card shadow-sm mb-3">
                <div class="card-header bg-white d-flex justify-content-between align-items-center">
                    <div>
                        <i class="bi bi-shop me-1"></i>
                        <a href="/store?id=${group.storeId}" class="fw-semibold text-decoration-none">
                            ${escapeHtml(group.storeName)}
                        </a>
                    </div>
                    <span class="small text-muted">Subtotal da loja: <strong>${formatMoney(group.subtotal)}</strong></span>
                </div>
                <div class="list-group list-group-flush">
                    ${group.items.map(item => `
                        <div class="list-group-item">
                            <div class="row align-items-center g-2">
                                <div class="col-md-5 d-flex align-items-center gap-3">
                                    <img src="${imageUrl(item.imagePath)}" class="cart-thumb" alt="${escapeHtml(item.productName)}">
                                    <div>
                                        <a href="/product?id=${item.productId}" class="fw-semibold text-decoration-none text-dark">
                                            ${escapeHtml(item.productName)}
                                        </a>
                                        <div class="small text-muted">Preço atual: ${formatMoney(item.currentUnitPrice)}</div>
                                        ${item.issueMessage ? `<div class="small text-danger fw-semibold">${escapeHtml(item.issueMessage)}</div>` : ''}
                                    </div>
                                </div>
                                <div class="col-6 col-md-3">
                                    <div class="input-group input-group-sm" style="max-width: 150px;">
                                        <button class="btn btn-outline-secondary" onclick="changeQty(${item.id}, ${item.quantity - 1})" ${item.quantity <= 1 ? 'disabled' : ''}>-</button>
                                        <input type="number" class="form-control text-center" value="${item.quantity}" min="1"
                                               onchange="changeQty(${item.id}, Number(this.value))">
                                        <button class="btn btn-outline-secondary" onclick="changeQty(${item.id}, ${item.quantity + 1})">+</button>
                                    </div>
                                    <div class="small text-muted mt-1">Estoque: ${item.availableStock}</div>
                                </div>
                                <div class="col-4 col-md-2 fw-bold text-md-end">
                                    ${formatMoney(item.subtotal)}
                                </div>
                                <div class="col-2 col-md-2 text-end">
                                    <button class="btn btn-outline-danger btn-sm" title="Remover" onclick="removeItem(${item.id})">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        `).join('');

        content.innerHTML = `
            <div class="row g-4">
                <div class="col-lg-8">
                    ${groupsHtml}
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm">
                        <div class="card-body">
                            <h2 class="h5 mb-3">Resumo do Carrinho</h2>
                            <div class="d-flex justify-content-between mb-2">
                                <span>Lojas (pedidos independentes):</span>
                                <strong>${cart.sellerGroups.length}</strong>
                            </div>
                            <div class="d-flex justify-content-between mb-2">
                                <span>Total de itens:</span>
                                <strong>${cart.totalItems}</strong>
                            </div>
                            <hr>
                            <div class="d-flex justify-content-between fs-5 fw-bold mb-3">
                                <span>Total:</span>
                                <span class="text-primary">${formatMoney(cart.totalAmount)}</span>
                            </div>
                            <a href="/checkout" class="btn btn-primary w-100 ${cart.canCheckout ? '' : 'disabled'}">
                                Ir para o Checkout
                            </a>
                            ${!cart.canCheckout ? '<div class="small text-danger mt-2 text-center">Resolva os avisos acima para prosseguir.</div>' : ''}
                        </div>
                    </div>
                </div>
            </div>
        `;
    } catch (err) {
        content.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function changeQty(itemId, newQty) {
    if (!newQty || newQty < 1) return;
    try {
        await apiRequest(`/api/cart/items/${itemId}`, {
            method: 'PUT',
            body: JSON.stringify({ quantity: newQty })
        });
        await loadCart();
    } catch (err) {
        await showError(err.message);
        await loadCart();
    }
}

async function removeItem(itemId) {
    try {
        await apiRequest(`/api/cart/items/${itemId}`, { method: 'DELETE' });
        await loadCart();
    } catch (err) {
        showError(err.message);
    }
}
