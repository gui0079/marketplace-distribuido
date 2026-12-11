const API_BASE_URL = 'http://localhost:8080';

async function apiRequest(path, options = {}) {
    const token = localStorage.getItem('token');
    const headers = new Headers(options.headers || {});

    if (token && !headers.has('Authorization')) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    const isFormData = options.body instanceof FormData;
    if (!isFormData && options.body && !headers.has('Content-Type')) {
        headers.set('Content-Type', 'application/json');
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        headers
    });

    if (response.status === 204) {
        return null;
    }

    const text = await response.text();
    let data = null;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = { error: text };
    }

    if (!response.ok) {
        if (response.status === 401 && token && !path.startsWith('/api/auth/')) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
        }
        let message = (data && data.error) ? data.error : `Erro HTTP ${response.status}`;
        if (data && data.fields) {
            const details = Object.values(data.fields).join(' ');
            if (details) {
                message = `${message} ${details}`;
            }
        }
        const error = new Error(message);
        error.status = response.status;
        error.data = data;
        throw error;
    }

    return data;
}

function imageUrl(path) {
    if (!path) {
        return 'https://placehold.co/400x300?text=Sem+Imagem';
    }
    if (path.startsWith('http://') || path.startsWith('https://')) {
        return path;
    }
    return `${API_BASE_URL}${path.startsWith('/') ? '' : '/'}${path}`;
}

function formatMoney(value) {
    const num = Number(value || 0);
    return num.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function formatDate(isoString) {
    if (!isoString) return '-';
    // Backend e banco armazenam em UTC; adiciona 'Z' se vier sem sufixo de fuso
    const hasTimezone = /(Z|[+-]\d{2}:\d{2})$/.test(isoString);
    const normalized = hasTimezone ? isoString : `${isoString}Z`;
    const date = new Date(normalized);
    if (Number.isNaN(date.getTime())) return isoString;

    const userTimeZone = Intl.DateTimeFormat().resolvedOptions().timeZone;
    return date.toLocaleString('pt-BR', {
        timeZone: userTimeZone,
        dateStyle: 'short',
        timeStyle: 'medium'
    });
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

function showSuccess(message, title = 'Sucesso') {
    return Swal.fire({
        icon: 'success',
        title,
        text: message,
        confirmButtonText: 'OK'
    });
}

function showError(message, title = 'Atenção') {
    return Swal.fire({
        icon: 'error',
        title,
        text: message,
        confirmButtonText: 'OK'
    });
}

function formatOrderStatus(status) {
    const map = {
        AGUARDANDO_PAGAMENTO: { label: 'Aguardando pagamento', badge: 'bg-warning text-dark' },
        AGUARDANDO_PROCESSAMENTO: { label: 'Aguardando processamento', badge: 'bg-info text-dark' },
        CONFIRMADO: { label: 'Confirmado', badge: 'bg-primary' },
        EM_PREPARACAO: { label: 'Em preparação', badge: 'bg-primary' },
        ENVIADO: { label: 'Enviado', badge: 'bg-info text-dark' },
        ENTREGUE: { label: 'Entregue', badge: 'bg-success' },
        FALHOU: { label: 'Falhou', badge: 'bg-danger' },
        CANCELADO: { label: 'Cancelado', badge: 'bg-secondary' }
    };
    const info = map[status] || { label: status, badge: 'bg-secondary' };
    return `<span class="badge ${info.badge}">${info.label}</span>`;
}
