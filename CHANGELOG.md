# Changelog

All notable changes to Veil Connect are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-13

### Added

- Telegram proxy discovery and management for MTProto and SOCKS5.
- V2Ray configuration management for VLESS, VMess, Trojan, and Shadowsocks.
- Real TCP latency testing for endpoints.
- Daily configuration batches in multiple sizes.
- Smart filtering by protocol, availability, and latency.
- Favorites and bulk copy actions.
- Source manager with toggleable built-in sources and custom subscription URLs.
- English and Persian interface with RTL support.
- Dark, light, and system themes.
- Adaptive launcher icon with a monochrome layer for Android themed icons.

### Changed

- Built-in source names and URLs are hidden in Settings; built-in sources are shown as **Default Source**.
- Only user-added sources display their custom name.
- Release builds are signed through environment variables rather than committed credentials.

### Fixed

- Removed unused AI Studio / Gemini / Firebase configuration and dependencies.
- Corrected the launcher icon scaling in themed-icon mode.
- Removed the "First Release" label from the version display.

[1.0.0]: https://github.com/SamanXdev/Veil-Connect/releases/tag/v1.0.0
