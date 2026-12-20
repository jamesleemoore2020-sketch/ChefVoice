'use strict';

// A Community card's title and its like/comment/share/save column must share a row. In opposite
// corners of the card, a long title ran under the buttons (seen on a phone, 2026-12-19).

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const ui = fs.readFileSync(path.join(__dirname, '..', 'app/src/main/java/com/chefvoice/app/ui/ChefVoiceApp.kt'), 'utf8');

test('the title takes only the width the actions leave', () => {
  const start = ui.indexOf('HeartBurstOverlay(heartTrigger, Modifier.align(Alignment.Center))');
  const end = ui.indexOf('contentDescription = "Save to cookbook"', start);
  assert.ok(start >= 0 && end > start, 'Community card not found');
  const card = ui.slice(start, end);
  const row = card.indexOf('Row(', card.indexOf('One row, not two opposite corners'));
  const weight = card.indexOf('Box(Modifier.weight(1f))', row);
  const title = card.indexOf('Text(recipe.title', weight);
  const like = card.indexOf('onClick = { onLike(recipe) }', title);
  assert.ok(row > 0 && weight > row && title > weight && like > title, 'row, weighted title, then actions');
  assert.doesNotMatch(card, /Alignment\.Bottom(Start|End)/);
});
