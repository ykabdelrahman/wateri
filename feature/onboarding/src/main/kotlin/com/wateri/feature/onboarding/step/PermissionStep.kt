package com.wateri.feature.onboarding.step

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.notifications.permission.ExactAlarmPermission
import com.wateri.core.notifications.permission.NotificationPermission
import com.wateri.feature.onboarding.R

/**
 * Asks for POST_NOTIFICATIONS, then — only if exact alarms are off — explains why "Alarms & reminders"
 * matters with a button to that settings page. Re-checks both whenever the app resumes.
 */
@Composable
internal fun PermissionStep(
    asked: Boolean,
    completing: Boolean,
    onAsked: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    companion: CharacterId = CharacterId.DEFAULT,
) {
    val context = LocalContext.current
    var notificationsOn by remember { mutableStateOf(NotificationPermission.isGranted(context)) }
    var exactOn by remember { mutableStateOf(ExactAlarmPermission.isGranted(context)) }
    LifecycleResumeEffect(Unit) {
        notificationsOn = NotificationPermission.isGranted(context)
        exactOn = ExactAlarmPermission.isGranted(context)
        onPauseOrDispose {}
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsOn = granted
        onAsked()
    }
    val request = {
        val permission = NotificationPermission.PERMISSION
        if (permission != null &&
            NotificationPermission.needsRuntimeRequest(context)
        ) {
            launcher.launch(permission)
        } else {
            // Already granted (or not needed): re-read it, or the step would say "No problem" after a grant made
            // while it was on screen.
            notificationsOn = NotificationPermission.isGranted(context)
            onAsked()
        }
    }
    PermissionContent(
        companion = companion,
        asked = asked,
        notificationsOn = notificationsOn,
        showExactCard = asked && notificationsOn && !exactOn && ExactAlarmPermission.isRequestable(),
        completing = completing,
        onRequest = request,
        onLater = onAsked,
        onOpenExact = {
            ExactAlarmPermission.settingsIntent(context)?.let {
                try {
                    context.startActivity(it)
                } catch (_: ActivityNotFoundException) {
                    exactOn = true
                }
            }
        },
        onFinish = onFinish,
        modifier = modifier,
    )
}

@Composable
internal fun PermissionContent(
    asked: Boolean,
    notificationsOn: Boolean,
    showExactCard: Boolean,
    completing: Boolean,
    onRequest: () -> Unit,
    onLater: () -> Unit,
    onOpenExact: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    companion: CharacterId = CharacterId.DEFAULT,
) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    Column(modifier.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Lagoon(
                Modifier.fillMaxWidth().height(if (asked) 158.dp else 230.dp).clip(WateriTheme.shapes.large),
                character = companion,
            ) {
                Friend(companion, Modifier.align(Alignment.Center).width(if (asked) 156.dp else 210.dp))
            }
            val (title, body) = when {
                !asked -> R.string.onboarding_permission_title to R.string.onboarding_permission_body
                notificationsOn -> R.string.onboarding_permission_ready to R.string.onboarding_permission_ready_body
                else -> R.string.onboarding_permission_ready to R.string.onboarding_permission_denied_body
            }
            StepHeader(stringResource(title), stringResource(body), centered = true)
            AnimatedVisibility(
                visible = showExactCard,
                enter = fadeIn(motion.standard()) + slideInVertically(motion.standard()) { it / 6 },
            ) {
                WateriCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Text(
                        stringResource(R.string.onboarding_exact_title),
                        style = WateriTheme.typography.titleSmall,
                        color = colors.text,
                    )
                    Text(
                        stringResource(R.string.onboarding_exact_body),
                        style = WateriTheme.typography.bodySmall,
                        color = colors.textMuted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    SecondaryButton(stringResource(R.string.onboarding_exact_action), onClick = onOpenExact)
                }
            }
        }
        Column(Modifier.padding(top = 8.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (asked) {
                PillButton(
                    stringResource(R.string.onboarding_start),
                    onClick = onFinish,
                    loading = completing,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                PillButton(
                    stringResource(R.string.onboarding_permission_allow),
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(),
                )
                SecondaryButton(stringResource(R.string.onboarding_permission_later), onClick = onLater, quiet = true)
            }
        }
    }
}
