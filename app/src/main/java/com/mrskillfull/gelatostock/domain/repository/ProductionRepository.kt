package com.mrskillfull.gelatostock.domain.repository

import com.mrskillfull.gelatostock.domain.model.ProductionRequest
import com.mrskillfull.gelatostock.domain.model.ProductionSession

interface ProductionRepository {
    suspend fun record(request: ProductionRequest): ProductionSession
}
