# ShadowBase frontend visual refresh

This archive includes a dark enterprise-style frontend presentation update.

## What changed
- Added `frontend/src/redesign.css` as a visual override layer, preserving the existing page-specific styles and behavior where possible.
- Refreshed the sidebar with grouped navigation, workspace identity, backend status, keyboard shortcut access, and a profile footer.
- Added a compact top navigation bar with route context and environment indicator.
- Updated document title and metadata.
- Added responsive layout rules for smaller screens.

## What did not change
- Backend Java source, database schema, API endpoints, API service modules, SQL editor implementation, routing paths, and existing page-level business logic were not intentionally redesigned.
- This is a frontend visual pass, not a completed backend/security/CDC/migration-engine audit.

## Run locally

```bash
cd frontend
npm ci
npm run dev
```

Validate with:

```bash
npm run lint
npm test
npm run build
```

Dependency installation and the build were not verified in the preparation environment because `npm ci` did not complete before timeout.

## Attribution and licensing

The original downloaded repository did not contain a LICENSE file in the supplied archive. This visual update does not grant rights to redistribute or claim authorship of the original project's source. Obtain the original author's permission or applicable license before publishing reused source. Clearly document independently authored changes and preserve any required notices.
