# FRP Mobile

[English](#english) · [简体中文](#简体中文)

## English

FRP Mobile is a small open-source Android app that runs the **frpc 0.72.0 for Android (official ARM64 binary or x86_64 built from upstream source)**. It lets you manage frpc TOML profiles on your phone without bundling any server, token, password, or tunnel configuration.

### Features

- Create, edit, validate, select, import, export, and delete multiple TOML profiles.
- Run the selected profile as a foreground service and view recent logs.
- Manage local-network and notification permissions from the app.
- Import and export through Android's file picker; broad storage access is not requested.
- Keep setup guidance compact after permissions are granted. Open it again whenever needed.
- Choose English or Simplified Chinese from Android's per-app language settings on Android 13+; older devices follow the system language.

Fresh installs start with **no profiles**. Upgrading from the earlier single-profile version migrates its private `visitor.toml` on the device as “Previous profile”. No user profile is included in the APK or repository.

### Getting started

1. Create a profile or import a TOML document.
2. Enter your own server address, credentials and tunnel settings.
3. Tap **Validate & save**, select the profile, and tap **Start**.
4. If your device suspends the tunnel when switching apps, allow FRP Mobile to run in the background in the device's battery settings.

### Permissions and privacy

- **Internet:** Needed by frpc. On Android 17/API 37, the app can request `ACCESS_LOCAL_NETWORK` for LAN connections. Older Android versions do not need a separate local-network grant.
- **Notifications:** On Android 13/API 33+, you can grant `POST_NOTIFICATIONS`. The foreground service can run without it, but its notification may not appear in the normal notification drawer.
- **Storage:** `ACTION_OPEN_DOCUMENT` and `ACTION_CREATE_DOCUMENT` grant access only to the file you choose. No broad storage permission is requested.
- **Profiles:** Stored in private app storage. Exported TOML files may contain credentials; keep them safe.

### Build

Android 8.0+ on ARM64 and x86_64 is supported. Run `./build.sh arm64` or `./build.sh x86_64` (Go 1.26 and Android NDK r28 (set `ANDROID_NDK_HOME`) are required for x86_64). Run `./build.sh` with OpenJDK 17+, Android SDK platform 35, and Android Build Tools 35. By default the script looks under `~/.cache/frpc-mobile/sdk35`. Override `FRPC_ANDROID_SDK`, `FRPC_ANDROID_BUILD_TOOLS`, or `JAVA_HOME` if needed. For ARM64 the script verifies the upstream frp archive SHA-256; for x86_64 it builds the pinned upstream source with Go and signs `dist/FRP-Mobile-<arch>.apk` with a locally generated key outside this repository. Keep that key to install future builds over an existing installation.

## 简体中文

FRP Mobile 是一款开源 Android 客户端，内置**frpc 0.72.0 Android 程序（ARM64 官方二进制或基于上游源码构建的 x86_64 版本）**。可直接在手机上管理 frpc TOML 配置；APK 与仓库均不包含任何服务器地址、令牌、密码或预置隧道。

### 功能

- 新建、编辑、校验、选择、导入、导出和删除多份 TOML 配置。
- 以前台服务运行当前配置，并查看最近的运行日志。
- 在应用内管理局域网和通知授权。
- 使用 Android 系统文件选择器导入和导出，不申请整个存储空间的访问权限。
- 授权完成后自动收起设置提示，需要时可再次展开。
- Android 13 及以上可在系统“应用语言”里单独选英语或简体中文；旧版系统跟随系统语言。

**全新安装没有任何配置。** 从旧版单配置应用升级时，原本保存在应用私有目录的 `visitor.toml` 会在本机迁移为“原有配置”；它不会被打包进 APK 或提交到仓库。

### 使用方法

1. 在应用中新建配置，或通过系统文件选择器导入 TOML。
2. 填写自己的服务器地址、密钥及隧道配置。
3. 点击“校验并保存”，选择配置，再点击“启动”。
4. 如果切换应用后隧道被暂停，请在手机电池设置中允许 FRP Mobile 后台运行。

### 权限与隐私

- **网络：** frpc 需要联网。Android 17/API 37 可按需授权 `ACCESS_LOCAL_NETWORK`；较旧系统无需单独授予局域网权限。
- **通知：** Android 13/API 33 及以上可授予 `POST_NOTIFICATIONS`。不授予也能启动前台服务，但通知可能不出现在普通通知栏。
- **文件：** 导入和导出通过系统文件选择器逐个文件授权，不申请广泛存储权限。
- **配置：** 保存在应用私有目录；导出的 TOML 可能包含密钥，请妥善保管。

### 构建

支持 Android 8.0 及以上的 ARM64 和 x86_64 设备。分别运行 `./build.sh arm64` 或 `./build.sh x86_64`（后者需要 Go 1.26 和 Android NDK r28，设置 `ANDROID_NDK_HOME`）。运行 `./build.sh` 需要 OpenJDK 17+、Android SDK Platform 35 和 Build Tools 35。脚本默认从 `~/.cache/frpc-mobile/sdk35` 读取 SDK，也可通过 `FRPC_ANDROID_SDK`、`FRPC_ANDROID_BUILD_TOOLS`、`JAVA_HOME` 指定位置。ARM64 构建时校验官方 frp 压缩包的 SHA-256，x86_64 从固定版本上游源码编译，并使用仓库外的本地密钥签名 `dist/FRP-Mobile-<arch>.apk`。请保留该签名密钥，以便后续覆盖安装。

## License / 许可证

App source is Apache-2.0. See [LICENSE](LICENSE). The embedded frpc binary uses the upstream [frp Apache-2.0 license](https://github.com/fatedier/frp/blob/v0.72.0/LICENSE).

应用源码采用 Apache-2.0，详见 [LICENSE](LICENSE)。内置 frpc 程序遵循上游 [frp Apache-2.0 许可证](https://github.com/fatedier/frp/blob/v0.72.0/LICENSE)。
