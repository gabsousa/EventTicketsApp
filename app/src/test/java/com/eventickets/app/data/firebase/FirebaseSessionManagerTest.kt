package com.eventickets.app.data.firebase

import app.cash.turbine.test
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseSessionManagerTest {

    private val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)
    private val sessionManager = FirebaseSessionManager(firebaseAuth)

    @Test
    fun `isUserAuthenticated_shouldReturnFalse_whenNoCurrentUser`() {
        every { firebaseAuth.currentUser } returns null

        assertFalse(sessionManager.isUserAuthenticated())
    }

    @Test
    fun `isUserAuthenticated_shouldReturnTrue_whenThereIsACurrentUser`() {
        every { firebaseAuth.currentUser } returns mockk<FirebaseUser>()

        assertTrue(sessionManager.isUserAuthenticated())
    }

    @Test
    fun `currentUserId_shouldReturnNull_whenLoggedOut`() {
        every { firebaseAuth.currentUser } returns null

        assertNull(sessionManager.currentUserId())
    }

    @Test
    fun `currentUserId_shouldReturnUid_whenAuthenticated`() {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns "u1"
        every { firebaseAuth.currentUser } returns user

        assertEquals("u1", sessionManager.currentUserId())
    }

    @Test
    fun `observeAuthState_shouldEmitTrue_whenListenerFiresWithUser`() = runTest {
        val listenerSlot = slot<FirebaseAuth.AuthStateListener>()
        every { firebaseAuth.addAuthStateListener(capture(listenerSlot)) } returns Unit
        val user = mockk<FirebaseUser>()
        every { firebaseAuth.currentUser } returns user

        sessionManager.observeAuthState().test {
            listenerSlot.captured.onAuthStateChanged(firebaseAuth)
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeAuthState_shouldEmitFalse_whenSessionIsRevokedExternally`() = runTest {
        val listenerSlot = slot<FirebaseAuth.AuthStateListener>()
        every { firebaseAuth.addAuthStateListener(capture(listenerSlot)) } returns Unit

        sessionManager.observeAuthState().test {
            every { firebaseAuth.currentUser } returns mockk<FirebaseUser>()
            listenerSlot.captured.onAuthStateChanged(firebaseAuth)
            assertEquals(true, awaitItem())

            every { firebaseAuth.currentUser } returns null
            listenerSlot.captured.onAuthStateChanged(firebaseAuth)
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
