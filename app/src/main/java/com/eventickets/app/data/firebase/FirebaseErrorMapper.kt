package com.eventickets.app.data.firebase

import com.eventickets.app.core.result.AppError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException
import java.util.concurrent.TimeoutException

/**
 * Traduz exceções técnicas do Firebase (Authentication + Firestore) para o vocabulário
 * estável de [AppError] — usado por toda implementação de repositório baseada em Firebase
 * (autenticação, eventos, ingressos), para nunca duplicar esse `when` em cada uma.
 */
fun Throwable.toAppError(): AppError = when (this) {
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException,
    -> AppError.InvalidCredentials

    is FirebaseAuthUserCollisionException -> AppError.EmailAlreadyInUse
    is FirebaseAuthWeakPasswordException -> AppError.WeakPassword
    is FirebaseNetworkException, is TimeoutException, is TimeoutCancellationException -> AppError.Network

    // Login/cadastro com muitas tentativas seguidas (proteção do próprio Firebase contra
    // força bruta) — não é falha de credenciais nem de rede, merece mensagem própria.
    is FirebaseTooManyRequestsException -> AppError.TooManyRequests

    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
        -> AppError.Network

        FirebaseFirestoreException.Code.NOT_FOUND -> AppError.DocumentNotFound

        // PERMISSION_DENIED: as regras recusaram a operação (ex.: sessão local de uma conta
        // já apagada no Console). UNAUTHENTICATED: o token de autenticação está ausente ou
        // expirou. Ambos, do ponto de vista do usuário, significam a mesma coisa: precisa
        // entrar de novo.
        FirebaseFirestoreException.Code.PERMISSION_DENIED,
        FirebaseFirestoreException.Code.UNAUTHENTICATED,
        -> AppError.Unauthorized

        // ABORTED: a transação (compra/cancelamento) perdeu a disputa de concorrência mesmo
        // após as tentativas automáticas do próprio SDK — outra operação alterou o mesmo
        // documento no meio do caminho. É diferente de "esgotado" (QuantityUnavailable):
        // aqui a operação simplesmente precisa ser refeita.
        FirebaseFirestoreException.Code.ABORTED -> AppError.TransactionConflict

        // RESOURCE_EXHAUSTED: cota do projeto no Firestore estourada — problema do lado do
        // servidor/plano, não algo que o usuário possa resolver tentando de novo na hora.
        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED -> AppError.Server

        else -> AppError.Unknown(message)
    }

    else -> AppError.Unknown(message)
}
