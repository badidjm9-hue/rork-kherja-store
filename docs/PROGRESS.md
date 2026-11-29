# KHERJA continuation: progress

Branch `feature/kherja-continue` (pushed to GitHub). Base: 00454e4.

| Phase | Status |
|---|---|
| Codemagic Android setup | done (on `codemagic/android-setup`) |
| Phase 1 audit and design comparison | done, accepted |
| Phase 2 login: OTP security, backend, Android, iOS, social phone linking, docs | code complete; mobile clients remain uncompiled and untested (see `docs/AUTH_SETUP.md`) |
| Phase 3 (parcel delivery) | implementation in progress on Android/iOS + additive Supabase migration 0008; not deployed or built/tested |
| Phases 4 to 9 (business, wallet, payments, campaign, extras, security) | not started |

## Commits on `feature/kherja-continue`

- `5e3d697` — `auth-otp`: production-safe OTP, password login, registration, reset, rate limits, migration 0005, initial backend tests
- `e102fe7` — Android login/register/forgot-password and Google/Apple OAuth PKCE
- `66375e2` — iOS login/register/forgot-password, native Apple and Google sign-in
- `2a87d6b` — authentication setup documentation
- `5384659` — hashed OTPs, social-account phone-link backend actions, migration 0006 database gate
- `c92f47f` — Android/iOS `link_request` and `link_verify` integration, migration 0007 `my_phone_verified()`, and updated authentication documentation

## Social-account phone verification

Both mobile clients call the `auth-otp` Edge Function with the signed-in user's bearer token:
1. `link_request` sends an SMS verification code to the requested phone.
2. `link_verify` validates the code and records the verified phone against the current account.
3. The clients call `my_phone_verified()` to determine whether the driver phone gate is satisfied.

Migration 0007 depends on 0006. Neither migration has been applied to a live Supabase project. The database triggers in 0006 remain the authoritative enforcement layer if the client RPC is unavailable.

## Verification status

- Backend Bun suite: 70 tests / 258 assertions passed in the reported environment.
- Migration SQL: exercised only against a disposable local Postgres setup with stand-in schemas.
- Android: not compiled or run; no APK or confirmed Codemagic result.
- iOS: not compiled or run; requires macOS/Xcode or CI.
- Live Supabase, SMS delivery, Google/Apple provider round trips, RTL/LTR device rendering, and design-fidelity comparison remain unverified.

## Owner decisions in force

Commission 15%/12% unapproved placeholders (admin-configurable); passenger payments cash only; Flexy/BaridiMob/Chargily for driver commission only; per-role navigation; illustrative screenshot prices; delivery 90/60 DZD/km with 350 DZD motorcycle minimum; splash variant undecided.

- Stabilization: OTP codes hashed; phone-link actions and database gate added; Codemagic workflow trigger remains scoped to `codemagic/android-setup`.


## Phase 3 — parcel delivery implementation (not released)

- Added `supabase/migrations/0008_delivery.sql` with a separate `delivery_orders` workflow; ride requests and rides are not repurposed.
- Server RPCs: `quote_delivery`, `create_delivery_order`, `open_delivery_feed`, `claim_delivery_order`, `update_delivery_status`, `cancel_delivery_order`, and `expire_delivery_orders`.
- Server-side pricing follows the recorded owner decision: car 90 DZD/km, motorcycle 60 DZD/km, motorcycle minimum 350 DZD; passenger payment is cash on delivery. No commission is charged or inferred in this phase.
- Driver feed is redacted: recipient name and phone are not returned until the driver claims the order. RLS exposes full rows only to the passenger owner or assigned driver.
- Orders expire after 15 minutes; a driver must be approved and online to see/claim orders. One active delivery per passenger and per driver is enforced by partial unique indexes.
- Android and iOS now have separate delivery tabs for passenger and driver roles, request creation, address search, server quote, driver claim, pickup/delivered transitions, passenger cancellation, and status refresh.
- The migration is additive and has **not** been applied to Supabase (local or production) in this work. No production data or secrets were changed.
- Android/iOS builds and device testing have **not** been run. SQL behavior, auth/RLS behavior, geocoding, and end-to-end delivery remain unverified. Review and test migration 0008 in a disposable Supabase project before any production rollout.


## UI completion pass — 2026-11-26

