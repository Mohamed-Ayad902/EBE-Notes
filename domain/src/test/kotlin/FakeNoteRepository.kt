import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.model.UpdateNoteRequest
import com.mayad7474.domain.repository.INotesRepository

class FakeNoteRepository(private val notes: MutableList<Note> = mutableListOf()) :
    INotesRepository {

    override fun observeAllNotes(): List<Note> = notes

    override suspend fun getNoteById(id: Long): Note? {
        return notes.find { it.id == id }
    }

    override suspend fun createNote(request: CreateNoteRequest): Long {
        val newId = (notes.maxOfOrNull { it.id } ?: 0L) + 1
        notes.add(
            Note(
                id = newId,
                title = request.title,
                content = request.content,
                lastModifiedAt = System.currentTimeMillis(),
                imageFilename = request.imageUriString
            )
        )
        return newId
    }

    override suspend fun updateNote(request: UpdateNoteRequest) {
        val index = notes.indexOfFirst { it.id == request.id }
        if (index != -1) {
            notes[index] = Note(
                id = request.id,
                title = request.title,
                content = request.content,
                lastModifiedAt = System.currentTimeMillis(),
                imageFilename = request.newImageUriString
            )
        }
    }

    override suspend fun deleteNote(id: Long) {
        notes.removeIf { it.id == id }
    }

    override suspend fun getImageContentUriString(filename: String): String? {
        return if (notes.any { it.imageFilename == filename }) "content://fake/uri/$filename" else null
    }
}
