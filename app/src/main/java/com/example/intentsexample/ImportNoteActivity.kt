package com.example.intentsexample

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

class ImportNoteActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val importedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()

        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

            if (importedText.isNotBlank()) {
                putExtra(MainActivity.EXTRA_IMPORTED_TEXT, importedText)
            }
        }

        startActivity(mainIntent)
        finish()
    }
}