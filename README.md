# SHADOW VPN

A modern Android VPN client backed by a self-hosted WireGuard server.

## Current status

**Milestone 2 — WireGuard engine integrated (not yet connected to a provisioned server).**

The app now includes the official WireGuard Android tunnel library, its VPN service declaration, and a controller that parses a supplied WireGuard profile and requests a real tunnel state change. The UI still does not provide a profile or invoke the controller, so the app is not yet ready for everyday VPN use.

## Android app

- Kotlin + Jetpack Compose
- Minimum Android version: 8.0 (API 26)
- Application ID: `com.shadowvpn.app`
- Official WireGuard tunnel backend: `com.wireguard.android:tunnel`

Open the repository in Android Studio and build the `:app` module. A GitHub Actions workflow also builds a debug APK and publishes it as a workflow artifact.

## Server

The `server/` directory contains a Docker Compose template for a self-hosted WireGuard server.

1. Provision a Linux VPS with a public IP address.
2. Copy `server/.env.example` to `.env` on the VPS and replace the placeholder server address.
3. Allow the configured UDP port in both the host and provider firewalls.
4. Start the service with `docker compose up -d`.
5. Securely provision a client profile for the Android app.

Never commit generated client configurations, private keys, or server credentials. The server template is not deployed by this repository; a VPS and operator configuration are required.

## Roadmap

- [x] Android project and dark UI scaffold
- [x] Self-hosted WireGuard server template
- [x] Official WireGuard Android tunnel dependency
- [x] VPN service registration and tunnel controller
- [ ] Secure profile provisioning/import
- [ ] Connect/disconnect flow with Android consent
- [ ] Server list and connection diagnostics
- [ ] End-to-end test against a deployed server
- [ ] Release signing and APK distribution
