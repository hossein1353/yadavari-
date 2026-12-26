package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ReminderEntity
import com.example.data.ReminderPriority
import com.example.data.RepeatRule
import com.example.ui.theme.SuccessEmerald
import com.example.util.PersianFormat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderCard(
    item: ReminderEntity,
    nowMillis: Long = System.currentTimeMillis(),
    usePersianDigits: Boolean,
    showDateBadge: Boolean,
    onToggleComplete: () -> Unit,
    onToggleAlarm: () -> Unit,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val category = item.categoryEnum
    val priority = item.priorityEnum
    val overdue = item.isOverdue(nowMillis)

    val cardColor by animateColorAsState(
        targetValue = when {
            item.isCompleted -> MaterialTheme.colorScheme.surfaceContainerLow
            overdue -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "card_bg"
    )

    val borderColor = when {
        item.isCompleted -> MaterialTheme.colorScheme.outlineVariant
        overdue -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
        priority == ReminderPriority.HIGH -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (item.isCompleted) 0.72f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("reminder_card_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (item.isCompleted) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Vertical category accent bar
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, start = 4.dp)
                    .width(4.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (item.isCompleted) MaterialTheme.colorScheme.outline else category.color)
            )

            // 48dp accessible completion checkbox
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.testTag("toggle_complete_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (item.isCompleted) "علامت‌گذاری به عنوان انجام‌نشده" else "انجام شد",
                    tint = if (item.isCompleted) SuccessEmerald else category.color,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp, end = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.isAppointment && !item.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "قرار",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (item.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.location.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = item.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Time badge
                    MetaPill(
                        icon = Icons.Rounded.Schedule,
                        text = PersianFormat.formatTime(item.hour, item.minute, usePersianDigits),
                        tint = if (overdue) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        container = if (overdue) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        }
                    )

                    // Live countdown badge for pending reminders
                    if (!item.isCompleted) {
                        val countdownText = PersianFormat.formatCountdownCompact(
                            targetMillis = item.triggerAtMillis,
                            nowMillis = nowMillis,
                            usePersianDigits = usePersianDigits
                        )
                        MetaPill(
                            icon = Icons.Rounded.Alarm,
                            text = if (overdue) countdownText else "باقی‌مانده: $countdownText",
                            tint = if (overdue) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                            container = if (overdue) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            }
                        )
                    }

                    if (showDateBadge) {
                        MetaPill(
                            icon = Icons.Rounded.Event,
                            text = item.jalaliDate.formatDayMonth(usePersianDigits),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            container = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }

                    // Category badge
                    MetaPill(
                        icon = category.icon,
                        text = category.label,
                        tint = category.color,
                        container = category.color.copy(alpha = 0.12f)
                    )

                    if (priority == ReminderPriority.HIGH && !item.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = priority.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    if (item.repeatEnum != RepeatRule.NONE) {
                        MetaPill(
                            icon = Icons.Rounded.Repeat,
                            text = item.repeatEnum.label,
                            tint = MaterialTheme.colorScheme.secondary,
                            container = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        )
                    }
                }
            }

            // Secondary alarm & optional delete icon actions (full 48dp touch targets)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!item.isCompleted) {
                    IconButton(
                        onClick = onToggleAlarm,
                        modifier = Modifier.testTag("toggle_alarm_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (item.hasAlarm) Icons.Rounded.Alarm else Icons.Outlined.NotificationsOff,
                            contentDescription = if (item.hasAlarm) "آلارم فعال" else "فقط اعلان",
                            tint = if (item.hasAlarm) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_reminder_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: androidx.compose.ui.graphics.Color,
    container: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = container
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}
