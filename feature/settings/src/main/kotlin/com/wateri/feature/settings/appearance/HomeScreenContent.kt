package com.wateri.feature.settings.appearance

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold

/** Home screen events. */
internal data class HomeScreenActions(
    val onLayout: (HomeLayout) -> Unit = {},
    val onShowCalendar: (Boolean) -> Unit = {},
    val onShakeToUndo: (Boolean) -> Unit = {},
    val onWaterFillTilt: (Boolean) -> Unit = {},
    val onColorFill: (Boolean) -> Unit = {},
    val onGroupFill: (Boolean) -> Unit = {},
) {
    companion object {
        fun from(vm: PreferencesViewModel) = HomeScreenActions(
            vm::setHomeLayout,
            vm::setShowCalendar,
            vm::setShakeToUndo,
            vm::setWaterFillTilt,
            vm::setColorFill,
            vm::setGroupFillByType,
        )
    }
}

/**
 * Home screen: layout picker with mini previews, then the home toggles. Water fill tilt only moves the
 * Character layout's water, so its toggle is disabled (and says so) for Ring and Grid.
 */
@Composable
internal fun HomeScreenContent(state: PreferencesUiState, actions: HomeScreenActions, onBack: () -> Unit) {
    val s = state.settings
    SettingsScaffold(stringResource(R.string.settings_home_screen), onBack) {
        LayoutPicker(s.homeLayout, s.colorFill, actions.onLayout, state.profile)
        SettingsGroup(title = stringResource(R.string.settings_home_controls)) {
            ToggleRow(
                stringResource(R.string.settings_show_calendar),
                s.showCalendar,
                actions.onShowCalendar,
                leadingIcon = WateriIcons.Ui.calendar,
            )
            SettingsDivider(inset = true)
            ToggleRow(
                stringResource(R.string.settings_shake_to_undo),
                s.shakeToUndo,
                actions.onShakeToUndo,
                subtitle = stringResource(R.string.settings_shake_to_undo_sub),
                leadingIcon = R.drawable.settings_ic_vibrate,
            )
        }
        SettingsGroup(title = stringResource(R.string.settings_water)) {
            ToggleRow(
                stringResource(R.string.settings_water_fill_tilt),
                s.waterFillTilt,
                actions.onWaterFillTilt,
                enabled = s.homeLayout == HomeLayout.CHARACTER,
                subtitle = stringResource(R.string.settings_water_fill_tilt_sub),
                leadingIcon = R.drawable.settings_ic_level,
            )
            SettingsDivider(inset = true)
            ToggleRow(
                stringResource(R.string.settings_color_fill),
                s.colorFill,
                actions.onColorFill,
                subtitle = stringResource(R.string.settings_color_fill_sub),
                leadingIcon = R.drawable.settings_ic_palette,
            )
            SettingsDivider(inset = true)
            ToggleRow(
                stringResource(R.string.settings_group_fill),
                s.groupFillByType,
                actions.onGroupFill,
                enabled = s.colorFill,
                subtitle = stringResource(R.string.settings_group_fill_sub),
                leadingIcon = R.drawable.settings_ic_grid,
            )
        }
    }
}
