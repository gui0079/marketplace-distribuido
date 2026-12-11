function saveAuth(authResponse) {
    localStorage.setItem('token', authResponse.token);
    localStorage.setItem('user', JSON.stringify(authResponse.user));
}

function getToken() {
    return localStorage.getItem('token');
}

function getUser() {
    const raw = localStorage.getItem('user');
    if (!raw) return null;
    try {
        return JSON.parse(raw);
    } catch {
        return null;
    }
}

function isLoggedIn() {
    return Boolean(getToken() && getUser());
}

function isSeller() {
    const user = getUser();
    return Boolean(user && user.role === 'VENDEDOR');
}

let currentPageAccess = 'public';

const tokenWhenPageLoaded = getToken();

function hidePageAndRedirect(url) {
    if (document.body) {
        document.body.style.display = 'none';
    }
    window.location.replace(url);
}

async function logout() {
    if (getToken()) {
        try {
            await apiRequest('/api/auth/logout', { method: 'POST' });
        } catch {
        }
    }
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    hidePageAndRedirect('/');
}

function requireAuth() {
    currentPageAccess = 'auth';
    if (!isLoggedIn()) {
        hidePageAndRedirect('/login');
        return false;
    }
    return true;
}

function requireSeller() {
    if (!requireAuth()) return false;
    currentPageAccess = 'seller';
    if (!isSeller()) {
        hidePageAndRedirect('/');
        return false;
    }
    return true;
}

function hasSessionChanged() {
    return getToken() !== tokenWhenPageLoaded;
}

function checkAuthOnPageShow(event) {
    if (currentPageAccess === 'seller') {
        if (!requireSeller()) return;
    } else if (currentPageAccess === 'auth') {
        if (!requireAuth()) return;
    }

    if (event.persisted && hasSessionChanged()) {
        if (document.body) {
            document.body.style.display = 'none';
        }
        window.location.reload();
    }
}

window.addEventListener('pageshow', checkAuthOnPageShow);

async function refreshUserProfile() {
    if (!getToken()) return null;
    try {
        const user = await apiRequest('/api/users/me');
        localStorage.setItem('user', JSON.stringify(user));
        return user;
    } catch {
        return null;
    }
}
