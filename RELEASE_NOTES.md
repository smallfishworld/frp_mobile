# FRP Mobile 1.4 / 发布说明

## English

- New profile manager: create, edit, validate, select, import, export, and delete multiple frpc TOML files.
- Fresh installs contain no personal configuration or preset tunnel. Existing private `visitor.toml` files migrate locally when upgrading.
- Refined tunnel controls with equally sized Start and Stop buttons.
- English and Simplified Chinese UI, including Android per-app language selection on Android 13+.
- Compact permission summary after setup, with on-demand local-network, notification, storage, and background-execution guidance.
- Official frpc 0.72.0 Android ARM64 binary; no server-side changes required.

The APK is signed with a local development key. An update install works only over an APK signed by the same key. Source builds use their own key unless the original signing key is retained.

## 简体中文

- 新增多配置管理：新建、编辑、校验、选择、导入、导出和删除 frpc TOML。
- 全新安装不包含个人配置或预置隧道；升级时仅在本机迁移旧版私有 `visitor.toml`。
- 优化隧道控制区，启动与停止按钮同宽同高。
- 界面支持英语和简体中文；Android 13 及以上可使用系统的应用语言设置。
- 权限设置完成后显示简洁摘要，局域网、通知、文件与后台运行说明可按需展开。
- 内置官方 frpc 0.72.0 Android ARM64 程序，无需修改服务端。

APK 使用本地开发签名。只有同一签名密钥构建的 APK 才能覆盖安装；自行构建时请保留自己的签名密钥。
