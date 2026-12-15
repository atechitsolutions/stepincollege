import { useCallback, useEffect, useState } from 'react';

export async function apiRequest(url, options = {}) {
  const response = await fetch(url, { credentials: 'include', ...options });
  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(body?.message || body?.error || `Request failed (${response.status})`);
    error.status = response.status;
    throw error;
  }
  return body;
}

function mapContentItem(item) {
  return { ...item.data, cmsId: item.id, slug: item.slug, title: item.title, sortOrder: item.sortOrder, published: item.published };
}

const localKey = (section) => `sic.cms.${section}`;

export function hasLocalContent(section) {
  return localStorage.getItem(localKey(section)) !== null;
}

export function clearLocalContent(section) {
  localStorage.removeItem(localKey(section));
}

export function canUseLocalFallback(error) {
  return error instanceof TypeError || !error.status || error.status === 404 || error.status >= 500;
}

export function readLocalContent(section, defaults = []) {
  try {
    const saved = localStorage.getItem(localKey(section));
    if (saved !== null) return JSON.parse(saved);
  } catch (error) {
    console.warn(`Unable to read local content section "${section}".`, error);
  }
  return defaults.map((item, index) => ({
    ...item,
    id: item.id || `local-${section}-${item.slug || index}`,
    createdAt: item.createdAt || new Date(0).toISOString(),
    updatedAt: item.updatedAt || new Date(0).toISOString(),
  }));
}

export function writeLocalContent(section, items) {
  localStorage.setItem(localKey(section), JSON.stringify(items));
  notifyCmsUpdated();
}

export function useCmsCollection(api, section, fallback) {
  const [items, setItems] = useState(fallback);

  const load = useCallback(async () => {
    try {
      const collection = await apiRequest(`${api}/content/${encodeURIComponent(section)}`);
      const local = readLocalContent(section, fallback);
      const localItems = local.map((item) => item.data ? mapContentItem(item) : item);
      setItems(hasLocalContent(section) ? localItems : collection.initialized ? collection.items.map(mapContentItem) : localItems);
    } catch (error) {
      console.error(`Unable to load public content section "${section}".`, error);
      const local = readLocalContent(section, fallback);
      setItems(local.map((item) => item.data ? mapContentItem(item) : item));
    }
  }, [api, section, fallback]);

  useEffect(() => {
    load();
    window.addEventListener('sic-cms-updated', load);
    return () => window.removeEventListener('sic-cms-updated', load);
  }, [load]);

  return items;
}

export function notifyCmsUpdated() {
  window.dispatchEvent(new Event('sic-cms-updated'));
}
