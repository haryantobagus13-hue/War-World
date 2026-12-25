package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Guild
import com.example.model.GuildMessage
import com.example.model.Territory
import com.example.model.UserProfile
import com.example.ui.WarWorldViewModel
import com.example.ui.components.GoldActionButton
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GuildScreen(
    profile: UserProfile,
    guilds: List<Guild>,
    messages: List<GuildMessage>,
    territories: List<Territory>,
    viewModel: WarWorldViewModel,
) {
    val myGuild = guilds.firstOrNull { it.id == profile.guildId }
    var showCreateDialog by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var spouseInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. My Guild / Join or Create
        item {
            RoyalCard(highlighted = myGuild != null) {
                SectionHeader(
                    title = if (myGuild != null) "[${myGuild.tag}] ${myGuild.name}" else "Sistem Guild Kerajaan",
                    subtitle = if (myGuild != null) {
                        "Lv.${myGuild.level} • ${myGuild.memberCount} Anggota • Poin Perang ${formatNumber(myGuild.warPoints)}"
                    } else {
                        "Bergabung atau dirikan Guild untuk Chat & Perang Wilayah."
                    },
                    icon = Icons.Default.Groups,
                )
                Spacer(Modifier.height(8.dp))
                if (myGuild == null) {
                    GoldActionButton(
                        text = "Dirikan Guild Baru",
                        icon = Icons.Default.Add,
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("create_guild_button"),
                    )
                    Spacer(Modifier.height(10.dp))
                    if (guilds.isEmpty()) {
                        Text("Belum ada guild. Jadilah pendiri pertama di server ini!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    } else {
                        guilds.forEach { g ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBg,
                                border = BorderStroke(1.dp, ObsidianBorder),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("[${g.tag}] ${g.name}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("${g.memberCount}/50 anggota • Poin ${formatNumber(g.warPoints)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.joinGuild(g) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, RoyalGold),
                                    ) {
                                        Text("Gabung", color = RoyalGold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(myGuild.description.ifBlank { "Berjuang bersama menaklukkan Takhta Dunia." }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        // 2. Interactive Real-Time Guild Chat
        if (myGuild != null) {
            item {
                RoyalCard {
                    SectionHeader(
                        title = "Chat Interaktif Guild",
                        subtitle = "Sinkronisasi real-time antar anggota guild.",
                        icon = Icons.Default.Chat,
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (messages.isEmpty()) {
                                Text("Belum ada pesan. Sapa rekan guild pertamamu!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                messages.takeLast(12).forEach { msg ->
                                    val isMe = msg.senderId == profile.userId
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                                    ) {
                                        Text(
                                            text = "${msg.senderName} • ${msg.senderTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMe) RoyalGold else ArcaneSapphire,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isMe) RoyalGold.copy(alpha = 0.2f) else ObsidianSurfaceElevated,
                                        ) {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { if (it.length <= 250) chatInput = it },
                            placeholder = { Text("Tulis pesan strategi...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("guild_chat_input"),
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    viewModel.sendGuildChat(myGuild, chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier.testTag("guild_chat_send_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim pesan", tint = RoyalGold)
                        }
                    }
                }
            }
        }

        // 3. Weekly Cross-Server Guild War Territory Map
        item {
            RoyalCard(highlighted = true) {
                SectionHeader(
                    title = "Perang Wilayah Antar Server",
                    subtitle = "Kerahkan pasukan mingguan untuk menguasai 5 wilayah suci.",
                    icon = Icons.Default.Flag,
                )
                Spacer(Modifier.height(8.dp))
                territories.forEach { t ->
                    val ownedByMyGuild = myGuild != null && t.controllingGuildId == myGuild.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (ownedByMyGuild) EmeraldRelic else ObsidianBorder),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (ownedByMyGuild) EmeraldRelic else ImperialCrimson,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.name, style = MaterialTheme.typography.titleSmall, color = RoyalGoldSoft)
                                Text("Dikuasai: ${t.controllingGuildName} (${formatNumber(t.warPower)})", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text(t.bonusText, style = MaterialTheme.typography.labelSmall, color = ArcaneSapphire)
                            }
                            if (myGuild != null) {
                                GoldActionButton(
                                    text = "Serbu",
                                    onClick = { viewModel.deployToGuildWar(myGuild, t) },
                                )
                            } else {
                                StatusChip("Butuh Guild", TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 4. In-Game Royal Marriage System
        item {
            RoyalCard {
                SectionHeader(
                    title = "Pernikahan Kerajaan",
                    subtitle = "Buff pasangan aktif di Puzzle, Raid & PvP (+15% ATK, +10% Emas).",
                    icon = Icons.Default.Favorite,
                )
                Spacer(Modifier.height(8.dp))
                if (profile.married) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Pasangan: ${profile.spouseName}", style = MaterialTheme.typography.titleMedium, color = ImperialCrimson)
                            Text("Cincin Abadi Tier ${profile.weddingRingTier}/5", style = MaterialTheme.typography.bodySmall, color = RoyalGoldSoft)
                        }
                        if (profile.weddingRingTier < 5L) {
                            GoldActionButton(
                                text = "Upgrade (${150 * profile.weddingRingTier}💎)",
                                onClick = { viewModel.upgradeWeddingRing() },
                            )
                        } else {
                            StatusChip("MAX TIER", RoyalGold)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = spouseInput,
                        onValueChange = { if (it.length <= 36) spouseInput = it },
                        label = { Text("Nama Pasangan") },
                        placeholder = { Text("Contoh: Lady Seraphina") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    GoldActionButton(
                        text = "Menikah (200 Permata)",
                        icon = Icons.Default.Favorite,
                        onClick = {
                            viewModel.marryPartner(spouseInput)
                            spouseInput = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("marry_button"),
                    )
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showCreateDialog) {
        var gName by remember { mutableStateOf("") }
        var gTag by remember { mutableStateOf("") }
        var gDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Dirikan Guild Baru", style = MaterialTheme.typography.titleLarge, color = RoyalGoldSoft) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = gName, onValueChange = { if (it.length <= 36) gName = it }, label = { Text("Nama Guild") }, singleLine = true)
                    OutlinedTextField(value = gTag, onValueChange = { if (it.length <= 5) gTag = it.uppercase() }, label = { Text("Tag (2-5 huruf)") }, singleLine = true)
                    OutlinedTextField(value = gDesc, onValueChange = { if (it.length <= 150) gDesc = it }, label = { Text("Semboyan") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createGuild(gName, gTag, gDesc)
                    showCreateDialog = false
                }) { Text("Dirikan", color = RoyalGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal", color = TextSecondary) }
            },
        )
    }
}
