package dev.local.frpcmobile;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

final class ConfigStore {
    static final int MAX_BYTES = 64 * 1024;
    private static final String PREFS = "profiles";
    private static final String SELECTED = "selected";

    private ConfigStore() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static File directory(Context context) {
        File dir = new File(context.getFilesDir(), "profiles");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException(Strings.t(context, "无法创建配置目录"));
        return dir;
    }

    static void migrateLegacy(Context context) {
        File legacy = new File(context.getFilesDir(), "visitor.toml");
        if (!legacy.isFile()) return;
        File target = new File(directory(context), "legacy.toml");
        if (target.exists()) return;
        if (legacy.renameTo(target)) {
            prefs(context).edit().putString("name.legacy.toml", Strings.t(context, "原有配置"))
                    .putString(SELECTED, "legacy.toml").apply();
        }
    }

    static File[] list(Context context) {
        File[] files = directory(context).listFiles((dir, name) -> validId(name));
        if (files == null) return new File[0];
        Arrays.sort(files, Comparator.comparing(File::getName));
        return files;
    }

    static boolean validId(String id) {
        return id != null && id.matches("[a-zA-Z0-9_-]+\\.toml");
    }

    static File file(Context context, String id) {
        if (!validId(id)) throw new IllegalArgumentException(Strings.t(context, "配置文件名无效"));
        return new File(directory(context), id);
    }

    static String selected(Context context) {
        String id = prefs(context).getString(SELECTED, null);
        if (id != null && validId(id) && file(context, id).isFile()) return id;
        File[] files = list(context);
        return files.length == 0 ? null : files[0].getName();
    }

    static void select(Context context, String id) {
        if (!file(context, id).isFile()) throw new IllegalArgumentException(Strings.t(context, "配置不存在"));
        prefs(context).edit().putString(SELECTED, id).apply();
    }

    static String name(Context context, String id) {
        String stored = prefs(context).getString("name." + id, id);
        return "legacy.toml".equals(id) && "原有配置".equals(stored)
                ? Strings.t(context, "原有配置") : stored;
    }

    static byte[] read(Context context, String id) throws IOException {
        File f = file(context, id);
        if (!f.isFile() || f.length() > MAX_BYTES) throw new IOException(Strings.t(context, "配置文件不存在或过大"));
        return Files.readAllBytes(f.toPath());
    }

    static String save(Context context, String id, String name, byte[] data) throws Exception {
        String title = name == null ? "" : name.trim();
        if (title.isEmpty() || title.length() > 40) throw new IllegalArgumentException(Strings.t(context, "名称长度应为 1–40 个字符"));
        if (data.length == 0 || data.length > MAX_BYTES)
            throw new IllegalArgumentException(Strings.t(context, "TOML 配置应为 1–64 KB"));
        verify(context, data);
        String key = id == null ? UUID.randomUUID().toString().replace("-", "") + ".toml" : id;
        AtomicFile atomic = new AtomicFile(file(context, key));
        FileOutputStream output = atomic.startWrite();
        try {
            output.write(data);
            atomic.finishWrite(output);
        } catch (Exception e) {
            atomic.failWrite(output);
            throw e;
        }
        prefs(context).edit().putString("name." + key, title).putString(SELECTED, key).apply();
        return key;
    }

    static void delete(Context context, String id) {
        File f = file(context, id);
        if (f.isFile() && !f.delete()) throw new IllegalStateException(Strings.t(context, "删除失败"));
        prefs(context).edit().remove("name." + id).apply();
        if (id.equals(prefs(context).getString(SELECTED, null))) {
            File[] files = list(context);
            prefs(context).edit().putString(SELECTED,
                    files.length == 0 ? null : files[0].getName()).apply();
        }
    }

    static void verify(Context context, byte[] data) throws Exception {
        File candidate = File.createTempFile("verify-", ".toml", context.getCacheDir());
        File result = File.createTempFile("verify-", ".log", context.getCacheDir());
        Process verifier = null;
        try {
            Files.write(candidate.toPath(), data);
            File binary = new File(context.getApplicationInfo().nativeLibraryDir, "libfrpc.so");
            verifier = new ProcessBuilder(binary.getAbsolutePath(), "verify", "-c",
                    candidate.getAbsolutePath()).redirectErrorStream(true).redirectOutput(result).start();
            if (!verifier.waitFor(5, TimeUnit.SECONDS) || verifier.exitValue() != 0)
                throw new IllegalArgumentException(Strings.t(context, "frpc 校验失败，请检查 TOML 格式和必填字段"));
        } finally {
            if (verifier != null && verifier.isAlive()) verifier.destroyForcibly();
            candidate.delete();
            result.delete();
        }
    }
}
