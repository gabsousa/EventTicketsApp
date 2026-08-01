package com.eventickets.app.domain.model

/** Status da compra dentro do próprio aplicativo — nada específico de gateway de pagamento. */
enum class PurchaseStatus {
    PENDING,
    APPROVED,
    DECLINED,
    CANCELLED,
}
