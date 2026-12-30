-- ===================================================================
-- CINI TICKET — Oracle Database User & Schema Setup Script
-- Run this script as SYSTEM or SYSDBA in SQL*Plus or Oracle SQL Developer
-- ===================================================================

-- 1. If using Oracle 12c / 18c / 19c / 21c Pluggable Database (e.g. XEPDB1):
ALTER SESSION SET CONTAINER = XEPDB1;

-- 2. Drop existing user (if recreating)
-- DROP USER CINI_USER CASCADE;

-- 3. Create the Cini Ticket schema owner
CREATE USER CINI_USER IDENTIFIED BY <CHANGE_ME_STRONG_PASSWORD>
DEFAULT TABLESPACE USERS
TEMPORARY TABLESPACE TEMP
QUOTA UNLIMITED ON USERS;

-- 4. Grant essential privileges for Spring Boot JPA
GRANT CONNECT, RESOURCE TO CINI_USER;
GRANT CREATE SESSION TO CINI_USER;
GRANT CREATE TABLE TO CINI_USER;
GRANT CREATE VIEW TO CINI_USER;
GRANT CREATE SEQUENCE TO CINI_USER;
GRANT CREATE TRIGGER TO CINI_USER;
GRANT CREATE PROCEDURE TO CINI_USER;
GRANT UNLIMITED TABLESPACE TO CINI_USER;

COMMIT;

-- ===================================================================
-- Verification Query:
-- SELECT USERNAME, ACCOUNT_STATUS FROM ALL_USERS WHERE USERNAME = 'CINI_USER';
-- ===================================================================
