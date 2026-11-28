package `in`.shopodisha.messages.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmsRecipientTest {
    @Test
    fun preservesCountryCodeAndShortCode() {
        assertEquals("+12025550123", singleSmsRecipient("+1 (202) 555-0123"))
        assertEquals("12345", singleSmsRecipient("12345"))
    }

    @Test
    fun rejectsBlankAndMultipleRecipients() {
        listOf("", "+", "  ", "123,456", "123;456", "123?body=hi", "12+34").forEach {
            assertNull(singleSmsRecipient(it))
        }
    }
}
