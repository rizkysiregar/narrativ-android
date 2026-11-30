package com.rizkysiregar.narrativ

import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.rizkysiregar.narrativ.link.DeepLinks
import com.rizkysiregar.narrativ.notification.PushNotifications
import com.rizkysiregar.narrativ.ui.main.MainRoot

import com.rizkysiregar.narrativ.ui.theme.NarrativTheme

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		// Swaps the launch theme for the app theme, so it must run before super.onCreate.
		installSplashScreen()
		super.onCreate(savedInstanceState)
		// The theme is dark-only, so keep the system bar icons light regardless of the device mode.
		enableEdgeToEdge(
			statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
			navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
		)
		if (savedInstanceState == null) {
			PushNotifications.consumeTap(intent.extras)
			consumeLink(intent)
		}
		setContent {
			NarrativTheme {
				MainRoot()
			}
		}
	}

	override fun onNewIntent(intent: Intent) {
		super.onNewIntent(intent)
		setIntent(intent)
		PushNotifications.consumeTap(intent.extras)
		consumeLink(intent)
	}

	// a web link of the app (https://<web host>/p/{id} or /u/{username}) opens the same screens as a tapped push
	private fun consumeLink(intent: Intent) {
		if (intent.action != Intent.ACTION_VIEW) return
		DeepLinks.parse(intent.dataString, BuildConfig.WEB_ORIGIN)?.let(PushNotifications::open)
	}
}
