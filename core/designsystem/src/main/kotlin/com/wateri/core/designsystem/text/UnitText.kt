package com.wateri.core.designsystem.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.format.UnitSymbols
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit

/** The unit's symbol in the app language ("ml", "مل"), for labels next to a number. */
@Composable
@ReadOnlyComposable
fun unitSymbol(unit: VolumeUnit): String = stringResource(UnitSymbols.resOf(unit))

@Composable
@ReadOnlyComposable
fun unitSymbol(unit: WeightUnit): String = stringResource(UnitSymbols.resOf(unit))
