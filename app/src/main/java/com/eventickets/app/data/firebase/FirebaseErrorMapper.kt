package com.eventickets.app.data.firebase

import com.eventickets.app.core.result.AppError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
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
    is FirebaseNetworkException, is TimeoutException -> AppError.Network

    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
        -> AppError.Network

        FirebaseFirestoreException.Code.NOT_FOUND -> AppError.DocumentNotFound
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.Unauthorized
        else -> AppError.Unknown(message)
    }

    else -> AppError.Unknown(message)
}
