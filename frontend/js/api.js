(() => {
  async function request(method, endpoint, body) {
    const token = localStorage.getItem('levelZeroToken');
    const headers = { 'Accept': 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (token) headers['Authorization'] = `Bearer ${token}`;
    const response = await fetch(`${window.LEVEL_ZERO_CONFIG.apiBaseUrl}${endpoint}`, {
      method, headers, body: body === undefined ? undefined : JSON.stringify(body)
    });
    const text = await response.text();
    let data = text;
    try { data = text ? JSON.parse(text) : null; } catch (_) {}
    if (!response.ok) {
      const message = typeof data === 'string' ? data : (data?.message || data?.error || JSON.stringify(data));
      throw new Error(message || `Request failed (${response.status})`);
    }
    return data;
  }
  window.API = {
    get: endpoint => request('GET', endpoint),
    post: (endpoint, body) => request('POST', endpoint, body),
    put: (endpoint, body) => request('PUT', endpoint, body),
    patch: (endpoint, body) => request('PATCH', endpoint, body ?? {}),
    delete: endpoint => request('DELETE', endpoint)
  };
})();
