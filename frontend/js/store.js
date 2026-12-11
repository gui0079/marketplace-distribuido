document.addEventListener('DOMContentLoaded', async () => {
    renderNavbar('catalog');

    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');
    const header = document.getElementById('store-header');
    const grid = document.getElementById('store-products');

    if (!id) {
        header.innerHTML = '<div class="card-body text-danger">Loja não informada.</div>';
        return;
    }

    try {
        const [store, productsPage] = await Promise.all([
            apiRequest(`/api/stores/${id}`),
            apiRequest(`/api/stores/${id}/products?page=0&size=24`)
        ]);

        header.innerHTML = `
            <div class="card-body">
                <h1 class="h3 mb-1"><i class="bi bi-shop me-2"></i>${escapeHtml(store.name)}</h1>
                <p class="text-muted small mb-2">Vendedor: ${escapeHtml(store.sellerName)}</p>
                <p class="mb-0">${escapeHtml(store.description || 'Sem descrição cadastrada.')}</p>
            </div>
        `;

        if (!productsPage.content || productsPage.content.length === 0) {
            grid.innerHTML = '<div class="col-12"><div class="alert alert-secondary">Esta loja ainda não possui anúncios ativos.</div></div>';
            return;
        }

        grid.innerHTML = productsPage.content.map(product => {
            const cover = product.images && product.images.length > 0 ? imageUrl(product.images[0].filePath) : imageUrl(null);
            const condLabel = product.conditionType === 'NOVO' ? 'Novo' : 'Usado';
            const badge = product.stockQuantity > 0
                ? `<span class="badge bg-success">Disponível (${product.stockQuantity})</span>`
                : `<span class="badge bg-danger">Sem estoque</span>`;

            return `
                <div class="col-sm-6 col-md-4 col-lg-3">
                    <div class="card h-100 shadow-sm">
                        <a href="/product?id=${product.id}">
                            <img src="${cover}" class="card-img-top product-card-img" alt="${escapeHtml(product.name)}">
                        </a>
                        <div class="card-body d-flex flex-column">
                            <div class="d-flex justify-content-between mb-1">
                                <span class="badge bg-light text-dark border">${condLabel}</span>
                                ${badge}
                            </div>
                            <h3 class="h6 card-title mb-2">
                                <a href="/product?id=${product.id}" class="text-decoration-none text-dark">
                                    ${escapeHtml(product.name)}
                                </a>
                            </h3>
                            <div class="mt-auto">
                                <div class="fs-5 fw-bold text-primary mb-2">${formatMoney(product.price)}</div>
                                <a href="/product?id=${product.id}" class="btn btn-outline-primary btn-sm w-100">Ver produto</a>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    } catch (err) {
        header.innerHTML = `<div class="card-body text-danger">${escapeHtml(err.message)}</div>`;
    }
});
