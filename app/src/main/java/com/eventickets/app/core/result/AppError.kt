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

    // Erros de dados LOCAIS (JSON em `assets/` + Room) — nunca reaproveitar Network/Server
    // aqui. O app não tem backend hoje; se o carregamento de eventos falhar, a causa é sempre
    // local (arquivo, formato ou banco), e a mensagem exibida deve refletir isso, não sugerir
    // "verifique sua internet" para um problema que não tem nada a ver com rede.

    /** `assets/events.json` não foi encontrado (falha ao abrir o asset). */
    data object LocalFileNotFound : AppError

    /** O conteúdo de `assets/events.json` não pôde ser interpretado (JSON inválido/campo incompatível). */
    data class LocalDataCorrupted(val cause: String? = null) : AppError

    /** Falha ao ler ou gravar no Room. */
    data object LocalDatabaseError : AppError

    /** Qualquer falha não prevista. Mantém a mensagem original apenas para logs. */
    data class Unknown(val cause: String? = null) : AppError
}
