package com.shadowvpn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Dns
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080B12)
private val Panel = Color(0xFF111827)
private val Muted = Color(0xFF8995A8)
private val Accent = Color(0xFF579BFF)
private val White = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShadowHome() }
    }
}

@Composable
private fun ShadowHome() {
    var selectedLocation by remember { mutableStateOf("Automatic") }
    var showInfo by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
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

                Spacer(Modifier.height(42.dp))
                Text("YOUR PRIVACY,", color = Muted, fontSize = 12.sp, letterSpacing = 2.4.sp)
                Text("YOUR CONTROL.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(34.dp))

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier.size(220.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFF1A3B69), Color(0xFF101A2B), Background)))
                    )
                    Box(
                        modifier = Modifier.size(164.dp).clip(CircleShape)
                            .border(1.dp, Color(0xFF315B91), CircleShape)
                            .background(Color(0xFF101A2A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Accent, modifier = Modifier.size(54.dp))
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text("NOT CONNECTED", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Spacer(Modifier.height(7.dp))
                Text("Choose a server to prepare your connection", color = Muted, fontSize = 12.sp)

                Spacer(Modifier.height(28.dp))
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
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF1B2A40)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Outlined.Dns, contentDescription = null, tint = Accent) }
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("VPN LOCATION", color = Muted, fontSize = 9.sp, letterSpacing = 1.3.sp)
                            Text(selectedLocation, color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Choose location", tint = Muted)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { showInfo = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF07111F))
                ) {
                    Icon(Icons.Outlined.Bolt, contentDescription = null)
                    Text("  CONNECT", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                }

                if (showInfo) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "A VPN server profile is not configured yet. No VPN tunnel has been started.",
                        color = Color(0xFFFFC979), fontSize = 12.sp
                    )
                }

                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFE6A84B)))
                    Text("  SERVER SETUP REQUIRED", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
                }
                Text("SHADOW VPN  •  VERSION 0.1.0", color = Color(0xFF566174), fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}
