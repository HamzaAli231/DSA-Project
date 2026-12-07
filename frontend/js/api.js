(() => {
  const headers = { 'Content-Type': 'application/json', 'Accept': 'application/json' };
  async function request(method, endpoint, body) {
    const base = window.LEVEL_ZERO_CONFIG.apiBaseUrl.replace(/\/$/, '');
    const response = await fetch(base + endpoint, {
      method,
      headers,
      ...(body !== undefined ? { body: JSON.stringify(body) } : {})
    });
    const raw = await response.text();
    let data = raw;
    try { data = raw ? JSON.parse(raw) : null; } catch (_) {}
    if (!response.ok) {
      const detail = typeof data === 'string' ? data : JSON.stringify(data);
      throw new Error(`HTTP ${response.status}: ${detail || response.statusText}`);
    }
    return data;
  }
  window.API = {
    get: endpoint => request('GET', endpoint),
    post: (endpoint, body) => request('POST', endpoint, body),
    put: (endpoint, body) => request('PUT', endpoint, body),
    patch: (endpoint, body) => request('PATCH', endpoint, body),
    delete: endpoint => request('DELETE', endpoint)
  };
})();