- Added a MapKit map preview to the iOS passenger home, showing the current pickup location and selected destination when available; added an Algiers fallback map region before location permission resolves.
- Android passenger home already renders its interactive map preview; this was confirmed in the current source.
- Added `docs/UI_COMPLETION_TRACKER.md` to record existing screen coverage, missing passenger/driver/admin interfaces, and build/E2E verification gates.
- This UI pass is code-only. Xcode/Gradle builds and device tests have not been run. No Supabase migration or production change was made.


## Additional settings UI pass — 2026-11-26

- Added Arabic/French help, privacy-information, and about panels to Android and iOS settings. These panels explain basic app flows and device permissions; they are not a substitute for owner-approved legal policy text or a configured support channel.
- Corrected the Android driver delivery tab to use the parcel/shipping icon.
- No native build or device test was run. No production backend, database, or storage configuration was changed.

## Driver profile and document workflow — 2026-11-26

- Android and iOS driver profiles now expose vehicle make, model, plate, and color. iOS saves the existing vehicle_color profile field with visible error handling.
- Added typed driver-document models and read APIs on both platforms for the existing driver_documents table.
- Added private Storage upload and submit_driver_document RPC wiring on Android and iOS. The UI lists the five required document types and reflects pending, approved, and rejected review states, including rejection reasons.
- The existing migration 0003_driver_documents.sql defines the private bucket, Storage policies, table/RLS, upload RPC, and admin review flow. This work did not apply or deploy that migration; verify its presence in the target Supabase project before attempting uploads.
- Driver document uploads now accept JPEG/PNG/HEIC images and PDF on both Android and iOS. The Storage bucket in migration 0003 already permits PDF; Android uses the document picker and iOS uses the Files importer for PDFs. Native build and upload verification remain pending.
- No Xcode or Gradle build, device upload, RLS test, or admin review E2E was run. Treat this implementation as source-complete but not build-verified.

## Feature-branch verification — 2026-11-26

- On `feature/kherja-ui-completion`, admin routes now load on demand; the built entry bundle fell from 1.27 MB to 616 KB (gzip: 361 KB to 183 KB). A Vite warning remains because the shared entry chunk is still over 500 KB. Added three unit tests for pricing-version classification and configuration helpers.
- Admin verification: production build passed; 3 unit tests passed; ESLint reported 0 errors and 11 existing warnings. The browser-test command found no browser test files.
- Updated admin dependencies, moved React Router to patched v7, and removed the unused direct Zod dependency. `bun audit` reports no known vulnerabilities.
- Applied migrations 0001–0008 in order to a disposable PostgreSQL 16 database with local stand-ins for Supabase Auth and Storage. Verified phone gating, delivery quote minimum, duplicate-order rejection, participant RLS, redacted driver feed, claim, and valid/invalid status transitions.
- That database test exposed an ambiguous `status` reference in `open_delivery_feed()`, which is fixed by qualifying the expiry-update columns. No production database, secrets, or Edge Functions were changed.
- Android/iOS builds remain unverified: this environment has no Android SDK/JDK or Xcode. The TypeScript project check exceeded the available command timeout. No screen-reference images were present in the repository for visual comparison.


## Admin completion pass — integrated onto `feature/kherja-ui-completion`

| Item | Status |
|---|---|
| Admin: driver document review (private-bucket signed links, approve/reject with reason, audit via `admin_review_document`) | done; admin typecheck/build/lint pass; not exercised against a live Supabase |
| Admin: Deliveries page (status filters, search, pagination, 15 s refresh) + `deliveries.read` permission | done, same verification; requires migration 0009 |
| Admin: driver "phone verified" badge via `admin_driver_phone_status()` | done; requires migration 0009 |
| Migration 0009 (additive, **not applied**) | applies and re-applies cleanly on throwaway Postgres 16 with stand-in `auth`/permission schema; RLS and RPC permission checks pass |
| Codemagic: debug APK + iOS simulator workflows trigger on this branch | configured; first debug build reached `generateConfig` and stopped because `EXPO_PUBLIC_SUPABASE_URL` / `EXPO_PUBLIC_SUPABASE_ANON_KEY` are not set in Codemagic |

## Integration verification — `feature/kherja-integrated` (2026-11-26)

Executed in this environment, with results:

