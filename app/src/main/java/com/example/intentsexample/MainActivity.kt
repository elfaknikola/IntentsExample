package com.example.intentsexample

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateListOf
import com.example.intentsexample.ui.NotesScreen

class MainActivity : ComponentActivity() {

    private val notes = mutableStateListOf<Note>()

    private val noteActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data ?: return@registerForActivityResult

                val index = data.getIntExtra(EditNoteActivity.EXTRA_INDEX, -1)
                val subject = data.getStringExtra(EditNoteActivity.EXTRA_SUBJECT).orEmpty()
                val text = data.getStringExtra(EditNoteActivity.EXTRA_TEXT).orEmpty()

                val note = Note(subject, text)

                if (index == -1) {
                    notes.add(note)
                } else {
                    notes[index] = note
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleImportedNote(intent)

        setContent {
            MaterialTheme {
                NotesScreen(
                    notes = notes,
                    onAddNoteClick = {
                        openAddNoteScreen()
                    },
                    onNoteClick = { note, index ->
                        openEditNoteScreen(note, index)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleImportedNote(intent)
    }

    private fun handleImportedNote(intent: Intent?) {
        val importedText = intent
            ?.getStringExtra(EXTRA_IMPORTED_TEXT)
            .orEmpty()

        if (importedText.isNotBlank()) {
            notes.add(
                Note(
                    subject = "Imported note",
                    text = importedText
                )
            )

            intent?.removeExtra(EXTRA_IMPORTED_TEXT)
        }
    }

    private fun openAddNoteScreen() {
        val intent = Intent(this, EditNoteActivity::class.java)
        noteActivityLauncher.launch(intent)
    }

    private fun openEditNoteScreen(note: Note, index: Int) {
        val intent = Intent(this, EditNoteActivity::class.java).apply {
            putExtra(EditNoteActivity.EXTRA_INDEX, index)
            putExtra(EditNoteActivity.EXTRA_SUBJECT, note.subject)
            putExtra(EditNoteActivity.EXTRA_TEXT, note.text)
        }

        noteActivityLauncher.launch(intent)
    }

    companion object {
        const val EXTRA_IMPORTED_TEXT = "extra_imported_text"
    }
}