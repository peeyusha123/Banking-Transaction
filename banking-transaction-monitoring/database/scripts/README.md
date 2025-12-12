PL/SQL Database Scripts for Banking Transaction Monitoring

Files:
- schema_plsql.sql      : Creates sequences, tables, triggers and indexes (Oracle PL/SQL).
- procedures_plsql.sql  : Stored procedures/functions to create transactions, calculate risk, approve/reject transactions, and audit.
- seed_data_plsql.sql   : Sample users, accounts, and transactions for testing.

Usage (Oracle DB):
1. Connect to your Oracle database as a user with CREATE TABLE and CREATE PROCEDURE privileges.
2. Run the schema script to create tables and triggers:
   sqlplus ADMIN_USER@DB_CONNECT_STRING @schema_plsql.sql
3. Run the procedures script to add stored procedures:
   sqlplus ADMIN_USER@DB_CONNECT_STRING @procedures_plsql.sql
4. Load seed data (optional):
   sqlplus ADMIN_USER@DB_CONNECT_STRING @seed_data_plsql.sql

Notes and integration tips:
- The backend currently uses Spring Boot with JDBC/JPA. If you plan to use Oracle, update `spring.datasource.url`, driver and dialect in `application.properties`.
- If you prefer MySQL, the PL/SQL scripts must be translated to MySQL-compatible SQL (sequences -> AUTO_INCREMENT, triggers and procedures syntax differ).
- The stored procedures perform basic risk scoring and transactional processing; in production you should move complex ML logic to a dedicated service and keep DB procedures limited to integrity and audit-critical operations.
- Replace placeholder password hashes in `seed_data_plsql.sql` with properly hashed passwords before using.

Next steps I can do for you:
- Provide a MySQL-compatible version of these scripts.
- Wire Spring Boot DataSource to Oracle and add JDBC-based calls to the stored procedures.
- Create unit tests and example client calls that invoke `sp_create_transaction`.

