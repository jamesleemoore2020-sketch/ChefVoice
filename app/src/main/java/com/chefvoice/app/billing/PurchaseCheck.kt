package com.chefvoice.app.billing

/** What the backend said about one Play purchase. */
internal enum class PurchaseCheck { ACTIVE, INACTIVE, FAILED }

/** What the app does about it. A blank [problem] means there is nothing to tell the chef. */
internal data class PurchaseOutcome(val acknowledge: Boolean, val problem: String)

/**
 * Decides what happens after verifyChefVoicePurchase answers, or fails to.
 *
 * Only a purchase the backend turned into an entitlement is acknowledged. Google Play
 * refunds one that stays unacknowledged for three days, so acknowledging a purchase that
 * granted nothing would keep the chef's money for nothing.
 *
 * [alreadyAcknowledged] purchases were verified before: failing to re-check one at sign-in
 * takes nothing away (the entitlement is already written), so it is not worth a message.
 */
internal fun purchaseOutcome(check: PurchaseCheck, alreadyAcknowledged: Boolean): PurchaseOutcome = when {
    check == PurchaseCheck.ACTIVE -> PurchaseOutcome(acknowledge = !alreadyAcknowledged, problem = "")
    alreadyAcknowledged -> PurchaseOutcome(acknowledge = false, problem = "")
    check == PurchaseCheck.INACTIVE -> PurchaseOutcome(
        acknowledge = false,
        problem = "Google Play does not show this purchase as active yet, so ChefVoice Pro was not turned on. " +
            "Check its status in Google Play, then try again."
    )
    else -> PurchaseOutcome(
        acknowledge = false,
        problem = "Google Play accepted your purchase, but ChefVoice could not confirm it, so Pro is not on yet. " +
            "You do not need to buy it again. Check your connection and try again; ChefVoice also checks each time it " +
            "opens. Google Play normally refunds a purchase that is not confirmed within 3 days."
    )
}
