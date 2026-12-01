package com.rizkysiregar.narrativ.data.repository

import com.rizkysiregar.narrativ.data.remote.model.request.user.ConfirmEmailChangeRequest
import com.rizkysiregar.narrativ.data.remote.model.response.auth.ForgotPasswordResponse
import com.rizkysiregar.narrativ.data.remote.model.response.auth.LoginResponse
import com.rizkysiregar.narrativ.data.remote.model.ResultState
import com.rizkysiregar.narrativ.data.remote.model.request.user.DeleteAccountRequest
import com.rizkysiregar.narrativ.data.remote.model.request.user.SearchUserRequest
import com.rizkysiregar.narrativ.data.remote.model.response.PaginationResponseWrapper
import com.rizkysiregar.narrativ.data.remote.model.response.user.FollowStatusResponse
import com.rizkysiregar.narrativ.data.remote.model.response.user.FollowUserResponse
import com.rizkysiregar.narrativ.data.remote.model.response.user.ProfileImageUploadUrlResponse
import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import kotlinx.coroutines.flow.Flow

/**
 * Author: Habib Rizky Almajid Siregar
 * Date: 04/01/26
 */
interface UserRepository {
	/** Each of these throws when the call fails, like [PostRepository.createUploadUrl]. */
	suspend fun createProfileImageUploadUrl(contentType: String): ProfileImageUploadUrlResponse
	suspend fun setProfileImage(objectKey: String): UserSearchItemResponse
	suspend fun deleteProfileImage(): UserSearchItemResponse

	/** Sets the bio of the signed-in user (an empty text removes it) and returns the refreshed profile. Throws when it fails. */
	suspend fun updateBio(bio: String): UserSearchItemResponse

	fun sendEmailChangeOtp(email: String): Flow<ResultState<ForgotPasswordResponse>>

	/** The email is changed when this succeeds; the caller stores the new token pair, the old one no longer works. */
	fun confirmEmailChange(request: ConfirmEmailChangeRequest): Flow<ResultState<LoginResponse>>

	/** The account is gone on the server when this succeeds; the caller clears the local session. */
	fun deleteAccount(request: DeleteAccountRequest): Flow<ResultState<String>>

	fun getUserProfile(userId: String): Flow<ResultState<UserSearchItemResponse>>

	/** For profile links of the web (`/u/{username}`); the backend answers 404 for a banned, deleted or blocked user. */
	fun getUserByUsername(username: String): Flow<ResultState<UserSearchItemResponse>>

	fun searchUsers(request: SearchUserRequest): Flow<ResultState<PaginationResponseWrapper<UserSearchItemResponse>>>
	fun follow(userId: String): Flow<ResultState<String>>
	fun unfollow(userId: String): Flow<ResultState<String>>
	fun getFollowStatus(userId: String): Flow<ResultState<FollowStatusResponse>>
	fun getFollowers(userId: String, page: Int, size: Int): Flow<ResultState<PaginationResponseWrapper<FollowUserResponse>>>
	fun getFollowing(userId: String, page: Int, size: Int): Flow<ResultState<PaginationResponseWrapper<FollowUserResponse>>>
}
