Demo / Run Instructions (backend + DB stored procedures)

1) Prepare DB
- For Oracle: run the scripts in `banking-transaction-monitoring/database/scripts` in order:
  - `schema_plsql.sql`
  - `procedures_plsql.sql`
  - `seed_data_plsql.sql`

2) Configure Spring Boot to use the DB
- Copy `src/main/resources/application-oracle.properties` -> `src/main/resources/application.properties` or set `spring.profiles.active=oracle` and provide the proper credentials in environment variables.

3) Build and run backend

```bash
cd backend
mvn -U clean package
java -jar target/transaction-monitoring-1.0.0.jar
```

4) Frontend
- Start the frontend dev server in `banking-transaction-monitoring/frontend` (see README there).

5) Example curl calls
- Login (replace with seeded user credentials):

```bash
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"alice","password":"alicepass"}'
```

- Initiate transaction through DB stored procedure (use token from login):

```bash
curl -X POST http://localhost:8080/api/transactions/initiate-db \
  -H "Authorization: Bearer <token>" \
  -H 'Content-Type: application/json' \
  -d '{"fromAccountId":1, "toAccountId":2, "amount":100.0, "description":"test"}'
```

Notes
- The stored procedure `sp_create_transaction` performs atomic processing and writes `bt_audit_log` entries.
- For local development without Oracle, modify the SQL scripts for MySQL or use the Spring Boot in-memory logic endpoints.
