package com.rizkysiregar.narrativ.ui.components

import android.content.Context
import android.content.Intent

/** Opens the system share sheet with a link. */
fun Context.shareLink(url: String, chooserTitle: String) {
	val send = Intent(Intent.ACTION_SEND).apply {
		type = "text/plain"
		putExtra(Intent.EXTRA_TEXT, url)
	}
	startActivity(Intent.createChooser(send, chooserTitle))
}
