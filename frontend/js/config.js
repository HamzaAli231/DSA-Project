
(() => {
  const saved = localStorage.getItem('levelZeroApiBaseUrl');

  window.LEVEL_ZERO_CONFIG = {
    apiBaseUrl: saved || 'http://localhost:8080/api'
  };
})();
