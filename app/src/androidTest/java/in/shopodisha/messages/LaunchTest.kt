package `in`.shopodisha.messages

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun handsOffValidatedDraftToTextingApp() {
        compose.onNodeWithText(compose.activity.getString(R.string.app_name)).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.compose_handoff_notice)).assertIsDisplayed()
        val openTextApp = compose.onNodeWithText(compose.activity.getString(R.string.open_text_app))
        openTextApp.assertIsNotEnabled()
        val recipient = compose.onNodeWithText(compose.activity.getString(R.string.recipient_label))
        recipient.performScrollTo().performClick()
        recipient.performTextInput("+12025550123")
        recipient.assertTextContains("+12025550123")

        val body = compose.onNodeWithText(compose.activity.getString(R.string.message_label))
        body.performScrollTo().performClick()
        body.performTextInput("Synthetic test draft")
        body.assertTextContains("Synthetic test draft")
        openTextApp.assertIsEnabled()

        val outgoingIntent = AtomicReference<Intent>()
        val monitor = object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
                if (intent.action != Intent.ACTION_SENDTO) return null
                outgoingIntent.set(Intent(intent))
                return Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
            }
        }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.addMonitor(monitor)
        try {
            openTextApp.performScrollTo().performClick()
            compose.waitUntil { outgoingIntent.get() != null }
            val intent = checkNotNull(outgoingIntent.get())
            assertEquals("smsto", intent.data?.scheme)
            assertEquals("+12025550123", intent.data?.schemeSpecificPart)
            assertEquals("Synthetic test draft", intent.getStringExtra("sms_body"))
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }
}
