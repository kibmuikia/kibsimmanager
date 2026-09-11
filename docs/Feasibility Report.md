# KibSimManager — Feasibility Report
**Date:** 2026-09-08 · **Target device:** Android 15 (AP3A.240905.015.A2) · **Stack:** Kotlin + Jetpack Compose

## 1. Idea
A dedicated Android app for managing contacts stored **on SIM cards only** — read, insert, edit, delete, import/export — across all SIMs in the device. Trigger: the OS (AOSP/Google Contacts) makes SIM contact management awkward or impossible (can read/import, cannot write reliably).

## 2. Technical feasibility — VERDICT: VIABLE, with caveats

### 2.1 Two available API paths

**A. `SimPhonebookContract` (public, API 31+, i.e. Android 12+)**
- `content://com.android.simphonebook/*` — a real public ContentProvider since Android 12.
- `SimPhonebookContract.ElementaryFiles` — query the SIM's phonebook elementary files (ADN, FDN, SDN) with per-SIM metadata: `nameMaxCharacterCount`, `phoneNumberMaxCharacterCount`, `emailMaxCharacterCount` (Android 12+), `recordCount`, `maxRecordCount`, `subscriptionId`. No more probing for limits.
- `SimPhonebookContract.SimRecords.getContentUri(subscriptionId, elementaryFileType)` — full CRUD (insert/update/delete).
- Only writeable elementary files: ADN (and ADN-like files); FDN/SDN are read-only (requires privileged access anyway).
- Supports **multi-SIM natively** via subscriptionId — no hacks.
- Writing SIM records requires the normal `WRITE_CONTACTS` permission — not telephony.
- This is the primary path. Given your device is Android 15, it will work; AOSP IccProvider (the `content://icc/adn` path) is still present but semi-hidden.

**B. Legacy `content://icc/adn` (IccProvider, hidden but functional)**
- Works on all versions, single-SIM only (no subId in URI on modern builds).
- Name/number limits must be probed (insert-test-truncate-delete loop, cached in prefs) — the approach used by vestrel00/contacts-android.
- Use as fallback for devices < API 31 or where OEM breaks SimPhonebookContract.

**Recommended architecture:** abstraction layer `SimContactRepository` with two impls: `SimPhonebookRepository` (API 31+) and `IccProviderRepository` (fallback, API 21–30). Same internal model, strategy-selected at runtime.

### 2.2 Hard constraints (design around them)
- SIM stores **name + number only** (some USIMs + Android 12+ expose emails; unreliable across OEMs). No photos, no multiple numbers, no structured names.
- Character limits vary per SIM (~20–30 chars name, 20 chars number). Enforce in UI with live counters, not just at submit.
- Record capacity varies (typically 100–500 per phonebook). Read `maxRecordCount` from ElementaryFiles.
- Insert result Uris are unreliable on some OEMs — always re-query to verify.
- Duplicates are allowed by the SIM; dedupe is a UI concern, not a storage concern.
- IDs are not stable across delete/insert — never store/recall by recordId across sessions.
- Writes are slow (modem round-trips, ~100–300ms per op). Batch import of 200 contacts will take a minute — show progress, use coroutine chunking.
- FDN contacts are visible but locked (PIN2); display read-only with clear "SIM-locked" state.
- eSIMs and some MVNOs expose empty/odd elementary file data — handle gracefully.

### 2.3 OEM behaviour (the real risk)
- **Samsung:** syncs SIM contacts into ContactsProvider with `accountType: vnd.sec.contact.sim`; edits via their Contacts app propagate. Third-party writes may succeed silently while Samsung's sync layer diverges — verify writes by re-query.
- **Xiaomi:** imports SIM contacts to provider (`com.android.contacts.usim`) but does **not** sync back.
- **Pixel/AOSP:** cleanest behaviour; SimPhonebookContract is the AOSP reference implementation.
- Matrix of OEM quirks is unbounded → ship with a per-device capability report in-app (what your device's stack reports vs what it honours).

### 2.4 Play Store / policy
- `READ_CONTACTS` / `WRITE_CONTACTS` are sensitive permissions requiring runtime requests + Play policy declaration (core functionality justification). Fine for a contacts manager — clearly a whitelisted use case.
- No special permissions beyond contacts. No telephony permission needed for elementary-file access.
- Privacy policy required (Play policy). Contacts are user data.
- Target SDK 35 (Android 15) required for Play from Aug 2025.

## 3. Market feasibility
- **Niche but real:** power users, people switching phones who keep contacts on SIM for carrier-portability, feature-phone migrants (big in Kenya/African markets where SIM-as-storage habits persist), backup purists.
- **Competition:** vestrel00/contacts-android (library, not app — but its SIM APIs prove the path); Samsung Contacts (built-in); Google Contacts (read-only for SIM). No polished SIM-only manager on Play.
- **Differentiation:** pure-SIM focus, dual/triple SIM support, per-SIM capacity/limit dashboards, one-tap backup of entire SIM phonebook to file (.vcf) or ContactsProvider, "copy device→SIM" workflows the stock apps refuse.
- **Realistic scope:** utility app. Free with optional one-time pro unlock (batch ops, backup/restore). Don't expect volume — expect loyal niche.

## 4. Technical plan (Kotlin + Compose)
- **Min SDK 26**, target/compile **35**. Compose BOM, Material 3, dynamic color.
- **DI:** Hilt. **Persistence:** Room (for app-side caches of exports/backups only — never authoritative store; the SIM is the store).
- **Core layers:**
  - `data/sim/SimPhonebookSource` (API 31+) — ContentResolver CRUD on SimPhonebookContract
  - `data/sim/IccProviderSource` (API ≤30 fallback) — content://icc/adn + limit-probing
  - `domain/SimContactRepository` — normalises both
  - `domain/SimCapability` — per-subscription limits, capacity, file availability
- **UI:** Compose screens — SIM list (per-SIM cards), contact list (per elementary file), editor (with live char-count validation vs limits), batch copy wizard (device→SIM, SIM→device, SIM→SIM), capacity dashboard.
- **Permissions UX:** pre-permission rationale screen, then `READ_CONTACTS`/`WRITE_CONTACTS` runtime requests.
- **Testing:** real-device matrix priority — Pixel (clean AOSP), Samsung (quirky sync), Xiaomi (no sync). Emulators fake SIM elementary files poorly; on-device testing is mandatory.

## 5. Risks & mitigations
| Risk | Severity | Mitigation |
|---|---|---|
| OEM silently drops SimPhonebookContract support | High | IccProvider fallback path |
| Character/record limits differ per SIM/OEM | Medium | Query ElementaryFiles, probe on API<31, cache per subId |
| Insert returns success but row not written (Samsung) | Medium | Re-query verification after every write |
| Slow writes on batch import | Low | Coroutine chunking + progress UI |
| Play policy friction on contacts permissions | Low | Contacts manager is a clear legitimate use |
| eSIM / virtual SIM no elementary files | Low | Detect & show "not supported" state |

## 6. Recommendation
**GO.** Build it. Technical feasibility confirmed on Android 12+ via public API, with a legacy fallback. Scope MVP tightly: read/write/delete on ADN for all active SIMs, editor with live limits, batch copy device→SIM. Ship fast, then expand (backup/export, FDN viewer, per-OEM quirk handling) based on real feedback.

Estimated MVP: 2–3 weeks solo for a Kotlin/Compose-proficient dev, with the bulk of risk concentrated in cross-device behaviour verification.
