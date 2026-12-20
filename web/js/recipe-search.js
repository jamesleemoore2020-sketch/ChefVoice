// Finding a recipe in the chef's own library. Port of app/.../util/RecipeSearch.kt: every word
// typed has to begin a word of the title, the description, a tag or an ingredient.
import { searchWords } from './chef-search.js';

export function recipeMatches(recipe,query){
  const wanted=searchWords(query);
  if(!wanted.length)return true;
  const words=[recipe?.title,recipe?.description,...(recipe?.tags||[]),...(recipe?.ingredients||[]).map(i=>i?.name)]
    .flatMap(searchWords);
  return wanted.every(part=>words.some(word=>word.startsWith(part)));
}
