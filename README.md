# FRP Mobile

A small, open-source Android app for running the **official frpc 0.72.0 Android ARM64 binary**. It manages local TOML profiles; it contains no server address, token, password, secret key, or preconfigured tunnel.

## Features

- Create, edit, validate, select, import, export, and delete multiple frpc TOML profiles.
- Run one selected profile in an Android foreground service, with a notification and stop action.
- View recent frpc output in the app.
- Manage notifications, local-network permission, document storage, and background-execution guidance.
- Preserve a previous version's private `visitor.toml` as the local profile “原有配置” when upgrading. A fresh installation starts with **no profiles**.

The app currently packages one `arm64-v8a` binary. Android 8.0 or newer is required.

## First use

1. Create a profile in the app or import a TOML document through Android's file picker.
2. Edit the connection details and secrets for your own frps server. The optional STCP template contains placeholders only.
3. Tap **校验并保存**, select the profile, then tap **启动**.
4. If your phone suspends the tunnel when switching apps, allow FRP Mobile to run in the background in the phone's battery settings.

Only a profile explicitly selected in the app is run. There is no server or visitor configured by default.

## Permissions and files

- **Internet:** Required for frpc. On Android 17/API 37, this app targets SDK 37 and can request `ACCESS_LOCAL_NETWORK` for LAN connections. Older Android versions do not require a separate local-network grant.
- **Notifications:** On Android 13/API 33 and newer, the app can request `POST_NOTIFICATIONS`. The foreground service can run without it, but the notification may not appear in the normal notification drawer.
- **Storage:** Import and export use Android's Storage Access Framework (`ACTION_OPEN_DOCUMENT` and `ACTION_CREATE_DOCUMENT`). Access is limited to the selected file. The app does not request broad storage access.
- **Background execution:** Some manufacturers freeze even foreground services. The app links to its system settings; the user must allow background activity if their device requires it.

Profiles are kept in private app storage. Exported TOML files can contain credentials. The APK and repository contain no personal configuration.

## Build

Run `./build.sh` with OpenJDK 17+, Android SDK platform 35, and Android Build Tools 35. By default it looks under `~/.cache/frpc-mobile/sdk35`; override `FRPC_ANDROID_SDK`, `FRPC_ANDROID_BUILD_TOOLS`, or `JAVA_HOME` as needed. The script downloads the official frp v0.72.0 Android ARM64 archive, checks its SHA-256, packages the upstream Apache-2.0 license, then signs `dist/FRP-Mobile-arm64.apk` with a local key stored outside the repository.

Keep the local signing key if you want update installs over previous builds. Do not commit signing keys or user TOML files.

## License

App source: Apache-2.0, see [LICENSE](LICENSE). The embedded frpc binary uses the upstream [frp Apache-2.0 license](https://github.com/fatedier/frp/blob/v0.72.0/LICENSE).
