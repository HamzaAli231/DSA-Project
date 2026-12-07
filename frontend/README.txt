LEVEL ZER0 - HTML / CSS / JAVASCRIPT FRONTEND

FOLDER STRUCTURE
  index.html       Main web page
  css/style.css    Dark gaming theme and responsive layout
  js/config.js     Backend API URL configuration
  js/api.js        Fetch wrapper for GET / POST / PUT / PATCH / DELETE
  js/app.js        Dashboard, modules, forms, tables and interactions
  assets/          Place local images/icons here

HOW TO RUN
1. Keep your Spring Boot backend running on http://localhost:8080.
2. Open this folder in VS Code.
3. Install the VS Code extension "Live Server" if you do not already have it.
4. Right-click index.html and choose "Open with Live Server".
5. If backend uses a different address, open Settings in the sidebar and update API Base URL.

IMPORTANT
- This is a browser frontend. It does not replace or modify your Java backend or original DSA files.
- The backend must allow browser CORS requests from the Live Server origin. If browser console reports a CORS error, configure CORS in Spring Boot for your Live Server origin (commonly http://127.0.0.1:5500 or http://localhost:5500).
- Modules use the controller routes shared for Customers, Stations, PCs, PS5, Sessions, Payments, Staff and Queue.
- Booking UI/API is not included because no Booking controller/endpoint was supplied.
- Reports currently show live record counts, not detailed financial analytics.
- Session start uses the normal POST /sessions form; Complete uses PATCH /sessions/{id}/complete.
- API payload fields are based on the supplied Java model classes. If a controller/service has extra validation or required fields, the API will show its error in a toast.
- Do not put database credentials in frontend files. Browser code is visible to users.
