package local.antenna.calculator.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import java.net.URLEncoder
import local.antenna.calculator.R

private const val HANDBOOK_FEEDBACK_EMAIL = "ssotnikov@gmail.com"

internal fun handbookFeedbackAddress(subject: String): String {
    val encodedSubject = URLEncoder.encode(subject, Charsets.UTF_8.name()).replace("+", "%20")
    return "mailto:$HANDBOOK_FEEDBACK_EMAIL?subject=$encodedSubject"
}

internal fun openHandbookFeedback(context: Context, subject: String) {
    val intent = Intent(Intent.ACTION_SENDTO, handbookFeedbackAddress(subject).toUri())
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(HANDBOOK_FEEDBACK_EMAIL))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val failureMessage = try {
        context.startActivity(intent)
        null
    } catch (_: ActivityNotFoundException) {
        R.string.handbook_feedback_no_email_app
    } catch (_: SecurityException) {
        R.string.link_open_failed
    }
    if (failureMessage != null) Toast.makeText(context, failureMessage, Toast.LENGTH_LONG).show()
}
