package com.eventickets.app.core.result

/**
 * Resultado explícito de uma operação que pode falhar.
 *
 * Preferido a exceções que sobem pela stack porque torna o caminho de erro parte
 * da assinatura (o chamador é obrigado a tratá-lo) e mantém as camadas desacopladas
 * de tipos de exceção específicos de bibliotecas.
 */
sealed interface Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>
    data class Failure(val error: AppError) : Resource<Nothing>
}

inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Failure -> this
}

inline fun <T> Resource<T>.onSuccess(action: (T) -> Unit): Resource<T> {
    if (this is Resource.Success) action(data)
    return this
}

inline fun <T> Resource<T>.onFailure(action: (AppError) -> Unit): Resource<T> {
    if (this is Resource.Failure) action(error)
    return this
}
