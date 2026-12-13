-- Run once in the same Oracle schema used by the backend.
-- Customer passwords are stored as BCrypt hashes, never as plain text.
ALTER TABLE CUSTOMERS ADD (CUSTOMER_PASSWORD VARCHAR2(255));

-- Existing customers will have NULL passwords until they use the new
-- registration flow or an administrator provisions a password through
-- a future password-reset workflow. Do not manually store plain passwords.
