package `in`.shopodisha.messages

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TextLinkTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun opensSmsLinkAsEditableDraft() {
        openTextLink("sms:%2B12025550123?body=Hello%20from%20a%20link").use {
            compose.onNodeWithText("Phone number").assertTextContains("+12025550123")
            compose.onNodeWithText("Message").assertTextContains("Hello from a link")
            compose.onNodeWithText("Open texting app").assertIsEnabled()
        }
    }

    @Test
    fun rejectsMultipleRecipientsAndKeepsExplicitDraftBody() {
        val link = "smsto:12345,67890?body=Query"
        openTextLink(link, "Explicit draft").use {
            compose.onNodeWithText("Message").assertTextContains("Explicit draft")
            compose.onNodeWithText("Open texting app").assertIsNotEnabled()
        }
    }

    private fun openTextLink(link: String, body: String? = null): ActivityScenario<MainActivity> {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(link))
            .setClass(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
        if (body != null) intent.putExtra("sms_body", body)
        return ActivityScenario.launch(intent)
    }
}
