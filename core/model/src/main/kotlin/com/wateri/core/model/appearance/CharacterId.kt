package com.wateri.core.model.appearance

/** Stable key of a home-screen character asset (e.g. `female0`). */
@JvmInline
value class CharacterId(val value: String) {
    init {
        require(value.isNotBlank()) { "CharacterId must not be blank" }
    }

    companion object {
        val DEFAULT = CharacterId("female0")
    }
}
