package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.repository.PurchaseRepository

class CancelTicketUseCase(
    private val repository: PurchaseRepository,
) {
    suspend operator fun invoke(purchaseId: String): Resource<Unit> = repository.cancelPurchase(purchaseId)
}
