export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || `http://${window.location.hostname === '127.0.0.1' ? '127.0.0.1' : 'localhost'}:8080/api/v1`).replace(/\/api\/v1\/?$/, '');
