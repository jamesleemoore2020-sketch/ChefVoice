# The rules gate's random timeouts (2026-12-19)

Test tooling only. No app, PWA, functions, rules, parser, Live or App Check change; nothing to deploy.

**Symptom.** The "Firestore rules (emulator)" job failed now and then, always in `pwa-live-host.test.js`, with
`RESOURCE_EXHAUSTED: Received message larger than max (3537607897 vs 4194304)` on a `Listen` stream and then a
test timeout: runs 36664722129, 36676350985, 50559197930, 50562584564 and 50564475485.

**Cause: the emulator.** Firestore emulator v1.19.8 can write two messages to one `Listen` stream at once.
A captured chunk held one message's 5-byte header, then a second message's header, then the first one's body, so the
client read message text as a length. The SDK then backs off for longer than the tests wait. Quickly stopping and
starting listeners triggers it. It is the open report https://github.com/firebase/firebase-tools/issues/8654.
The live Firestore service is not this program, and nothing like this has been seen there.

**Fix.** `rules-tests` moves from firebase-tools 14.27.0 to 16.0.1, which runs emulator v1.23.0. A stress script
corrupted v1.19.8 within a few dozen listens; on v1.23.0 it ran over 12,000 with none. The rules suite then passed
87 / 0 three times in a row. The test SDK (`firebase` 11) is unchanged.
firebase-tools 16 needs JDK 25 or newer, so the CI job moves from 21 to 25; a PC that runs `RUN_RULES_GATES.cmd` needs it too.

Longer test timeouts or automatic retries would only have hidden it. If the message returns, check which emulator
version the run downloaded first.
