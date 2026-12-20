package com.chefvoice.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chefvoice.app.model.Meal
import com.chefvoice.app.model.MealPlanEntry
import com.chefvoice.app.model.Recipe
import com.chefvoice.app.util.MealPlanner
import com.chefvoice.app.util.RecipeSearch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

private fun dayLabel(day: LocalDate, today: LocalDate): String = when (day) {
    today -> "Today"
    today.plusDays(1) -> "Tomorrow"
    else -> day.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
}

private fun shortDate(day: LocalDate): String = day.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))

/** A week of meals, and one button that turns what is left of it into a shopping list. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MealPlanScreen(
    entries: List<MealPlanEntry>,
    recipes: List<Recipe>,
    recipeFor: (MealPlanEntry) -> Recipe?,
    message: String,
    onDismissMessage: () -> Unit,
    onBack: () -> Unit,
    onPlan: (Recipe, LocalDate, Meal) -> Unit,
    onRemove: (String) -> Unit,
    onOpen: (Recipe) -> Unit,
    onShop: (List<LocalDate>) -> Unit,
    onOpenShoppingList: () -> Unit,
    today: LocalDate = LocalDate.now()
) {
    // Saved, so opening a planned recipe and coming back lands on the same week.
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    var addingTo by remember { mutableStateOf<LocalDate?>(null) }
    val week = remember(weekOffset, today) {
        MealPlanner.weekOf(today.plusWeeks(weekOffset.toLong()), WeekFields.of(Locale.getDefault()).firstDayOfWeek)
    }
    // Opens at today: the days already gone are a scroll back, not the first thing seen.
    val days = androidx.compose.foundation.lazy.rememberLazyListState(week.indexOf(today).coerceAtLeast(0))
    Scaffold(topBar = { TopAppBar(title = { Text("Meal plan") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { weekOffset-- }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous week") }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        when (weekOffset) { 0 -> "This week"; 1 -> "Next week"; -1 -> "Last week"; else -> "Week of ${shortDate(week.first())}" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${shortDate(week.first())} – ${shortDate(week.last())}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { weekOffset++ }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next week") }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.weight(1f), state = days, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(week, key = { it.toString() }) { day ->
                    val planned = MealPlanner.on(entries, day)
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (day == today) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = if (planned.isEmpty()) 6.dp else 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }, verticalAlignment = Alignment.CenterVertically) {
                                    Text(dayLabel(day, today), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(shortDate(day), style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { addingTo = day }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add a meal on ${dayLabel(day, today)}", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            planned.forEach { entry -> PlannedMealRow(entry, recipeFor(entry), onOpen, onRemove) }
                        }
                    }
                }
                item { Spacer(Modifier.height(4.dp)) }
            }
            if (message.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(message, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { onDismissMessage(); onOpenShoppingList() }) { Text("View list") }
                }
            }
            Button(
                enabled = week.any { !it.isBefore(today) && MealPlanner.on(entries, it).isNotEmpty() },
                onClick = { onShop(week) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 52.dp)
            ) { IconText(Icons.Rounded.ShoppingCart, "Shop for this week") }
        }
    }
    addingTo?.let { day ->
        AddMealDialog(
            title = "${dayLabel(day, today)}, ${shortDate(day)}",
            recipes = recipes,
            onDismiss = { addingTo = null },
            onPick = { recipe, meal -> onPlan(recipe, day, meal); addingTo = null }
        )
    }
}

@Composable
private fun PlannedMealRow(entry: MealPlanEntry, recipe: Recipe?, onOpen: (Recipe) -> Unit, onRemove: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                .clickable(enabled = recipe != null, role = Role.Button) { recipe?.let(onOpen) }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecipeThumb(recipe, 52)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.meal.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(recipe?.title ?: entry.recipeTitle, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (recipe == null) "No longer in your recipes" else "Serves ${entry.servings}${if (entry.shopped) " · on your shopping list" else ""}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        IconButton(onClick = { onRemove(entry.id) }) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove ${entry.recipeTitle} from the plan")
        }
    }
}

/** A recipe's picture small, or a plate when it has none. */
@Composable
internal fun RecipeThumb(recipe: Recipe?, sizeDp: Int) {
    val shape = RoundedCornerShape(14.dp)
    val photo = recipe?.media?.firstOrNull()
    if (photo != null) MediaPicture(photo, null, Modifier.size(sizeDp.dp).clip(shape))
    else Surface(Modifier.size(sizeDp.dp), shape = shape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun MealChips(selected: Meal, onSelect: (Meal) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Meal.entries.forEach { meal -> FilterChip(selected = meal == selected, onClick = { onSelect(meal) }, label = { Text(meal.label) }) }
    }
}

@Composable
private fun AddMealDialog(title: String, recipes: List<Recipe>, onDismiss: () -> Unit, onPick: (Recipe, Meal) -> Unit) {
    var meal by remember { mutableStateOf(Meal.DINNER) }
    var query by remember { mutableStateOf("") }
    val found = remember(recipes, query) { RecipeSearch.filter(recipes, query) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MealChips(meal) { meal = it }
                if (recipes.isEmpty()) {
                    Text("Create or save a recipe first, then plan it here.")
                } else {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search your recipes") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (found.isEmpty()) Text("No recipe matches “${query.trim()}”.")
                    LazyColumn(Modifier.heightIn(max = 320.dp)) {
                        items(found, key = { it.id }) { recipe ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .clickable(role = Role.Button) { onPick(recipe, meal) }.padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RecipeThumb(recipe, 44)
                                Spacer(Modifier.width(12.dp))
                                Text(recipe.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/** From a recipe: which day, which meal. */
@Composable
internal fun PlanRecipeDialog(recipeTitle: String, servings: Int, onDismiss: () -> Unit, onPlan: (LocalDate, Meal) -> Unit) {
    val today = remember { LocalDate.now() }
    var day by remember { mutableStateOf(today) }
    var meal by remember { mutableStateOf(Meal.DINNER) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to meal plan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("$recipeTitle · Serves $servings")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(14) { ahead ->
                        val option = today.plusDays(ahead.toLong())
                        FilterChip(
                            selected = option == day,
                            onClick = { day = option },
                            label = {
                                Text(
                                    if (ahead < 2) dayLabel(option, today)
                                    else option.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())),
                                    modifier = Modifier.semantics { contentDescription = "${dayLabel(option, today)} ${shortDate(option)}" }
                                )
                            }
                        )
                    }
                }
                MealChips(meal) { meal = it }
            }
        },
        confirmButton = { Button(onClick = { onPlan(day, meal) }) { Text("Add to plan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
