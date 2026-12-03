package com.mrskillfull.gelatostock.domain.repository

import com.mrskillfull.gelatostock.domain.model.Sale
import com.mrskillfull.gelatostock.domain.model.SaleRequest

interface SaleRepository {
    suspend fun record(request: SaleRequest): Sale
}
