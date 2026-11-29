# KHERJA — illustration assets still required (design reference alignment)

Approved and kept: KJ logo, original car, duo characters, Welcome frames (`kj_logo`, `kj_car`, `kj_duo`, `kj_front`, `kj_moto`, `welcome_drive_0..8`).
Rule: do not invent or replace these. Items below are MISSING (not in repo) and must be supplied as transparent PNG @2x/@3x or SVG, same soft-3D blue style.

| # | Asset | Used by | Status |
|---|---|---|---|
| 1 | Service icons: Ride (car), Food (cloche), Parcel (box) — soft 3D, ~96 px | Home service tiles | MISSING |
| 2 | Food hero images (burger, pizza, salad) + restaurant placeholder | Food delivery list/menu | MISSING |
| 3 | Parcel box illustration (closed/open) + delivery scooter | Parcel delivery, order status | MISSING |
| 4 | Algerian-inspired architecture scene (arches, dome, palm, road) | Home "Where to today?" banner, onboarding | MISSING |
| 5 | Pale skyline backdrop (city + palm) behind car | Book a Ride header | MISSING |
| 6 | Empty-state set: no rides, no orders, no notifications, no wallet activity, no drivers | All empty states | MISSING |
| 7 | Error / no-connection / location-off / permissions illustrations | Global states | MISSING |
| 8 | Driver portrait placeholder + generic avatar | Driver card, profile | MISSING |
| 9 | Document illustrations (licence, vehicle card, insurance) | Driver document upload | MISSING |
| 10 | Motorcycle (blue, same style as car) for ride type | Moto selection | EXISTS (`kj_moto`) — verify style match |

## Replacement registry (phase 3)

Sizes and formats below are proposals for the final art. Android: WebP or vector in `res/drawable-*`; iOS: PNG @2x/@3x or PDF in the asset catalog. Transparent background.

| Proposed asset name | Screen | Temporary replacement in code | Final illustration | Size (dp/pt), export |
|---|---|---|---|---|
| `kj_empty_trips` | History | system history/clock icon via `EmptyState` / `KJEmptyState` | no trips | 160x120, @3x 480x360 |
| `kj_empty_wallet` | Wallet | wallet icon, same components | no transactions | 160x120 |
| `kj_empty_notifications` | Notifications | bell icon (iOS `ExtrasEmpty`) | no notifications | 160x120 |
| `kj_empty_places` | Saved places | pin icon | no saved places | 160x120 |
| `kj_empty_vehicles` | Vehicles | car icon | no vehicle | 160x120 |
| `kj_empty_requests` | Driver feed | inbox/tray icon | no requests | 160x120 |
| `kj_empty_delivery` | Parcel delivery | shipping icon (Android); text card (iOS) | parcel box | 160x120 |
| `kj_state_error` | Load failures | error/warning icon in `ErrorState` / `KJErrorState` | connection/server problem | 160x120 |
| `kj_state_cancelled` | Ride cancelled | Android existing icon; iOS `xmark.circle` | cancelled ride | 160x120 |
| `kj_state_location_off` | Location denied | existing text and system icon | location off | 160x120 |
| `kj_avatar_default` | Driver card, profile | initials in a circle | driver portrait placeholder | 64x64, @3x 192x192 |
| `kj_doc_*` | Driver documents | existing system icons / text rows | licence, vehicle card, insurance | 48x48 |
| `kj_service_ride`, `kj_service_parcel` | Home (no tiles in code today) | none | service icons | 96x96 |
| `kj_home_banner`, `kj_booking_skyline` | Home, booking (not in code today) | none (gradient background) | Algerian architecture, skyline | 360x160 |
| Food assets | none: food delivery does not exist | none | n/a until the feature is approved | n/a |

To replace an empty or error placeholder, add an image parameter to the shared component and pass the asset at the call site; layouts do not need redesign. That parameter is not implemented yet.
