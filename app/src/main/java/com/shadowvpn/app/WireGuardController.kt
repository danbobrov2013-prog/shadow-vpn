package com.shadowvpn.app

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Handler
import android.os.Looper
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

/**
 * Adapter around the official WireGuard userspace backend.
 * Only real server-issued profiles can establish a tunnel.
 * Private keys must never be committed to source control.
 */
class WireGuardController(context: Context) {
    private val appContext = context.applicationContext
    private val backend = GoBackend(appContext)
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val tunnel = object : Tunnel {
        override fun getName(): String = "Shadow"
        override fun onStateChange(newState: Tunnel.State) = Unit
    }

    fun permissionIntent(): Intent? = VpnService.prepare(appContext)

    fun validateProfile(profileText: String): Result<Unit> = runCatching {
        require(profileText.isNotBlank()) { "VPN profile is empty." }\n        require(profileText.length <= 65_536) { "VPN profile is too large (maximum 64 KB)." }\n        require(profileText.contains("[Interface]", ignoreCase = true)) {\n            "WireGuard profile is missing the [Interface] section."\n        }\n        require(profileText.contains("[Peer]", ignoreCase = true)) {\n            "WireGuard profile is missing the [Peer] section."\n        }
        require(!profileText.contains('<') && !profileText.contains('>')) {
            "This is an example template. Replace its placeholders with real server details first."
        }
        Config.parse(ByteArrayInputStream(profileText.toByteArray(StandardCharsets.UTF_8)))
        Unit
    }

    fun connect(profileText: String, onComplete: (Result<Unit>) -> Unit) {
        executor.execute {
            val result = runCatching {
                validateProfile(profileText).getOrThrow()
                val config = Config.parse(
                    ByteArrayInputStream(profileText.toByteArray(StandardCharsets.UTF_8))
                )
                backend.setState(tunnel, Tunnel.State.UP, config)
                check(backend.getState(tunnel) == Tunnel.State.UP) {
                    "WireGuard did not enter the connected state."
                }
                Unit
            }
            mainHandler.post { onComplete(result) }
        }
    }

    fun disconnect(onComplete: (Result<Unit>) -> Unit = {}) {
        executor.execute {
            val result = runCatching {
                backend.setState(tunnel, Tunnel.State.DOWN, null)
                Unit
            }
            mainHandler.post { onComplete(result) }
        }
    }

    fun close() {
        executor.shutdown()
    }
}
