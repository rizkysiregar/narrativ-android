package com.rizkysiregar.narrativ.link

import com.rizkysiregar.narrativ.notification.PushNotifications.PushTarget
import java.net.URI
import java.net.URISyntaxException
import java.net.URLEncoder

/**
 * The web links the app opens and shares: `/p/{postId}` (a post, `#comments` opens its comments) and
 * `/u/{username}` (a profile), on the web client's own host. The same pages exist in the web client, so a link works
 * for people without the app too.
 *
 * Anything that is not exactly one of these on the expected host over https is refused, so another app (or a
 * crafted link) cannot make the app navigate somewhere it should not.
 */
object DeepLinks {

	private val POST_ID = Regex("^[A-Za-z0-9-]{1,64}$")
	private val USERNAME = Regex("^[A-Za-z0-9._-]{1,50}$")
	private const val MAX_URL_LENGTH = 2048

	/** The screen a link opens, or null when it is not one of ours. [webOrigin] is e.g. `https://app.example.com`. */
	fun parse(url: String?, webOrigin: String): PushTarget? {
		if (url.isNullOrBlank() || url.length > MAX_URL_LENGTH) return null
		val uri = parseUri(url.trim()) ?: return null
		val origin = parseUri(webOrigin) ?: return null
		if (uri.scheme != "https" || uri.userInfo != null) return null
		if (!uri.host.equals(origin.host, ignoreCase = true)) return null
		if (uri.port != -1 && uri.port != 443) return null

		val segments = (uri.path ?: return null).trim('/').split('/')
		if (segments.size != 2) return null
		val value = segments[1]
		return when (segments[0]) {
			"p" -> if (POST_ID.matches(value)) PushTarget.Post(value, openComments = uri.fragment == "comments") else null
			"u" -> if (USERNAME.matches(value)) PushTarget.ProfileByUsername(value) else null
			else -> null
		}
	}

	fun postUrl(webOrigin: String, postId: String): String = "${webOrigin.trimEnd('/')}/p/${encode(postId)}"

	fun profileUrl(webOrigin: String, username: String): String = "${webOrigin.trimEnd('/')}/u/${encode(username)}"

	private fun encode(segment: String) = URLEncoder.encode(segment, "UTF-8").replace("+", "%20")

	private fun parseUri(value: String): URI? = try {
		URI(value)
	} catch (_: URISyntaxException) {
		null
	}
}
