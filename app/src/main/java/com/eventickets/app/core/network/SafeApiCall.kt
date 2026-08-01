package com.eventickets.app.core.network

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Ponto ÚNICO de tradução de exceções técnicas -> [AppError].
 *
 * Toda chamada de rede da camada de dados passa por aqui, garantindo tratamento de erros
 * centralizado (DRY) e impedindo que `HttpException`/`IOException` vazem para o domínio.
 */
suspend inline fun <T> safeApiCall(crossinline block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        // Cancelamento de corrotina deve sempre propagar — não é um erro de negócio.
        throw e
    } catch (e: HttpException) {
        Resource.Failure(e.toAppError())
    } catch (e: IOException) {
        Resource.Failure(AppError.Network)
    } catch (e: SerializationException) {
        Resource.Failure(AppError.Server)
    } catch (e: Throwable) {
        Resource.Failure(AppError.Unknown(e.message))
    }

fun HttpException.toAppError(): AppError = when (code()) {
    401, 403 -> AppError.Unauthorized
    404 -> AppError.NotFound
    in 500..599 -> AppError.Server
    else -> AppError.Unknown("HTTP ${code()}")
}
