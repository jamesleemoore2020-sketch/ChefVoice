'use strict';

// Which triggers ask Cloud Run for a quarter CPU, and why the rest must not.
// See FUNCTION_CPU_2026-12-19.md.

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const source = fs.readFileSync(path.join(__dirname, 'functions', 'index.js'), 'utf8');
// Each export's own options: the text from its name to the start of its handler.
const options = new Map([...source.matchAll(/^exports\.(\w+) = \w+\(([\s\S]*?)async/gm)].map((m) => [m[1], m[2]]));

test('a fractional CPU always comes with one event at a time, as Cloud Run requires', () => {
  assert.match(source, /const SMALL_TRIGGER = Object\.freeze\(\{ cpu: 0\.25, concurrency: 1 \}\);/);
  assert.equal(source.match(/\bcpu:/g).length, 1, 'CPU is set in one place');
});

test('only the once-per-action triggers are small; bulk and fan-out ones share a full CPU', () => {
  assert.equal(options.size, 20);
  const small = [...options].filter(([, text]) => text.includes('...SMALL_TRIGGER')).map(([name]) => name).sort();
  assert.deepEqual(small, [
    'cleanupBlockedSocialRelationship', 'consumeChefVoiceStorageUploadPermit', 'notifyCommentReply',
    'notifyDirectMessage', 'notifyNewFollower', 'notifyRecipeComment', 'notifyRecipeLike',
  ]);
});
