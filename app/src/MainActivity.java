package dev.local.frpcmobile;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final int IMPORT = 10;
    private static final int EXPORT = 11;
    private static final int NOTIFICATIONS = 12;
    private static final int LOCAL_NETWORK = 13;
    private static final String LOCAL_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int BG = Color.rgb(12, 23, 26);
    private static final int CARD = Color.rgb(24, 40, 43);
    private static final int CARD_ALT = Color.rgb(32, 51, 54);
    private static final int SECONDARY_BUTTON = Color.rgb(54, 77, 78);
    private static final int INK = Color.rgb(234, 247, 243);
    private static final int SUBTLE = Color.rgb(156, 187, 182);
    private static final int MINT = Color.rgb(110, 230, 188);

    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView status, log;
    private LinearLayout profiles;
    private Button start, stop;
    private String exportId;
    private boolean saving;
    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            if (status != null) {
                status.setText(VisitorService.status.isEmpty() ? tr("未启动") : VisitorService.status);
                start.setEnabled(!VisitorService.active && !saving && ConfigStore.selected(MainActivity.this) != null);
                stop.setEnabled(VisitorService.active);
                String latest = VisitorService.logs();
                if (latest.isEmpty()) latest = tr("启动后显示运行日志。");
                if (!latest.contentEquals(log.getText())) log.setText(latest);
            }
            ui.postDelayed(this, 750);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        ConfigStore.migrateLegacy(this);
        showHome();
    }

    @Override protected void onStart() { super.onStart(); ui.post(refresh); }
    @Override protected void onStop() { ui.removeCallbacks(refresh); super.onStop(); }

    private void showHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout page = column();
        page.setPadding(dp(22), dp(28), dp(22), dp(38));
        scroll.addView(page);

        add(page, text("PRIVATE NETWORK · FRP", 12, MINT, true), 0);
        add(page, text("FRP Mobile", 34, INK, true), 5);
        add(page, text(tr("官方 frpc 0.72.0  ·  Android ARM64"), 13, SUBTLE, false), 3);

        LinearLayout hero = card(CARD_ALT);
        add(hero, text(tr("隧道状态"), 13, SUBTLE, true), 0);
        status = text(VisitorService.status.isEmpty() ? tr("未启动") : VisitorService.status,
                23, MINT, true);
        add(hero, status, 8);
        LinearLayout actions = row();
        start = button(tr("启动"), true);
        stop = button(tr("停止"), false);
        actions.addView(start, weight());
        actions.addView(stop, weight());
        add(hero, actions, 16);
        start.setOnClickListener(v -> {
            String id = ConfigStore.selected(this);
            if (id == null) { toast(tr("请先添加配置")); return; }
            Intent intent = new Intent(this, VisitorService.class)
                    .setAction(VisitorService.START).putExtra(VisitorService.PROFILE, id);
            startForegroundService(intent);
        });
        stop.setOnClickListener(v -> startService(new Intent(this, VisitorService.class)
                .setAction(VisitorService.STOP)));
        add(page, hero, 24);

        add(page, text(tr("配置文件"), 21, INK, true), 25);
        add(page, text(tr("在设备上创建和编辑，或从文件导入。首次安装不预置任何连接。"), 13, SUBTLE, false), 5);
        LinearLayout createActions = row();
        Button create = button(tr("＋ 新建"), true);
        Button importFile = button(tr("导入文件"), false);
        createActions.addView(create, weight());
        createActions.addView(importFile, weight());
        create.setOnClickListener(v -> { if (canEdit()) edit(null, "", ""); });
        importFile.setOnClickListener(v -> {
            if (!canEdit()) return;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, IMPORT);
        });
        add(page, createActions, 13);
        profiles = column();
        add(page, profiles, 7);
        renderProfiles();

        add(page, text(tr("运行日志"), 21, INK, true), 27);
        LinearLayout logCard = card(CARD);
        log = text("", 12, SUBTLE, false);
        log.setTypeface(Typeface.MONOSPACE);
        log.setTextIsSelectable(true);
        add(logCard, log, 0);
        add(page, logCard, 10);

        LinearLayout settingsCard = card(CARD);
        add(settingsCard, text(tr("权限与设备设置"), 18, INK, true), 0);
        add(settingsCard, text(needsPermissions() ? tr("有权限待设置") : tr("权限已就绪 · 按需管理"), 13,
                needsPermissions() ? MINT : SUBTLE, false), 5);
        LinearLayout details = column();
        boolean expanded = getPreferences(MODE_PRIVATE).getBoolean("settings_expanded", needsPermissions());
        details.setVisibility(expanded ? View.VISIBLE : View.GONE);
        Button toggle = button(expanded ? tr("收起设置") : tr("查看设置"), false);
        toggle.setOnClickListener(v -> {
            boolean show = details.getVisibility() != View.VISIBLE;
            details.setVisibility(show ? View.VISIBLE : View.GONE);
            toggle.setText(show ? tr("收起设置") : tr("查看设置"));
            getPreferences(MODE_PRIVATE).edit().putBoolean("settings_expanded", show).apply();
        });
        add(settingsCard, toggle, 12);
        permissionCard(details, tr("局域网"), localNetworkDescription(), tr("管理局域网授权"),
                v -> localNetworkAction());
        permissionCard(details, tr("通知"), notificationDescription(), tr("授权通知"),
                v -> notificationAction());
        permissionCard(details, tr("配置文件存储"),
                tr("导入和导出使用系统文件选择器，逐文件授权；无需授予整个存储空间访问权。"),
                tr("选择配置文件"), v -> importFile.performClick());
        permissionCard(details, tr("后台运行"),
                tr("如果切换应用后隧道暂停，请在系统电池设置允许此应用后台运行。"),
                tr("打开应用设置"), v -> openAppSettings());
        add(settingsCard, details, 0);
        add(page, settingsCard, 22);
        setContentView(scroll);
    }

    private void renderProfiles() {
        profiles.removeAllViews();
        File[] files = ConfigStore.list(this);
        if (files.length == 0) {
            add(profiles, text(tr("还没有配置。点击“新建”开始。"), 14, SUBTLE, false), 11);
            return;
        }
        String selected = ConfigStore.selected(this);
        for (File file : files) {
            String id = file.getName();
            boolean chosen = id.equals(selected);
            LinearLayout panel = card(chosen ? CARD_ALT : CARD);
            add(panel, text((chosen ? "●  " : "○  ") + ConfigStore.name(this, id),
                    18, chosen ? MINT : INK, true), 0);
            add(panel, text(chosen ? tr("当前配置") : tr("点此切换配置"), 12, SUBTLE, false), 4);
            panel.setOnClickListener(v -> {
                if (VisitorService.active) { toast(tr("请先停止隧道再切换")); return; }
                ConfigStore.select(this, id);
                renderProfiles();
            });
            LinearLayout controls = row();
            Button edit = button(tr("编辑"), false);
            Button export = button(tr("导出"), false);
            Button delete = button(tr("删除"), false);
            controls.addView(edit, weight());
            controls.addView(export, weight());
            controls.addView(delete, weight());
            edit.setOnClickListener(v -> {
                if (!canEdit()) return;
                try {
                    edit(id, ConfigStore.name(this, id),
                            new String(ConfigStore.read(this, id), StandardCharsets.UTF_8));
                } catch (Exception e) { toast(tr("读取失败：") + e.getMessage()); }
            });
            export.setOnClickListener(v -> exportProfile(id));
            delete.setOnClickListener(v -> {
                if (!canEdit()) return;
                new AlertDialog.Builder(this).setTitle(tr("删除配置？"))
                        .setMessage(tr("将从本机删除“") + ConfigStore.name(this, id) + tr("”。"))
                        .setNegativeButton(tr("取消"), null)
                        .setPositiveButton(tr("删除"), (d, w) -> {
                            try { ConfigStore.delete(this, id); renderProfiles(); }
                            catch (Exception e) { toast(e.getMessage()); }
                        }).show();
            });
            add(panel, controls, 13);
            add(profiles, panel, 9);
        }
    }

    private void edit(String id, String title, String toml) {
        LinearLayout layout = column();
        layout.setPadding(dp(20), dp(8), dp(20), dp(8));
        EditText name = input(tr("配置名称"), false);
        name.setText(title);
        add(layout, name, 5);
        EditText content = input(tr("输入 frpc TOML"), true);
        content.setTypeface(Typeface.MONOSPACE);
        content.setTextSize(13);
        content.setMinLines(14);
        content.setText(toml);
        add(layout, content, 12);
        Button sample = button(tr("插入通用 STCP 示例"), false);
        sample.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(tr("插入示例？"))
                .setMessage(tr("示例包含占位地址和密钥，请改成自己的信息。"))
                .setNegativeButton(tr("取消"), null)
                .setPositiveButton(tr("插入"), (d, w) -> content.setText(
                        "serverAddr = 'your-server.example'\nserverPort = 7000\nloginFailExit = false\n\n" +
                        "[[visitors]]\nname = 'my_visitor'\ntype = 'stcp'\nserverName = 'my_service'\n" +
                        "secretKey = 'replace-me'\nbindAddr = '127.0.0.1'\nbindPort = 9000\n"))
                .show());
        add(layout, sample, 10);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(id == null ? tr("新建配置") : tr("编辑配置"))
                .setView(scroll)
                .setNegativeButton(tr("取消"), null)
                .setPositiveButton(tr("校验并保存"), null)
                .create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w -> {
            if (saving) return;
            saving = true;
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            String label = name.getText().toString();
            byte[] data = content.getText().toString().getBytes(StandardCharsets.UTF_8);
            new Thread(() -> {
                String error = null;
                try { ConfigStore.save(this, id, label, data); }
                catch (Exception e) { error = e.getMessage(); }
                String result = error;
                runOnUiThread(() -> {
                    saving = false;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    if (result == null) {
                        dialog.dismiss();
                        toast(tr("配置已保存"));
                        renderProfiles();
                    } else toast(tr("保存失败：") + result);
                });
            }, "config-save").start();
        }));
        dialog.show();
    }

    private boolean canEdit() {
        if (VisitorService.active) { toast(tr("请先停止隧道再修改配置")); return false; }
        return true;
    }

    private void exportProfile(String id) {
        exportId = id;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, ConfigStore.name(this, id) + ".toml");
        startActivityForResult(intent, EXPORT);
    }

    @Override protected void onActivityResult(int request, int result, Intent reply) {
        super.onActivityResult(request, result, reply);
        if (result != RESULT_OK || reply == null || reply.getData() == null) return;
        Uri uri = reply.getData();
        if (request == IMPORT) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IllegalStateException(tr("无法读取文件"));
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (data.size() + n > ConfigStore.MAX_BYTES)
                        throw new IllegalArgumentException(tr("文件超过 64 KB"));
                    data.write(buffer, 0, n);
                }
                String name = uri.getLastPathSegment();
                if (name == null) name = tr("导入的配置");
                name = name.substring(name.lastIndexOf('/') + 1).replaceFirst("(?i)\\.toml$", "");
                edit(null, name, new String(data.toByteArray(), StandardCharsets.UTF_8));
            } catch (Exception e) { toast(tr("导入失败：") + e.getMessage()); }
        } else if (request == EXPORT && exportId != null) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IllegalStateException(tr("无法写入文件"));
                out.write(ConfigStore.read(this, exportId));
                toast(tr("配置已导出，请妥善保管其中的密钥"));
            } catch (Exception e) { toast(tr("导出失败：") + e.getMessage()); }
            exportId = null;
        }
    }

    private String localNetworkDescription() {
        if (Build.VERSION.SDK_INT < 37)
            return tr("当前系统无需单独授予局域网权限。");
        return checkSelfPermission(LOCAL_PERMISSION) == PackageManager.PERMISSION_GRANTED
                ? tr("已授权访问局域网。") : tr("连接局域网设备时需要授权。");
    }

    private boolean needsPermissions() {
        return (Build.VERSION.SDK_INT >= 37 &&
                checkSelfPermission(LOCAL_PERMISSION) != PackageManager.PERMISSION_GRANTED) ||
                (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED);
    }

    private void localNetworkAction() {
        if (Build.VERSION.SDK_INT < 37) { toast(tr("当前系统无需单独授权局域网")); return; }
        if (checkSelfPermission(LOCAL_PERMISSION) == PackageManager.PERMISSION_GRANTED)
            openAppSettings();
        else requestPermissions(new String[]{LOCAL_PERMISSION}, LOCAL_NETWORK);
    }

    private String notificationDescription() {
        if (Build.VERSION.SDK_INT < 33) return tr("当前系统无需单独授权通知。");
        return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                ? tr("已授权，可在通知栏查看和停止隧道。") : tr("授权后可在通知栏查看和停止隧道。");
    }

    private void notificationAction() {
        if (Build.VERSION.SDK_INT < 33) { toast(tr("当前系统无需单独授权通知")); return; }
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
            openAppSettings();
        else requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATIONS);
    }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(request, permissions, grants);
        if (request == NOTIFICATIONS || request == LOCAL_NETWORK) {
            if (!needsPermissions()) getPreferences(MODE_PRIVATE).edit()
                    .remove("settings_expanded").apply();
            showHome();
        }
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName())));
    }

    private void permissionCard(LinearLayout page, String title, String description,
                                String action, View.OnClickListener listener) {
        LinearLayout panel = card(CARD);
        add(panel, text(title, 17, INK, true), 0);
        add(panel, text(description, 13, SUBTLE, false), 5);
        Button button = button(action, false);
        button.setOnClickListener(listener);
        add(panel, button, 12);
        add(page, panel, 10);
    }

    private LinearLayout column() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    private LinearLayout row() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.HORIZONTAL);
        return view;
    }

    private LinearLayout card(int color) {
        LinearLayout view = column();
        view.setPadding(dp(16), dp(16), dp(16), dp(16));
        view.setBackground(shape(color, 18));
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private EditText input(String hint, boolean multiline) {
        EditText view = new EditText(this);
        view.setHint(hint);
        view.setHintTextColor(SUBTLE);
        view.setTextColor(INK);
        view.setTextSize(16);
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        view.setBackground(shape(CARD_ALT, 10));
        if (multiline) view.setGravity(android.view.Gravity.TOP);
        else view.setSingleLine(true);
        return view;
    }

    private Button button(String value, boolean primary) {
        Button view = new Button(this);
        view.setText(value);
        view.setAllCaps(false);
        view.setTextSize(14);
        view.setTextColor(primary ? BG : INK);
        GradientDrawable background = shape(primary ? MINT : SECONDARY_BUTTON, 11);
        if (!primary) background.setStroke(dp(1), Color.rgb(94, 130, 126));
        view.setBackgroundTintList(null);
        view.setBackground(background);
        view.setElevation(0);
        view.setPadding(dp(9), dp(6), dp(9), dp(6));
        return view;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(46), 1);
        params.setMargins(dp(3), 0, dp(3), 0);
        return params;
    }

    private void add(LinearLayout parent, View view, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        parent.addView(view, params);
    }

    private int dp(int px) { return Math.round(px * getResources().getDisplayMetrics().density); }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
    private String tr(String chinese) { return Strings.t(this, chinese); }
}
