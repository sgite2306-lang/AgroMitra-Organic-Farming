// Centralized API client for AgroMitra REST endpoints (with automatic CSRF header support)

export class ApiError extends Error {
    constructor(message, status, fieldErrors = {}) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

export function buildQuery(params = {}) {
    const search = new URLSearchParams();
    Object.entries(params).forEach(([key, value]) => {
        if (value !== undefined && value !== null && String(value).trim() !== '') {
            search.set(key, String(value).trim());
        }
    });
    const qs = search.toString();
    return qs ? `?${qs}` : '';
}

function getCookie(name) {
    const prefix = `${name}=`;
    const match = document.cookie.split('; ').find(row => row.startsWith(prefix));
    return match ? decodeURIComponent(match.substring(prefix.length)) : null;
}

async function ensureCsrfToken() {
    let token = getCookie('XSRF-TOKEN');
    if (!token) {
        await fetch('/api/auth/csrf', { credentials: 'same-origin' });
        token = getCookie('XSRF-TOKEN');
    }
    return token;
}

export async function apiRequest(path, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const isMutating = !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method);

    const headers = {
        Accept: 'application/json',
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(options.headers || {})
    };

    if (isMutating) {
        const csrfToken = await ensureCsrfToken();
        if (csrfToken) {
            headers['X-XSRF-TOKEN'] = csrfToken;
        }
    }

    const response = await fetch(path, {
        credentials: 'same-origin',
        ...options,
        method,
        headers,
        body: options.body ? JSON.stringify(options.body) : undefined
    });

    if (response.status === 204) {
        return null;
    }

    const isJson = response.headers.get('content-type')?.includes('application/json');
    const data = isJson ? await response.json() : null;

    if (!response.ok) {
        const message = data?.message || `Request failed with status ${response.status}`;
        const fieldErrors = data?.fieldErrors || {};
        throw new ApiError(message, response.status, fieldErrors);
    }

    return data;
}

export const api = {
    getStats: () => apiRequest('/api/dashboard/stats'),
    searchAll: (q, type = 'all') => apiRequest(`/api/search${buildQuery({ q, type })}`),

    // Fertilizers
    getFertilizers: (params) => apiRequest(`/api/fertilizers${buildQuery(params)}`),
    getFertilizer: (id) => apiRequest(`/api/fertilizers/${id}`),
    createFertilizer: (body) => apiRequest('/api/fertilizers', { method: 'POST', body }),
    updateFertilizer: (id, body) => apiRequest(`/api/fertilizers/${id}`, { method: 'PUT', body }),
    deleteFertilizer: (id) => apiRequest(`/api/fertilizers/${id}`, { method: 'DELETE' }),

    // Pest Controls
    getPestControls: (params) => apiRequest(`/api/pest-controls${buildQuery(params)}`),
    getPestControl: (id) => apiRequest(`/api/pest-controls/${id}`),
    createPestControl: (body) => apiRequest('/api/pest-controls', { method: 'POST', body }),
    updatePestControl: (id, body) => apiRequest(`/api/pest-controls/${id}`, { method: 'PUT', body }),
    deletePestControl: (id) => apiRequest(`/api/pest-controls/${id}`, { method: 'DELETE' }),

    // Techniques
    getTechniques: (params) => apiRequest(`/api/techniques${buildQuery(params)}`),
    getTechnique: (id) => apiRequest(`/api/techniques/${id}`),
    createTechnique: (body) => apiRequest('/api/techniques', { method: 'POST', body }),
    updateTechnique: (id, body) => apiRequest(`/api/techniques/${id}`, { method: 'PUT', body }),
    deleteTechnique: (id) => apiRequest(`/api/techniques/${id}`, { method: 'DELETE' }),

    // Crops
    getCrops: (params) => apiRequest(`/api/crops${buildQuery(params)}`),
    getCrop: (id) => apiRequest(`/api/crops/${id}`),
    createCrop: (body) => apiRequest('/api/crops', { method: 'POST', body }),
    updateCrop: (id, body) => apiRequest(`/api/crops/${id}`, { method: 'PUT', body }),
    deleteCrop: (id) => apiRequest(`/api/crops/${id}`, { method: 'DELETE' }),

    // Auth
    login: (username, password) => apiRequest('/api/auth/login', {
        method: 'POST',
        body: { username, password }
    }),
    changePassword: (currentPassword, newPassword, confirmPassword) => apiRequest('/api/auth/change-password', {
        method: 'POST',
        body: { currentPassword, newPassword, confirmPassword }
    }),
    logout: () => apiRequest('/api/auth/logout', { method: 'POST' }),
    me: () => apiRequest('/api/auth/me')
};
