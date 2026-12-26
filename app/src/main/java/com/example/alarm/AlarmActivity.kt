package com.example.alarm

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReminderCategory
import com.example.ui.theme.YadavariTheme
import com.example.util.PersianFormat

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenFlags()

        val reminderId = intent.getLongExtra(AlarmConstants.EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(AlarmConstants.EXTRA_TITLE) ?: "یادآوری"
        val description = intent.getStringExtra(AlarmConstants.EXTRA_DESCRIPTION) ?: ""
        val location = intent.getStringExtra(AlarmConstants.EXTRA_LOCATION) ?: ""
        val categoryKey = intent.getStringExtra(AlarmConstants.EXTRA_CATEGORY) ?: "PERSONAL"
        val jalaliDateStr = intent.getStringExtra(AlarmConstants.EXTRA_JALALI_DATE_STR) ?: ""
        val timeStr = intent.getStringExtra(AlarmConstants.EXTRA_TIME_STR)
            ?: PersianFormat.formatTimeFromMillis(System.currentTimeMillis(), true)
        val snoozeMinutes = intent.getIntExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, 10)
        val isTest = intent.getBooleanExtra(AlarmConstants.EXTRA_IS_TEST, false)

        setContent {
            YadavariTheme(darkTheme = true) {
                AlarmFullScreenUi(
                    title = title,
                    description = description,
                    location = location,
                    category = ReminderCategory.fromKey(categoryKey),
                    jalaliDateStr = jalaliDateStr,
                    timeStr = timeStr,
                    snoozeMinutes = snoozeMinutes,
                    isTest = isTest,
                    onDismiss = {
                        sendAlarmAction(AlarmConstants.ACTION_STOP_ALARM, reminderId)
                        finish()
                    },
                    onSnooze = {
                        sendAlarmAction(AlarmConstants.ACTION_SNOOZE_ALARM, reminderId)
                        finish()
                    },
                    onComplete = {
                        sendAlarmAction(AlarmConstants.ACTION_COMPLETE_ALARM, reminderId)
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KeyguardManager::class.java)
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun sendAlarmAction(action: String, reminderId: Long) {
        val receiverIntent = Intent(this, AlarmActionReceiver::class.java).apply {
            this.action = action
            putExtras(intent.extras ?: Bundle())
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
        }
        sendBroadcast(receiverIntent)
    }
}

@Composable
private fun AlarmFullScreenUi(
    title: String,
    description: String,
    location: String,
    category: ReminderCategory,
    jalaliDateStr: String,
    timeStr: String,
    snoozeMinutes: Int,
    isTest: Boolean,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    onComplete: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "alarm_pulse")
    val outerScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer_pulse"
    )
    val bellScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bell_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A3D3F),
                        Color(0xFF0D2021),
                        Color(0xFF081212)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = if (isTest) "آلارم آزمایشی یادآوری" else "آلارم ${category.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = timeStr,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge
                )
                if (jalaliDateStr.isNotBlank()) {
                    Text(
                        text = jalaliDateStr,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFB7D8D6)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(outerScale)
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .scale(bellScale)
                            .background(
                                MaterialTheme.colorScheme.secondary,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "آلارم فعال",
                            tint = Color(0xFF281900),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (location.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = location,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                if (description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFCDE1E0),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("alarm_dismiss_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.AlarmOff, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "خاموش کردن آلارم",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = onSnooze,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("alarm_snooze_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f),
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعویق ${PersianFormat.formatNumber(snoozeMinutes)} دقیقه")
                    }

                    if (!isTest) {
                        OutlinedButton(
                            onClick = onComplete,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("alarm_complete_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("انجام شد")
                        }
                    }
                }

                Text(
                    text = "طراح:حسین اسدی",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7EA1A0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}
