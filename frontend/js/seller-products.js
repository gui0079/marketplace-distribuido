let productModal = null;
let myProducts = [];

document.addEventListener('DOMContentLoaded', async () => {
    if (!requireSeller()) return;
    renderNavbar('seller-products');

    productModal = new bootstrap.Modal(document.getElementById('productModal'));
    await loadCategoriesSelect();
    await loadMyProducts();

    document.getElementById('product-form').addEventListener('submit', handleSaveProduct);
});

async function loadCategoriesSelect() {
    const select = document.getElementById('prod-category');
    const categories = await apiRequest('/api/categories');
    select.innerHTML = categories.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('');
}

async function loadMyProducts() {
    const container = document.getElementById('seller-products-list');
    try {
        myProducts = await apiRequest('/api/seller/products');
        if (myProducts.length === 0) {
            container.innerHTML = '<div class="alert alert-secondary">Você ainda não cadastrou nenhum anúncio.</div>';
            return;
        }

        container.innerHTML = `
            <div class="table-responsive bg-white rounded shadow-sm">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Produto</th>
                            <th>Categoria</th>
                            <th>Preço</th>
                            <th>Estoque</th>
                            <th>Status</th>
                            <th class="text-end">Ações</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${myProducts.map(renderSellerRow).join('')}
                    </tbody>
                </table>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

function renderSellerRow(p) {
    const cover = p.images && p.images.length > 0 ? imageUrl(p.images[0].filePath) : imageUrl(null);
    const statusBadge = p.status === 'ATIVO'
        ? '<span class="badge bg-success">Ativo</span>'
        : '<span class="badge bg-secondary">Inativo</span>';
    const stockBadge = p.stockQuantity === 0
        ? '<span class="badge bg-danger ms-1">Zerado</span>'
        : '';

    return `
        <tr>
            <td>
                <div class="d-flex align-items-center gap-2">
                    <img src="${cover}" class="cart-thumb" alt="${escapeHtml(p.name)}">
                    <div>
                        <div class="fw-semibold">${escapeHtml(p.name)}</div>
                        <div class="small text-muted">${p.conditionType === 'NOVO' ? 'Novo' : 'Usado'} · ${p.images.length}/4 fotos</div>
                    </div>
                </div>
            </td>
            <td>${escapeHtml(p.categoryName)}</td>
            <td class="fw-semibold">${formatMoney(p.price)}</td>
            <td>
                <div class="input-group input-group-sm" style="width: 130px;">
                    <input type="number" min="0" class="form-control" id="stock-input-${p.id}" value="${p.stockQuantity}">
                    <button class="btn btn-outline-secondary" title="Salvar estoque" onclick="saveQuickStock(${p.id})">
                        <i class="bi bi-check"></i>
                    </button>
                </div>
                ${stockBadge}
            </td>
            <td>${statusBadge}</td>
            <td class="text-end">
                <button class="btn btn-outline-primary btn-sm me-1" onclick="openEditModal(${p.id})">
                    <i class="bi bi-pencil"></i> Editar
                </button>
                <button class="btn btn-outline-${p.status === 'ATIVO' ? 'warning' : 'success'} btn-sm"
                        onclick="toggleStatus(${p.id}, '${p.status === 'ATIVO' ? 'INATIVO' : 'ATIVO'}')">
                    ${p.status === 'ATIVO' ? 'Desativar' : 'Ativar'}
                </button>
            </td>
        </tr>
    `;
}

function openCreateModal() {
    document.getElementById('productModalTitle').textContent = 'Novo Anúncio';
    document.getElementById('prod-id').value = '';
    document.getElementById('product-form').reset();
    document.getElementById('existing-images-container').innerHTML = '';
    productModal.show();
}

function openEditModal(productId) {
    const product = myProducts.find(p => p.id === productId);
    if (!product) return;

    document.getElementById('productModalTitle').textContent = 'Editar Anúncio';
    document.getElementById('prod-id').value = product.id;
    document.getElementById('prod-name').value = product.name;
    document.getElementById('prod-category').value = product.categoryId;
    document.getElementById('prod-price').value = product.price;
    document.getElementById('prod-stock').value = product.stockQuantity;
    document.getElementById('prod-condition').value = product.conditionType;
    document.getElementById('prod-description').value = product.description;
    document.getElementById('prod-images').value = '';

    renderExistingImages(product);
    productModal.show();
}

function renderExistingImages(product) {
    const container = document.getElementById('existing-images-container');
    if (!product.images || product.images.length === 0) {
        container.innerHTML = '';
        return;
    }

    container.innerHTML = `
        <label class="form-label">Imagens atuais (${product.images.length}/4)</label>
        <div class="d-flex gap-3 flex-wrap">
            ${product.images.map(img => `
                <div class="text-center border rounded p-2">
                    <img src="${imageUrl(img.filePath)}" class="cart-thumb d-block mb-1" alt="Imagem">
                    <button type="button" class="btn btn-outline-danger btn-sm py-0 px-2"
                            onclick="removeProductImage(${product.id}, ${img.id})">
                        Remover
                    </button>
                </div>
            `).join('')}
        </div>
    `;
}

async function handleSaveProduct(e) {
    e.preventDefault();
    const id = document.getElementById('prod-id').value;
    const payload = {
        name: document.getElementById('prod-name').value.trim(),
        categoryId: Number(document.getElementById('prod-category').value),
        price: Number(document.getElementById('prod-price').value),
        stockQuantity: Number(document.getElementById('prod-stock').value),
        conditionType: document.getElementById('prod-condition').value,
        description: document.getElementById('prod-description').value.trim()
    };

    const fileInput = document.getElementById('prod-images');
    const files = Array.from(fileInput.files || []);

    try {
        let saved;
        if (id) {
            saved = await apiRequest(`/api/seller/products/${id}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
        } else {
            saved = await apiRequest('/api/seller/products', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
        }

        if (files.length > 0) {
            const formData = new FormData();
            files.forEach(file => formData.append('files', file));
            await apiRequest(`/api/seller/products/${saved.id}/images`, {
                method: 'POST',
                body: formData
            });
        }

        productModal.hide();
        await loadMyProducts();
        showSuccess('Anúncio salvo com sucesso!');
    } catch (err) {
        showError(err.message);
    }
}

async function removeProductImage(productId, imageId) {
    try {
        const updated = await apiRequest(`/api/seller/products/${productId}/images/${imageId}`, {
            method: 'DELETE'
        });
        await loadMyProducts();
        renderExistingImages(updated);
    } catch (err) {
        showError(err.message);
    }
}

async function toggleStatus(productId, newStatus) {
    try {
        await apiRequest(`/api/seller/products/${productId}/status`, {
            method: 'PATCH',
            body: JSON.stringify({ status: newStatus })
        });
        await loadMyProducts();
    } catch (err) {
        showError(err.message);
    }
}

async function saveQuickStock(productId) {
    const qty = Number(document.getElementById(`stock-input-${productId}`).value);
    try {
        await apiRequest(`/api/seller/products/${productId}/stock`, {
            method: 'PATCH',
            body: JSON.stringify({ stockQuantity: qty })
        });
        await loadMyProducts();
        showSuccess('Estoque atualizado!');
    } catch (err) {
        showError(err.message);
    }
}
