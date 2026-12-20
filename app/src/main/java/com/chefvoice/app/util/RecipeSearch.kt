package com.chefvoice.app.util

import com.chefvoice.app.model.Recipe

/**
 * Finding a recipe in the chef's own library. Every word typed has to begin a word of the title,
 * the description, a tag or an ingredient, so "gar pas" finds garlic pasta. Words are read the
 * way chef search reads them ([ChefSearch.searchWords]): accents, case and punctuation dropped.
 */
object RecipeSearch {
    fun matches(recipe: Recipe, query: String): Boolean {
        val wanted = ChefSearch.searchWords(query)
        if (wanted.isEmpty()) return true
        val words = buildList {
            addAll(ChefSearch.searchWords(recipe.title))
            addAll(ChefSearch.searchWords(recipe.description))
            recipe.tags.forEach { addAll(ChefSearch.searchWords(it)) }
            recipe.ingredients.forEach { addAll(ChefSearch.searchWords(it.name)) }
        }
        return wanted.all { part -> words.any { it.startsWith(part) } }
    }

    /** Title matches first; within each group the library's own order is kept. */
    fun filter(recipes: List<Recipe>, query: String): List<Recipe> {
        val wanted = ChefSearch.searchWords(query)
        if (wanted.isEmpty()) return recipes
        return recipes.filter { matches(it, query) }.sortedBy { recipe ->
            val title = ChefSearch.searchWords(recipe.title)
            if (wanted.all { part -> title.any { it.startsWith(part) } }) 0 else 1
        }
    }
}
