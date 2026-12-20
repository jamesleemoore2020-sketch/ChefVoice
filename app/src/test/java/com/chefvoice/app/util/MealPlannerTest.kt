package com.chefvoice.app.util

import com.chefvoice.app.model.Meal
import com.chefvoice.app.model.MealPlanEntry
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class MealPlannerTest {
    private val saturday = LocalDate.of(2026, 12, 19)
    private fun entry(id: String, day: LocalDate, meal: Meal = Meal.DINNER, shopped: Boolean = false, at: Long = 0) =
        MealPlanEntry(id = id, date = day.toString(), meal = meal, shopped = shopped, addedAt = at)

    @Test fun `a week starts on the phone's own first day`() {
        assertEquals(LocalDate.of(2026, 12, 13), MealPlanner.weekOf(saturday, DayOfWeek.SUNDAY).first())
        assertEquals(LocalDate.of(2026, 12, 14), MealPlanner.weekOf(saturday, DayOfWeek.MONDAY).first())
        assertEquals(LocalDate.of(2027, 1, 3), MealPlanner.weekOf(LocalDate.of(2027, 1, 1), DayOfWeek.MONDAY).last())
    }

    @Test fun `a day lists its meals in eating order`() {
        val entries = listOf(entry("d", saturday), entry("b2", saturday, Meal.BREAKFAST, at = 2), entry("b1", saturday, Meal.BREAKFAST, at = 1), entry("x", saturday.plusDays(1)))
        assertEquals(listOf("b1", "b2", "d"), MealPlanner.on(entries, saturday).map { it.id })
    }

    @Test fun `shopping skips the past and whatever is already on the list`() {
        val week = MealPlanner.weekOf(saturday, DayOfWeek.MONDAY)
        val entries = listOf(entry("past", saturday.minusDays(1)), entry("today", saturday), entry("done", saturday, shopped = true), entry("next", saturday.plusDays(3)))
        assertEquals(listOf("today"), MealPlanner.toShop(entries, week, saturday).map { it.id })
    }

    @Test fun `old and unreadable days are dropped`() {
        val entries = listOf(entry("old", saturday.minusDays(61)), entry("kept", saturday.minusDays(60)), MealPlanEntry(id = "bad", date = "soon"))
        assertEquals(listOf("kept"), MealPlanner.prune(entries, saturday).map { it.id })
    }
}
