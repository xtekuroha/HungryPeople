package io.github.tekuroha.hungrypeople.core.common

import android.content.Context
import android.content.Intent
import android.net.Uri

fun Context.openDialer(phoneNumber: String) {
    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")))
}
