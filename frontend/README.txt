LEVEL ZER0 - FRONTEND
=====================

Folder structure:
  index.html
  css/style.css
  js/config.js
  js/api.js
  js/app.js
  assets/

RUN:
1. Keep your Spring Boot backend running on port 8080.
2. Open this folder in VS Code.
3. Open index.html with the Live Server extension.
4. If running from another PC, open Settings / Backend connection and enter:
   http://<MAIN-PC-TAILSCALE-IP>:8080/api
5. The backend CORS configuration must allow the frontend origin.

AUTH:
- POST /api/auth/login with {email,password}
- POST /api/auth/register with {customerName,customerPhone,customerEmail,password}
- POST /api/auth/logout with Bearer token
- Admin and Staff accounts are expected to be created by the Admin through the backend's staff management process.

NOTES / LIMITATIONS:
- Customer registration and login use the authentication API in the supplied backend ZIP.
- Existing management screens call the existing /api endpoints and send the Bearer token.
- Staff payment UI is view/record only; Admin sees payment edit/delete controls. The backend must enforce these permissions too. Verify DELETE authorization server-side before production; the supplied PaymentController version previously inspected did not visibly guard DELETE.
- The supplied backend does not include a Booking API/controller/table. Customer booking is therefore shown as unavailable until booking backend endpoints are implemented. This frontend does not pretend to create real reservations.
- Staff creation form is exposed only to Admin. The backend must accept the exact staff payload and hash the password. Check StaffService behavior before using it in production.
- Customer role is sent to the player portal. Booking will become available after Booking API is added.
- Use HTTPS and secure token storage for any public internet deployment. This demo stores the token in localStorage and is intended for a trusted local/private network setup.
