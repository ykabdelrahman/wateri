package com.wateri.core.model.unit

/** The original app's pounds-per-kilogram factor. */
const val POUNDS_PER_KILOGRAM = 2.2046

/** Display unit for body weight. */
enum class WeightUnit(val kilogramsPerUnit: Double, val symbol: String) {
    KG(kilogramsPerUnit = 1.0, symbol = "kg"),
    LB(kilogramsPerUnit = 1.0 / POUNDS_PER_KILOGRAM, symbol = "lb"),
    ;

    fun toKilograms(amount: Double): Double = amount * kilogramsPerUnit

    fun fromKilograms(kilograms: Double): Double = kilograms / kilogramsPerUnit
}
