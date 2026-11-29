# Mobile error and exception states

Source-level status. Nothing here has run on a device. "Existing" means found in code before phase 3 and not re-tested.

| State | Android | iOS | Recovery | Status |
|---|---|---|---|---|
| Network unavailable | classified (`ErrorKeys`) | classified (`KJErrorKeys`) | message; retry on list screens and delivery | added |
| Request timeout | classified | classified | "check status, then retry" | added |
| Server error (5xx) | own message | generic message (HTTP status is not read on iOS) | retry on list screens | Android added; iOS gap |
| Session expired | sign-out with explanation | sign-out with explanation; 5xx/429 on refresh no longer signs out | sign in again | added |
| Upload failed | existing banner, now cause-specific | existing text, now cause-specific | pick the file again | partial |
| Authentication failed | existing | existing | correct and resubmit | existing |
| Account suspended | existing gate | existing gate | sign out / support | existing |
| Document rejected | existing, with reason | existing, with reason | upload again | existing |
| Location permission denied | existing | existing (address picker) | open settings / manual address | existing |
| GPS unavailable | existing 10 s fallback | existing fallback in picker | retry / manual address | existing |
| Ride cancelled | existing | new state in passenger tracking | back to home | iOS added; iOS driver side not reviewed |
| Driver unavailable (no offers / expired) | existing waiting and expiry handling | waiting state; expiry handling not reviewed | send a new request | partial |
| Parcel delivery cancelled / expired | passenger card | passenger card | create a new request | added for passenger; driver side not covered. There is no "failed" delivery status in the schema |
| Empty search results | existing picker; delivery added | existing picker; delivery added | change query | done |
| Empty transaction history | existing | shared empty state | none needed | done |
| Empty notifications | existing | existing | none needed | done |
| Load failure with retry | history, wallet, places, notifications, vehicles, driver feed, delivery | same | retry | added |
| Receipt, support, offer sheet, settings, ride detail | banners only | banners only | resubmit | not reviewed |
| Payment failed / pending | n/a | n/a | n/a | not applicable: passengers pay cash; no payment flow exists |
| Restaurant / food item unavailable | n/a | n/a | n/a | not applicable: no food delivery feature exists in apps or database |
