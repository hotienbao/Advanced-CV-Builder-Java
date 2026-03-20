package cvbuilder.util;

import cvbuilder.model.CVData;
import cvbuilder.model.PersonalInfo;

import java.awt.Component;
import java.awt.Desktop;
import java.io.*;
import java.nio.charset.StandardCharsets;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * Tạo HTML từ CVData.
 * Hỗ trợ 3 template:
 *   - "modern"  : sidebar đỏ, grid 2 cột (mặc định, giữ nguyên phong cách cũ nhưng đẹp hơn)
 *   - "classic" : sidebar xanh navy, thanh lịch kiểu châu Âu
 *   - "minimal" : nền trắng, đường kẻ mỏng, tối giản kiểu tech
 */
public class HtmlUtils {

    // ==================== Public API ====================

    public static String buildHtml(CVData cv) {
        if (cv == null) cv = new CVData();
        String template = cv.getTemplateName();
        if (template == null) template = "modern";
        switch (template) {
            case "classic": return buildClassicHtml(cv);
            case "minimal": return buildMinimalHtml(cv);
            default:        return buildModernHtml(cv);
        }
    }

    public static void exportHtmlAndOpen(CVData cv, Component parent) {
        String html = buildHtml(cv);
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn nơi xuất CV");
        chooser.setApproveButtonText("Xuất CV");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("HTML (*.html)", "html"));
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = ensureHtml(chooser.getSelectedFile());
            writeAndOpen(html, file, parent);
        }
    }

    public static void previewHtml(CVData cv) {
        try {
            File temp = File.createTempFile("cvbuilder_preview_", ".html");
            temp.deleteOnExit();
            writeFile(temp, buildHtml(cv));
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(temp.toURI());
        } catch (IOException ignored) {}
    }

    // ==================== Template: MODERN (đỏ, 2 cột) ====================

    private static String buildModernHtml(CVData cv) {
        Vars v = new Vars(cv);
        String avatar = v.avatarPath.isEmpty()
            ? "data:image/svg+xml;base64," + DEFAULT_AVATAR_B64
            : v.avatarPath;

        return "<!DOCTYPE html><html lang='vi'><head>" +
            "<meta charset='utf-8'>" +
            "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
            "<title>CV – " + esc(v.fullName) + "</title>" +
            "<style>" +
            "*{box-sizing:border-box;margin:0;padding:0}" +
            "body{font-family:'Segoe UI',Arial,sans-serif;background:#f0f2f5;color:#1a1a2e;print-color-adjust:exact;-webkit-print-color-adjust:exact}" +
            ".page{display:grid;grid-template-columns:280px 1fr;max-width:1050px;margin:32px auto;box-shadow:0 4px 24px rgba(0,0,0,.15);border-radius:12px;overflow:hidden}" +
            ".side{background:linear-gradient(160deg,#c0392b 0%,#96281b 100%);color:#fff;padding:36px 24px}" +
            ".side img{width:110px;height:110px;border-radius:50%;object-fit:cover;border:3px solid rgba(255,255,255,.5);display:block;margin:0 auto 16px}" +
            ".side .name{text-align:center;font-size:20px;font-weight:700;letter-spacing:.5px;margin-bottom:4px}" +
            ".side .contact{margin-top:24px}" +
            ".side .contact p{font-size:13px;margin:8px 0;display:flex;align-items:flex-start;gap:8px;opacity:.92}" +
            ".side .contact span.ic{min-width:16px;text-align:center}" +
            ".sblock{margin-top:28px}" +
            ".sblock h3{font-size:12px;text-transform:uppercase;letter-spacing:1.5px;opacity:.7;border-bottom:1px solid rgba(255,255,255,.3);padding-bottom:6px;margin-bottom:12px}" +
            ".sblock ul{list-style:none;padding:0}" +
            ".sblock li{font-size:13px;padding:4px 0;opacity:.92;display:flex;align-items:center;gap:6px}" +
            ".sblock li::before{content:'▸';font-size:10px;opacity:.6}" +
            ".main{background:#fff;padding:36px 32px}" +
            ".section{margin-bottom:28px}" +
            ".section h2{font-size:14px;font-weight:700;text-transform:uppercase;letter-spacing:1.2px;color:#c0392b;border-bottom:2px solid #c0392b;padding-bottom:6px;margin-bottom:14px}" +
            ".section p{font-size:14px;line-height:1.75;color:#333}" +
            ".entry{margin-bottom:14px;padding-left:12px;border-left:3px solid #f0d0ce}" +
            ".entry .title{font-weight:600;font-size:14px;color:#1a1a2e}" +
            ".entry .sub{font-size:12px;color:#888;margin:2px 0 6px}" +
            ".entry .desc{font-size:13px;color:#444;line-height:1.65}" +
            ".tag{display:inline-block;background:#fde8e6;color:#c0392b;border-radius:4px;padding:2px 10px;font-size:12px;margin:3px 4px 3px 0}" +
            "@media print{body{background:#fff}.page{box-shadow:none;margin:0;border-radius:0}}" +
            "</style></head><body>" +
            "<div class='page'>" +
            "<div class='side'>" +
            "<img src='" + esc(avatar) + "' alt='avatar'>" +
            "<div class='name'>" + esc(v.fullName) + "</div>" +
            "<div class='contact'>" +
            ci("✉", v.email) + ci("📞", v.phone) + ci("📍", v.address) +
            "</div>" +
            skillsBlock(v.skills) +
            "</div>" +
            "<div class='main'>" +
            section2col("📄 Tóm tắt", summaryP(v.summary)) +
            entriesSection("💼 Kinh nghiệm", v.experience) +
            entriesSection("🎓 Học vấn", v.education) +
            entriesSection("🚀 Dự án", v.projects) +
            tagsSection("🏆 Chứng chỉ", v.certifications) +
            "</div>" +
            "</div>" +
            "<p style='text-align:center;color:#aaa;font-size:11px;margin:16px 0 32px'>Tạo bằng CVBuilder • In: Ctrl+P</p>" +
            "</body></html>";
    }

    // ==================== Template: CLASSIC (navy, elegant) ====================

    private static String buildClassicHtml(CVData cv) {
        Vars v = new Vars(cv);
        String avatar = v.avatarPath.isEmpty()
            ? "data:image/svg+xml;base64," + DEFAULT_AVATAR_B64
            : v.avatarPath;

        return "<!DOCTYPE html><html lang='vi'><head>" +
            "<meta charset='utf-8'>" +
            "<title>CV – " + esc(v.fullName) + "</title>" +
            "<style>" +
            "*{box-sizing:border-box;margin:0;padding:0}" +
            "body{font-family:Georgia,'Times New Roman',serif;background:#f5f5f0;color:#2c2c2c;print-color-adjust:exact}" +
            ".page{max-width:900px;margin:32px auto;background:#fff;box-shadow:0 2px 16px rgba(0,0,0,.12)}" +
            ".header{background:#1a2a4a;color:#fff;padding:40px 48px;display:flex;align-items:center;gap:32px}" +
            ".header img{width:100px;height:100px;border-radius:50%;object-fit:cover;border:3px solid rgba(255,255,255,.4);flex-shrink:0}" +
            ".header .info .name{font-size:28px;font-weight:normal;letter-spacing:1px;margin-bottom:8px}" +
            ".header .info .contacts{font-size:13px;opacity:.85;font-family:'Segoe UI',sans-serif;display:flex;flex-wrap:wrap;gap:6px 20px}" +
            ".header .info .contacts span{display:flex;align-items:center;gap:5px}" +
            ".body{display:grid;grid-template-columns:1fr 2px 2fr;gap:0}" +
            ".left-col{padding:32px 28px 32px 48px;background:#fff}" +
            ".divider{background:#e8e0d0}" +
            ".right-col{padding:32px 48px 32px 28px}" +
            "h2{font-size:12px;font-weight:normal;text-transform:uppercase;letter-spacing:2px;color:#1a2a4a;border-bottom:1px solid #1a2a4a;padding-bottom:4px;margin:0 0 14px}" +
            ".lblock{margin-bottom:28px}" +
            ".lblock ul{list-style:none;font-family:'Segoe UI',sans-serif;font-size:13px}" +
            ".lblock li{padding:3px 0;color:#444;display:flex;gap:6px}" +
            ".lblock li::before{content:'–';color:#1a2a4a;flex-shrink:0}" +
            ".rblock{margin-bottom:28px}" +
            ".entry{margin-bottom:16px;font-family:'Segoe UI',sans-serif}" +
            ".entry .title{font-weight:600;font-size:14px}" +
            ".entry .sub{font-size:12px;color:#888;margin:2px 0 5px;font-style:italic}" +
            ".entry .desc{font-size:13px;color:#555;line-height:1.7}" +
            "p.summary{font-size:14px;line-height:1.8;font-family:'Segoe UI',sans-serif;color:#444}" +
            "@media print{body{background:#fff}.page{box-shadow:none;margin:0}}" +
            "</style></head><body>" +
            "<div class='page'>" +
            "<div class='header'>" +
            "<img src='" + esc(avatar) + "' alt='avatar'>" +
            "<div class='info'>" +
            "<div class='name'>" + esc(v.fullName) + "</div>" +
            "<div class='contacts'>" +
            "<span>✉ " + esc(v.email) + "</span>" +
            "<span>📞 " + esc(v.phone) + "</span>" +
            "<span>📍 " + esc(v.address) + "</span>" +
            "</div></div></div>" +
            "<div class='body'>" +
            "<div class='left-col'>" +
            "<div class='lblock'><h2>Kỹ năng</h2>" + listHtml(v.skills) + "</div>" +
            "</div>" +
            "<div class='divider'></div>" +
            "<div class='right-col'>" +
            "<div class='rblock'><h2>Tóm tắt</h2><p class='summary'>" + nl2br(v.summary) + "</p></div>" +
            "<div class='rblock'><h2>Kinh nghiệm</h2>" + entriesHtml(v.experience) + "</div>" +
            "<div class='rblock'><h2>Học vấn</h2>" + entriesHtml(v.education) + "</div>" +
            "<div class='rblock'><h2>Dự án</h2>" + entriesHtml(v.projects) + "</div>" +
            "<div class='rblock'><h2>Chứng chỉ</h2>" + listHtml(v.certifications) + "</div>" +
            "</div></div></div>" +
            "<p style='text-align:center;color:#bbb;font-size:11px;font-family:sans-serif;padding:20px 0'>Tạo bằng CVBuilder</p>" +
            "</body></html>";
    }

    // ==================== Template: MINIMAL (trắng, tech) ====================

    private static String buildMinimalHtml(CVData cv) {
        Vars v = new Vars(cv);

        return "<!DOCTYPE html><html lang='vi'><head>" +
            "<meta charset='utf-8'>" +
            "<title>CV – " + esc(v.fullName) + "</title>" +
            "<style>" +
            "*{box-sizing:border-box;margin:0;padding:0}" +
            "body{font-family:'Segoe UI',system-ui,sans-serif;background:#fff;color:#111;print-color-adjust:exact}" +
            ".page{max-width:780px;margin:40px auto;padding:0 24px 48px}" +
            ".top{border-bottom:2px solid #111;padding-bottom:20px;margin-bottom:28px}" +
            ".top h1{font-size:32px;font-weight:700;letter-spacing:-.5px}" +
            ".top .contacts{margin-top:8px;font-size:13px;color:#555;display:flex;flex-wrap:wrap;gap:4px 20px}" +
            "h2{font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:2px;color:#555;margin:0 0 12px}" +
            ".section{margin-bottom:28px;padding-bottom:20px;border-bottom:1px solid #eee}" +
            ".section:last-child{border-bottom:none}" +
            "p{font-size:14px;line-height:1.8;color:#333}" +
            ".entry{margin-bottom:14px}" +
            ".entry .row1{display:flex;justify-content:space-between;align-items:baseline}" +
            ".entry .title{font-weight:600;font-size:14px}" +
            ".entry .date{font-size:12px;color:#888}" +
            ".entry .company{font-size:13px;color:#666;margin:2px 0 5px}" +
            ".entry .desc{font-size:13px;color:#444;line-height:1.7}" +
            ".pill{display:inline-block;border:1px solid #ddd;border-radius:20px;padding:2px 12px;font-size:12px;margin:3px 4px 3px 0;color:#333}" +
            "@media print{.page{margin:0}}" +
            "</style></head><body>" +
            "<div class='page'>" +
            "<div class='top'>" +
            "<h1>" + esc(v.fullName) + "</h1>" +
            "<div class='contacts'>" +
            "<span>" + esc(v.email) + "</span>" +
            "<span>" + esc(v.phone) + "</span>" +
            "<span>" + esc(v.address) + "</span>" +
            "</div></div>" +
            minSection("Tóm tắt", "<p>" + nl2br(v.summary) + "</p>") +
            minSection("Kỹ năng", pillsHtml(v.skills)) +
            minEntriesSection("Kinh nghiệm", v.experience) +
            minEntriesSection("Học vấn", v.education) +
            minEntriesSection("Dự án", v.projects) +
            minSection("Chứng chỉ", pillsHtml(v.certifications)) +
            "</div>" +
            "<p style='text-align:center;color:#ccc;font-size:11px;margin-top:32px'>Tạo bằng CVBuilder</p>" +
            "</body></html>";
    }

    // ==================== HTML building helpers ====================

    /** Thẻ contact item trong sidebar */
    private static String ci(String icon, String text) {
        if (text.isEmpty()) return "";
        return "<p><span class='ic'>" + icon + "</span> " + esc(text) + "</p>";
    }

    /** Block kỹ năng sidebar */
    private static String skillsBlock(String skills) {
        if (skills == null || skills.trim().isEmpty()) return "";
        String[] lines = skills.split("\\r?\\n");
        StringBuilder sb = new StringBuilder("<div class='sblock'><h3>Kỹ năng</h3><ul>");
        for (String line : lines) {
            String s = stripBullet(line);
            if (!s.isEmpty()) sb.append("<li>").append(esc(s)).append("</li>");
        }
        return sb.append("</ul></div>").toString();
    }

    /** Section 2 cột (modern) */
    private static String section2col(String title, String body) {
        return "<div class='section'><h2>" + title + "</h2>" + body + "</div>";
    }

    /** Tóm tắt dạng paragraph */
    private static String summaryP(String s) {
        if (s == null || s.trim().isEmpty()) return "<p style='color:#aaa'>Chưa cập nhật</p>";
        return "<p>" + nl2br(s) + "</p>";
    }

    /**
     * Section kinh nghiệm/học vấn/dự án với entry layout.
     * Mỗi dòng đầu tiên của một entry được coi là tiêu đề (bold),
     * dòng thứ hai bắt đầu bằng "@" là sub-title (italic, xám),
     * các dòng còn lại là mô tả.
     * Các entry cách nhau bằng dòng trống.
     */
    private static String entriesSection(String title, String content) {
        return "<div class='section'><h2>" + title + "</h2>" + entriesHtml(content) + "</div>";
    }

    private static String entriesHtml(String content) {
        if (content == null || content.trim().isEmpty())
            return "<p style='color:#aaa;font-size:13px'>Chưa cập nhật</p>";
        String[] blocks = content.split("\\r?\\n\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String block : blocks) {
            block = block.trim();
            if (block.isEmpty()) continue;
            String[] lines = block.split("\\r?\\n");
            sb.append("<div class='entry'>");
            sb.append("<div class='title'>").append(esc(stripBullet(lines[0]))).append("</div>");
            int from = 1;
            if (lines.length > 1 && lines[1].trim().startsWith("@")) {
                sb.append("<div class='sub'>").append(esc(lines[1].trim().substring(1).trim())).append("</div>");
                from = 2;
            }
            if (from < lines.length) {
                StringBuilder desc = new StringBuilder();
                for (int i = from; i < lines.length; i++) {
                    String l = stripBullet(lines[i]).trim();
                    if (!l.isEmpty()) desc.append("• ").append(l).append("<br>");
                }
                if (desc.length() > 0)
                    sb.append("<div class='desc'>").append(desc).append("</div>");
            }
            sb.append("</div>");
        }
        return sb.toString();
    }

    /** Section tags (chứng chỉ) */
    private static String tagsSection(String title, String content) {
        return "<div class='section'><h2>" + title + "</h2>" + tagsHtml(content) + "</div>";
    }

    private static String tagsHtml(String content) {
        if (content == null || content.trim().isEmpty())
            return "<p style='color:#aaa;font-size:13px'>Chưa cập nhật</p>";
        String[] lines = content.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String s = stripBullet(line).trim();
            if (!s.isEmpty()) sb.append("<span class='tag'>").append(esc(s)).append("</span>");
        }
        return sb.toString();
    }

    /** Danh sách đơn giản (ul/li) cho classic */
    private static String listHtml(String content) {
        if (content == null || content.trim().isEmpty())
            return "<p style='color:#aaa;font-size:13px'>Chưa cập nhật</p>";
        String[] lines = content.split("\\r?\\n");
        StringBuilder sb = new StringBuilder("<ul>");
        for (String line : lines) {
            String s = stripBullet(line).trim();
            if (!s.isEmpty()) sb.append("<li>").append(esc(s)).append("</li>");
        }
        return sb.append("</ul>").toString();
    }

    /** Pills cho minimal */
    private static String pillsHtml(String content) {
        if (content == null || content.trim().isEmpty())
            return "<p style='color:#aaa;font-size:13px'>Chưa cập nhật</p>";
        String[] lines = content.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String s = stripBullet(line).trim();
            if (!s.isEmpty()) sb.append("<span class='pill'>").append(esc(s)).append("</span>");
        }
        return sb.toString();
    }

    private static String minSection(String title, String body) {
        return "<div class='section'><h2>" + title + "</h2>" + body + "</div>";
    }

    private static String minEntriesSection(String title, String content) {
        if (content == null || content.trim().isEmpty()) return "";
        String[] blocks = content.split("\\r?\\n\\r?\\n");
        StringBuilder sb = new StringBuilder("<div class='section'><h2>").append(title).append("</h2>");
        for (String block : blocks) {
            block = block.trim();
            if (block.isEmpty()) continue;
            String[] lines = block.split("\\r?\\n");
            sb.append("<div class='entry'>");
            sb.append("<div class='row1'><span class='title'>").append(esc(stripBullet(lines[0]))).append("</span>");
            int from = 1;
            String date = "";
            if (lines.length > 1 && lines[1].trim().startsWith("@")) {
                String sub = lines[1].trim().substring(1).trim();
                // Nếu có | tách company | date
                int pipe = sub.indexOf('|');
                if (pipe > 0) {
                    sb.append("<span class='date'>").append(esc(sub.substring(pipe + 1).trim())).append("</span>");
                    sub = sub.substring(0, pipe).trim();
                }
                sb.append("</div><div class='company'>").append(esc(sub)).append("</div>");
                from = 2;
            } else {
                sb.append("</div>");
            }
            if (from < lines.length) {
                StringBuilder desc = new StringBuilder();
                for (int i = from; i < lines.length; i++) {
                    String l = stripBullet(lines[i]).trim();
                    if (!l.isEmpty()) desc.append("• ").append(l).append("<br>");
                }
                if (desc.length() > 0)
                    sb.append("<div class='desc'>").append(desc).append("</div>");
            }
            sb.append("</div>");
        }
        return sb.append("</div>").toString();
    }

    // ==================== Low-level helpers ====================

    private static String stripBullet(String s) {
        if (s == null) return "";
        s = s.trim();
        if (!s.isEmpty() && (s.charAt(0) == '-' || s.charAt(0) == '•' || s.charAt(0) == '*'))
            s = s.substring(1).trim();
        return s;
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String nl2br(String s) {
        if (s == null || s.isEmpty()) return "";
        return esc(s).replace("\r\n", "<br>").replace("\n", "<br>").replace("\r", "<br>");
    }

    private static File ensureHtml(File f) {
        return f.getName().toLowerCase().endsWith(".html") ? f : new File(f.getAbsolutePath() + ".html");
    }

    private static void writeAndOpen(String html, File file, Component parent) {
        try {
            writeFile(file, html);
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(file.toURI());
            JOptionPane.showMessageDialog(parent,
                "Đã xuất: " + file.getAbsolutePath(), "Xuất thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Lỗi xuất CV: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void writeFile(File file, String content) throws IOException {
        try (Writer w = new OutputStreamWriter(new java.io.FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(content);
        }
    }

    /** Helper gom biến từ CVData để dùng trong template */
    private static class Vars {
        String fullName, email, phone, address, summary;
        String skills, experience, education, projects, certifications, avatarPath;
        Vars(CVData cv) {
            PersonalInfo p = cv.getPersonalInfo() != null ? cv.getPersonalInfo() : new PersonalInfo();
            fullName = safe(p.getFullName());
            email    = safe(p.getEmail());
            phone    = safe(p.getPhone());
            address  = safe(p.getAddress());
            summary  = safe(p.getSummary());
            skills   = safe(cv.getSkills());
            experience    = safe(cv.getExperience());
            education     = safe(cv.getEducation());
            projects      = safe(cv.getProjects());
            certifications = safe(cv.getCertifications());
            avatarPath    = safe(cv.getAvatarPath());
        }
        private static String safe(String s) { return s == null ? "" : s.trim(); }
    }

    /**
     * Avatar mặc định nhỏ (SVG người silhouette) được encode sẵn để hoạt động offline.
     * Base64 của: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
     *   <circle cx="60" cy="60" r="60" fill="#ddd"/>
     *   <circle cx="60" cy="45" r="20" fill="#aaa"/>
     *   <ellipse cx="60" cy="100" rx="36" ry="24" fill="#aaa"/>
     * </svg>
     */
    private static final String DEFAULT_AVATAR_B64 =
        "PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMjAgM" +
        "TIwIj48Y2lyY2xlIGN4PSI2MCIgY3k9IjYwIiByPSI2MCIgZmlsbD0iI2RkZCIvPjxjaXJjbGUgY" +
        "3g9IjYwIiBjeT0iNDUiIHI9IjIwIiBmaWxsPSIjYWFhIi8+PGVsbGlwc2UgY3g9IjYwIiBjeT0iM" +
        "TAwIiByeD0iMzYiIHJ5PSIyNCIgZmlsbD0iI2FhYSIvPjwvc3ZnPg==";
}
