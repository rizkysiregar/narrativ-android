package com.rizkysiregar.narrativ.ui.feature.home.profile

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.rizkysiregar.narrativ.R
import com.rizkysiregar.narrativ.data.cache.JwtTokenHolder
import com.rizkysiregar.narrativ.data.remote.model.ResultState
import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import com.rizkysiregar.narrativ.data.remote.upload.PresignedUploader
import com.rizkysiregar.narrativ.data.session.SessionManager
import com.rizkysiregar.narrativ.domain.profile.FetchUserProfileUseCase
import com.rizkysiregar.narrativ.domain.profile.ProfilePhotoUseCase
import com.rizkysiregar.narrativ.domain.profile.UpdateBioUseCase
import com.rizkysiregar.narrativ.domain.user.GetFollowStatusUseCase
import com.rizkysiregar.narrativ.testing.MainDispatcherRule
import com.rizkysiregar.narrativ.testing.fakes.FakeAppAnalytics
import com.rizkysiregar.narrativ.testing.fakes.FakeAppStrings
import com.rizkysiregar.narrativ.testing.fakes.FakeCrashReporter
import com.rizkysiregar.narrativ.testing.fakes.FakeImageCompressor
import com.rizkysiregar.narrativ.testing.fakes.FakeUserRepository
import com.rizkysiregar.narrativ.testing.preferencesFile
import com.rizkysiregar.narrativ.testing.testDataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class)
class ProfileViewModelBioTest {

	@get:Rule
	val mainRule = MainDispatcherRule(UnconfinedTestDispatcher())

	@get:Rule
	val folder = TemporaryFolder()

	private val context: Context = ApplicationProvider.getApplicationContext()
	private val users = FakeUserRepository()
	private val strings = FakeAppStrings()
	private val me = UserSearchItemResponse(id = "u1", username = "rizky", bio = "Penulis kopi")

	private suspend fun TestScope.viewModel(): ProfileViewModel {
		val dataStore = testDataStoreManager(backgroundScope, folder.preferencesFile())
		val session = SessionManager(dataStore, JwtTokenHolder(), FakeAppAnalytics(), FakeCrashReporter(), backgroundScope)
		return ProfileViewModel(
			dataStore,
			session,
			FetchUserProfileUseCase(users),
			GetFollowStatusUseCase(users),
			ProfilePhotoUseCase(context, users, FakeImageCompressor(), PresignedUploader(OkHttpClient(), Dispatchers.IO)),
			UpdateBioUseCase(users),
			strings
		)
	}

	private fun CoroutineScope.collectMessages(vm: ProfileViewModel, into: MutableList<String>) {
		launch { vm.photoMessages.collect { into += it } }
	}

	@Test
	fun aSavedBioReplacesTheProfileOnScreenAndSaysSo() = runTest(mainRule.dispatcher) {
		val vm = viewModel()
		users.onUpdateBio = { me }
		val messages = mutableListOf<String>()
		backgroundScope.collectMessages(vm, messages)

		val saved = vm.saveBio("  Penulis kopi ")

		assertThat(saved).isTrue()
		assertThat((vm.profileState.value as ResultState.Success).data.bio).isEqualTo("Penulis kopi")
		assertThat(users.bioUpdates).containsExactly("Penulis kopi")
		assertThat(messages).containsExactly("res:${R.string.profile_bio_saved}")
		assertThat(vm.isSavingBio.value).isFalse()
	}

	@Test
	fun aFailedSaveKeepsTheDialogOpenAndSaysWhy() = runTest(mainRule.dispatcher) {
		val vm = viewModel()
		users.onUpdateBio = { error("offline") }
		val messages = mutableListOf<String>()
		backgroundScope.collectMessages(vm, messages)

		val saved = vm.saveBio("hello")

		assertThat(saved).isFalse()
		assertThat(vm.profileState.value).isNull()
		assertThat(messages).containsExactly("res:${R.string.profile_err_bio}")
		assertThat(vm.isSavingBio.value).isFalse() // the user may try again
	}

	@Test
	fun aTooLongBioNeverReachesTheBackend() = runTest(mainRule.dispatcher) {
		val vm = viewModel()
		val messages = mutableListOf<String>()
		backgroundScope.collectMessages(vm, messages)

		val saved = vm.saveBio("x".repeat(161))

		assertThat(saved).isFalse()
		assertThat(users.bioUpdates).isEmpty()
		assertThat(messages).containsExactly("res:${R.string.profile_err_bio_too_long}:160")
	}
}
