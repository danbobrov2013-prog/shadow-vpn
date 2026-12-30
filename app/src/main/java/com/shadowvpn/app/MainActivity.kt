package com.shadowvpn.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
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
private val Green = Color(0xFF39C99A)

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
        mutableStateOf("Import a real WireGuard profile from your VPN server.")
    }

    fun connectWithProfile() {
        val config = profileText ?: return
        isBusy = true
        status = "CONNECTING"
        message = "Starting the encrypted WireGuard tunnel…"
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
        if (result.resultCode == Activity.RESULT_OK) connectWithProfile()
        else {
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
            loaded.fold(
                onSuccess = { text ->
                    controller.validateProfile(text).fold(
                        onSuccess = {
                            profileText = text
                            profileLabel = "WireGuard profile ready"
                            status = "PROFILE READY"
                            message = "Configuration parsed successfully. It stays in app memory only."
                        },
                        onFailure = { error ->
                            profileText = null
                            profileLabel = "Invalid configuration"
                            status = "PROFILE REJECTED"
                            message = error.message ?: "This file is not a usable WireGuard profile."
                        }
                    )
                },
                onFailure = { error ->
                    profileText = null
                    profileLabel = "Import failed"
                    status = "IMPORT FAILED"
                    message = error.message ?: "Could not read the profile."
                }
            )
        }
    }

    val orbScale by animateFloatAsState(
        targetValue = if (isConnected) 1.045f else 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "connection-orb"
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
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
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF172A48)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Accent)
                        }
                        Column(Modifier.padding(start = 11.dp)) {
                            Text("SHADOW", color = White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            Text("PRIVATE NETWORK", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                        }
                    }
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Muted)
                }

                Spacer(Modifier.height(34.dp))
                Text("YOUR PRIVACY,", color = Muted, fontSize = 12.sp, letterSpacing = 2.4.sp)
                Text("YOUR CONTROL.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(26.dp))

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier.size(214.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(
                                if (isConnected) Color(0xFF145B4A) else Color(0xFF1A3B69),
                                Color(0xFF101A2B), Background
                            )))
                    )
                    Box(
                        modifier = Modifier.size(160.dp).graphicsLayer { scaleX = orbScale; scaleY = orbScale }.clip(CircleShape)
                            .border(1.dp, if (isConnected) Green else Color(0xFF315B91), CircleShape)
                            .background(Color(0xFF101A2A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isConnected) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (isConnected) Green else Accent,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(status, color = if (isConnected) Green else White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(7.dp))
                Text(message, color = Muted, fontSize = 12.sp)

                Spacer(Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFF1B2A40)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, tint = Accent)
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text("VPN CONFIGURATION", color = Muted, fontSize = 9.sp, letterSpacing = 1.3.sp)
                                Text(profileLabel, color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (profileText != null) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Validated", tint = Green)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (profileText != null) "Profile syntax checked. Ready to connect."
                            else "No server profile is installed. The example file is only a template.",
                            color = Muted, fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { profilePicker.launch(arrayOf("text/plain", "application/octet-stream", "*/*")) },
                    enabled = !isBusy && !isConnected,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B2A40), contentColor = White)
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null)
                    Text("  IMPORT WIREGUARD PROFILE", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }

                if (profileText != null && !isConnected) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            profileText = null
                            profileLabel = "No profile imported"
                            status = "NOT CONNECTED"
                            message = "Profile removed from app memory."
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                        Text("  REMOVE PROFILE")
                    }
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
                            profilePicker.launch(arrayOf("text/plain", "application/octet-stream", "*/*"))
                        } else {
                            val permission = controller.permissionIntent()
                            if (permission == null) connectWithProfile() else permissionLauncher.launch(permission)
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isConnected) Color(0xFFE36B6B) else Accent,
                        contentColor = Color(0xFF07111F)
                    )
                ) {
                    Icon(Icons.Outlined.Bolt, contentDescription = null)
                    Text(
                        if (isBusy) "  PLEASE WAIT" else if (isConnected) "  DISCONNECT" else "  CONNECT",
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    "Your configuration is processed locally. Never share your .conf file or private key.",
                    color = Color(0xFF78869B), fontSize = 10.sp
                )
                Spacer(Modifier.height(20.dp))
                Text("SHADOW VPN  •  VERSION 0.5.0", color = Color(0xFF566174), fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}
