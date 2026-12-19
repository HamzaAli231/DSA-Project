LEVEL ZER0 - BACKEND AUTHENTICATION UPDATE

WHAT THIS UPDATE ADDS
1. POST /api/auth/login
   JSON: {"email":"user@example.com","password":"your-password"}
   Returns token, role, userId, name and email.
   Roles: ADMIN, STAFF, CUSTOMER.

2. POST /api/auth/register
   JSON: {"customerName":"Ali Khan","customerPhone":"03001234567",
          "customerEmail":"ali@example.com","password":"minimum8chars"}
   Creates a customer account. Customer password is BCrypt-hashed.

3. POST /api/auth/logout
   Header: Authorization: Bearer <token>

PAYMENT PERMISSIONS
- ADMIN and STAFF: GET payments and POST a new payment.
- ADMIN only: PATCH payment status, PUT payment, DELETE payment.
- Payment endpoints require the Authorization Bearer token.

STAFF MANAGEMENT
- All /api/staff management endpoints now require an ADMIN token.
- Create staff through POST /api/staff while logged in as ADMIN.
- Staff passwords are BCrypt-hashed by the existing StaffService.

DATABASE MIGRATION
Run database/01_customer_auth_migration.sql once in the same Oracle schema.
This adds CUSTOMERS.CUSTOMER_PASSWORD.

IMPORTANT EXISTING ADMIN ACCOUNT
The current admin row must have a valid BCrypt hash in STAFF.STAFF_PASSWORD,
STAFF_ROLE='ADMIN', and STAFF_STATUS='ACTIVE'. The login endpoint verifies
BCrypt hashes. If the existing row has a plain-text password or an unknown
hash, login will fail; reset it to a BCrypt hash using a secure provisioning
process before use. Do not put plain passwords in SQL scripts.

TOKEN NOTES
Tokens are in-memory and expire after 12 hours. Restarting the backend logs
all users out. This is a starter implementation; for production use a durable
JWT/session strategy, HTTPS, rate limiting, password reset and audit logging.

RUN
From the backend folder:
  .\mvnw.cmd spring-boot:run

DATABASE CONFIGURATION
Set DB_PASSWORD as an environment variable before starting the app. The
application.properties file uses ${DB_PASSWORD} and intentionally does not
contain a database password. The default service URL remains FREE.

Windows PowerShell (from the backend folder):
  $env:DB_URL = "jdbc:oracle:thin:@//localhost:1521/FREE"
  $env:DB_USERNAME = "SYSTEM"
  $env:DB_PASSWORD = "<your Oracle SYSTEM password>"
  .\mvnw.cmd spring-boot:run

Database diagnostic:
  Open http://localhost:8080/api/health/db
  A successful response reports status UP and the connected Oracle service.
  If it reports DOWN, verify the same username/password/service in SQL Developer.
  Do not paste database passwords into chat or commit them to Git.

SCOPE LIMITATIONS
This update secures the staff-management and payment endpoints described
above. Other existing business endpoints have not yet been converted to
role-protected endpoints. Booking endpoints/database tables are not included
in this backend-only authentication update.
