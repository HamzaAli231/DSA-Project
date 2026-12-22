
(() => {
  const saved = localStorage.getItem('levelZeroApiBaseUrl');

  window.LEVEL_ZERO_CONFIG = {
    apiBaseUrl: saved || 'http://100.118.152.96:8080/api'
  };
})();
