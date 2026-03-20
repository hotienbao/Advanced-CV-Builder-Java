package cvbuilder.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import cvbuilder.model.CVData;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * Lưu/load CVData dưới dạng JSON (thay thế parse .txt brittle cũ).
 * Auto-save vào thư mục temp hệ thống.
 */
public class JsonUtils {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path AUTOSAVE_PATH = Path.of(
            System.getProperty("java.io.tmpdir"), "cvbuilder_autosave.json");

    // ── Lưu vào file do người dùng chọn ──────────────────────────
    public static void save(CVData cv, File file) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(cv, w);
        }
    }

    // ── Mở từ file do người dùng chọn ────────────────────────────
    public static CVData load(File file) throws IOException {
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return GSON.fromJson(r, CVData.class);
        }
    }

    // ── Auto-save vào temp ────────────────────────────────────────
    public static void autoSave(CVData cv) {
        try (Writer w = new OutputStreamWriter(
                new FileOutputStream(AUTOSAVE_PATH.toFile()), StandardCharsets.UTF_8)) {
            GSON.toJson(cv, w);
        } catch (IOException ignored) {}
    }

    // ── Khôi phục auto-save nếu có ───────────────────────────────
    public static CVData loadAutoSave() {
        if (!Files.exists(AUTOSAVE_PATH)) return null;
        try (Reader r = new InputStreamReader(
                new FileInputStream(AUTOSAVE_PATH.toFile()), StandardCharsets.UTF_8)) {
            return GSON.fromJson(r, CVData.class);
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean hasAutoSave() {
        return Files.exists(AUTOSAVE_PATH);
    }

    public static void clearAutoSave() {
        try { Files.deleteIfExists(AUTOSAVE_PATH); } catch (IOException ignored) {}
    }

    // ── Tiện ích: serialize thành String (dùng trong debug) ──────
    public static String toJson(CVData cv) {
        return GSON.toJson(cv);
    }
}
