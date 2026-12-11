document.addEventListener('DOMContentLoaded', async () => {
    if (!requireAuth()) return;
    renderNavbar('profile');

    const user = await refreshUserProfile();
    if (!user) {
        logout();
        return;
    }

    document.getElementById('profile-name').textContent = user.name;
    document.getElementById('profile-email').textContent = user.email;
    document.getElementById('profile-role').textContent = user.role === 'VENDEDOR' ? 'Vendedor' : 'Cliente';

    if (user.address) {
        document.getElementById('cep').value = user.address.cep || '';
        document.getElementById('estado').value = user.address.estado || '';
        document.getElementById('cidade').value = user.address.cidade || '';
        document.getElementById('bairro').value = user.address.bairro || '';
        document.getElementById('rua').value = user.address.rua || '';
        document.getElementById('numero').value = user.address.numero || '';
        document.getElementById('complemento').value = user.address.complemento || '';
    }

    if (user.role === 'VENDEDOR' && user.store) {
        document.getElementById('seller-store-card').classList.remove('d-none');
        document.getElementById('store-name').value = user.store.name || '';
        document.getElementById('store-description').value = user.store.description || '';
        document.getElementById('public-store-link').href = `/store?id=${user.store.id}`;
    }

    document.getElementById('address-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            cep: document.getElementById('cep').value.trim(),
            estado: document.getElementById('estado').value.trim(),
            cidade: document.getElementById('cidade').value.trim(),
            bairro: document.getElementById('bairro').value.trim(),
            rua: document.getElementById('rua').value.trim(),
            numero: document.getElementById('numero').value.trim(),
            complemento: document.getElementById('complemento').value.trim()
        };

        try {
            await apiRequest('/api/users/me/address', {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            await refreshUserProfile();
            showSuccess('Endereço salvo com sucesso!');
        } catch (err) {
            showError(err.message);
        }
    });

    const storeForm = document.getElementById('store-form');
    if (storeForm) {
        storeForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                name: document.getElementById('store-name').value.trim(),
                description: document.getElementById('store-description').value.trim()
            };

            try {
                await apiRequest('/api/stores/me', {
                    method: 'PUT',
                    body: JSON.stringify(payload)
                });
                await refreshUserProfile();
                showSuccess('Dados da loja atualizados com sucesso!');
            } catch (err) {
                showError(err.message);
            }
        });
    }
});
