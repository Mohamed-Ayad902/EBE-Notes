import com.mayad7474.core.validation.NoteValidators
import com.mayad7474.core.validation.ValidationErrorCode
import com.mayad7474.core.validation.ValidationResult
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class NoteValidatorsTest {

    @Test
    fun `title empty returns EMPTY code`() {
        val res = NoteValidators.validateTitle("   ")
        assertTrue(res is ValidationResult.Invalid)
        assertEquals(ValidationErrorCode.EMPTY, (res as ValidationResult.Invalid).code)
    }

    @Test
    fun `title too long returns TOO_LONG`() {
        val long = "x".repeat(1000)
        val res = NoteValidators.validateTitle(long)
        assertTrue(res is ValidationResult.Invalid)
        assertEquals(ValidationErrorCode.TOO_LONG, (res as ValidationResult.Invalid).code)
    }

    @Test
    fun `valid title returns Valid`() {
        val res = NoteValidators.validateTitle("Hello")
        assertTrue(res is ValidationResult.Valid)
    }
}
