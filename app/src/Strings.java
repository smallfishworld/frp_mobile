package dev.local.frpcmobile;

import android.content.Context;

/** Small bilingual text catalog for the dependency-free UI. */
final class Strings {
    private Strings() {}

    static String t(Context context, String chinese) {
        String language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
        if ("zh".equals(language)) return chinese;
        switch (chinese) {
            case "未启动": return "Not running";
            case "正在连接": return "Connecting";
            case "Visitor 已启动": return "Visitor running";
            case "已停止": return "Stopped";
            case "已退出（": return "Exited (";
            case "启动失败": return "Start failed";
            case "正在停止": return "Stopping";
            case "请选择有效配置": return "Select a valid profile";
            case "配置文件不存在": return "Profile not found";
            case "FRP 隧道": return "FRP tunnel";
            case "[隐藏]": return "[hidden]";
            case "启动": return "Start";
            case "停止": return "Stop";
            case "启动后显示运行日志。": return "Runtime logs will appear here.";
            case "官方 frpc 0.72.0  ·  Android ARM64": return "Official frpc 0.72.0  ·  Android ARM64";
            case "隧道状态": return "Tunnel status";
            case "请先添加配置": return "Add a profile first";
            case "配置文件": return "Profiles";
            case "在设备上创建和编辑，或从文件导入。首次安装不预置任何连接。": return "Create or edit on this device, or import a file. No connections are preset.";
            case "＋ 新建": return "+ New";
            case "导入文件": return "Import file";
            case "运行日志": return "Runtime logs";
            case "权限与设备设置": return "Permissions & device settings";
            case "有权限待设置": return "Permissions need attention";
            case "权限已就绪 · 按需管理": return "Permissions ready · Manage as needed";
            case "收起设置": return "Hide settings";
            case "查看设置": return "View settings";
            case "局域网": return "Local network";
            case "管理局域网授权": return "Manage local access";
            case "通知": return "Notifications";
            case "授权通知": return "Allow notifications";
            case "配置文件存储": return "Profile files";
            case "导入和导出使用系统文件选择器，逐文件授权；无需授予整个存储空间访问权。": return "Import and export use the system file picker. Only the selected file is shared; broad storage access is not needed.";
            case "选择配置文件": return "Choose a profile file";
            case "后台运行": return "Background activity";
            case "如果切换应用后隧道暂停，请在系统电池设置允许此应用后台运行。": return "If the tunnel pauses when you switch apps, allow background activity in your device's battery settings.";
            case "打开应用设置": return "Open app settings";
            case "还没有配置。点击“新建”开始。": return "No profiles yet. Tap New to begin.";
            case "当前配置": return "Selected profile";
            case "点此切换配置": return "Tap to select";
            case "请先停止隧道再切换": return "Stop the tunnel before switching profiles";
            case "编辑": return "Edit";
            case "导出": return "Export";
            case "删除": return "Delete";
            case "读取失败：": return "Read failed: ";
            case "删除配置？": return "Delete profile?";
            case "将从本机删除“": return "Delete “";
            case "”。": return "” from this device.";
            case "取消": return "Cancel";
            case "配置名称": return "Profile name";
            case "输入 frpc TOML": return "Enter frpc TOML";
            case "插入通用 STCP 示例": return "Insert STCP example";
            case "插入示例？": return "Insert example?";
            case "示例包含占位地址和密钥，请改成自己的信息。": return "The example uses placeholder address and key. Replace them with your own values.";
            case "插入": return "Insert";
            case "新建配置": return "New profile";
            case "编辑配置": return "Edit profile";
            case "校验并保存": return "Validate & save";
            case "配置已保存": return "Profile saved";
            case "保存失败：": return "Save failed: ";
            case "请先停止隧道再修改配置": return "Stop the tunnel before changing profiles";
            case "无法读取文件": return "Cannot read file";
            case "文件超过 64 KB": return "File exceeds 64 KB";
            case "导入的配置": return "Imported profile";
            case "导入失败：": return "Import failed: ";
            case "无法写入文件": return "Cannot write file";
            case "配置已导出，请妥善保管其中的密钥": return "Profile exported. Keep its secrets safe.";
            case "导出失败：": return "Export failed: ";
            case "当前系统无需单独授予局域网权限。": return "This Android version does not need a separate local-network grant.";
            case "已授权访问局域网。": return "Local-network access granted.";
            case "连接局域网设备时需要授权。": return "Permission is needed to connect to LAN devices.";
            case "当前系统无需单独授权局域网": return "No separate local-network permission is needed";
            case "当前系统无需单独授权通知。": return "This Android version does not need a separate notification grant.";
            case "已授权，可在通知栏查看和停止隧道。": return "Granted. View and stop the tunnel from notifications.";
            case "授权后可在通知栏查看和停止隧道。": return "Allow notifications to view and stop the tunnel there.";
            case "当前系统无需单独授权通知": return "No separate notification permission is needed";
            case "无法创建配置目录": return "Cannot create profile directory";
            case "原有配置": return "Previous profile";
            case "配置文件名无效": return "Invalid profile filename";
            case "配置不存在": return "Profile does not exist";
            case "配置文件不存在或过大": return "Profile is missing or too large";
            case "名称长度应为 1–40 个字符": return "Name must be 1–40 characters";
            case "TOML 配置应为 1–64 KB": return "TOML profile must be 1–64 KB";
            case "删除失败": return "Delete failed";
            case "frpc 校验失败，请检查 TOML 格式和必填字段": return "frpc validation failed. Check TOML syntax and required fields";
            case "隧道": return "Tunnel";
            case "配置": return "Profiles";
            case "日志": return "Logs";
            case "设置": return "Settings";
            case "运行中": return "Running";
            case "点击停止": return "Tap to stop";
            case "点击启动": return "Tap to start";
            case "请稍候": return "Please wait";
            case "首次启动设置": return "First-time setup";
            case "检查权限，确保隧道稳定运行。": return "Review permissions for reliable tunnel operation.";
            case "完成设置": return "Finish setup";
            default: return chinese;
        }
    }
}
