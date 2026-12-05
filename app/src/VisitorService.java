package dev.local.frpcmobile;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;

public final class VisitorService extends Service {
    static final String START = "dev.local.frpcmobile.START";
    static final String STOP = "dev.local.frpcmobile.STOP";
    static final String PROFILE = "profile";
    private static final String CHANNEL = "visitor";
    private static final int NOTIFICATION_ID = 42;
    private static final ArrayDeque<String> LOGS = new ArrayDeque<>();
    static volatile String status = "";
    static volatile boolean active;

    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile Process child;
    private volatile boolean stopping;
    private String profileId;

    static synchronized String logs() {
        return String.join("\n", LOGS);
    }

    private static synchronized void log(String line) {
        if (LOGS.size() == 100) LOGS.removeFirst();
        LOGS.addLast(line.replaceAll("\\x1b\\[[0-9;]*m", "")
                .replaceAll("(?i)((?:auth\\.token|secretKey|password)\\s*[=:]\\s*).*", "$1[redacted]"));
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (STOP.equals(action)) {
            requestStop();
            return START_NOT_STICKY;
        }
        if (!START.equals(action)) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        if (active) return START_NOT_STICKY;

        String requested = intent.getStringExtra(PROFILE);
        if (!ConfigStore.validId(requested) || !ConfigStore.file(this, requested).isFile()) {
            status = tr("请选择有效配置");
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        profileId = requested;

        synchronized (VisitorService.class) { LOGS.clear(); }
        stopping = false;
        active = true;
        status = tr("正在连接");
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL, tr("FRP 隧道"), NotificationManager.IMPORTANCE_LOW));
        startForeground(NOTIFICATION_ID, notification());
        new Thread(() -> runVisitor(startId), "frpc-worker").start();
        return START_NOT_STICKY;
    }

    private void runVisitor(int startId) {
        Process proc = null;
        try {
            File executable = new File(getApplicationInfo().nativeLibraryDir, "libfrpc.so");
            File config = ConfigStore.file(this, profileId);
            if (!config.isFile()) throw new IOException(tr("配置文件不存在"));
            ProcessBuilder builder = new ProcessBuilder(
                    executable.getAbsolutePath(), "-c", config.getAbsolutePath());
            builder.directory(getFilesDir()).redirectErrorStream(true);
            proc = builder.start();
            child = proc;
            if (stopping) proc.destroy();
            try (BufferedReader output = new BufferedReader(
                    new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = output.readLine()) != null;) {
                    log(line);
                    if (line.contains("visitor added")) {
                        status = tr("Visitor 已启动");
                        main.post(() -> {
                            if (active && !stopping)
                                getSystemService(NotificationManager.class).notify(
                                        NOTIFICATION_ID, notification());
                        });
                    }
                }
            }
            int code = proc.waitFor();
            if (stopping) status = tr("已停止");
            else status = tr("已退出（") + code + "）";
            log(status);
        } catch (IOException e) {
            status = stopping ? tr("已停止") : tr("启动失败");
            log(status + "：" + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            status = tr("已停止");
        } finally {
            if (proc != null && proc.isAlive()) proc.destroyForcibly();
            child = null;
            main.post(() -> {
                active = false;
                stopForeground(STOP_FOREGROUND_REMOVE);
                stopSelf();
            });
        }
    }

    private void requestStop() {
        stopping = true;
        if (!active) { stopSelf(); return; }
        status = tr("正在停止");
        Process proc = child;
        if (proc != null) {
            proc.destroy();
            new Thread(() -> {
                try {
                    if (!proc.waitFor(3, TimeUnit.SECONDS)) proc.destroyForcibly();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "frpc-stop").start();
        }
    }

    @Override public void onDestroy() {
        stopping = true;
        Process proc = child;
        if (proc != null && proc.isAlive()) proc.destroyForcibly();
        super.onDestroy();
    }

    private Notification notification() {
        int pendingFlags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent open = PendingIntent.getActivity(
                this, 0, new Intent(this, MainActivity.class), pendingFlags);
        PendingIntent stop = PendingIntent.getService(
                this, 1, new Intent(this, VisitorService.class).setAction(STOP), pendingFlags);
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_tunnel)
                .setContentTitle("FRP Mobile · " + ConfigStore.name(this, profileId))
                .setContentText(status)
                .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
                .addAction(new Notification.Action.Builder(null, tr("停止"), stop).build())
                .build();
    }

    private String tr(String chinese) { return Strings.t(this, chinese); }
}
