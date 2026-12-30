# SHADOW VPN

A modern Android VPN client backed by a self-hosted WireGuard server.

## Current status

**Milestone 3 — Android profile import and tunnel controls implemented; server provisioning and end-to-end validation remain.**

The Android app now includes the official WireGuard tunnel library, a controller, Android VPN consent handling, and UI flows to import a WireGuard configuration and request connect/disconnect. Imported profile text is held in app memory only and is not uploaded by the app. This implementation has not yet been validated against a deployed VPN server.

## Android app

- Kotlin + Jetpack Compose
- Minimum Android version: 8.0 (API 26)
- Application ID: `com.shadowvpn.app`
- Version: `0.3.0`
- Official WireGuard tunnel backend: `com.wireguard.android:tunnel`

Open the repository in Android Studio and build the `:app` module. GitHub Actions builds a debug APK and publishes it as a workflow artifact when the build succeeds.

## Server

The `server/` directory contains a Docker Compose template for a self-hosted WireGuard server.

1. Provision a Linux VPS with a public IP address.
2. Copy `server/.env.example` to `.env` on the VPS and replace the placeholder server address.
3. Allow the configured UDP port in both the host and provider firewalls.
4. Start the service with `docker compose up -d`.
5. Generate a client profile on the server and import that profile into SHADOW VPN.

Never commit generated client configurations, private keys, or server credentials. The server template is not deployed by this repository; a VPS and operator configuration are required.

## Roadmap

- [x] Android project and dark UI scaffold
- [x] Self-hosted WireGuard server template
- [x] Official WireGuard Android tunnel dependency
- [x] VPN service registration and tunnel controller
- [x] Import WireGuard profile from device storage
- [x] Android VPN consent and connect/disconnect UI flow
- [ ] Build verification and device testing
- [ ] Provision and validate a real WireGuard server
- [ ] Server list and connection diagnostics
- [ ] Release signing and APK distribution
