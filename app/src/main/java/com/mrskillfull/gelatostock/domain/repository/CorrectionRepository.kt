package com.mrskillfull.gelatostock.domain.repository

import com.mrskillfull.gelatostock.domain.model.CorrectionReceipt
import com.mrskillfull.gelatostock.domain.model.CorrectionRequest

interface CorrectionRepository {
    suspend fun record(request: CorrectionRequest): CorrectionReceipt
}
