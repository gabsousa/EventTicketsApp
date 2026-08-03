package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.remote.firebase.dto.UserDto
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.session.SessionManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseAuthRepositoryImplTest {

    private val firebaseAuth = mockk<FirebaseAuth>()
    private val firestore = mockk<FirebaseFirestore>()
    private val sessionManager = mockk<SessionManager>()
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val crashlytics = mockk<FirebaseCrashlytics>(relaxed = true)

    private val repository = FirebaseAuthRepositoryImpl(firebaseAuth, firestore, sessionManager, analytics, crashlytics)

    private val usersCollection = mockk<CollectionReference>()
    private val userDocRef = mockk<DocumentReference>(relaxed = true)

    init {
        every { firestore.collection("users") } returns usersCollection
        every { usersCollection.document(any()) } returns userDocRef
    }

    @Test
    fun `getCurrentUser_shouldReturnNull_whenNoSessionExists`() = runTest {
        every { sessionManager.currentUserId() } returns null

        val result = repository.getCurrentUser()

        assertEquals(Resource.Success(null), result)
    }

    @Test
    fun `getCurrentUser_shouldReturnUser_whenSessionExists`() = runTest {
        every { sessionManager.currentUserId() } returns "u1"
        val snapshot = mockk<DocumentSnapshot>()
        every { userDocRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObject(UserDto::class.java) } returns
            UserDto(uid = "u1", name = "Alice", email = "alice@email.com")

        val result = repository.getCurrentUser()

        assertTrue(result is Resource.Success)
        assertEquals("Alice", (result as Resource.Success).data?.name)
    }

    @Test
    fun `login_shouldReturnInvalidCredentials_whenFirebaseAuthRejectsPassword`() = runTest {
        every { firebaseAuth.signInWithEmailAndPassword("user@email.com", "wrong") } returns
            Tasks.forException(mockk<FirebaseAuthInvalidCredentialsException>(relaxed = true))

        val result = repository.login("user@email.com", "wrong")

        assertEquals(Resource.Failure(AppError.InvalidCredentials), result)
    }

    @Test
    fun `login_shouldReturnUser_andSetCrashlyticsUserId_onSuccess`() = runTest {
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns "u1"
        every { authResult.user } returns firebaseUser
        every { firebaseAuth.signInWithEmailAndPassword("user@email.com", "123456") } returns Tasks.forResult(authResult)
        val snapshot = mockk<DocumentSnapshot>()
        every { userDocRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObject(UserDto::class.java) } returns
            UserDto(uid = "u1", name = "Alice", email = "user@email.com")

        val result = repository.login("user@email.com", "123456")

        assertTrue(result is Resource.Success)
        assertEquals("u1", (result as Resource.Success).data.id)
        verify { crashlytics.setUserId("u1") }
    }

    @Test
    fun `login_shouldReturnDocumentNotFound_whenProfileDocumentIsMissing`() = runTest {
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns "u1"
        every { authResult.user } returns firebaseUser
        every { firebaseAuth.signInWithEmailAndPassword(any(), any()) } returns Tasks.forResult(authResult)
        val snapshot = mockk<DocumentSnapshot>()
        every { userDocRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObject(UserDto::class.java) } returns null

        val result = repository.login("user@email.com", "123456")

        assertEquals(Resource.Failure(AppError.DocumentNotFound), result)
    }

    @Test
    fun `register_shouldReturnEmailAlreadyInUse_whenEmailIsTaken`() = runTest {
        every { firebaseAuth.createUserWithEmailAndPassword(any(), any()) } returns
            Tasks.forException(mockk<com.google.firebase.auth.FirebaseAuthUserCollisionException>(relaxed = true))

        val result = repository.register("Alice", "user@email.com", "123456")

        assertEquals(Resource.Failure(AppError.EmailAlreadyInUse), result)
    }

    @Test
    fun `register_shouldCreateProfileDocument_andReturnUser_onSuccess`() = runTest {
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns "u1"
        every { authResult.user } returns firebaseUser
        every { firebaseAuth.createUserWithEmailAndPassword("user@email.com", "123456") } returns Tasks.forResult(authResult)
        every { userDocRef.set(any()) } returns Tasks.forResult(null)

        val result = repository.register("Alice", "user@email.com", "123456")

        assertTrue(result is Resource.Success)
        assertEquals("Alice", (result as Resource.Success).data.name)
        verify { userDocRef.set(any()) }
        verify { crashlytics.setUserId("u1") }
    }

    @Test
    fun `logout_shouldSignOut_andClearCrashlyticsUserId`() = runTest {
        every { firebaseAuth.signOut() } returns Unit

        val result = repository.logout()

        assertEquals(Resource.Success(Unit), result)
        verify { firebaseAuth.signOut() }
        verify { crashlytics.setUserId("") }
    }
}