| Check | Result |
|---|---|
| `bun install --frozen-lockfile` (admin) after rewriting 117 lockfile URLs from `package-firewall.replit.internal` to `registry.npmjs.org` (only the URL prefix changed; versions and integrity hashes untouched; every URL matches `<name>/-/<basename>-<version>.tgz`) | passed, 120 packages |
| Admin `tsc --noEmit` (includes the new files) | passed |
| Admin `vite build` | passed (entry chunk still ~617 kB, Vite size warning remains) |
| Admin unit tests (`vitest run`): pricing (3) + labels (5) | 8 passed, 0 failed; no browser tests exist |
| Admin `eslint` | 0 errors, 11 pre-existing warnings |
| Backend `bun test` (auth-otp) | 70 passed, 0 failed |
| Migrations 0001-0009 applied in order on a fresh throwaway PostgreSQL 16 with stand-in `auth`/`storage` objects (`supabase/tests/local_stack_stub.sql`) | all applied without errors |
| Behavioural SQL suite `supabase/tests/stack_behavior.sql` (run via `supabase/tests/run_local.sh`): phone gate, document upload/submit/review + audit, admin permissions (0009), delivery create/feed/claim/status with recipient-data privacy | 41 checks passed |

Not executed / not verified: Android build, iOS build, any device or simulator test, RTL/LTR visual check, comparison with the owner's design references (none in the repository), real Supabase behaviour (stand-ins are not Supabase), Edge Function deployment, SMS, Google/Apple sign-in, push notifications, and the first Codemagic run (stopped earlier because `EXPO_PUBLIC_SUPABASE_URL` / `EXPO_PUBLIC_SUPABASE_ANON_KEY` are not set in Codemagic).


## Support/SOS completion continuation — 2026-11-26

- Current integrated branch HEAD at start of this pass: `48b075e`.
- Source inspection confirms Android support/SOS is reachable from shared settings for rider and driver; iOS saved places, notifications/preferences, driver vehicles, receipts, and support/SOS are wired into Settings and ride history; Admin Support/SOS is permission-gated and has ticket/SOS status actions.
- Added migration 0012 for support staff notifications on new tickets/SOS, user notifications when ticket/SOS status changes, and per-user transaction locking for the SOS rate limit.
- Added SQL behavioral checks for the notification lifecycle. These have not been executed in this environment; migration 0012 has not been applied to any Supabase project.
- Native builds and device testing remain unverified. Admin typecheck/lint/build remain unverified here because dependencies cannot be installed.

## Verification of integrated head (executed, 2026-11-27)

Run on `feature/kherja-integrated` at 7fb6476 (migrations 0001-0012 on a throwaway PG16, never a real Supabase):

- SQL: 136 PASS lines, `ALL CHECKS PASSED` (stack_behavior incl. 0010) and `SUPPORT/SOS 0011 PASSED`.
- Admin: `bun install --frozen-lockfile` ok, `tsc -p tsconfig.app.json` 0 errors, vitest 12/12, eslint 0 errors (11 warnings), `vite build` ok.
- Edge function: `bun test` 70 pass / 0 fail.
- Static: every localisation key used on Android and iOS is defined (fr + ar); only intentional `app_tagline_ar` is fr-only.

Not executed (environment cannot): Android/iOS builds, device/simulator runs, RTL visual check, design comparison against reference images (none supplied), real Supabase, SMS, Google/Apple sign-in, push delivery, Codemagic (needs EXPO_PUBLIC_SUPABASE_URL / EXPO_PUBLIC_SUPABASE_ANON_KEY).

## Phase 1 – account deletion + iOS presence parity (not yet run on a device)
- `supabase/migrations/0013_delete_account.sql` (NOT applied to any Supabase project): `delete_my_account()` anonymises and closes the profile (`account_status='deleted'`), removes saved places, notifications, vehicles, driver documents rows and verified phone, keeps ride/wallet/message history. Refuses while a request/ride/delivery is active. Local PG16 tests: `supabase/tests/delete_account_0013.sql` (13 checks, all PASS on a disposable database).
- Android + iOS: "Supprimer mon compte / حذف حسابي" with a confirmation dialog in Settings; on success the user is signed out; a session whose profile is `deleted` is signed out with a notice.
- Superseded by Phase 4: the Auth identity deletion path is now implemented in code, with migrations 0015–0016 and an authenticated Edge Function action. It is not yet deployed, so live accounts still use the earlier profile-only deletion until the owner approves deployment.
- iOS driver presence now also calls `ping_location` (same as Android).
- Not built or run on Android/iOS in this environment.

