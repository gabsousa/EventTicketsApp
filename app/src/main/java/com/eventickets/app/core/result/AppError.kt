package com.eventickets.app.core.result

/**
 * Representação de domínio de qualquer falha da aplicação.
 *
 * Erros de infraestrutura (HTTP, IO, parsing) NUNCA vazam para as camadas superiores.
 * A camada de dados traduz exceções técnicas para um [AppError] estável, e a camada de
 * apresentação decide como apresentá-lo (via mapeamento para texto na UI).
 *
 * Isso concentra o tratamento de erros em um único vocabulário (SOLID: SRP / OCP —
 * novos tipos de erro são adicionados aqui sem alterar quem os consome).
 */
sealed interface AppError {

    /** Sem conexão, timeout ou host inacessível. */
    data object Network : AppError

    /** O servidor respondeu com erro (5xx) ou de forma inesperada. */
    data object Server : AppError

    /** Recurso solicitado não existe (404). */
    data object NotFound : AppError

    /** Falha de autenticação/autorização (401/403). */
    data object Unauthorized : AppError

    /** E-mail e/ou senha não conferem com nenhuma conta cadastrada. */
    data object InvalidCredentials : AppError

    /** Já existe uma conta cadastrada com esse e-mail. */
    data object EmailAlreadyInUse : AppError

    /** Formato de e-mail inválido. */
    data object InvalidEmail : AppError

    /** Senha mais curta que o mínimo exigido pelo provedor de autenticação. */
    data object WeakPassword : AppError

    /** Documento/registro solicitado não existe no Firestore. */
    data object DocumentNotFound : AppError

    /** Pagamento recusado pela adquirente/gateway (cartão sem saldo, dados inválidos etc.). */
    data class PaymentDeclined(val reason: String?) : AppError

    /** Pagamento cancelado pelo próprio usuário durante o processamento (ex.: no terminal Cielo). */
    data object PaymentCancelled : AppError

    /** Nenhum ingresso selecionado ao tentar finalizar a compra. */
    data object EmptyCart : AppError

    /** Quantidade escolhida excede o disponível ou o limite por pedido. */
    data object QuantityUnavailable : AppError

    /** Muitas tentativas seguidas (login/cadastro) — proteção do provedor contra força bruta. */
    data object TooManyRequests : AppError

    /**
     * A transação (compra/cancelamento de ingresso) perdeu a disputa de concorrência com
     * outra operação sobre o mesmo documento, mesmo após as tentativas automáticas do SDK.
     * Diferente de [QuantityUnavailable]: aqui não se sabe se ainda há ingressos disponíveis,
     * só que a operação não foi concluída e precisa ser refeita.
     */
    data object TransactionConflict : AppError

    /** Qualquer falha não prevista. Mantém a mensagem original apenas para logs. */
    data class Unknown(val cause: String? = null) : AppError
}
