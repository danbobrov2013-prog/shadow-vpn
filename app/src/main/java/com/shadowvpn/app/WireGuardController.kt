package com.shadowvpn.app

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

/**
 * Thin adapter around the official WireGuard userspace backend.
 *
 * The caller must obtain Android VPN consent before connect() and must supply
 * a real, securely provisioned wg-quick profile. Never put private keys in source.
 */
class WireGuardController(context: Context) {
    private val appContext = context.applicationContext
    private val backend = GoBackend(appContext)
    private val executor = Executors.newSingleThreadExecutor()

    private val tunnel = object : Tunnel {
        override fun getName(): String = "Shadow"
        override fun onStateChange(newState: Tunnel.State) = Unit
    }

    fun permissionIntent(): Intent? = VpnService.prepare(appContext)

    fun connect(
        profileText: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        executor.execute {
            val result = runCatching {
                require(profileText.isNotBlank()) { "VPN profile is empty." }
                val bytes = profileText.toByteArray(StandardCharsets.UTF_8)
                val config = Config.parse(ByteArrayInputStream(bytes))
                backend.setState(tunnel, Tunnel.State.UP, config)
                check(backend.getState(tunnel) == Tunnel.State.UP) {
                    "WireGuard did not enter the connected state."
                }
            }
            onComplete(result)
        }
    }

    fun disconnect(onComplete: (Result<Unit>) -> Unit = {}) {
        executor.execute {
            val result = runCatching {
                backend.setState(tunnel, Tunnel.State.DOWN, null)
                Unit
            }
            onComplete(result)
        }
    }

    fun close() {
        executor.shutdown()
    }
}
