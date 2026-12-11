let currentPage = 0;
const pageSize = 8;

document.addEventListener('DOMContentLoaded', async () => {
    renderNavbar('catalog');
    await loadCategories();
    await loadProducts(0);

    document.getElementById('filter-form').addEventListener('submit', (e) => {
        e.preventDefault();
        loadProducts(0);
    });

    document.getElementById('category-select').addEventListener('change', () => loadProducts(0));
    document.getElementById('sort-select').addEventListener('change', () => loadProducts(0));
});

async function loadCategories() {
    const select = document.getElementById('category-select');
    try {
        const categories = await apiRequest('/api/categories');
        categories.forEach(cat => {
            const option = document.createElement('option');
            option.value = cat.id;
            option.textContent = cat.name;
            select.appendChild(option);
        });
    } catch (err) {
        console.error(err);
    }
}

async function loadProducts(page = 0) {
    currentPage = page;
    const search = document.getElementById('search-input').value.trim();
    const categoryId = document.getElementById('category-select').value;
    const sort = document.getElementById('sort-select').value;

    const params = new URLSearchParams({
        page: String(page),
        size: String(pageSize),
        sort
    });
    if (search) params.set('search', search);
    if (categoryId) params.set('categoryId', categoryId);

    const grid = document.getElementById('products-grid');
    grid.innerHTML = '<div class="col-12 text-center py-4 text-muted">Carregando produtos...</div>';

    try {
        const data = await apiRequest(`/api/products?${params.toString()}`);
        document.getElementById('results-count').textContent =
            `${data.totalElements} produto(s) encontrado(s)`;

        if (!data.content || data.content.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="alert alert-secondary text-center">
                        Nenhum produto encontrado com os filtros informados.
                    </div>
                </div>
            `;
            document.getElementById('pagination').innerHTML = '';
            return;
        }

        grid.innerHTML = data.content.map(renderProductCard).join('');
        renderPagination(data);
    } catch (err) {
        grid.innerHTML = `<div class="col-12"><div class="alert alert-danger">${escapeHtml(err.message)}</div></div>`;
    }
}

function renderProductCard(product) {
    const cover = product.images && product.images.length > 0 ? imageUrl(product.images[0].filePath) : imageUrl(null);
    const condLabel = product.conditionType === 'NOVO' ? 'Novo' : 'Usado';
    const availabilityBadge = product.stockQuantity > 0
        ? `<span class="badge bg-success">Disponível (${product.stockQuantity})</span>`
        : `<span class="badge bg-danger">Sem estoque</span>`;

    return `
        <div class="col-sm-6 col-md-4 col-lg-3">
            <div class="card h-100 shadow-sm">
                <a href="/product?id=${product.id}">
                    <img src="${cover}" class="card-img-top product-card-img" alt="${escapeHtml(product.name)}">
                </a>
                <div class="card-body d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-center mb-1">
                        <span class="badge bg-light text-dark border">${condLabel}</span>
                        ${availabilityBadge}
                    </div>
                    <h2 class="h6 card-title mb-1">
                        <a href="/product?id=${product.id}" class="text-decoration-none text-dark">
                            ${escapeHtml(product.name)}
                        </a>
                    </h2>
                    <p class="small text-muted mb-2">
                        <i class="bi bi-shop me-1"></i>
                        <a href="/store?id=${product.storeId}" class="text-muted text-decoration-none">
                            ${escapeHtml(product.storeName)}
                        </a>
                    </p>
                    <div class="mt-auto">
                        <div class="fs-5 fw-bold text-primary mb-2">${formatMoney(product.price)}</div>
                        <a href="/product?id=${product.id}" class="btn btn-outline-primary btn-sm w-100">
                            Ver detalhes
                        </a>
                    </div>
                </div>
            </div>
        </div>
    `;
}

function renderPagination(pageData) {
    const ul = document.getElementById('pagination');
    if (pageData.totalPages <= 1) {
        ul.innerHTML = '';
        return;
    }

    let html = `
        <li class="page-item ${pageData.first ? 'disabled' : ''}">
            <button class="page-link" onclick="loadProducts(${pageData.page - 1})">Anterior</button>
        </li>
    `;

    for (let i = 0; i < pageData.totalPages; i++) {
        html += `
            <li class="page-item ${i === pageData.page ? 'active' : ''}">
                <button class="page-link" onclick="loadProducts(${i})">${i + 1}</button>
            </li>
        `;
    }

    html += `
        <li class="page-item ${pageData.last ? 'disabled' : ''}">
            <button class="page-link" onclick="loadProducts(${pageData.page + 1})">Próxima</button>
        </li>
    `;

    ul.innerHTML = html;
}
