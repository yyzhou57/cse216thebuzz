# flutter_application_1

A new Flutter project.

## Getting Started

This project is a starting point for a Flutter application.

A few resources to get you started if this is your first Flutter project:

- [Lab: Write your first Flutter app](https://docs.flutter.dev/get-started/codelab)
- [Cookbook: Useful Flutter samples](https://docs.flutter.dev/cookbook)

For help getting started with Flutter development, view the
[online documentation](https://docs.flutter.dev/), which offers tutorials,
samples, guidance on mobile development, and a full API reference.


## API Documentation DartDoc

Detailed DartDoc API docs for the mobile app are here:  
[View the API docs](doc/api/index.html)


## ✅ Completed Tech‑Debt

Below is the list of sprint 10 technical debt items we identified and how we resolved each of them:

- **Hard‑coded URLs**  
  Replaced all instances of `10.0.2.2` (Android emulator local host) with a single `BackendConfig.backendUrl` constant, so switching between local and production endpoints is now trivial.

- **Scattered HTTP logic**  
  Consolidated every network call into a single `makeApiRequest()` helper supporting GET/POST/PUT/DELETE, with automatic JSON encoding/decoding, unified headers, and detailed request/response logging.

- **Inconsistent auth handling**  
  Moved from manual cookie‑jar logic to a proper Google Sign‑In → backend `idToken` → `sessionToken` flow, storing the bearer token in client state and attaching it to every API call.

- **Missing error‑state UI**  
  Added `isLoading` flags, `FutureBuilder` widgets for posts/profile, and SnackBars for both successes and failures—so the user always sees real‑time feedback on network ops.

- **Rigid JSON parsing**  
  Updated post/comment models and UI code to dynamically map multiple possible JSON field names (`mId` vs `id`, `mContent` vs `content`, etc.), making the client resilient to backend changes.

- **Ad‑hoc comment controllers**  
  Refactored comment‑input logic into a per‑post map of `TextEditingController`s, removing manual widget state hacks and preventing lost text when scrolling.

- **No debug visibility**  
  Built a debug panel (buttons to “Inspect Posts”, “Debug Specific Post”, and “Show All Fields”) so we can inspect any API response shape directly in the app without recompiling.

- **Logging & diagnostics**  
  Instrumented every network call with `print()` statements showing endpoints, methods, partial bodies, status codes, and truncated response bodies—essential for troubleshooting regressions in CI.

- **Utility functions missing**  
  Introduced a tiny `Math.min()` helper to safely truncate logs (e.g. `token.substring(0, Math.min(8, token.length))`) without pulling in extra dependencies.

- **Lack of documentation**  
  Generated full DartDoc API docs for `lib/*.dart` using  
  ```bash
  flutter pub global run dartdoc --output doc/api
