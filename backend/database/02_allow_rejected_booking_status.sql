-- Run once in the same Oracle schema used by the GCM backend (GCM_USER).
-- This updates the BOOKINGS status check constraint so Admin/Staff can reject
-- pending requests. Existing booking rows are not changed.

DECLARE
    v_constraint_name USER_CONSTRAINTS.CONSTRAINT_NAME%TYPE;
BEGIN
    -- Find the CHECK constraint attached to BOOKING_STATUS.
    SELECT uc.CONSTRAINT_NAME
      INTO v_constraint_name
      FROM USER_CONSTRAINTS uc
      JOIN USER_CONS_COLUMNS ucc
        ON ucc.CONSTRAINT_NAME = uc.CONSTRAINT_NAME
       AND ucc.TABLE_NAME = uc.TABLE_NAME
     WHERE uc.TABLE_NAME = 'BOOKINGS'
       AND uc.CONSTRAINT_TYPE = 'C'
       AND ucc.COLUMN_NAME = 'BOOKING_STATUS'
       AND ROWNUM = 1;

    EXECUTE IMMEDIATE 'ALTER TABLE BOOKINGS DROP CONSTRAINT ' || v_constraint_name;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        NULL; -- No existing status check constraint; create it below.
END;
/

ALTER TABLE BOOKINGS ADD CONSTRAINT CHK_BOOKINGS_STATUS_ALLOWED
CHECK (BOOKING_STATUS IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'REJECTED'));

COMMIT;
