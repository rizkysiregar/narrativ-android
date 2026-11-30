package com.rizkysiregar.narrativ.ui.feature.home

import androidx.lifecycle.ViewModel
import com.rizkysiregar.narrativ.data.remote.model.ResultState
import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import com.rizkysiregar.narrativ.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Turns the username of a web profile link into the user, which the profile screen needs. */
@HiltViewModel
class DeepLinkViewModel @Inject constructor(
	private val users: UserRepository
) : ViewModel() {

	/** The user, or null when the link points to nobody the viewer may see (404) or the request failed. */
	suspend fun resolveProfile(username: String): UserSearchItemResponse? =
		(users.getUserByUsername(username).first { it is ResultState.Success || it is ResultState.Failure } as? ResultState.Success)?.data
}
