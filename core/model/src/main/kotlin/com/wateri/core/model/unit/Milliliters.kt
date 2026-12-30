package com.wateri.core.model.unit

/** A volume, always stored in millilitres. Convert at the UI edge with [toUnit] / [of]. */
@JvmInline
value class Milliliters(val value: Double) : Comparable<Milliliters> {
    init {
        require(value.isFinite()) { "Volume must be finite, was $value" }
    }

    operator fun plus(other: Milliliters): Milliliters = Milliliters(value + other.value)

    operator fun minus(other: Milliliters): Milliliters = Milliliters(value - other.value)

    operator fun times(factor: Double): Milliliters = Milliliters(value * factor)

    operator fun div(other: Milliliters): Double = value / other.value

    override fun compareTo(other: Milliliters): Int = value.compareTo(other.value)

    fun coerceAtLeastZero(): Milliliters = if (value < 0.0) ZERO else this

    fun toUnit(unit: VolumeUnit): Double = value / unit.millilitersPerUnit

    companion object {
        val ZERO = Milliliters(0.0)

        fun of(amount: Double, unit: VolumeUnit): Milliliters = Milliliters(amount * unit.millilitersPerUnit)
    }
}

val Int.ml: Milliliters get() = Milliliters(toDouble())