## Phase 2 – suspended passengers
- Suspended passenger accounts previously got no gate (every action failed with "Account suspended"). Android now wraps the passenger tabs in `DriverGate(driverRules = false)`; iOS shows `DriverStatusView(.suspended, showSignOut: true)` instead of the tab bar. Not built or run on a device here.

## Phase 3 – admin account-state and detail-query handling

- Admin passenger/driver lists now include a dedicated deleted-account filter and count, and render deleted accounts as deleted rather than active.
- Deleted profiles no longer expose driver approval, suspension, or reactivation actions in the Admin UI.
- Added migration 0014 to make deleted accounts terminal in `admin_set_account_status`; privileged account-status changes cannot reactivate a deleted profile. Migration 0014 is committed only and has NOT been applied to Supabase.
- Restored the historical migration 0002 unchanged; the new guard lives in additive migration 0014.
- Admin person-detail panels now render errors from the ride-history and driver-phone-verification queries instead of silently omitting those sections.
- No builds or tests were run in this development pass. Supabase TEST and deployed Edge Functions were not changed.
- Admin overview custom date ranges now validate missing/reversed dates, disable the invalid query, and show a bilingual inline message instead of producing an invalid timestamp/query key.

## Phase 4 – authenticated account deletion path (code only; not deployed)

- Android and iOS now call the authenticated `auth-otp` `delete_account` action. The Edge Function resolves the user from the verified bearer token, calls the idempotent profile-anonymisation RPC using that user's JWT, then deletes only that Auth identity using the service role.
- Active trips block deletion before Auth removal. If Auth deletion fails after profile anonymisation, the endpoint returns an explicit retryable partial-state response; the RPC is idempotent for retry.
- A schema review found `profiles.id → auth.users.id ON DELETE CASCADE`; migration 0015 removes that FK so deleting the Auth identity cannot cascade-delete the anonymised profile and retained ride/wallet/message history.
- Migration 0015 also replaces `delete_my_account()` to remove private driver-document Storage objects before deleting their metadata.
- Added handler tests and disposable-Postgres migration tests for migrations 0015–0016. Migration 0015/0016 and Edge Function code are not applied/deployed to Supabase. Native builds remain unrun.
- Follow-up migration 0016 converts remaining nullable foreign keys to `auth.users` (creator, reviewer, publisher, and audit actors) to `ON DELETE SET NULL`, while keeping cascade only for identity-owned rows. This prevents historical audit/admin metadata from blocking Auth deletion.

## Phase 5 – push delivery backend prepared (not deployed)

- Migration 0017 adds a private device-token registry, authenticated register/unregister RPCs, and automatic token cleanup when an account is deleted.
- Migration 0018 excludes deleted/staff profiles from customer metrics and broadcasts, adds a deleted-account dashboard metric, and blocks new in-app/push notifications to deleted profiles. A disposable SQL regression test is wired into the local runner.
- Added `push-notifications` Edge Function for Supabase notification-insert webhooks, with FCM HTTP v1 and APNs token authentication. Provider secrets are read only from function environment; no keys or tokens are committed.
- Added disposable SQL checks for token ownership, unregister, and deleted-account cleanup.
- Android Firebase project/configuration and iOS APNs entitlement/token registration remain outstanding. See `docs/PUSH_SETUP.md`. No provider credentials, database migration, webhook or Edge Function were configured/deployed.
- Android source now has an optional Firebase Messaging dependency, conditional Google Services plugin activation when `google-services.json` is present, token registration/unregistration, permission prompting and foreground/background notification display. iOS source requests notification permission after sign-in, registers APNs tokens, and unregisters on sign-out. Neither platform can receive real pushes until its provider project/capability is configured.
- Android token registration now checks the Android 13+ notification permission before sending an FCM token to Supabase; denied permission does not register a push endpoint.
- The retryable partial-deletion response uses HTTP 202 with an explicit `partial` flag so both native clients can display the server's actionable message instead of collapsing it into a generic 5xx service error.

## Driver document PDF support

- Android driver settings now use the document picker for JPEG/PNG/HEIC/PDF and validate supported MIME types before upload.
- iOS driver profile now offers photo or PDF selection, enforces the 10 MB limit, preserves the correct MIME type/extension, and uploads to the existing private bucket.
- Migration 0003 already permits `application/pdf`; no new schema migration was required. No build or device upload test was run.

## Admin loading/error state pass

- Vehicles page now displays loading and error states for its secondary driver-profile lookup instead of silently replacing failed owner names with IDs.
- Live-map empty copy now distinguishes an empty active-ride/request list from online drivers still visible on the map.
- Reports already provides CSV export, date-range validation, query errors and empty-state messages; no changes needed there.

