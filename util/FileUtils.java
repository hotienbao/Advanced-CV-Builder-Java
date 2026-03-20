package cvbuilder.util;

import cvbuilder.model.CVData;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import javax.swing.*;

/**
 * Tiện ích đọc/ghi file CV.
 * - Định dạng lưu trữ chính: .cvjson (JSON thuần, không cần thư viện ngoài)
 * - Vẫn hỗ trợ mở file .txt cũ để tương thích ngược
 * - Auto-save nháp vào thư mục temp hệ thống
 */
public class FileUtils {

    private static final String AUTOSAVE_NAME = "cvbuilder_autosave.cvjson";

    // ===== Lưu / Mở file JSON (.cvjson) =====

    /** Hiển thị dialog lưu file .cvjson */
    public static void saveCvJson(CVData cv, java.awt.Component parent) {
        JFileChooser chooser = buildChooser("Lưu CV (.cvjson)", "CV JSON", "cvjson");
        chooser.setApproveButtonText("Lưu");
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = ensureExtension(chooser.getSelectedFile(), ".cvjson");
            writeJson(cv, file, parent);
        }
    }

    /** Hiển thị dialog mở file .cvjson, trả về CVData hoặc null nếu hủy/lỗi */
    public static CVData openCvJson(java.awt.Component parent) {
        JFileChooser chooser = buildChooser("Mở CV (.cvjson)", "CV JSON", "cvjson");
        chooser.setApproveButtonText("Mở");
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return readJson(chooser.getSelectedFile(), parent);
        }
        return null;
    }

    // ===== Auto-save =====

    /** Lưu nháp tự động vào thư mục temp — không show dialog, không throw */
    public static void autoSave(CVData cv) {
        File file = getAutoSaveFile();
        try {
            writeJsonSilent(cv, file);
        } catch (Exception ignored) {}
    }

    /** Đọc nháp tự động nếu tồn tại, trả về null nếu không có */
    public static CVData loadAutoSave() {
        File file = getAutoSaveFile();
        if (!file.exists()) return null;
        try {
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return CVData.fromJson(json);
        } catch (Exception e) {
            return null;
        }
    }

    /** Xoá file auto-save (khi user lưu thủ công hoặc xoá form) */
    public static void deleteAutoSave() {
        File file = getAutoSaveFile();
        if (file.exists()) file.delete();
    }

    public static File getAutoSaveFile() {
        return new File(System.getProperty("java.io.tmpdir"), AUTOSAVE_NAME);
    }

    // ===== Helpers nội bộ =====

    private static void writeJson(CVData cv, File file, java.awt.Component parent) {
        try {
            writeJsonSilent(cv, file);
            JOptionPane.showMessageDialog(parent,
                "Đã lưu: " + file.getAbsolutePath(),
                "Lưu thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                "Lỗi lưu file: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void writeJsonSilent(CVData cv, File file) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(cv.toJson());
            w.flush();
        }
    }

    private static CVData readJson(File file, java.awt.Component parent) {
        try {
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return CVData.fromJson(json);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                "Lỗi đọc file: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private static JFileChooser buildChooser(String title, String desc, String ext) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(desc + " (*." + ext + ")", ext));
        return chooser;
    }

    private static File ensureExtension(File file, String ext) {
        if (!file.getName().toLowerCase().endsWith(ext)) {
            return new File(file.getAbsolutePath() + ext);
        }
        return file;
    }

    // ===== Validation =====

    /** Validate email đơn giản */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /** Validate phone — cho phép +, khoảng trắng, dấu gạch */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        return phone.matches("^[+]?[0-9][\\d\\s\\-]{7,14}$");
    }
}
