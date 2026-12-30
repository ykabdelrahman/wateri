package com.wateri.core.model.unit

/** Display unit for volumes. [millilitersPerUnit] converts one unit into millilitres. */
enum class VolumeUnit(val millilitersPerUnit: Double, val symbol: String) {
    ML(millilitersPerUnit = 1.0, symbol = "ml"),
    L(millilitersPerUnit = 1_000.0, symbol = "L"),
    US_OZ(millilitersPerUnit = 29.5735, symbol = "oz"),
    UK_OZ(millilitersPerUnit = 28.4131, symbol = "fl oz"),
}