## Phase 5 – Admin deleted-account visibility

- Added migration 0018 to keep anonymised/deleted accounts out of active passenger/driver totals and customer broadcast audiences, while exposing a separate deleted-account metric.
- `push_notification()` now refuses new notifications for deleted profiles; customer broadcasts also skip staff/admin accounts and report the actual eligible recipient count.
- Added regression coverage for metrics, notification suppression, broadcast recipient counts and deleted/staff exclusions. Migration 0018 remains unapplied to Supabase.

## Phase 6 – private driver-document cleanup on account deletion

- Account deletion closes/anonymises the profile, removes all files in the user's private `driver-documents` folder through the Supabase Storage API, then deletes the Auth identity.
- This avoids deleting Storage metadata directly in SQL, which can leave underlying object files orphaned. Cleanup repeats the first page after each removal so offset pagination cannot skip files as the result set shrinks.
- If Storage cleanup fails, the Auth identity is retained and the Edge Function returns a retryable partial-completion response. Repeating the request is safe because profile closure is idempotent and remaining files are listed again.
- Handler tests cover cleanup ordering, active-trip blocking and retryable Storage failure. Changes are code-only; no migration or Edge Function has been deployed.

## Phase 7 – push delivery hardening (code only)

- The push webhook now removes FCM tokens when Google reports `UNREGISTERED` and APNs tokens when Apple returns HTTP 410, preventing repeated delivery attempts to dead devices.
- FCM service-account OAuth assertions now use the standard service-account claims without a user-impersonation subject.
- Android creates the `kherja_updates` notification channel during app startup, before Android can render background FCM notifications; the messaging service reuses the same channel helper.
- Admin live-map now has an initial loading overlay, a clear empty state, and filters out drivers without both coordinates.
- No tests or native builds were run in this pass. Push credentials, APNs entitlement, Firebase project configuration, database webhook, and Supabase deployment remain owner setup steps.

## Phase 8 – passenger location-permission UX

- Android passenger booking now explains denied location permission and offers direct app Settings and retry actions while preserving manual address/map selection.
- iOS address picker now explains denied/restricted permission, links to app Settings, handles the denied state without waiting for a location timeout, and surfaces saved-place loading failures.
- Admin live map now shows its initial loading overlay and filters online drivers without both coordinates. These changes remain uncompiled/unverified on devices.

## Phase 8 – APNs environment routing and iOS push entitlement

- Push devices now store their APNs environment per installation. Debug iOS builds register as `development` and release builds as `production`; Android remains on FCM production. The push Edge Function selects the matching APNs host per device, so development and TestFlight devices can coexist in the same TEST project.
- Added migration 0019 and a disposable-Postgres regression test for environment persistence and token re-registration.
- Added the iOS `aps-environment` entitlement with Debug/Release build settings. A matching Apple provisioning profile and APNs key are still required before device push delivery can work.
- Migration 0019 and push function changes are code-only and have not been deployed.

## Passenger address search and GPS fallback

- Android `GeoService` now has a strict address-search path that distinguishes provider/network failures from genuine empty results; PlaceSearch shows saved-place loading/errors and search errors separately.
- Android passenger booking now stops showing an endless location spinner when GPS has no fix after 10 seconds, and offers location settings plus a retry that restarts the tracker.
- iOS already shows no-results and search errors; the address picker now also handles denied location and saved-place failures.
- No device permission, network, or map tests were run.

## Push environment routing

- Migration 0019 adds a per-device APNs environment field. iOS Debug registers as development; Release/TestFlight/App Store registers as production. The webhook chooses the APNs sandbox/production endpoint per token; Android defaults to production because FCM does not use APNs environments.
- Added a disposable SQL test for both environment paths. Migration 0019 is committed only and has not been applied to Supabase.

## Phase 9 – Admin RBAC, staff invitations and delivery operations

