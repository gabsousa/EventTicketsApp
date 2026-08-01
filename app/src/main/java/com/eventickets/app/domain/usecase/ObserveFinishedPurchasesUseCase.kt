package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow

class ObserveFinishedPurchasesUseCase(
    private val repository: PurchaseRepository,
) {
    operator fun invoke(): Flow<List<Purchase>> = repository.observeFinishedPurchases()
}
