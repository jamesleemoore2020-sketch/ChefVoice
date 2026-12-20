# Fixes from the December 2026 outage audit (PWA 0.5.22 / Android 0.11.21)

On 2026-12-18 no recipe photo loaded and every Cloud Function failed. The cause was not code: the
Google Cloud free trial had ended and closed the project's billing account (Storage answered 402,
"disabled in state closed"). James upgraded it and made the prepayment; photos came back within
minutes and the functions within about half an hour. No files were lost among the public photos.

The outage showed three things worth fixing.

## A purchase that could not be confirmed said nothing (Android)

`verifyChefVoicePurchase` failing was only logged, so a buyer paid and saw no change. Now a dialog
says Pro is not on yet, that there is no need to buy again, and offers **Try again**, which re-checks
the same purchase (`restorePurchases`) and never starts a second one.

A purchase the backend answered `active: false` for was also being acknowledged, although it had
granted nothing. Google Play refunds only unacknowledged purchases, so that could have kept a chef's
money. It is no longer acknowledged, and the chef is told. The decision is `purchaseOutcome`
(`billing/PurchaseCheck.kt`), tested in `PurchaseCheckTest`. A purchase acknowledged earlier that
fails its re-check at sign-in stays quiet: its entitlement is already written.

## A photo that could not load showed the browser's broken-image icon (PWA)

`web/js/media-fallback.js` swaps a failed recipe photo or video for a plain tile, as Android already
did. One capturing listener on `#main` covers the feed and both recipe screens.
`e2e/media-fallback.spec.mjs` covers it with Storage refused.

## The functions' packages had known vulnerabilities

`npm audit --omit=dev` listed 16 to 19 per codebase, 2 or 3 critical. With firebase-admin 14.7.0,
firebase-functions 7.4.1, undici 7.30.5 (import) and refreshed lock files, all four list none. No
function code changed. undici stays on 7 because 8 needs a newer Node 22 than Cloud Functions may run.

## Not changed

Parser, corpus, Firestore and Storage rules, Live, App Check, entitlement logic on the server.

## Release

**Live since 2026-12-19:** PWA 0.5.22, and the import, share, notifications and billing functions.
Still to come: Android 0.11.21 on a phone, then Play.

**Android 0.11.21 / 82 was built on 2026-12-19** with `tools/BuildProductionTrust.ps1`, from the app code of
`c37f846`: `ChefVoice-v0.11.21-Production.aab`, SHA-256 `dd5cc1ec…e1f3` (**superseded, do not upload; see below**), the matching APK, and the R8
mapping file to upload with it. Signed with the certificate Play distributes (`3c81185f…3274`). Not uploaded.

Installed over 0.11.20 on James's phone the same day, as an update that kept its data. It opens, the account is
still signed in, My recipes shows, and the first three Community photos load; no crash. Seen there: on a
Community card a long title runs under the like/comment/share column. Profile, the purchase dialog, and the
0.11.20 checks still open in `BUILD_STATUS.md` were not run.

**Rebuilt the same day, still 0.11.21 / 82, with the title fix. The AAB to upload is SHA-256
`8e648a5b…0d2a`**, same certificate. A Community card's title and its button column were in opposite corners
of the card; they now share a row in `ChefVoiceApp.kt`, and the title takes only the width the buttons leave
(`notifications/community-card-layout.test.js`). Android tests 277 / 0 (2 skipped), notification gates 122 / 0.
On James's phone since 18:20 that day: all three Community titles wrap clear of the buttons, the photos load, and
Profile opens signed in with Pro active; no crash. Not seen: a title long enough to be cut short, or large system text.

The files are not in git; they are in the worktree `mid-task-handoff-e6a4a5`.

Billing was a package update only: `index.js` is the code that was already live, so seats, free days and
entitlements are unchanged. `functions:list` showed `maxInstances` 20 on four billing functions before the
deploy and none after. The source never set one, and where the 20 came from is unknown. No real purchase or
new signup has been tried since.

**Deploying notifications uses up the region's Cloud Run CPU quota.** Every function reserves a whole
CPU, and its 20 restart together. On 2026-12-19, 18 updated and `notifyNewFollower` and
`syncFollowerCountOnDelete` failed on quota; billing and `transcribeChefVoice` then answered 503
"Rate exceeded" until the instances went idle. After about 18 minutes without traffic they recovered, and
the two were deployed by name (`--only functions:chefvoice-notifications:<name>`). Polling the functions
meanwhile keeps them awake. Until the quota is raised or the small triggers reserve less CPU, deploy
this codebase a few functions at a time, and never right before or after another functions deploy.

Device check still to do: the purchase dialog with a Play licence tester. It has not been seen on a
phone; only its decision is tested.
