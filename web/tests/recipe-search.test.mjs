import test from 'node:test';
import assert from 'node:assert/strict';
import { recipeMatches } from '../js/recipe-search.js';

const pasta={title:'Garlic Pasta',description:'A quick dinner',tags:['Weeknight'],ingredients:[{name:'jalapeño'}]};

test('every word typed has to begin a word of the recipe',()=>{
  assert.ok(recipeMatches(pasta,'gar pas'));
  assert.ok(recipeMatches(pasta,'PASTA garlic'));
  assert.ok(!recipeMatches(pasta,'garlic beef'));
  assert.ok(!recipeMatches(pasta,'arlic'));
});
test('ingredients, tags and descriptions are searched without their accents',()=>{
  for(const q of ['jalapeno','weeknight','quick dinner',''])assert.ok(recipeMatches(pasta,q),q);
  assert.ok(!recipeMatches({},'soup'),'a recipe missing every field does not throw');
});
