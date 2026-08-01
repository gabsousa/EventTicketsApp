package com.eventickets.app.data.local.datasource

import com.eventickets.app.data.local.datasource.dto.EventJsonDto

/**
 * Porta de leitura do JSON local. Interface para que a Repository dependa de uma abstração
 * (testável com um fake) e não da implementação concreta que sabe abrir `assets/`.
 *
 * IMPORTANTE: implementações desta interface NUNCA devem verificar conectividade — ler um
 * arquivo dos assets do próprio APK não depende de rede.
 */
interface LocalJsonDataSource {
    /**
     * @throws LocalAssetNotFoundException se o arquivo não existir/não puder ser aberto.
     * @throws LocalJsonParseException se o conteúdo não for um JSON válido no formato esperado.
     */
    suspend fun loadEvents(): List<EventJsonDto>
}
