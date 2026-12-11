document.addEventListener('DOMContentLoaded', () => {
    renderNavbar('login');

    if (isLoggedIn()) {
        window.location.href = '/';
        return;
    }

    const form = document.getElementById('login-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('email').value.trim();
        const password = document.getElementById('password').value;

        try {
            const response = await apiRequest('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({ email, password })
            });
            saveAuth(response);
            window.location.href = '/';
        } catch (err) {
            showError(err.message, 'Falha no login');
        }
    });
});
