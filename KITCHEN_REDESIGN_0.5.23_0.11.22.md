# Kitchen redesign: look, search, ticks, meal plan, share-in (PWA 0.5.23 / Android 0.11.22)

A review against ReciMe, Paprika, Samsung Food and Recipe Diary (2026-12-19) found ChefVoice fast
but plainer than its rivals and short of features they all have. This release answers that list.

## Android

- **Icons.** Emoji became Material icons (`material-icons-extended`, shrunk by R8; the AAB grew by
  about 0.26 MB in all). Live reactions stay emoji: they are the reaction, not a label for one.
- **Recipes.** One scrolling page: a Create card, Import / Shopping / Meal plan tiles, search, then
  photo cards. The old buttons were pinned and kept a third of the screen from the recipes. Search
  (`util/RecipeSearch.kt`) wants every word typed to begin a word of the title, description, tags
  or ingredients.
- **Recipe page.** Large swipeable photo (tap for the whole picture), facts, and Like / Save /
  Share / Plan / Collect together under the title. ChefVoice Review shows only where there is a
  recording to check. "As written / Metric / Imperial" no longer clip.
- **Ticking ingredients**, per recipe, for as long as the app runs.
- **Meal plan** (`ui/MealPlanScreen.kt`, `util/MealPlanner.kt`): a week of breakfasts, lunches and
  dinners, kept on the phone like collections. "Shop for this week" adds each plan's ingredients
  at its planned servings, once, from today on. Plans over 60 days old are dropped.
- **Share a recipe link into ChefVoice.** `ShareImportActivity` receives it and passes it to the one
  MainActivity. It is not a filter on MainActivity because Android would open a second copy in the
  browser's task, and the last copy to save would overwrite the other's recipes. The link is filled
  in, never fetched, until Import is tapped, and it waits while a recipe is being created, cooked
  or broadcast, because opening Import would end that.
- **Create** has one big microphone, which pulses only while listening. **Profile** starts with the
  chef; the edit fields fold away; Appearance moved down. Wording is plainer throughout.
- Tabs keep their scroll position when a recipe is opened over them, and screens fade in. It is not a
  cross-fade: that would keep the leaving screen composed, and Create and Live must release the
  microphone at once.

## PWA

- Search over the chef's own recipes (`js/recipe-search.js`, the same rule as Android), ingredient
  ticks, line icons in the tab bar, units on one line, a darker hero, plainer wording.
- **Fixed:** a recipe that was not published never showed its own photos, only the stock cover,
  although they were saved in the browser. Both the list and the recipe page now show them.
- Not here yet: the meal plan.

## Not changed

Parser, golden corpus, Firestore and Storage rules, Functions, Live signaling, Second Pass matching
and App Check. "6 clove" still reads as captured.

## Checks

PWA 383 / 0, jsdom 74 / 35 / 18 / 56, e2e 35 / 0, Android 291 / 0 (2 skipped), notification gates
122 / 0, billing 17 / 0. `KitchenToolsTest` drives search, ticks, the plan and shared links through
the real app at 360 dp. The signed release builds. **Not yet run on a phone.** Nothing deployed.
