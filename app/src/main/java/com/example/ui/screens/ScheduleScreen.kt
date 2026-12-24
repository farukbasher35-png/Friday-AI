package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MissionEntity
import com.example.data.local.MissionPriority
import com.example.ui.theme.StarkAmber
import com.example.ui.theme.StarkBorder
import com.example.ui.theme.StarkCrimson
import com.example.ui.theme.StarkCyan
import com.example.ui.theme.StarkEmerald
import com.example.ui.theme.StarkGold
import com.example.ui.theme.StarkNavyDark
import com.example.ui.theme.StarkSurfaceDark
import com.example.ui.theme.StarkSurfaceVariant
import com.example.ui.theme.StarkTextMuted
import com.example.ui.theme.StarkTextPrimary
import com.example.ui.theme.StarkTextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ScheduleScreen(
    missions: List<MissionEntity>,
    onAddMission: (title: String, description: String, timeMillis: Long, priority: MissionPriority, category: String) -> Unit,
    onToggleCompletion: (MissionEntity) -> Unit,
    onDeleteMission: (MissionEntity) -> Unit,
    onSpeakMission: (MissionEntity) -> Unit,
    onVoiceSchedulePrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredMissions = remember(missions, selectedFilter) {
        when (selectedFilter) {
            "ACTIVE" -> missions.filter { !it.isCompleted }
            "TACTICAL" -> missions.filter { it.priority == MissionPriority.TACTICAL }
            "CRITICAL" -> missions.filter { it.priority == MissionPriority.CRITICAL }
            "AVENGERS" -> missions.filter { it.priority == MissionPriority.AVENGERS }
            "COMPLETED" -> missions.filter { it.isCompleted }
            else -> missions
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Voice Scheduling Prompt Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVoiceSchedulePrompt() }
                        .testTag("voice_schedule_banner"),
                    colors = CardDefaults.cardColors(containerColor = StarkSurfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(StarkBorder))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(StarkCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = StarkCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VOICE SCHEDULING ACTIVE",
                                color = StarkCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Say: 'Schedule Avengers briefing tomorrow at 3 PM'",
                                color = StarkTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Filter Tabs
            item {
                val filters = listOf("ALL", "ACTIVE", "TACTICAL", "CRITICAL", "AVENGERS", "COMPLETED")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { f ->
                        val isSel = selectedFilter == f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSel) StarkCyan else StarkSurfaceDark)
                                .border(1.dp, if (isSel) StarkCyan else StarkBorder, RoundedCornerShape(16.dp))
                                .clickable { selectedFilter = f }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("filter_$f")
                        ) {
                            Text(
                                text = f,
                                color = if (isSel) StarkNavyDark else StarkTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Mission Items Count Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REGISTERED MISSIONS (${filteredMissions.size})",
                        color = StarkTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Empty state
            if (filteredMissions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = StarkCyan.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No missions found for this filter.",
                                color = StarkTextSecondary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Tap + to add a mission or schedule by voice.",
                                color = StarkTextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredMissions, key = { it.id }) { mission ->
                    MissionCardItem(
                        mission = mission,
                        onToggle = { onToggleCompletion(mission) },
                        onDelete = { onDeleteMission(mission) },
                        onSpeak = { onSpeakMission(mission) }
                    )
                }
            }
        }

        // Floating Action Button to Add Mission manually
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_mission_fab"),
            containerColor = StarkCyan,
            contentColor = StarkNavyDark
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Mission")
        }
    }

    if (showAddDialog) {
        AddMissionDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, desc, timeMillis, priority, category ->
                onAddMission(title, desc, timeMillis, priority, category)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun MissionCardItem(
    mission: MissionEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (mission.priority) {
        MissionPriority.ROUTINE -> StarkCyan
        MissionPriority.TACTICAL -> StarkGold
        MissionPriority.CRITICAL -> StarkAmber
        MissionPriority.AVENGERS -> StarkCrimson
    }

    val timeFormatted = SimpleDateFormat("h:mm a, MMMM d", Locale.getDefault())
        .format(mission.scheduledTimeMillis)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mission_item_${mission.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (mission.isCompleted) StarkNavyDark.copy(alpha = 0.6f) else StarkSurfaceDark
        ),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (mission.isCompleted) StarkBorder.copy(alpha = 0.5f) else StarkBorder
            )
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority & Category Badges
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(priorityColor.copy(alpha = 0.2f))
                            .border(1.dp, priorityColor.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = mission.priority.levelCode,
                            color = priorityColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StarkSurfaceVariant)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = mission.category.uppercase(),
                            color = StarkTextSecondary,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Complete Toggle
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(32.dp).testTag("toggle_complete_${mission.id}")
                ) {
                    Icon(
                        imageVector = if (mission.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Toggle Complete",
                        tint = if (mission.isCompleted) StarkEmerald else StarkTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = mission.title,
                color = if (mission.isCompleted) StarkTextMuted else StarkTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = if (mission.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )

            if (mission.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mission.description,
                    color = StarkTextMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer with Time & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = StarkCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeFormatted,
                        color = StarkCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Voice Playback Button
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.size(36.dp).testTag("speak_mission_${mission.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak Mission",
                            tint = StarkCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Delete Button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp).testTag("delete_mission_${mission.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Mission",
                            tint = StarkTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddMissionDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, description: String, timeMillis: Long, priority: MissionPriority, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(MissionPriority.TACTICAL) }
    var selectedCategory by remember { mutableStateOf("Tactical") }
    var timeOffsetHours by remember { mutableStateOf(2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StarkSurfaceDark,
        title = {
            Text(
                text = "LOG NEW STARK MISSION",
                color = StarkCyan,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Mission Title") },
                    placeholder = { Text("e.g. Nanotech Calibration") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StarkCyan,
                        unfocusedBorderColor = StarkBorder,
                        focusedTextColor = StarkTextPrimary,
                        unfocusedTextColor = StarkTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_title_field")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tactical Details") },
                    placeholder = { Text("e.g. Check telemetry conduits") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StarkCyan,
                        unfocusedBorderColor = StarkBorder,
                        focusedTextColor = StarkTextPrimary,
                        unfocusedTextColor = StarkTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_desc_field")
                )

                Text(
                    text = "PRIORITY PROTOCOL",
                    color = StarkTextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MissionPriority.entries.forEach { p ->
                        val isSel = selectedPriority == p
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) StarkCyan else StarkSurfaceVariant)
                                .clickable { selectedPriority = p }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = p.levelCode,
                                color = if (isSel) StarkNavyDark else StarkTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Text(
                    text = "SCHEDULE TIME",
                    color = StarkTextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1 to "+1h", 3 to "+3h", 6 to "+6h", 24 to "Tomorrow").forEach { (hrs, label) ->
                        val isSel = timeOffsetHours == hrs
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) StarkGold else StarkSurfaceVariant)
                                .clickable { timeOffsetHours = hrs }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSel) StarkNavyDark else StarkTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val cal = Calendar.getInstance()
                        cal.add(Calendar.HOUR_OF_DAY, timeOffsetHours)
                        onConfirm(title, description, cal.timeInMillis, selectedPriority, selectedCategory)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StarkCyan, contentColor = StarkNavyDark),
                modifier = Modifier.testTag("confirm_add_mission_btn")
            ) {
                Text("REGISTER")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = StarkTextMuted)
            }
        }
    )
}
