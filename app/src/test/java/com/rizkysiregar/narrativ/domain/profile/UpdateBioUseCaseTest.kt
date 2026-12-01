package com.rizkysiregar.narrativ.domain.profile

import com.google.common.truth.Truth.assertThat
import com.rizkysiregar.narrativ.data.remote.model.response.user.UserSearchItemResponse
import com.rizkysiregar.narrativ.testing.fakes.FakeUserRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class UpdateBioUseCaseTest {

	private val users = FakeUserRepository()
	private val useCase = UpdateBioUseCase(users)
	private val me = UserSearchItemResponse(id = "u1", username = "rizky", bio = "Penulis kopi")

	@Test
	fun theBioIsTrimmedAndSentAndTheRefreshedProfileIsReturned() = runTest {
		users.onUpdateBio = { me }

		val result = useCase("  Penulis kopi \n")

		assertThat(result).isEqualTo(me)
		assertThat(users.bioUpdates).containsExactly("Penulis kopi")
	}

	@Test
	fun aBlankTextIsSentAsAnEmptyBioSoTheBackendRemovesIt() = runTest {
		users.onUpdateBio = { me.copy(bio = null) }

		useCase("   ")

		assertThat(users.bioUpdates).containsExactly("")
	}

	@Test
	fun aBioOfExactlyTheLimitIsAccepted() = runTest {
		users.onUpdateBio = { me }

		useCase("x".repeat(UpdateBioUseCase.MAX_LENGTH))

		assertThat(users.bioUpdates.single()).hasLength(160)
	}

	@Test
	fun aBioOverTheLimitIsRefusedWithoutACall() = runTest {
		assertThrows(BioTooLongException::class.java) { kotlinx.coroutines.runBlocking { useCase("x".repeat(161)) } }

		assertThat(users.bioUpdates).isEmpty()
	}

	@Test
	fun spacesAroundALongTextDoNotCountTowardsTheLimit() = runTest {
		users.onUpdateBio = { me }

		useCase("  " + "x".repeat(160) + "  ")

		assertThat(users.bioUpdates.single()).hasLength(160)
	}
}
