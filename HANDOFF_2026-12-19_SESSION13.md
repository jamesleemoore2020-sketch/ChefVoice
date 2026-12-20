# ChefVoice handoff, 2026-12-19 (session 13)

**UPDATE:** NEXT steps 1 and 2 are done and live, on seven triggers rather than all of them (`FUNCTION_CPU_2026-12-19.md`). Billing is deployed too. Android 0.11.21 is built and on James's phone. `master` was fast-forwarded to this branch on 2026-12-19 and is current again, so start new work from it. Left of NEXT step 3: the Play upload.

**TASK:** Make the small Cloud Functions reserve less CPU, so a deploy or a busy day cannot use up the region's Cloud Run quota.

**TOUCHED:** Nothing uncommitted. Branch `claude/website-app-audit-0aec1d`, pushed, since merged into `master`. Background: `OUTAGE_AUDIT_FIXES_0.5.22_0.11.21.md`.

**DECISIONS**
- James approved the CPU fix. He has not approved deploying it: test, then ask.
- Target the background triggers in `notifications/functions/index.js`: `notify*`, `sync*`, `cleanupBlockedSocialRelationship`, `consumeChefVoiceStorageUploadPermit`, `pushChefVoiceNotification`. Fractional CPU requires `concurrency: 1`.
- Leave callables people wait on, and the 512MiB/1GiB deletion and backfill jobs, at a full CPU unless there is a reason to change them.
- Deploy in small batches by name: `firebase deploy --only functions:chefvoice-notifications:<name>,... --project chefvoice-d7fec`.

**RULED OUT**
- Running `DEPLOY_NOTIFICATIONS.cmd` in full: its 20 simultaneous restarts failed two functions on quota and made billing and `transcribeChefVoice` answer 503 for over 20 minutes.
- Polling while limited: 503s continued through repeated checks; about 18 quiet minutes cleared them.
- Blaming the app for missing photos: the cause was the closed Google Cloud billing account, since paid and reopened.

**STATE**
- Live: PWA 0.5.22; import, share and all 20 notifications functions. All 28 functions are ACTIVE; unsigned callables answer 401/403; photos and share links answer 200.
- CI passes on `9d5c2c3`.
- Not released: billing functions (package updates), Android 0.11.21 (versionCode 82).

**GOTCHAS**
- All 28 functions currently have 1 CPU and concurrency 80. Check Google's documented minimum CPU for each memory size before choosing a value.
- With `concurrency: 1`, a burst starts more instances; consider `maxInstances`, and check the total CPU still falls.
- Add a source-text test for the options in `notifications/*.test.js`, then run `RUN_NOTIFICATION_GATES.cmd` and `RUN_RULES_GATES.cmd`.
- In PowerShell use `firebase.cmd`; `firebase.ps1` is blocked. Python is not installed.
- `.cmd` scripts end in `pause`; run them with `< nul`.
- Billing and Firestore rules deploys each need James's explicit request. Never deploy Hosting unpinned. App Check enforcement stays off.
- James handles passwords and payments. Commit and push each finished task.

**NEXT**
1. Set the reduced CPU options on those triggers, add the test, run both gates, commit, push.
2. Ask James before deploying in batches; check purchase and Review callables between batches.
3. Then, each with his approval: billing functions deploy; Android release build, phone check and Play upload; bring `master` up to date.

**OPEN**
- The region's actual CPU quota is unknown (the console needs James's sign-in).
- Untested: signed-in photo upload, ChefVoice Review, a purchase and its new problem dialog, a Live call, the service worker on a real phone.
- Which Android version is on Google Play?
- Has James set a budget alert (about $10/month was suggested)?
