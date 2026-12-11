import { useCallback, useEffect, useState } from 'react';

export async function apiRequest(url, options = {}) {
  const response = await fetch(url, options);
  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.message || body?.error || `Request failed (${response.status})`);
  }
  return body;
}

function mapContentItem(item) {
  return { ...item.data, cmsId: item.id, slug: item.slug, title: item.title, sortOrder: item.sortOrder, published: item.published };
}

export function useCmsCollection(api, section, fallback) {
  const [items, setItems] = useState(fallback);

  const load = useCallback(async () => {
    try {
      const collection = await apiRequest(`${api}/content/${encodeURIComponent(section)}`);
      setItems(collection.initialized ? collection.items.map(mapContentItem) : fallback);
    } catch (error) {
      console.error(`Unable to load public content section "${section}".`, error);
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
