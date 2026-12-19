package com.chefvoice.app.billing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PurchaseCheckTest {
    @Test
    fun aVerifiedPurchaseIsAcknowledgedOnceAndQuietly() {
        assertEquals(PurchaseOutcome(true, ""), purchaseOutcome(PurchaseCheck.ACTIVE, alreadyAcknowledged = false))
        assertEquals(PurchaseOutcome(false, ""), purchaseOutcome(PurchaseCheck.ACTIVE, alreadyAcknowledged = true))
    }

    @Test
    fun aPurchaseThatCouldNotBeCheckedTellsTheBuyerAndIsNotAcknowledged() {
        val outcome = purchaseOutcome(PurchaseCheck.FAILED, alreadyAcknowledged = false)
        assertFalse(outcome.acknowledge)
        assertTrue(outcome.problem.contains("do not need to buy it again"))
    }

    @Test
    fun aPurchaseThatGrantedNothingIsNotAcknowledged() {
        val outcome = purchaseOutcome(PurchaseCheck.INACTIVE, alreadyAcknowledged = false)
        assertFalse(outcome.acknowledge)
        assertTrue(outcome.problem.contains("not turned on"))
    }

    @Test
    fun anOldPurchaseFailingItsRecheckSaysNothing() {
        for (check in listOf(PurchaseCheck.FAILED, PurchaseCheck.INACTIVE)) {
            assertEquals(PurchaseOutcome(false, ""), purchaseOutcome(check, alreadyAcknowledged = true))
        }
    }
}
