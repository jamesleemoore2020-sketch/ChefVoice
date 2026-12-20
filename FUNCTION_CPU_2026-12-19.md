# Smaller CPU for the once-per-action triggers (2026-12-19)

**Live since 2026-12-19 (evening, US Mountain time).** Functions only: no app, PWA, parser, rules, Live or App Check change.

## Why

Every running Cloud Run instance counts its CPU against one quota for the region, and every function
reserved a whole CPU. The full notifications deploy on 2026-12-19 used the quota up: two functions failed
to update, and billing and `transcribeChefVoice` answered 503 until instances went idle.

## What changed

Seven triggers in `notifications/functions/index.js` now take `SMALL_TRIGGER` (0.25 CPU, one event at a
time): `notifyDirectMessage`, `notifyRecipeComment`, `notifyCommentReply`, `notifyRecipeLike`,
`notifyNewFollower`, `cleanupBlockedSocialRelationship`, `consumeChefVoiceStorageUploadPermit`.

One instance of each of the 20 notifications functions now reserves 14.75 CPU, down from 20; all 28
functions together, 22.75, down from 28.

## What deliberately did not

Cloud Run requires `concurrency: 1` below one CPU, so a burst starts an instance per event.
These keep a full CPU, shared by up to 80 events:

- `pushChefVoiceNotification`: a Live alert creates one notification per follower.
- `syncRecipeLikeCountOnDelete`, `syncRecipeCommentCountOnDelete`, `syncFollowerCountOnDelete`,
  `syncChefSearchTokens`: deletions and backfills fire them in bulk.
- `notifyFollowedChefLive`, `notifyFollowedChefLiveLegacyCreate`: they fan out to every follower inside the default timeout.
- Callables: someone is waiting, or the job needs the memory.

## Cost and limits

- A cold start of a small trigger may be slower, so a first notification may arrive a little later. Not measured.
- This lowers the load; it does not remove the limit. The quota's value is still unknown, and raising it is the fuller fix.

## Release

Done in the two batches below: no quota errors, all seven started on 0.25 CPU, `verifyChefVoicePurchase` and
`transcribeChefVoice` answered 401 after each. No real notification or signed-in upload has been tried since.

Deploy only the seven, by name, in two batches, never right after another functions deploy. Between
batches, check that `verifyChefVoicePurchase` and `transcribeChefVoice` answer 401, not 503:

1. `functions:chefvoice-notifications:` + `notifyDirectMessage`, `notifyRecipeLike`, `notifyNewFollower`, `cleanupBlockedSocialRelationship`
2. `functions:chefvoice-notifications:` + `notifyRecipeComment`, `notifyCommentReply`, `consumeChefVoiceStorageUploadPermit`

Tests: notification gates 121 / 0 (new: `notifications/trigger-cpu.test.js`), rules emulator 87 / 0.
