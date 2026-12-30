package com.wateri.core.domain.goal

import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.POUNDS_PER_KILOGRAM
import com.wateri.core.model.unit.VolumeUnit
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToLong

/**
 * Recommended daily intake, ported from the original `ProfileModel.calculateDailyGoal` (analysis §3).
 *
 * The original works in `Float`, stores weight in pounds and divides by 2.2046 again, rounds the litre value
 * (minus 0.5 L) half-up to two decimals and multiplies by 33.814 to get US ounces. All of that is kept so that
 * results match the original to the millilitre (70.2 kg male moderate temperate → 2,700 ml).
 */
object GoalCalculator {
    private const val OUNCES_PER_LITRE = 33.814f

    operator fun invoke(profile: Profile): Milliliters = calculate(profile)

    fun calculate(profile: Profile): Milliliters {
        val weightLb = (profile.weightKg * POUNDS_PER_KILOGRAM).toFloat()
        val wKg = weightLb / 2.2046f
        val f2 = 2.3f * wKg
        val base = genderCoefficient(profile.gender) * wKg + 873.1f
        val s = base * activityMultiplier(profile.activityLevel)
        val s0 = base * activityMultiplier(ActivityLevel.SEDENTARY)
        val f3 = 0.107f * s + 92.2f
        val f4 = ((s - s0) * 0.75f) / 0.58f + 500.0f
        val extra = genderExtraMl(profile.gender) + climateExtraMl(profile.climate)
        val litres = (1700.0f + f2 + f3 + f4 + extra - (s * 0.119f - 2.25f)) / 1000.0f
        // Literal port of `f8 - ((f8 - (f8 - 500)) / 1000)`, i.e. "minus 0.5 L" with the original float error.
        val adjusted = litres - ((litres - (litres - 500.0f)) / 1000.0f)
        val rounded = BigDecimal(adjusted.toString()).setScale(2, RoundingMode.HALF_UP).toFloat()
        val ounces = rounded * OUNCES_PER_LITRE
        val ml = (ounces * VolumeUnit.US_OZ.millilitersPerUnit).roundToLong().coerceAtLeast(0)
        return Milliliters(ml.toDouble())
    }

    /**
     * [calculate] split into readable parts ([GoalBreakdown]). The formula's energy term
     * `k(activity) · (sexCoefficient · weight + 873.1)` is split so that sedentary adds no activity line and only
     * men get a sex line; the parts are the same algebra as [calculate] before its rounding, and the rounding line
     * makes them add up to `calculate(profile)` exactly.
     */
    fun breakdown(profile: Profile): GoalBreakdown {
        val w = ((profile.weightKg * POUNDS_PER_KILOGRAM).toFloat() / 2.2046f).toDouble()
        val g = genderCoefficient(profile.gender).toDouble()
        val gOther = genderCoefficient(Gender.FEMALE).toDouble()
        val k = energyShare(activityMultiplier(profile.activityLevel).toDouble())
        val kSedentary = energyShare(activityMultiplier(ActivityLevel.SEDENTARY).toDouble())
        val baseline = CONSTANT_ML + kSedentary * BMR_INTERCEPT
        val weight = WEIGHT_ML_PER_KG * w + kSedentary * gOther * w
        val activity = (k - kSedentary) * (gOther * w + BMR_INTERCEPT)
        val sex = k * (g - gOther) * w
        val pregnancy = genderExtraMl(profile.gender).toDouble()
        val climate = climateExtraMl(profile.climate).toDouble()
        val total = calculate(profile)
        val parts = baseline + weight + activity + sex + pregnancy + climate
        return GoalBreakdown(
            baselineMl = baseline,
            weightMl = weight,
            activityMl = activity,
            sexMl = sex,
            pregnancyMl = pregnancy,
            climateMl = climate,
            roundingMl = total.value - parts,
            total = total,
        )
    }

    /** Net share of the energy term per activity multiplier [a]: `0.107a + (a - 1.4)·0.75/0.58 - 0.119a`. */
    private fun energyShare(a: Double): Double {
        val sedentary = activityMultiplier(ActivityLevel.SEDENTARY).toDouble()
        return 0.107 * a + (a - sedentary) * 0.75 / 0.58 - 0.119 * a
    }

    /** 1700 + 92.2 + 500 + 2.25 − 500 (the "minus 0.5 L"). */
    private const val CONSTANT_ML = 1794.45
    private const val BMR_INTERCEPT = 873.1
    private const val WEIGHT_ML_PER_KG = 2.3

    internal fun genderCoefficient(gender: Gender): Float = when (gender) {
        Gender.MALE -> 11.472f
        Gender.FEMALE, Gender.PREGNANT, Gender.BREASTFEEDING, Gender.OTHER -> 8.126f
    }

    internal fun activityMultiplier(level: ActivityLevel): Float = when (level) {
        ActivityLevel.SEDENTARY -> 1.4f
        ActivityLevel.LIGHT -> 1.53f
        ActivityLevel.MODERATE -> 1.76f
        ActivityLevel.VERY_ACTIVE -> 2.25f
    }

    private fun genderExtraMl(gender: Gender): Float = when (gender) {
        Gender.PREGNANT -> 300.0f
        Gender.BREASTFEEDING -> 700.0f
        Gender.MALE, Gender.FEMALE, Gender.OTHER -> 0.0f
    }

    private fun climateExtraMl(climate: Climate): Float = when (climate) {
        Climate.HOT -> 500.0f
        Climate.COLD -> 200.0f
        Climate.TEMPERATE -> 0.0f
    }
}
