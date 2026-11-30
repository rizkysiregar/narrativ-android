package com.rizkysiregar.narrativ.link

import com.rizkysiregar.narrativ.notification.PushNotifications.PushTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinksTest {

	private val origin = "https://app.example.com"

	private fun parse(url: String?) = DeepLinks.parse(url, origin)

	@Test
	fun aPostLinkOpensThePost() {
		assertEquals(PushTarget.Post("2f6c-91", openComments = false), parse("https://app.example.com/p/2f6c-91"))
	}

	@Test
	fun theCommentsFragmentOpensTheComments() {
		assertEquals(PushTarget.Post("p1", openComments = true), parse("https://app.example.com/p/p1#comments"))
		assertEquals(PushTarget.Post("p1", openComments = false), parse("https://app.example.com/p/p1#other"))
	}

	@Test
	fun aProfileLinkOpensTheProfileByUsername() {
		assertEquals(PushTarget.ProfileByUsername("ani.w_1"), parse("https://app.example.com/u/ani.w_1"))
	}

	@Test
	fun aTrailingSlashQueryAndHostCaseAreFine() {
		assertEquals(PushTarget.Post("p1", false), parse("https://APP.example.com/p/p1/?utm=share"))
		assertEquals(PushTarget.Post("p1", false), parse("  https://app.example.com:443/p/p1  "))
	}

	@Test
	fun anotherHostIsRefused() {
		assertNull(parse("https://evil.example.org/p/p1"))
		assertNull(parse("https://app.example.com.evil.org/p/p1"))
		assertNull(parse("https://sub.app.example.com/p/p1"))
	}

	@Test
	fun onlyPlainHttpsOnTheDefaultPortIsAccepted() {
		assertNull(parse("http://app.example.com/p/p1"))
		assertNull(parse("https://app.example.com:8443/p/p1"))
		assertNull(parse("https://user:pw@app.example.com/p/p1"))
		assertNull(parse("com.rizkysiregar.narrativ://p/p1"))
	}

	@Test
	fun otherPathsAreRefused() {
		for (path in listOf("", "/", "/p", "/p/", "/u", "/settings", "/p/p1/extra", "/x/p1", "/p/p1/comments")) {
			assertNull("path $path", parse("https://app.example.com$path"))
		}
	}

	@Test
	fun idsAndUsernamesWithOtherCharactersAreRefused() {
		assertNull(parse("https://app.example.com/p/..%2F..%2Fadmin"))
		assertNull(parse("https://app.example.com/p/a%20b"))
		assertNull(parse("https://app.example.com/u/ani%2Fbudi"))
		assertNull(parse("https://app.example.com/p/" + "a".repeat(65)))
		assertNull(parse("https://app.example.com/u/" + "a".repeat(51)))
	}

	@Test
	fun garbageIsRefused() {
		assertNull(parse(null))
		assertNull(parse(""))
		assertNull(parse("   "))
		assertNull(parse("not a url"))
		assertNull(parse("https://app.example.com/p/" + "a".repeat(3000)))
		assertNull(DeepLinks.parse("https://app.example.com/p/p1", "not a url"))
	}

	@Test
	fun sharedLinksAreOneOfTheLinksTheAppOpens() {
		assertEquals(PushTarget.Post("p-1", false), parse(DeepLinks.postUrl("$origin/", "p-1")))
		assertEquals(PushTarget.ProfileByUsername("ani.w"), parse(DeepLinks.profileUrl(origin, "ani.w")))
	}

	@Test
	fun aUsernameWithOddCharactersIsEncodedInTheSharedLink() {
		assertEquals("https://app.example.com/u/a%20b%2Fc", DeepLinks.profileUrl(origin, "a b/c"))
	}
}
