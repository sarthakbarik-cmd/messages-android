package `in`.shopodisha.messages

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Telephony
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import `in`.shopodisha.messages.ui.MessagesScreen
import `in`.shopodisha.messages.ui.MessagesTheme
import `in`.shopodisha.messages.ui.singleSmsRecipient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val textLink = intent.data?.takeIf {
            intent.action == Intent.ACTION_SENDTO && (it.scheme == "sms" || it.scheme == "smsto")
        }
        val recipient = textLink?.encodedSchemeSpecificPart
            ?.substringBefore('?')
            ?.let { singleSmsRecipient(Uri.decode(it)) }
            .orEmpty()
        val body = textLink?.let {
            intent.getStringExtra("sms_body") ?: bodyFromTextLink(it)
        }.orEmpty()
        setContent {
            MessagesTheme {
                MessagesScreen(recipient, body, openTextApp = ::openTextApp)
            }
        }
    }

    private fun bodyFromTextLink(uri: Uri): String {
        val query = uri.encodedSchemeSpecificPart.substringAfter('?', "")
        return Uri.Builder().scheme("sms").authority("draft").encodedQuery(query)
            .build().getQueryParameter("body").orEmpty()
    }

    private fun openTextApp(recipient: String, body: String): Boolean {
        val textingApp = Telephony.Sms.getDefaultSmsPackage(this) ?: return false
        if (textingApp == packageName) return false
        val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", recipient, null))
            .setPackage(textingApp)
            .putExtra("sms_body", body)
        return try {
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
