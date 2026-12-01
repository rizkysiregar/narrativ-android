package com.rizkysiregar.narrativ.data.remote.model.request.user

/**
 * Changes the profile of the signed-in user. A field that is null is not sent and stays as it is; an empty [bio]
 * removes the bio.
 */
data class UpdateProfileRequest(
	val bio: String? = null
)
