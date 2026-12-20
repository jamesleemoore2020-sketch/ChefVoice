package com.chefvoice.app.util

import com.chefvoice.app.model.Ingredient
import com.chefvoice.app.model.Recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeSearchTest {
    private val pasta = Recipe(
        id = "pasta", title = "Garlic Pasta", description = "A quick dinner", tags = listOf("Weeknight"),
        ingredients = listOf(Ingredient(name = "jalapeño")), steps = emptyList()
    )
    private val chicken = Recipe(
        id = "chicken", title = "Roast Chicken", description = "", tags = emptyList(),
        ingredients = listOf(Ingredient(name = "garlic"), Ingredient(name = "pasta water")), steps = emptyList()
    )

    @Test fun `every word typed has to begin a word of the recipe`() {
        assertTrue(RecipeSearch.matches(pasta, "gar pas"))
        assertTrue(RecipeSearch.matches(pasta, "PASTA garlic"))
        assertFalse(RecipeSearch.matches(pasta, "garlic beef"))
        assertFalse("the middle of a word is not a match", RecipeSearch.matches(pasta, "arlic"))
    }

    @Test fun `ingredients tags and descriptions are searched without their accents`() {
        assertTrue(RecipeSearch.matches(pasta, "jalapeno"))
        assertTrue(RecipeSearch.matches(pasta, "weeknight"))
        assertTrue(RecipeSearch.matches(pasta, "quick dinner"))
    }

    @Test fun `a title match comes before an ingredient match and an empty search keeps everything`() {
        assertEquals(listOf(pasta, chicken), RecipeSearch.filter(listOf(chicken, pasta), "garlic"))
        assertEquals(listOf(chicken, pasta), RecipeSearch.filter(listOf(chicken, pasta), "  "))
    }
}
