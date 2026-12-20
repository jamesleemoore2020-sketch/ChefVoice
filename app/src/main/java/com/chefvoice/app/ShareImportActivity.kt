package com.chefvoice.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Where a browser's Share button hands ChefVoice a recipe link. It draws nothing: it passes the
 * text to the one MainActivity and goes.
 *
 * The share filter is not on MainActivity itself, because Android opens a share target inside the
 * sharing app's task. That would be a second MainActivity with its own copy of the library, and
 * whichever copy saved last would overwrite the other's recipes.
 */
class ShareImportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent?.takeIf { it.action == Intent.ACTION_SEND }
            ?.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty().trim()
        if (text.isNotEmpty()) {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .putExtra(EXTRA_SHARED_TEXT, text.take(MAX_SHARED_TEXT))
            )
        }
        finish()
    }

    companion object {
        const val EXTRA_SHARED_TEXT = "chefvoice_shared_text"
        private const val MAX_SHARED_TEXT = 4096
    }
}
