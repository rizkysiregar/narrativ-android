package com.rizkysiregar.narrativ.domain.profile

import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import com.rizkysiregar.narrativ.data.repository.UserRepository
import javax.inject.Inject

/**
 * Changes the bio of the signed-in user. The text is trimmed; an empty one removes the bio. A text over
 * [MAX_LENGTH] characters is refused here, before any call, with [BioTooLongException]. Throws when the call fails.
 */
class UpdateBioUseCase @Inject constructor(
	private val userRepository: UserRepository
) {

	suspend operator fun invoke(text: String): UserSearchItemResponse {
		val bio = text.trim()
		if (bio.length > MAX_LENGTH) throw BioTooLongException()
		return userRepository.updateBio(bio)
	}

	companion object {
		/** The limit of the backend (UpdateMyUserRequest.bio). */
		const val MAX_LENGTH = 160
	}
}

class BioTooLongException : IllegalArgumentException("The bio can be at most ${UpdateBioUseCase.MAX_LENGTH} characters")
