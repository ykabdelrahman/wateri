package com.wateri.core.model.appearance

/** Key of a colour theme defined by `:core:designsystem`. */
@JvmInline
value class ThemeId(val value: String) {
    init {
        require(value.isNotBlank()) { "ThemeId must not be blank" }
    }

    companion object {
        val DEFAULT = ThemeId("ocean")
    }
}
