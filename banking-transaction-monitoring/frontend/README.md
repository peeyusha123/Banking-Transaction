Frontend for Banking Transaction Monitoring (minimal Vite + React)

Prerequisites
- Node.js >= 18
- Backend running at http://localhost:8080 (or set VITE_API_URL)

Quick start
1. Install dependencies

```bash
cd banking-transaction-monitoring/frontend
npm install
```

2. Start dev server

```bash
npm run dev
```

3. Open the URL shown by Vite (usually http://localhost:5173).

Configuration
- To point the frontend at a different backend URL, create a `.env` file with:

```
VITE_API_URL=http://localhost:8080
```

What this includes
- `src/components/TransactionForm.jsx` — form to call `/api/transactions/initiate`.
- `src/components/FlaggedList.jsx` — shows `/api/transactions/flagged`.
- `src/services/api.js` — Axios instance.

Notes
- The frontend is intentionally minimal to serve as an end-to-end demo UI for the Spring Boot backend.
- For authentication, pass `Authorization: Bearer <token>` via the `api` instance headers before making protected calls.
