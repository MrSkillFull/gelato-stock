package com.mrskillfull.gelatostock.domain.model

data class Flavor(
    val id: Long,
    val name: String,
    val defaultPriceCents: Long?,
    val active: Boolean,
)
