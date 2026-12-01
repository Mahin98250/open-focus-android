package org.openfocus.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.blocking.WebsiteFilterStore

@Composable
fun WebsiteFilterScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { WebsiteFilterStore(context) }
    var domains by remember { mutableStateOf(store.blockedDomains()) }
    var vpnEnabled by remember { mutableStateOf(store.isVpnEnabled()) }
    var newDomain by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var vpnConsentPending by remember { mutableStateOf(false) }

    // VPN consent launcher
    val vpnConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            store.startVpn()
            vpnEnabled = true
        }
        vpnConsentPending = false
    }

    fun toggleVpn(enable: Boolean) {
        if (enable) {
            val intent = VpnService.prepare(context)
            if (intent != null) {
                vpnConsentPending = true
                vpnConsentLauncher.launch(intent)
            } else {
                store.startVpn()
                vpnEnabled = true
            }
        } else {
            store.stopVpn()
            vpnEnabled = false
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Language, contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text("Website Filter", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(Modifier.height(4.dp))
        Text(
            "Block distracting websites during focus sessions. " +
            "Uses a local-only VPN — no data leaves your device.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(16.dp))

        // VPN toggle card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Website Filtering", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        if (vpnEnabled) "Active — local VPN running" else "Off — tap to enable",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = vpnEnabled,
                    onCheckedChange = { toggleVpn(it) },
                    enabled = !vpnConsentPending
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Domain list header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Blocked Domains (${domains.size})",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground)
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Outlined.Add, contentDescription = "Add domain",
                    tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (domains.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text(
                "No blocked websites yet. Tap + to add a domain (e.g. instagram.com).",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(domains) { domain ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(domain, color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                store.removeDomain(domain)
                                domains = store.blockedDomains()
                            }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Quick presets
        Spacer(Modifier.height(16.dp))
        Text("Quick Add", fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        val presets = listOf("instagram.com","tiktok.com","twitter.com","reddit.com",
                             "facebook.com","snapchat.com","netflix.com","youtube.com")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.take(4).forEach { preset ->
                val already = domains.contains(preset)
                FilterChip(
                    selected = already,
                    onClick = {
                        if (already) { store.removeDomain(preset) }
                        else { store.addDomain(preset) }
                        domains = store.blockedDomains()
                    },
                    label = { Text(preset.removeSuffix(".com"), fontSize = 12.sp) }
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.drop(4).forEach { preset ->
                val already = domains.contains(preset)
                FilterChip(
                    selected = already,
                    onClick = {
                        if (already) { store.removeDomain(preset) }
                        else { store.addDomain(preset) }
                        domains = store.blockedDomains()
                    },
                    label = { Text(preset.removeSuffix(".com"), fontSize = 12.sp) }
                )
            }
        }
    }

    // Add domain dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; newDomain = "" },
            title = { Text("Block a website") },
            text = {
                OutlinedTextField(
                    value = newDomain,
                    onValueChange = { newDomain = it },
                    label = { Text("Domain (e.g. reddit.com)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newDomain.isNotBlank()) {
                        store.addDomain(newDomain)
                        domains = store.blockedDomains()
                    }
                    showAddDialog = false
                    newDomain = ""
                }) { Text("Block") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; newDomain = "" }) { Text("Cancel") }
            }
        )
    }
}