- Added per-employee permission overrides backed by PostgreSQL. Custom permissions replace role defaults; the super-admin always resolves to every registered permission, including permissions added by later migrations.
- Hardened admin promotion: only an active super-admin may grant super-admin access or grant `admins.manage`; the last active super-admin cannot be deactivated or demoted.
- Added an employee invitation Edge Function. New invitations and existing customer accounts start with an empty custom permission set (least privilege) and only gain the actions selected by an authorized admin in the dashboard.
- Added `deliveries.manage` and an audited, reason-required admin cancellation action. Delivery participants receive in-app notifications when support cancels an active delivery.
- Admin dashboard now displays an explicit access-denied screen for authenticated non-admin accounts and supports bilingual permission descriptions and bulk select/clear.
- Added tests for custom-permission exact overrides, super-admin completeness, escalation protection and delivery cancellation. These are committed but have not been run; no migration or Edge Function has been deployed.
- Follow-up hardening lets delegated admin managers preserve an existing `admins.manage` grant while still preventing them from granting it to new employees.
- Added a self-service password-change dialog in the admin sidebar so invited employees can set a durable password after accepting their invitation.
- Added a Codemagic web build workflow for the admin dashboard, using the existing TEST Supabase variables and producing a static `dist` artifact; it does not deploy the site.
- Added delegated-manager permission ceilings: employees can only be granted permissions the manager already holds; an existing elevated permission can be preserved without allowing it to be newly granted. Role changes are bounded by the actor's own permission set.
- Added permission-aware profile RLS for admin accounts and a follow-up allowing vehicle readers to resolve driver owners without exposing passenger profiles. Ordinary app-user profile visibility remains unchanged.
- Added disposable-Postgres regression coverage for profile visibility, deactivated staff access, role changes, delegated permission ceilings and vehicle-owner visibility. None of these tests have been executed yet.
- Admin permission editor now lets a delegated manager remove an existing elevated grant from an employee, while still preventing that manager from granting the same permission to a new employee. Database-side delegation limits remain authoritative.
- Aligned the iOS language welcome screen with Android: matching logo/artwork hierarchy, language choices and primary action. Android now holds the branded splash for at least 1.5 seconds, matching the iOS minimum.
- Reviewed the Admin route guards and permission catalog: super-admin access is backed by the database `has_perm` bypass, while staff routes and mutation actions remain individually permission-gated. Pricing editor exposes per-vehicle price/km and driver commission controls behind `pricing.manage`.
- Extended the delegated-permission regression case to cover revoking an elevated permission safely; the SQL test is registered in the disposable-Postgres runner but has not been executed.
- Made both language welcome screens vertically scrollable so the language choices and continue action remain reachable on compact phones.
- Static permission-catalog comparison found no missing frontend permission identifiers; `ride.adjust` in SQL is an audit action, not an authorization permission.

## Premium visual redesign – vehicle artwork (branch feature/kherja-premium-motion)
- Old raster car/moto images (`car_hero`, `car_moto`, `moto_art`) removed on both platforms. New original vector artwork lives in `design/artwork/` (`kherja_car.svg`, `kherja_moto.svg`, composed `kherja_duo.svg`), drawn in the KHERJA palette; `build_assets.py` generates Android VectorDrawables (`kj_car`, `kj_moto`, `kj_duo`) and iOS vector PDFs (asset catalog, vector preserved).
- Used by: splash, language, role selection, sign-in hero, vehicle pickers, driver/ride history cards (replacing every previous reference).
- Not yet built or rendered on a device here; SVG previews were rendered with rsvg-convert only.

## Demo accounts, welcome scene and motion pass (2026-11-28, branch feature/kherja-premium-motion, from 6e0d130)

Done
- Demo passenger (0500000001) and driver (0500000002) created in the `kherja-test` Supabase project; passwords are not stored in the repo (see docs/DEMO_ACCOUNTS.md, supabase/seed/demo_accounts.sql).
- New welcome scene on iOS and Android: front-view car with driver and passenger drives in, brakes, flashes and honks; Arabic brand line and start button. Tap skips; Reduce Motion shows the final frame.
- Car and motorcycle redrawn; new `kj_front` asset.
- Buttons: press highlight, state transitions, haptics. Android history, wallet, notification, offer and driver request rows now animate in (the previous `AnimatedVisibility(visible = true)` wrappers never played). Ride status transitions.

Verified
- SQL-level end-to-end ride on `kherja-test` under the `authenticated` role with each demo user's JWT claims: request, offer, accept, arrived, started, completed (fare 120, commission 18, driver net 102). Wrong-role actions were rejected by the database. This left one completed demo ride and its transactions.
- Stored password hashes match the issued passwords.
- Kotlin 2.0.21 parse of the Android sources: no syntax errors (dependencies unavailable, so types were NOT checked).
- Drawable XML parses; SVG artwork rendered with rsvg-convert.

