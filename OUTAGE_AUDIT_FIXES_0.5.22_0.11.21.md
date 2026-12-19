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

**Nothing here is live.** `DEPLOY_NOTIFICATIONS.cmd`, `DEPLOY_BILLING.cmd`, `DEPLOY_IMPORT.cmd` and
`DEPLOY_SHARE.cmd` take the packages, in any order; `DEPLOY_PWA.cmd` takes 0.5.22; Android 0.11.21
needs a release build and Play. `firebase login --reauth` comes first: the CLI's login has expired.

Device check still to do: the purchase dialog with a Play licence tester. It has not been seen on a
phone; only its decision is tested.
