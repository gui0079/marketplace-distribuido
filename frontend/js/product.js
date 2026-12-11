let currentProduct = null;

document.addEventListener('DOMContentLoaded', async () => {
    renderNavbar('catalog');

    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');
    const container = document.getElementById('product-container');

    if (!id) {
        container.innerHTML = '<div class="alert alert-warning">Produto não informado.</div>';
        return;
    }

    try {
        currentProduct = await apiRequest(`/api/products/${id}`);
        renderProduct(currentProduct);
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
});

function renderProduct(product) {
    const container = document.getElementById('product-container');
    const images = product.images && product.images.length > 0
        ? product.images.map(img => imageUrl(img.filePath))
        : [imageUrl(null)];

    const condLabel = product.conditionType === 'NOVO' ? 'Novo' : 'Usado';
    const inStock = product.stockQuantity > 0;

    container.innerHTML = `
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <div class="row g-4">
                    <div class="col-md-6">
                        <img id="main-product-image" src="${images[0]}" class="product-main-img mb-3" alt="${escapeHtml(product.name)}">
                        ${images.length > 1 ? `
                            <div class="d-flex gap-2 flex-wrap">
                                ${images.map((src, idx) => `
                                    <img src="${src}" class="product-thumb ${idx === 0 ? 'active' : ''}"
                                         onclick="selectThumb(this, '${src}')" alt="Miniatura ${idx + 1}">
                                `).join('')}
                            </div>
                        ` : ''}
                    </div>
                    <div class="col-md-6">
                        <div class="mb-2">
                            <span class="badge bg-secondary me-1">${escapeHtml(product.categoryName)}</span>
                            <span class="badge bg-light text-dark border">${condLabel}</span>
                        </div>
                        <h1 class="h3 mb-2">${escapeHtml(product.name)}</h1>
                        <div class="fs-2 fw-bold text-primary mb-3">${formatMoney(product.price)}</div>

                        <div class="mb-3">
                            ${inStock
                                ? `<span class="badge bg-success fs-6">Em estoque: ${product.stockQuantity} unidade(s)</span>`
                                : `<span class="badge bg-danger fs-6">Sem estoque</span>`
                            }
                        </div>

                        <div class="border rounded p-3 bg-light mb-3">
                            <div class="small text-muted">Vendido por:</div>
                            <a href="/store?id=${product.storeId}" class="fw-semibold text-decoration-none">
                                <i class="bi bi-shop me-1"></i>${escapeHtml(product.storeName)}
                            </a>
                            ${product.storeDescription ? `<div class="small text-muted mt-1">${escapeHtml(product.storeDescription)}</div>` : ''}
                        </div>

                        ${inStock ? `
                            <div class="row g-2 align-items-center mb-3">
                                <div class="col-4">
                                    <label for="buy-qty" class="form-label small mb-1">Quantidade</label>
                                    <input type="number" id="buy-qty" class="form-control" value="1" min="1" max="${product.stockQuantity}">
                                </div>
                                <div class="col-8 align-self-end">
                                    <button id="add-to-cart-btn" class="btn btn-primary w-100" onclick="addToCart()">
                                        <i class="bi bi-cart-plus me-1"></i>Adicionar ao carrinho
                                    </button>
                                </div>
                            </div>
                        ` : `
                            <div class="alert alert-warning mb-3">
                                Este produto está sem estoque no momento e não pode ser comprado.
                            </div>
                        `}

                        <hr>
                        <h2 class="h6">Descrição</h2>
                        <p class="mb-0" style="white-space: pre-line;">${escapeHtml(product.description)}</p>
                    </div>
                </div>
            </div>
        </div>
    `;
}

function selectThumb(el, src) {
    document.getElementById('main-product-image').src = src;
    document.querySelectorAll('.product-thumb').forEach(img => img.classList.remove('active'));
    el.classList.add('active');
}

async function addToCart() {
    if (!isLoggedIn()) {
        const res = await Swal.fire({
            icon: 'info',
            title: 'Entre na sua conta',
            text: 'É necessário estar autenticado para usar o carrinho.',
            showCancelButton: true,
            confirmButtonText: 'Ir para Login',
            cancelButtonText: 'Cancelar'
        });
        if (res.isConfirmed) {
            window.location.href = '/login';
        }
        return;
    }

    const quantity = parseInt(document.getElementById('buy-qty').value, 10) || 1;
    try {
        await apiRequest('/api/cart/items', {
            method: 'POST',
            body: JSON.stringify({
                productId: currentProduct.id,
                quantity
            })
        });
        const result = await Swal.fire({
            icon: 'success',
            title: 'Adicionado ao carrinho!',
            text: `${currentProduct.name} foi adicionado ao seu carrinho.`,
            showCancelButton: true,
            confirmButtonText: 'Ir para o carrinho',
            cancelButtonText: 'Continuar comprando'
        });
        if (result.isConfirmed) {
            window.location.href = '/cart';
        }
    } catch (err) {
        showError(err.message);
    }
}