NOT verified
- No Android build, no iOS build, no unit tests, no device or simulator run; animations and haptics have never been seen running.
- HTTP sign-in through the `auth-otp` edge function was not called.
- The seed .sql file was not run through psql; the accounts were created with equivalent SQL.
- GitHub Actions jobs do not start: "account is locked due to a billing issue" (also true before these changes).

Open
- `kherja-test` has migrations 0001-0012 only; 0013-0029 (account deletion, push devices, admin permissions) are not applied.
- Any account, including the passenger demo, may switch role to driver, but stays `pending` until an admin approves it.
- The React admin dashboard was not changed.

## Cinematic splash, calm welcome, motion research (2026-11-28, branch feature/kherja-premium-motion)

Source: the user's GIF (`design/splash/kherja_splash_source.gif`, 9 frames, 438x388). The characters are used as supplied; no vector stand-ins.
- Frames 0-5 (car approaches, windscreen cracks) were encoded to `kj_splash.mp4` (H.264, 63 frames, 2.1 s, 0.85 MB, blend-interpolated so faces stay intact). Frames 6-8 (extreme close-up) are not used.
- Splash (iOS `SplashIntro.swift`, Android `SplashIntro.kt`): clip plays once (AVPlayer / MediaPlayer+TextureView), then native camera shake, motion blur (Android 12+), glass-crack drawn over the whole screen, white flash, heavy haptic, card dissolve, logo + tagline reveal. Reduce Motion / animation scale 0 skip straight to the logo.
- Minimum splash raised 1.5 s -> 3.2 s on both platforms; iOS bootstrap now runs concurrently with the splash instead of after it.
- Welcome (iOS `WelcomeView.swift`, Android `Welcome.kt`): upstream vector-car scene replaced by the same street image with one slow push-in, royal-blue wash, burgundy accent; brand line, start button, tap-to-skip and Reduce Motion behaviour kept. `kj_front` asset is no longer referenced.
- New: `KJSuccessCheck` (iOS, used on ride detail), admin CSS motion (`.kj-reveal`, `.kj-skeleton`, global button press, prefers-reduced-motion).
- Fix found by `tsc`: `Login.tsx` used `supabase` without importing it (password-reset would throw at runtime).

Research conclusion: native SwiftUI / Compose animation; no Lottie or Rive (no new dependencies). Compose BOM 2026.02.01 includes `SharedTransitionLayout`; not adopted yet. Apple HIG: purposeful, brief, cancellable, avoid animating frequent interactions.

Verified: admin `tsc -p tsconfig.app.json` exit 0, vitest 12/12, vite build OK. Bracket balance of new Swift/Kotlin files.
NOT verified: no Android build, no iOS build, nothing ever run on a device; video playback, blur, crack and shake have never been seen. Limit of the source art: the characters exist only as raster frames, so they cannot be animated as separate layers (blinking, head turn); the clip's own motion is all there is.
Not done: shared-element transitions, floating-label inputs, animated route drawing, per-service icon animation, interactive bottom sheets.

## Welcome scene: original animation, scenery removed (2026-11-28)

Replaces the street-image card on the welcome screen (`kj_splash_a` with push-in and colour washes). The splash sequence is unchanged and still shows the scenery.
- The 9 frames of the supplied GIF (`design/artwork/welcome_source.gif`) are shown at their original 180 ms timing, looping, directly on the screen background with no card or frame. Nothing is redrawn: `design/artwork/cut_welcome_frames.py` only creates the alpha channel.
- Logo, brand line, accent, button and their timing are unchanged. Reduce Motion shows still frame 3 of 9.

Verified: for every frame, all non-transparent pixels equal the source GIF's pixels; Android WebP and iOS PNG are identical; composites on the app background were inspected; Kotlin parse of `Welcome.kt` and `L10n.kt` shows no syntax errors (types not checked).

NOT verified: Android and iOS builds, device or simulator run.

Known limits
- The source is 438x388 px and soft, so it is upscaled on phones. A higher-resolution original would fix this.
- The animation includes the cracked-windscreen and blurred close-up frames, as in the original.
- From frame 3 on, the source canvas cuts off the car, so those edges are faded to transparent.
- Scenery seen through the car windows is kept as part of the glass.
- Outlines were traced by hand and refined automatically; small edge imperfections are possible.

