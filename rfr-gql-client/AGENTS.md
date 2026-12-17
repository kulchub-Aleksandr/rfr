# rfr-gql-client — agent guide

React/TS/Apollo SPA; details in [README.md](README.md), repo rules in [root AGENTS.md](../AGENTS.md).

- Never treat a snackbar, updated card or UI state as proof of persistence: mutation responses update the Apollo cache directly (normalized by `id`, `Feed` merged), while backend photo feed/likes are mock and revert to seed JSON on reread. Verify with an independent read (fresh GraphQL query/refetch or backend/DB), not the mutation result.
- Each GraphQL operation has its own hook in `src/hooks` with a stable `operationName` (intercepted by e2e); add new operations there.
- After changes run `npm run lint` (`--max-warnings 0`) and `npm run build`; use `npm install <pkg>`, not `npm ci`, when changing dependencies.
- No comments in TS/TSX; do not start the dev stack or e2e without explicit user permission.
