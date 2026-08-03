package com.eventickets.app.data.firebase

import com.eventickets.app.core.result.AppError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeoutException

/**
 * Cobre a fronteira anticorrupção entre exceções técnicas do Firebase e o vocabulário estável
 * de [AppError] — usada por toda implementação de repositório baseada em Firebase.
 *
 * As exceções do Firebase Auth são mockadas (em vez de construídas via `new`) porque seus
 * construtores reais chamam `android.text.TextUtils`, indisponível num teste JVM puro (sem
 * Robolectric) — o mapeamento em si só depende do TIPO da exceção, então o mock é suficiente.
 *
 * NÃO há testes aqui para os ramos de [com.google.firebase.firestore.FirebaseFirestoreException]
 * (Network/DocumentNotFound/Unauthorized/TransactionConflict/Server) — o `<clinit>` da própria
 * classe `FirebaseFirestoreException.Code` chama `android.util.SparseArray.get(...)`, que o
 * android.jar de teste (não-Robolectric) faz falhar com "not mocked" assim que a classe é
 * referenciada, mesmo só para configurar um mock. Ver observação no relatório final: precisa de
 * Robolectric (ou teste instrumentado) para cobrir esse ramo especificamente.
 */
class FirebaseErrorMapperTest {

    @Test
    fun `toAppError_shouldMapInvalidUser_toInvalidCredentials`() {
        val error = mockk<FirebaseAuthInvalidUserException>()

        assertEquals(AppError.InvalidCredentials, error.toAppError())
    }

    @Test
    fun `toAppError_shouldMapInvalidCredentials_toInvalidCredentials`() {
        val error = mockk<FirebaseAuthInvalidCredentialsException>()

        assertEquals(AppError.InvalidCredentials, error.toAppError())
    }

    @Test
    fun `toAppError_shouldMapUserCollision_toEmailAlreadyInUse`() {
        val error = mockk<FirebaseAuthUserCollisionException>()

        assertEquals(AppError.EmailAlreadyInUse, error.toAppError())
    }

    /**
     * REGRESSÃO ENCONTRADA (não corrigida aqui — ver relatório final): [FirebaseAuthWeakPasswordException]
     * herda de [FirebaseAuthInvalidCredentialsException] no SDK do Firebase. Como o `when` em
     * `toAppError()` verifica `is FirebaseAuthInvalidCredentialsException` ANTES de
     * `is FirebaseAuthWeakPasswordException`, o ramo de senha fraca nunca é alcançado — o erro
     * real acaba sendo classificado como [AppError.InvalidCredentials], não [AppError.WeakPassword].
     * Este teste documenta o comportamento ATUAL (o bug), não o esperado pelo domínio.
     */
    @Test
    fun `toAppError_shouldMapWeakPassword_toInvalidCredentials_dueToSupertypeOrderingBug`() {
        val error = mockk<FirebaseAuthWeakPasswordException>()

        assertEquals(AppError.InvalidCredentials, error.toAppError())
    }

    @Test
    fun `toAppError_shouldMapNetworkException_toNetwork`() {
        assertEquals(AppError.Network, mockk<FirebaseNetworkException>().toAppError())
    }

    @Test
    fun `toAppError_shouldMapTimeoutException_toNetwork`() {
        assertEquals(AppError.Network, TimeoutException("timeout").toAppError())
    }

    @Test
    fun `toAppError_shouldMapTooManyRequests_toTooManyRequests`() {
        assertEquals(AppError.TooManyRequests, mockk<FirebaseTooManyRequestsException>().toAppError())
    }

    @Test
    fun `toAppError_shouldMapAnyOtherThrowable_toUnknown`() {
        val error = IllegalStateException("algo inesperado")

        assertEquals(AppError.Unknown("algo inesperado"), error.toAppError())
    }
}
