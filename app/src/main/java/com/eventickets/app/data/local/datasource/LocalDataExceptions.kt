package com.eventickets.app.data.local.datasource

/**
 * Exceções específicas de leitura de dados locais. Existem para que a Repository consiga
 * distinguir "arquivo não encontrado" de "JSON inválido" de "qualquer outra coisa" — nunca
 * capturando tudo genericamente como se fosse falha de rede (não há rede envolvida aqui).
 */

/** `assets/<file>` não pôde ser aberto (não existe, ou falha de I/O ao ler o asset). */
class LocalAssetNotFoundException(fileName: String, cause: Throwable) :
    Exception("Asset '$fileName' não encontrado ou ilegível", cause)

/** O conteúdo do asset não é um JSON válido, ou não bate com o formato esperado. */
class LocalJsonParseException(fileName: String, cause: Throwable) :
    Exception("Falha ao interpretar o JSON de '$fileName'", cause)
