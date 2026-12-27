package com.tapvault.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tapvault.data.local.AppPrefs
import com.tapvault.security.BiometricAuth
import com.tapvault.ui.components.GhostButton
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.SettingsViewModel
import kotlinx.coroutines.launch

private sealed interface PwAction {
    data class Export(val uri: Uri) : PwAction
    data class Import(val uri: Uri) : PwAction
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val vm: SettingsViewModel = viewModel()
    val scope = rememberCoroutineScope()

    var biometric by remember { mutableStateOf(AppPrefs.biometricEnabled(context)) }
    var autoBackup by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<PwAction?>(null) }

    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri -> if (uri != null) pending = PwAction.Export(uri) }

    val importPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pending = PwAction.Import(uri) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(18.dp).verticalScroll(rememberScrollState())
    ) {
        Text("Settings", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("local vault & security", color = Tv.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))

        status?.let {
            GlassCard(fill = Tv.Accent2.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text(it, color = Tv.Text, fontSize = 12.5.sp)
            }
        }

        SettingRow(Icons.Filled.PhoneAndroid, "On-device vault", "Nothing leaves your phone", trailingText = "On")
        SettingRow(Icons.Filled.Lock, "Vault encryption", "AES-256 at rest (SQLCipher)", trailingText = "Always")
        SettingRow(
            Icons.Filled.Fingerprint, "Biometric lock", "Require fingerprint / face to open",
            toggle = biometric
        ) { want ->
            if (want && !BiometricAuth.canAuthenticate(context)) {
                status = "No biometric is enrolled on this device. Add one in system settings first."
            } else {
                biometric = want
                AppPrefs.setBiometricEnabled(context, want)
                status = if (want) "Biometric lock enabled." else "Biometric lock disabled."
            }
        }
        SettingRow(Icons.Filled.Backup, "Auto-backup", "Daily encrypted .vault file", toggle = autoBackup) { autoBackup = it }

        Spacer(Modifier.height(16.dp))
        GhostButton("Export encrypted backup", Icons.Filled.Upload, Modifier.fillMaxWidth()) {
            status = null
            exportPicker.launch("tapvault-backup.vault")
        }
        Spacer(Modifier.height(10.dp))
        GhostButton("Import backup", Icons.Filled.Download, Modifier.fillMaxWidth()) {
            status = null
            importPicker.launch(arrayOf("application/octet-stream", "*/*"))
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "NFCVault · on-device · 13.56 MHz NFC only",
            color = Tv.TextFaint, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(120.dp))
    }

    pending?.let { action ->
        val isExport = action is PwAction.Export
        PasswordDialog(
            title = if (isExport) "Set a backup password" else "Enter backup password",
            confirmLabel = if (isExport) "Export" else "Import",
            onDismiss = { pending = null },
            onConfirm = { pw ->
                val chars = pw.toCharArray()
                pending = null
                scope.launch {
                    val result = when (action) {
                        is PwAction.Export -> vm.export(action.uri, chars)
                        is PwAction.Import -> vm.import(action.uri, chars)
                    }
                    status = when (result) {
                        is SettingsViewModel.Status.Ok -> result.message
                        is SettingsViewModel.Status.Err -> result.message
                    }
                }
            }
        )
    }
}

@Composable
private fun PasswordDialog(
    title: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var pw by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Tv.BgElevated,
        title = { Text(title, color = Tv.Text) },
        text = {
            OutlinedTextField(
                value = pw,
                onValueChange = { pw = it },
                singleLine = true,
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Tv.Accent,
                    unfocusedBorderColor = Tv.Stroke,
                    focusedLabelColor = Tv.Accent,
                    unfocusedLabelColor = Tv.TextFaint,
                    focusedTextColor = Tv.Text,
                    unfocusedTextColor = Tv.Text,
                    cursorColor = Tv.Accent2
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { if (pw.length >= 4) onConfirm(pw) }) {
                Text(confirmLabel, color = Tv.Accent2)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Tv.TextDim) }
        }
    )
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
