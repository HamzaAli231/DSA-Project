// LEVEL ZER0 frontend configuration
// Change this URL if your Spring Boot backend uses another host or port.
window.LEVEL_ZERO_CONFIG = {
  apiBaseUrl: localStorage.getItem('levelZeroApiBaseUrl') || 'http://localhost:8080/api'
};
