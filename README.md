# SHADOW VPN

A dark, modern Android VPN client with a self-hosted WireGuard server.

## Project status

**Milestone 1 — Android project scaffold and initial UI.**

The current Android screen is a UI scaffold. It does not establish a VPN tunnel yet and must not be treated as a working VPN. WireGuard client integration, profile provisioning, and end-to-end testing are the next milestones.

## Android app

- Kotlin
- Jetpack Compose
- Minimum Android version: 8.0 (API 26)
- Application ID: `com.shadowvpn.app`

Open this repository in Android Studio and build the `:app` module.

## Self-hosted server

The `server/` directory contains a Docker Compose template for a WireGuard server using the LinuxServer image.

1. Provision a Linux VPS with a public IP address and a supported kernel.
2. Copy `server/.env.example` to `server/.env` on the VPS.
3. Set `SERVERURL` to the VPS public IP or DNS name.
4. Allow the configured UDP port in the VPS firewall and provider firewall.
5. Start with `docker compose up -d` from the server directory.
6. Securely protect generated peer configuration and private keys. Never commit them.

Do not expose the generated client configuration publicly. The server template is not deployed by this repository; a VPS and operator configuration are required.

## Roadmap

- [x] Android project structure and initial dark UI
- [x] Self-hosted WireGuard deployment template
- [ ] Integrate the official WireGuard Android tunnel backend
- [ ] Add secure profile provisioning and import
- [ ] Implement Android VPN permission flow and connection state
- [ ] Add server selection and diagnostics
- [ ] Build and test release APK
