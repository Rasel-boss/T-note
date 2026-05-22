package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.NoteDatabase
import com.example.data.NoteRepository
import com.example.ui.NoteViewModel
import com.example.ui.screens.NotesMainScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun testAppFlowAndVisualElements() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, NoteDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val repository = NoteRepository(db.noteDao())
    val viewModel = NoteViewModel(repository)

    composeTestRule.setContent {
      MyApplicationTheme {
        NotesMainScreen(viewModel = viewModel)
      }
    }

    // 1. Verify search bar is displayed
    composeTestRule.onNodeWithTag("search_bar_input").assertExists()

    // 2. Click the Floating Action Button to add a note
    composeTestRule.onNodeWithTag("add_note_fab").performClick()

    // 3. Type text into note title and content
    composeTestRule.onNodeWithTag("note_title_input").performTextInput("Testing Notes Main Flow")
    composeTestRule.onNodeWithTag("note_content_input").performTextInput("This is compiled and verified dynamically.")

    // 4. Input some tags
    composeTestRule.onNodeWithTag("tags_input_field").performTextInput("work, personal")

    // 5. Verify and save note using save button
    composeTestRule.onNodeWithTag("save_note_button").performClick()

    // 6. Verify visual existence back on screen
    composeTestRule.onNodeWithTag("search_bar_input").assertExists()
    
    // Take a reference screenshot to confirm visual correctness
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")

    db.close()
  }
}
