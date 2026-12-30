package com.wateri.feature.settings.reminders

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.notifications.permission.BatteryOptimisation
import com.wateri.core.notifications.permission.ExactAlarmPermission
import com.wateri.core.notifications.permission.NotificationPermission
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold

/**
 * Manage permission: notification status (request it, or open the app's notification settings once
 * Android stops asking), "Alarms & reminders" status and the battery-optimisation exemption. All three refresh when
 * the user comes back.
 */
@Composable
internal fun NotificationPermissionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var notifications by remember { mutableStateOf(NotificationPermission.isGranted(context)) }
    var alarms by remember { mutableStateOf(ExactAlarmPermission.isGranted(context)) }
    var battery by remember { mutableStateOf(BatteryOptimisation.isIgnoring(context)) }
    LifecycleResumeEffect(Unit) {
        notifications = NotificationPermission.isGranted(context)
        alarms = ExactAlarmPermission.isGranted(context)
        battery = BatteryOptimisation.isIgnoring(context)
        onPauseOrDispose {}
    }
    var asked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifications = granted && NotificationPermission.isGranted(context)
        asked = true
    }
    val permission = NotificationPermission.PERMISSION
    SettingsScaffold(stringResource(R.string.settings_permission_title), onBack) {
        SettingsGroup(
            stringResource(R.string.settings_permission_notifications),
            footer = stringResource(R.string.settings_permission_notifications_footer),
        ) {
            StatusRow(notifications)
            SettingsDivider()
            ManageRow(if (notifications) R.string.settings_manage else R.string.settings_reminders_allow) {
                if (permission != null && NotificationPermission.needsRuntimeRequest(context) && !asked) {
                    launcher.launch(permission)
                } else {
                    context.open(NotificationPermission.appSettingsIntent(context))
                }
            }
        }
        SettingsGroup(
            stringResource(R.string.settings_permission_alarms),
            footer = stringResource(R.string.settings_permission_alarms_footer),
        ) {
            StatusRow(alarms)
            val intent = ExactAlarmPermission.settingsIntent(context)
            if (intent != null) {
                SettingsDivider()
                ManageRow { context.open(intent) }
            }
        }
        SettingsGroup(
            stringResource(R.string.settings_permission_battery),
            footer = stringResource(R.string.settings_permission_battery_footer),
        ) {
            StatusRow(battery, R.string.settings_battery_unrestricted, R.string.settings_battery_restricted)
            SettingsDivider()
            ManageRow { context.open(*BatteryOptimisation.manageIntents(context).toTypedArray()) }
        }
    }
}

@Composable
private fun StatusRow(
    granted: Boolean,
    @StringRes grantedText: Int = R.string.settings_granted,
    @StringRes deniedText: Int = R.string.settings_not_granted,
) {
    val colors = WateriTheme.colors
    val tint = if (granted) colors.success else colors.warning
    SettingsRow(
        stringResource(if (granted) grantedText else deniedText),
        leadingIcon = if (granted) WateriIcons.Ui.check else R.drawable.settings_ic_info,
        leadingTint = tint,
        titleColor = tint,
    )
}

@Composable
private fun ManageRow(@StringRes label: Int = R.string.settings_manage, onClick: () -> Unit) {
    SettingsRow(stringResource(label), titleColor = WateriTheme.colors.primary, onClick = onClick)
}

/** Opens the first of [intents] the phone has a screen for. */
private fun Context.open(vararg intents: Intent) {
    for (intent in intents) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (_: ActivityNotFoundException) {
            // Some OEM builds drop these settings pages; try the next one. The status row still tells the truth.
        }
    }
}
