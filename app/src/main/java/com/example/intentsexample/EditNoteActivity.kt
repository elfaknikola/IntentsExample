package com.example.intentsexample

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.intentsexample.ui.EditNoteScreen

class EditNoteActivity : ComponentActivity() {

    private var noteIndex: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        noteIndex = intent.getIntExtra(EXTRA_INDEX, -1)

        val initialSubject = intent.getStringExtra(EXTRA_SUBJECT).orEmpty()
        val initialText = intent.getStringExtra(EXTRA_TEXT).orEmpty()

        setContent {
            MaterialTheme {
                EditNoteScreen(
                    initialSubject = initialSubject,
                    initialText = initialText,
                    isEditMode = noteIndex != -1,
                    onSaveClick = { subject, text ->
                        saveNote(subject, text)
                    },
                    onShareClick = { subject, text ->
                        shareNote(subject, text)
                    },
                    onCancelClick = {
                        cancelEditing()
                    }
                )
            }
        }
    }

    private fun saveNote(subject: String, text: String) {
        val resultIntent = Intent().apply {
            putExtra(EXTRA_INDEX, noteIndex)
            putExtra(EXTRA_SUBJECT, subject)
            putExtra(EXTRA_TEXT, text)
        }

        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    private fun shareNote(subject: String, text: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, "$subject\n\n$text")
        }

        val chooserIntent = Intent.createChooser(
            shareIntent,
            "Share note"
        )

        startActivity(chooserIntent)
    }

    private fun cancelEditing() {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    companion object {
        const val EXTRA_INDEX = "extra_index"
        const val EXTRA_SUBJECT = "extra_subject"
        const val EXTRA_TEXT = "extra_text"
    }
}