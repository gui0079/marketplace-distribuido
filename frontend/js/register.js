document.addEventListener('DOMContentLoaded', () => {
    renderNavbar('register');

    if (isLoggedIn()) {
        window.location.href = '/';
        return;
    }

    const roleSelect = document.getElementById('role');
    const storeFields = document.getElementById('store-fields');
    const storeNameInput = document.getElementById('storeName');

    function toggleStoreFields() {
        const seller = roleSelect.value === 'VENDEDOR';
        storeFields.classList.toggle('d-none', !seller);
        storeNameInput.required = seller;
    }

    roleSelect.addEventListener('change', toggleStoreFields);
    toggleStoreFields();

    const form = document.getElementById('register-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const role = roleSelect.value;
        const payload = {
            name: document.getElementById('name').value.trim(),
            email: document.getElementById('email').value.trim(),
            password: document.getElementById('password').value,
            role,
            storeName: role === 'VENDEDOR' ? storeNameInput.value.trim() : null,
            storeDescription: role === 'VENDEDOR' ? document.getElementById('storeDescription').value.trim() : null
        };

        try {
            const response = await apiRequest('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            saveAuth(response);
            await showSuccess('Conta criada com sucesso!');
            window.location.href = '/profile';
        } catch (err) {
            showError(err.message, 'Erro no cadastro');
        }
    });
});
