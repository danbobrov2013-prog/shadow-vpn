package com.shadowvpn.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080B12)
private val Panel = Color(0xFF111827)
private val Muted = Color(0xFF8995A8)
private val Accent = Color(0xFF579BFF)
private val White = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    private lateinit var controller: WireGuardController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = WireGuardController(this)
        setContent { ShadowHome(controller) }
    }

    override fun onDestroy() {
        if (::controller.isInitialized) controller.close()
        super.onDestroy()
    }
}

@Composable
private fun ShadowHome(controller: WireGuardController) {
    val context = LocalContext.current
    var profileText by remember { mutableStateOf<String?>(null) }
    var profileLabel by remember { mutableStateOf("No profile imported") }
    var isConnected by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("NOT CONNECTED") }
    var message by remember {
        mutableStateOf("Import a WireGuard configuration supplied by your VPN server.")
    }

    fun connectWithProfile() {
        val config = profileText ?: return
        isBusy = true
        status = "CONNECTING"
        message = "Starting the WireGuard tunnel…"
        controller.connect(config) { result ->
            isBusy = false
            result.onSuccess {
                isConnected = true
                status = "CONNECTED"
                message = "WireGuard reports an active tunnel."
            }.onFailure { error ->
                isConnected = false
                status = "CONNECTION FAILED"
                message = error.message ?: "Unable to start the VPN tunnel."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            connectWithProfile()
        } else {
            status = "PERMISSION REQUIRED"
            message = "Android VPN permission was not granted. No tunnel was started."
        }
    }

    val profilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val loaded = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: error("Could not read the selected file.")
            }
            loaded.onSuccess { text ->
                profileText = text
                profileLabel = "WireGuard profile imported"
                status = "PROFILE READY"
                message = "Profile is kept in app memory only; it is not uploaded."
            }.onFailure { error ->
                profileText = null
                profileLabel = "No profile imported"
                status = "IMPORT FAILED"
                message = error.message ?: "Could not read the profile."
            }
        }
    }

    DisposableEffect(controller) {
        onDispose { }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF172A48)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Accent)
                        }
                        Column(modifier = Modifier.padding(start = 11.dp)) {
                            Text("SHADOW", color = White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            Text("PRIVATE NETWORK", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                        }
                    }
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Muted)
                }

                Spacer(Modifier.height(38.dp))
                Text("YOUR PRIVACY,", color = Muted, fontSize = 12.sp, letterSpacing = 2.4.sp)
                Text("YOUR CONTROL.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(30.dp))

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier.size(210.dp).clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        if (isConnected) Color(0xFF145B4A) else Color(0xFF1A3B69),
                                        Color(0xFF101A2B),
                                        Background
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier.size(158.dp).clip(CircleShape)
                            .border(
                                1.dp,
                                if (isConnected) Color(0xFF39C99A) else Color(0xFF315B91),
                                CircleShape
                            )
                            .background(Color(0xFF101A2A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isConnected) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (isConnected) Color(0xFF39C99A) else Accent,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(status, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(7.dp))
                Text(message, color = Muted, fontSize = 12.sp)

                Spacer(Modifier.height(26.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                                .background(Color(0xFF1B2A40)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, tint = Accent)
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("VPN CONFIGURATION", color = Muted, fontSize = 9.sp, letterSpacing = 1.3.sp)
                            Text(profileLabel, color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { profilePicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B2A40),
                        contentColor = White
                    )
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null)
                    Text("  IMPORT WIREGUARD PROFILE", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (isConnected) {
                            isBusy = true
                            status = "DISCONNECTING"
                            controller.disconnect { result ->
                                isBusy = false
                                result.onSuccess {
                                    isConnected = false
                                    status = "NOT CONNECTED"
                                    message = "The WireGuard tunnel is stopped."
                                }.onFailure { error ->
                                    status = "DISCONNECT FAILED"
                                    message = error.message ?: "Unable to stop the tunnel."
                                }
                            }
                        } else if (profileText == null) {
                            profilePicker.launch(arrayOf("*/*"))
                        } else {
                            val permission = controller.permissionIntent()
                            if (permission == null) connectWithProfile()
                            else permissionLauncher.launch(permission)
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isConnected) Color(0xFFE36B6B) else Accent,
                        contentColor = Color(0xFF07111F)
                    )
                ) {
                    Icon(Icons.Outlined.Bolt, contentDescription = null)
                    Text(
                        if (isBusy) "  PLEASE WAIT" else if (isConnected) "  DISCONNECT" else "  CONNECT",
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    "Profile keys stay on this device and are not sent to SHADOW servers.",
                    color = Color(0xFF78869B),
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(22.dp))
                Text(
                    "SHADOW VPN  •  VERSION 0.3.0",
                    color = Color(0xFF566174),
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
