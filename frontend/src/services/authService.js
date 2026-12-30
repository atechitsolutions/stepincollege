export function getToken(){ return null; }
export function getCurrentUser(){ try { return JSON.parse(sessionStorage.getItem('sic-account') || 'null'); } catch { return null; } }
