# BMAAS Frontend

React 18 + Vite 5 + Tailwind CSS 3 client for the Bug Management and Auto-Assignment System.

## Source Structure (`src/`)

| Path | Responsibility |
|---|---|
| `api/api.js` | Centralized Axios instance with JWT Authorization interceptor and API modules (`authAPI`, `projectsAPI`, `modulesAPI`, `developersAPI`, `bugsAPI`, `slaRulesAPI`) |
| `pages/` | Route views: `Login`, `Register`, `Dashboard`, `ProjectDetail`, `Developers`, `DeveloperBugs`, `DeveloperLeaderboard`, `Bugs`, `BugDetail`, `BugForm`, `SlaRules` |
| `App.jsx` | React Router routes and `PrivateRoute` authentication guard |
| `index.css` | Tailwind CSS directives and base styles |
| `main.jsx` | React application entry point |

## Environment Setup

```bash
cp .env.example .env
# Defaults to VITE_API_URL=http://localhost:8080/api
```

`.env` is gitignored; keep `.env.example` updated when adding new variables.

## Scripts

```bash
npm install      # Install dependencies
npm run dev      # Start Vite dev server on http://localhost:5173
npm run build    # Build production bundle to dist/
npm run preview  # Preview production build locally
```
