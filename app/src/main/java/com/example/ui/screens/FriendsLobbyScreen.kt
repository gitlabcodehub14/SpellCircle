package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.DuelRoom
import com.example.game.School
import com.example.ui.components.SchoolBadge
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DamageRed
import com.example.ui.theme.HealGreen
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant
import com.example.viewmodel.UiState

@Composable
fun FriendsLobbyScreen(
    currentUserId: String,
    roomsState: UiState<List<DuelRoom>>,
    isBusy: Boolean,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var codeInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Friend Duel Lobby",
                    style = MaterialTheme.typography.displayMedium,
                    color = BurnishedGold,
                )
                Text(
                    text = "Host a private 1v1 duel room and send the 6-character code to a friend.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistLavender,
                )
            }

            // Host New Room
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.SportsKabaddi,
                                contentDescription = null,
                                tint = BurnishedGold,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Host a Duel Circle",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = StarlightWhite,
                                )
                                Text(
                                    text = "Creates an invite code your friend enters below",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistLavender,
                                )
                            }
                        }

                        Button(
                            onClick = onCreateRoom,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGold,
                                contentColor = ObsidianNight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_room_button"),
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = ObsidianNight,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.create_room))
                            }
                        }
                    }
                }
            }

            // Join Existing Room
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, ArcaneOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Join by Room Code",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite,
                        )
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { raw ->
                                codeInput = raw.uppercase().filter { it.isLetterOrDigit() }.take(6)
                            },
                            label = { Text(stringResource(R.string.room_code_hint)) },
                            placeholder = { Text("ARC74K") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("join_code_input"),
                        )
                        Button(
                            onClick = { onJoinRoom(codeInput) },
                            enabled = codeInput.length == 6 && !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("join_room_button"),
                        ) {
                            Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.join_room))
                        }
                    }
                }
            }

            // Active & Recent Rooms List
            item {
                Text(
                    text = "Your Duel Rooms",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightWhite,
                )
            }

            when (roomsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = BurnishedGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = roomsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val rooms = roomsState.data
                    if (rooms.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VelvetSurfaceVariant.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Groups,
                                        contentDescription = null,
                                        tint = MistLavender,
                                        modifier = Modifier.size(36.dp),
                                    )
                                    Text(
                                        text = "No duels yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarlightWhite,
                                    )
                                    Text(
                                        text = "Create a room above and share the code with a friend to start battling.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistLavender,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        items(rooms, key = { it.roomCode }) { room ->
                            DuelRoomRow(
                                room = room,
                                currentUserId = currentUserId,
                                onClick = { onOpenRoom(room.roomCode) },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DuelRoomRow(
    room: DuelRoom,
    currentUserId: String,
    onClick: () -> Unit,
) {
    val amHost = room.hostUid == currentUserId
    val oppName = if (amHost) room.guestName.ifBlank { "Waiting for friend..." } else room.hostName
    val oppSchool = School.fromName(if (amHost) room.guestSchool.ifBlank { room.hostSchool } else room.hostSchool)
    val (statusLabel, statusColor) = when {
        room.status == "waiting" -> "WAITING" to BurnishedGold
        room.status == "finished" && room.winnerUid == currentUserId -> "VICTORY" to HealGreen
        room.status == "finished" -> "FINISHED" to DamageRed
        room.turnUid == currentUserId -> "YOUR TURN" to HealGreen
        else -> "RIVAL TURN" to MistLavender
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TwilightSurface,
        border = BorderStroke(1.dp, if (room.turnUid == currentUserId && room.status == "active") HealGreen.copy(alpha = 0.7f) else ArcaneOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("room_row_${room.roomCode}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = room.roomCode,
                        style = MaterialTheme.typography.titleLarge,
                        color = BurnishedGold,
                    )
                    if (room.guestUid.isNotBlank()) {
                        SchoolBadge(school = oppSchool, compact = true)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "vs $oppName • Round ${room.round}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightWhite,
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }
    }
}
