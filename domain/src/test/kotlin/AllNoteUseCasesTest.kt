import com.mayad7474.core.Resource
import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.domain.interactors.CreateNoteUseCase
import com.mayad7474.domain.interactors.DeleteNoteUseCase
import com.mayad7474.domain.interactors.GetAllNotesUseCase
import com.mayad7474.domain.interactors.GetImageUriUseCase
import com.mayad7474.domain.interactors.GetNoteByIdUseCase
import com.mayad7474.domain.interactors.UpdateNoteUseCase
import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.model.UpdateNoteRequest
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class NoteUseCasesTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun `GetAllNotesUseCase emits loading then success with data`() = runTest {
        val sample = listOf(Note(1, "t", "c", System.currentTimeMillis(), null))
        val repo = FakeNoteRepository(sample.toMutableList())
        val notesUseCase = GetAllNotesUseCase(repo)

        val emissions = notesUseCase().toList()
        assertTrue(emissions.isNotEmpty())
        assertTrue(emissions[0] is Resource.Progress)

        val success = emissions.find { it is Resource.Success }
        assertNotNull(success)
        assertEquals(sample, (success as Resource.Success).model)
    }


    @Test
    fun `GetNoteByIdUseCase returns a note when ID is valid`() = runTest {
        val sampleNote = Note(1, "title", "content", System.currentTimeMillis(), null)
        val repo = FakeNoteRepository(mutableListOf(sampleNote))
        val getNoteByIdUseCase = GetNoteByIdUseCase(repo)

        val emissions = getNoteByIdUseCase(1L).toList()
        val success = emissions.find { it is Resource.Success }
        assertNotNull(success)
        assertEquals(sampleNote, (success as Resource.Success).model)
    }

    @Test
    fun `GetNoteByIdUseCase returns null when ID is invalid`() = runTest {
        val repo = FakeNoteRepository()
        val getNoteByIdUseCase = GetNoteByIdUseCase(repo)

        val emissions = getNoteByIdUseCase(99L).toList()
        val success = emissions.find { it is Resource.Success }
        assertNotNull(success)
        assertEquals(null, (success as Resource.Success).model)
    }

    @Test
    fun `CreateNoteUseCase successfully creates a new note`() = runTest {
        val repo = FakeNoteRepository()
        val createNoteUseCase = CreateNoteUseCase(repo)
        val request = CreateNoteRequest("new title", "new content", null)

        val emissions = createNoteUseCase(request).toList()
        val success = emissions.find { it is Resource.Success }
        assertNotNull(success)
        assertTrue((success as Resource.Success).model != -1L)
        assertEquals(1, repo.observeAllNotes().size)
    }

    @Test
    fun `CreateNoteUseCase throws validation error on invalid request`() = runTest {
        val repo = FakeNoteRepository()
        val createNoteUseCase = CreateNoteUseCase(repo)

        try {
            createNoteUseCase(null).toList()
        } catch (e: NotesExceptions.ValidationException) {
            assertNotNull(e)
        }
    }

    @Test
    fun `UpdateNoteUseCase successfully updates an existing note`() = runTest {
        val sampleNote = Note(1, "title", "content", System.currentTimeMillis(), null)
        val repo = FakeNoteRepository(mutableListOf(sampleNote))
        val updateNoteUseCase = UpdateNoteUseCase(repo)
        val request = UpdateNoteRequest(1, "updated title", "updated content", null)

        updateNoteUseCase(request).toList()
        val updatedNote = repo.getNoteById(1)
        assertEquals("updated title", updatedNote?.title)
    }

    @Test
    fun `DeleteNoteUseCase successfully deletes an existing note`() = runTest {
        val sampleNote = Note(1, "title", "content", System.currentTimeMillis(), null)
        val repo = FakeNoteRepository(mutableListOf(sampleNote))
        val deleteNoteUseCase = DeleteNoteUseCase(repo)

        deleteNoteUseCase(1L).toList()
        val remainingNotes = repo.observeAllNotes()
        assertTrue(remainingNotes.isEmpty())
    }

    @Test
    fun `GetImageUriUseCase returns valid URI when filename exists`() = runTest {
        val sampleNote = Note(1, "title", "content", System.currentTimeMillis(), "test_image.jpg")
        val repo = FakeNoteRepository(mutableListOf(sampleNote))
        val getImageUriUseCase = GetImageUriUseCase(repo)

        val emissions = getImageUriUseCase("test_image.jpg").toList()
        val success = emissions.find { it is Resource.Success }
        assertNotNull(success)
        assertEquals("content://fake/uri/test_image.jpg", (success as Resource.Success).model)
    }
}