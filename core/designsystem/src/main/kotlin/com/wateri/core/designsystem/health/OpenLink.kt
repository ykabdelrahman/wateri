package com.wateri.core.designsystem.health

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import com.wateri.core.designsystem.R

/**
 * Opens [url] in the user's browser. The app itself needs no INTERNET permission and sends nothing: the browser
 * loads the page. No `resolveActivity` check (that would need a `<queries>` entry); a phone without a browser gets
 * a short message instead. Returns whether a browser took the link.
 */
fun Context.openLink(url: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    Toast.makeText(this, R.string.ds_link_no_browser, Toast.LENGTH_LONG).show()
    false
}
