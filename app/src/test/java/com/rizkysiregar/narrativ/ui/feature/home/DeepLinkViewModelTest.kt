package com.rizkysiregar.narrativ.ui.feature.home

import com.google.common.truth.Truth.assertThat
import com.rizkysiregar.narrativ.data.remote.model.ResultState
import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import com.rizkysiregar.narrativ.testing.fakes.FakeUserRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DeepLinkViewModelTest {

	private val users = FakeUserRepository()
	private val viewModel = DeepLinkViewModel(users)

	@Test
	fun theUsernameOfALinkIsLookedUpAndTheUserReturned() = runTest {
		val ani = UserSearchItemResponse(id = "u1", username = "ani")
		users.onGetUserByUsername = { flowOf(ResultState.Loading, ResultState.Success(ani)) }

		assertThat(viewModel.resolveProfile("ani")).isEqualTo(ani)
		assertThat(users.usernameRequests).containsExactly("ani")
	}

	@Test
	fun aPersonWhoCannotBeShownGivesNothing() = runTest {
		users.onGetUserByUsername = { flowOf(ResultState.Loading, ResultState.Failure("not found")) }

		assertThat(viewModel.resolveProfile("ghost")).isNull()
	}
}
