package com.tapvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tapvault.ui.components.AppBackground
import com.tapvault.ui.screens.CloneScreen
import com.tapvault.ui.screens.DetailScreen
import com.tapvault.ui.screens.EmulateScreen
import com.tapvault.ui.screens.ScanScreen
import com.tapvault.ui.screens.SettingsScreen
import com.tapvault.ui.screens.ToolsScreen
import com.tapvault.ui.screens.VaultScreen
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.VaultViewModel

@Composable
fun TapVaultRoot(nfcAvailable: Boolean, nfcEnabled: Boolean) {
    val nav = rememberNavController()
    val vaultVm: VaultViewModel = viewModel()
    val backEntry by nav.currentBackStackEntryAsState()
    val route = backEntry?.destination?.route
    val showBar = route in setOf("vault", "emulate", "tools", "settings")

    Box(Modifier.fillMaxSize()) {
        AppBackground(Modifier.fillMaxSize())

        NavHost(nav, startDestination = "vault", modifier = Modifier.fillMaxSize()) {
            composable("vault") {
                VaultScreen(
                    vaultVm = vaultVm,
                    nfcEnabled = nfcEnabled && nfcAvailable,
                    onOpenCard = { nav.navigate("detail/$it") },
                    onScan = { nav.navigate("scan") }
                )
            }
            composable("scan") {
                ScanScreen(onClose = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
            }
            composable("detail/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toLongOrNull() ?: -1L
                DetailScreen(
                    id = id,
                    vaultVm = vaultVm,
                    onBack = { nav.popBackStack() },
                    onClone = { nav.navigate("clone/$id") },
                    onEmulate = { nav.navigate("emulate") }
                )
            }
            composable("clone/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toLongOrNull() ?: -1L
                CloneScreen(id = id, vaultVm = vaultVm, onClose = { nav.popBackStack() })
            }
            composable("emulate") { EmulateScreen(vaultVm = vaultVm, onScan = { nav.navigate("scan") }) }
            composable("tools") { ToolsScreen(nfcEnabled = nfcEnabled && nfcAvailable) }
            composable("settings") { SettingsScreen() }
        }

        if (showBar) {
            BottomBar(
                current = route,
                modifier = Modifier.align(Alignment.BottomCenter),
                onSelect = { dest ->
                    if (dest != route) nav.navigate(dest) {
                        popUpTo("vault") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onScan = { nav.navigate("scan") }
            )
        }
    }
}

@Composable
private fun BottomBar(
    current: String?,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit,
    onScan: () -> Unit
) {
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Tv.Surface)
                .border(1.dp, Tv.Stroke, RoundedCornerShape(18.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavItem("Vault", Icons.Filled.CreditCard, current == "vault") { onSelect("vault") }
            NavItem("Emulate", Icons.Filled.Contactless, current == "emulate") { onSelect("emulate") }
            Spacer(Modifier.size(56.dp)) // room for FAB
            NavItem("Tools", Icons.Outlined.Build, current == "tools") { onSelect("tools") }
            NavItem("Me", Icons.Filled.Person, current == "settings") { onSelect("settings") }
        }

        // centered floating scan button
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-6).dp)
                .size(54.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Tv.Accent, Tv.Accent2)))
                .clickable { onScan() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, "Scan a card", tint = Tv.Bg, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() }.padding(6.dp)
    ) {
        Icon(
            icon, label,
            tint = if (selected) Tv.Signal else Tv.TextFaint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            label,
            color = if (selected) Tv.Signal else Tv.TextFaint,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
