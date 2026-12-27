package com.tapvault.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.ui.components.GhostButton
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.theme.Tv

@Composable
fun SettingsScreen() {
    // These toggles are UI preferences for now; encryption itself is always on (SQLCipher).
    var biometric by remember { mutableStateOf(false) }
    var autoBackup by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(18.dp).verticalScroll(rememberScrollState())
    ) {
        Text("Settings", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("local vault & security", color = Tv.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))

        SettingRow(Icons.Filled.PhoneAndroid, "On-device vault", "Nothing leaves your phone", trailingText = "On")
        SettingRow(Icons.Filled.Lock, "Vault encryption", "AES-256 at rest (SQLCipher)", trailingText = "Always")
        SettingRow(Icons.Filled.Fingerprint, "Biometric lock", "Require fingerprint / face to open", toggle = biometric) { biometric = it }
        SettingRow(Icons.Filled.Backup, "Auto-backup", "Daily encrypted .vault file", toggle = autoBackup) { autoBackup = it }

        Spacer(Modifier.height(16.dp))
        GhostButton("Export encrypted backup", Icons.Filled.Upload, Modifier.fillMaxWidth()) {
            // TODO(phase 6): serialize the vault to an AES-encrypted .vault file via the system file picker.
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "TapVault · on-device · 13.56 MHz NFC only",
            color = Tv.TextFaint, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Spacer(Modifier.height(120.dp))
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    toggle: Boolean? = null,
    onToggle: ((Boolean) -> Unit)? = null
) {
    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Tv.Text.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Tv.TextFaint, fontSize = 11.sp)
            }
            when {
                toggle != null && onToggle != null -> Switch(
                    checked = toggle, onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Tv.Bg,
                        checkedTrackColor = Tv.Accent,
                        uncheckedTrackColor = Tv.Glass,
                        uncheckedBorderColor = Tv.Stroke
                    )
                )
                trailingText != null -> Text(trailingText, color = Tv.Accent2, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
