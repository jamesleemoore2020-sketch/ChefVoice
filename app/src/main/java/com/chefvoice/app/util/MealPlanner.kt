package com.chefvoice.app.util

import com.chefvoice.app.model.Meal
import com.chefvoice.app.model.MealPlanEntry
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** The meal plan's date arithmetic, apart from any screen. Dates are ISO days ("2026-12-19"). */
object MealPlanner {
    private const val KEEP_PAST_DAYS = 60L

    fun weekOf(day: LocalDate, firstDay: DayOfWeek): List<LocalDate> {
        val start = day.with(TemporalAdjusters.previousOrSame(firstDay))
        return List(7) { start.plusDays(it.toLong()) }
    }

    fun on(entries: List<MealPlanEntry>, day: LocalDate): List<MealPlanEntry> =
        entries.filter { it.date == day.toString() }.sortedWith(compareBy({ it.meal.ordinal }, { it.addedAt }))

    /** Old weeks are dropped so the stored plan cannot grow for ever. An unreadable day goes too. */
    fun prune(entries: List<MealPlanEntry>, today: LocalDate): List<MealPlanEntry> {
        val oldest = today.minusDays(KEEP_PAST_DAYS)
        return entries.filter { entry ->
            runCatching { LocalDate.parse(entry.date) }.getOrNull()?.let { !it.isBefore(oldest) } == true
        }
    }

    /** What "Add to shopping list" still has to add: never the past, and never the same plan twice. */
    fun toShop(entries: List<MealPlanEntry>, week: List<LocalDate>, today: LocalDate): List<MealPlanEntry> =
        week.filter { !it.isBefore(today) }.flatMap { on(entries, it) }.filter { !it.shopped }

    fun mealFrom(name: String): Meal = Meal.entries.firstOrNull { it.name == name } ?: Meal.DINNER
}
