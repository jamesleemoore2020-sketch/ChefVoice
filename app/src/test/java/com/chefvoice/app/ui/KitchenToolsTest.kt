package com.chefvoice.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import com.chefvoice.app.data.RecipeRepository
import com.chefvoice.app.model.Ingredient
import com.chefvoice.app.model.Meal
import com.chefvoice.app.model.Recipe
import com.google.firebase.FirebaseApp
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Search, ticking off ingredients, the meal plan and links shared into ChefVoice (0.11.22). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class KitchenToolsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var appState: ChefAppState
    private var sharedText by mutableStateOf("")

    private val pasta = Recipe(
        id = "tools-pasta", title = "Tomato pasta", servings = 2,
        ingredients = listOf(Ingredient(quantity = "200", unit = "g", name = "spaghetti"), Ingredient(quantity = "2", unit = "tbsp", name = "olive oil")),
        steps = listOf("Boil the pasta.")
    )
    private val beans = Recipe(
        id = "tools-beans", title = "Slow beans", servings = 4,
        ingredients = listOf(Ingredient(quantity = "500", unit = "g", name = "beans")), steps = listOf("Simmer.")
    )

    @Before
    fun startApp() {
        assertTrue("Firebase must stay uninitialised in these tests", FirebaseApp.getApps(compose.activity).isEmpty())
        compose.setContent {
            ChefVoiceApp(
                createAppState = { context -> ChefAppState(context).also { appState = it } },
                pendingSharedText = sharedText,
                onSharedTextConsumed = { sharedText = "" }
            )
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        onUi { appState.saveRecipe(pasta); appState.saveRecipe(beans) }
    }

    private fun onUi(block: () -> Unit) {
        compose.runOnUiThread(block)
        compose.waitForIdle()
    }

    private fun openTab(label: String) {
        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab) and hasContentDescription(label, substring = true)).performClick()
        compose.waitForIdle()
    }

    private fun scrollTo(text: String) = compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))

    @Test
    fun searchFindsARecipeByWhatIsInIt() {
        compose.onNode(hasSetTextAction()).performTextInput("olive")
        compose.waitForIdle()
        scrollTo("Tomato pasta")
        compose.onNodeWithText("Tomato pasta").assertIsDisplayed()
        compose.onAllNodesWithText("Slow beans").assertCountEquals(0)
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.waitForIdle()
        scrollTo("Slow beans")
    }

    @Test
    fun anIngredientTicksOffAndTheTicksCanBeCleared() {
        onUi { appState.openRecipe(pasta) }
        scrollTo("200 g spaghetti")
        val line = compose.onNode(hasText("200 g spaghetti") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        line.assertIsOff().performClick()
        compose.waitForIdle()
        line.assertIsOn()
        scrollTo("Clear ticks")
        compose.onNodeWithText("Clear ticks").performClick()
        compose.waitForIdle()
        assertTrue(appState.gatheredIngredients(pasta.id).isEmpty())
    }

    /** "As" and "Imperia" were all that fitted before. */
    @Test
    fun theUnitChoicesShowTheirWholeLabelOnANarrowPhone() {
        onUi { appState.openRecipe(pasta) }
        scrollTo("As written")
        for (label in listOf("As written", "Metric", "Imperial")) {
            val results = mutableListOf<TextLayoutResult>()
            compose.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            val layout = results.single()
            assertEquals("$label wraps", 1, layout.lineCount)
            assertTrue("$label is cut off", layout.multiParagraph.intrinsics.maxIntrinsicWidth <= layout.layoutInput.constraints.maxWidth)
        }
    }

    @Test
    fun aPlannedMealIsKeptAndShoppedForOnce() {
        val today = LocalDate.now()
        onUi {
            appState.recipeView = appState.recipeViewFor(pasta).copy(servings = 4)
            appState.planRecipe(pasta, today, Meal.DINNER)
            appState.showMealPlan = true
        }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Tomato pasta"))
        assertEquals(listOf(pasta.id), RecipeRepository(compose.activity).loadMealPlan().map { it.recipeId })
        compose.onNodeWithText("Shop for this week").performClick()
        compose.waitForIdle()
        // Planned for four, so twice what the recipe for two says.
        assertEquals(listOf("400", "4"), appState.shoppingItems.map { it.quantity })
        compose.onNodeWithText("Shop for this week").performClick()
        compose.waitForIdle()
        assertEquals("the same plan is not bought twice", listOf("400", "4"), appState.shoppingItems.map { it.quantity })
        assertTrue(appState.mealPlan.single().shopped)
    }

    @Test
    fun theRecipePagePlansTheMeal() {
        onUi { appState.openRecipe(pasta) }
        compose.onNodeWithContentDescription("Add to meal plan").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Tomorrow").performClick()
        compose.onNodeWithText("Lunch").performClick()
        compose.onNodeWithText("Add to plan").performClick()
        compose.waitForIdle()
        val planned = appState.mealPlan.single()
        assertEquals(LocalDate.now().plusDays(1).toString(), planned.date)
        assertEquals(Meal.LUNCH, planned.meal)
    }

    @Test
    fun aSharedLinkOpensTheImportScreenAndWaitsForTheChef() {
        onUi { sharedText = "Look at this! https://example.com/soup" }
        compose.onNodeWithText("https://example.com/soup").assertIsDisplayed()
        assertFalse("nothing is fetched until Import is tapped", appState.recipeImportBusy)
        assertEquals("", sharedText)
    }

    @Test
    fun aSharedLinkWaitsForTheRecipeBeingCreated() {
        openTab("Create")
        onUi { sharedText = "https://example.com/soup" }
        compose.onNodeWithText("Your link is waiting").assertIsDisplayed()
        assertFalse(appState.showRecipeImport)
        compose.onNodeWithText("OK").performClick()
        compose.waitForIdle()
        openTab("Recipes")
        assertTrue(appState.showRecipeImport)
    }
}