## Official design-system adoption (blue/white reference) — token-level migration
- Scope done: centralized tokens only (iOS `KJ.Radius/Size/Space/Shadow` in `Theme.swift`; Android `KJ.radius*/buttonHeight/shadow*` in `Theme.kt`; Admin `--radius` + `.kj-card` in `index.css`).
- Flat royal-blue buttons (52 pt, radius 16, no glossy gradient / colored glow), cards radius 18 with a soft ink shadow, bottom sheets radius 24 / lighter shadow, saturated corner circles replaced by a pale-blue atmospheric wash, 13 hand-written blue iOS shadows moved to the token.
- Palette, KJ logo, characters/car and Welcome animation untouched.
- NOT done / not verified: no iOS or Android build was possible here (no Xcode / Android SDK); visual result never seen on a device. Reference's soft-3D illustrations (food, parcel, empty states, Algerian architecture), map restyling, per-screen layout alignment and Arabic/French/English visual QA remain open.

### Phase 2 (screen migration), step A
- Removed glassmorphism (blur material) from iOS/Android auth surfaces → solid white + hairline + soft shadow; radii >= 22 on cards/sheets/buttons moved to tokens (iOS 29 files incl. Android/Admin); Admin `rounded-2xl`→`rounded-xl`, dialog/sheet `shadow-lg`→`shadow-md`; avatar gradient removed.
- Maps: iOS muted base + functional POIs only (`KJMapStyle`); Android OSM tiles desaturated via colour filter; Admin switched to CARTO `light_all` tiles. Routes remain royal blue.
- Asset gap list: `docs/DESIGN_ASSETS_NEEDED.md`.
- Verified: Admin tsc/vitest/build/lint (see commit). NOT verified: iOS/Android compile and visuals (no toolchain); AR/FR/EN visual QA needs a device.

### Phase 2, step B
- Shared `KJEmptyState` (iOS Theme.swift; Android `EmptyState` aligned): 24 pt icon in 64 pt soft circle, semibold title. Used by Driver requests/go-online, History, Extras (places/notifications/vehicles).
- Oversized icons reduced (driver status 40→32, empty states 40–52→24). Heavy/black font weights → bold on iOS and Android (Splash/Welcome untouched).
- Still open: per-screen visual QA, loading/error-state coverage audit, AR/FR/EN QA on device, iOS/Android compile (no toolchain here).

### Phase 2, step C
- Loading states: remaining list spinners/pulsing dots replaced by skeletons (iOS Extras places; Android Extras places/vehicles/rides, Driver feed; Admin `LoadingBlock` now skeleton rows). Negotiation "searching for driver" dots and button spinners intentionally kept.
- Admin audit: every page has loading/error/empty handling (Drivers/Passengers via shared `PeopleTable`).
- Checks: Admin tsc OK, vitest 12/12, build OK, lint 0 errors / 12 warnings. iOS/Android not compiled (no toolchain); AR/FR/EN device QA still open.

## Phase 3 — error states and consistency (2026-11-29, from 970a3b8)

Done
- Cause-specific errors and retry states on Android, iOS and Admin; see `docs/ERROR_STATES.md`.
- Delivery screens: failed refresh keeps the last orders, quote retry, cancelled/expired outcome, localisation. Android no longer makes unguarded order reloads after actions.
- iOS: cancelled ride state; chat and rating failures no longer swallowed; server outage no longer signs the user out.
- Radius tokens, bold weights, Material shapes, shared iOS form field.
- Screen inventory: `docs/SCREEN_AUDIT.md`. Asset registry: `docs/DESIGN_ASSETS_NEEDED.md`.
- Maps: reviewed in source only (muted base, royal-blue route, blue pickup, burgundy destination already in place); unchanged. Colour/marker parity on iOS was not verified visually.

Checks run
- Android `ErrorKeys` unit tests: 9/9 (standalone Kotlin 2.0.21 + JUnit). Kotlin diagnostics show no syntax errors; types are NOT checked (dependencies missing).
- iOS: bracket balance and fr/ar localisation key check. No Swift compiler.
- Admin: parse check of all TS/TSX; `errors.test.ts` 4/4 under `bun test`. `tsc` type check, ESLint, vitest suite and vite build NOT run (no node_modules).
- `auth-otp`: `bun test` 75 pass. Migrations + SQL behaviour suite on a throwaway local Postgres: exit 0.

Open
- Per-screen visual review against the reference (images not in the repository), dialogs, bottom sheets, navigation bars, RTL/LTR and text overflow.
- Android and iOS compile, device and simulator tests.
