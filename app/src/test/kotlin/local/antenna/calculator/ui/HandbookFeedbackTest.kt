package local.antenna.calculator.ui

import java.net.URI
import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HandbookFeedbackTest {
    @Test
    fun localizedTitlesRemainOneSubjectInTheMailtoAddress() {
        for (subject in listOf("Отзыв: Яги — Уда", "Feedback: 50% loop + dipole & ground #2?")) {
            val address = URI(handbookFeedbackAddress(subject))
            val fields = address.rawSchemeSpecificPart.split("?", "&")

            assertEquals("mailto", address.scheme)
            assertEquals("ssotnikov@gmail.com", fields[0])
            assertEquals(2, fields.size)
            assertEquals("subject=$subject", URLDecoder.decode(fields[1], Charsets.UTF_8.name()))
            assertNull(address.fragment)
        }
    }
}
