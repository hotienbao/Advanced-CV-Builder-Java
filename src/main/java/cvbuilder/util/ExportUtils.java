package cvbuilder.util;

import cvbuilder.model.CVData;
import cvbuilder.model.CVData.Entry;
import cvbuilder.template.TemplateEngine;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;

import java.awt.Desktop;
import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

/**
 * Xuất CV ra HTML, PDF (qua browser print), DOCX.
 *
 * PDF: Mở browser, hướng dẫn Ctrl+P → Save as PDF.
 *   Ưu điểm: đẹp hơn bất kỳ thư viện Java nào, giữ màu sắc, font, layout
 *   hoàn toàn chính xác. Không phụ thuộc thư viện ngoài.
 */
public class ExportUtils {

    // ── HTML ─────────────────────────────────────────────────────────
    public static void exportHtml(CVData cv, File file) throws IOException {
        String html = TemplateEngine.build(cv);
        writeUtf8(file, html);
    }

    // ── PDF via browser print ────────────────────────────────────────
    /**
     * Xuất PDF bằng cách:
     * 1. Tạo file HTML tạm thời với hướng dẫn in ở đầu trang
     * 2. Mở browser
     * 3. Browser tự hiện dialog hướng dẫn
     * Người dùng nhấn Ctrl+P (hoặc Cmd+P) → chọn "Save as PDF"
     */
    public static void exportPdfViaBrowser(CVData cv, File outputDir, String fileName) throws IOException {
        String cvHtml = TemplateEngine.build(cv);

        // Wrap thêm banner hướng dẫn print ở đầu trang
        String fullHtml = buildPrintGuideHtml(cvHtml, fileName);

        // Lưu vào temp file và mở browser
        File temp = new File(outputDir, fileName.replace(".pdf", "_PRINT_ME.html"));
        writeUtf8(temp, fullHtml);

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(temp.toURI());
        }
    }

    private static String buildPrintGuideHtml(String cvHtml, String suggestedName) {
        return "<!DOCTYPE html><html><head><meta charset='utf-8'>"
            + "<style>"
            + "@media screen {"
            + "  #print-guide{"
            + "    position:fixed;top:0;left:0;right:0;z-index:9999;"
            + "    background:#1d4ed8;color:#fff;padding:14px 24px;"
            + "    display:flex;align-items:center;justify-content:space-between;"
            + "    font-family:system-ui,sans-serif;font-size:15px;font-weight:500;"
            + "    box-shadow:0 2px 12px rgba(0,0,0,0.25);"
            + "  }"
            + "  #print-guide .steps{display:flex;align-items:center;gap:20px}"
            + "  #print-guide .step{background:rgba(255,255,255,0.2);padding:6px 14px;border-radius:6px;font-size:14px}"
            + "  #print-guide .arrow{opacity:0.7;font-size:18px}"
            + "  #print-guide .btn{background:#fff;color:#1d4ed8;border:none;padding:9px 20px;"
            + "    border-radius:8px;font-weight:700;font-size:14px;cursor:pointer;"
            + "    box-shadow:0 2px 6px rgba(0,0,0,0.15)}"
            + "  #print-guide .btn:hover{background:#eff6ff}"
            + "  body{margin-top:60px}"
            + "}"
            + "@media print{#print-guide{display:none!important}body{margin-top:0!important}}"
            + "</style></head><body>"
            + "<div id='print-guide'>"
            + "  <div>"
            + "    <div style='margin-bottom:6px;font-size:13px;opacity:0.85'>De luu CV thanh PDF:</div>"
            + "    <div class='steps'>"
            + "      <span class='step'>1. Nhan Ctrl+P</span>"
            + "      <span class='arrow'>&#8594;</span>"
            + "      <span class='step'>2. Destination: Save as PDF</span>"
            + "      <span class='arrow'>&#8594;</span>"
            + "      <span class='step'>3. Nhan Save</span>"
            + "    </div>"
            + "  </div>"
            + "  <button class='btn' onclick='window.print()'>In / Luu PDF ngay</button>"
            + "</div>"
            + extractBody(cvHtml)
            + "</body></html>";
    }

    /** Lấy phần nội dung giữa <body>...</body> */
    private static String extractBody(String html) {
        int start = html.indexOf("<body>");
        int end   = html.lastIndexOf("</body>");
        if (start < 0 || end < 0) return html;
        return html.substring(start + 6, end);
    }

    // ── Preview HTML ─────────────────────────────────────────────────
    public static void previewHtml(CVData cv) throws IOException {
        File temp = File.createTempFile("cvbuilder_preview_", ".html");
        exportHtml(cv, temp);
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(temp.toURI());
        }
    }

    // ── DOCX ─────────────────────────────────────────────────────────
    public static void exportDocx(CVData cv, File file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument()) {
            CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
            CTPageMar pgMar = sectPr.addNewPgMar();
            pgMar.setTop(BigInteger.valueOf(720));
            pgMar.setBottom(BigInteger.valueOf(720));
            pgMar.setLeft(BigInteger.valueOf(900));
            pgMar.setRight(BigInteger.valueOf(900));

            addHeading(doc, nz(cv.getFullName()), "1D4ED8", 28, true);
            if (!nz(cv.getJobTitle()).isBlank())
                addHeading(doc, cv.getJobTitle(), "64748B", 13, false);

            StringBuilder cl = new StringBuilder();
            appendContact(cl, cv.getEmail(), cv.getPhone(), cv.getAddress(), cv.getWebsite(), cv.getLinkedin());
            if (cl.length() > 0) {
                XWPFParagraph cp = doc.createParagraph();
                cp.setSpacingAfter(200);
                XWPFRun rc = cp.createRun();
                rc.setText(cl.toString());
                rc.setFontSize(11);
                rc.setColor("64748B");
                rc.setFontFamily("Calibri");
            }

            addHRule(doc);

            if (!nz(cv.getSummary()).isBlank()) {
                addSectionTitle(doc, "TOM TAT BAN THAN");
                addBodyText(doc, cv.getSummary());
                addSpacer(doc);
            }
            if (!cv.getExperiences().isEmpty()) {
                addSectionTitle(doc, "KINH NGHIEM LAM VIEC");
                for (Entry e : cv.getExperiences()) addEntry(doc, e);
            }
            if (!cv.getEducations().isEmpty()) {
                addSectionTitle(doc, "HOC VAN");
                for (Entry e : cv.getEducations()) addEntry(doc, e);
            }
            if (!cv.getProjects().isEmpty()) {
                addSectionTitle(doc, "DU AN NOI BAT");
                for (Entry e : cv.getProjects()) addEntry(doc, e);
            }
            if (!cv.getSkills().isEmpty()) {
                addSectionTitle(doc, "KY NANG");
                StringBuilder sk = new StringBuilder();
                for (String s : cv.getSkills()) {
                    String name = s.contains("|") ? s.split("\\|")[0].trim() : s.trim();
                    if (sk.length() > 0) sk.append("   |   ");
                    sk.append(name);
                }
                addBodyText(doc, sk.toString());
                addSpacer(doc);
            }
            if (!cv.getCertifications().isEmpty()) {
                addSectionTitle(doc, "CHUNG CHI & GIAI THUONG");
                for (String c : cv.getCertifications()) {
                    XWPFParagraph p = doc.createParagraph();
                    XWPFRun r = p.createRun();
                    r.setText("* " + c);
                    r.setFontSize(11);
                    r.setFontFamily("Calibri");
                    r.setColor("374151");
                }
                addSpacer(doc);
            }
            if (!cv.getLanguages().isEmpty()) {
                addSectionTitle(doc, "NGON NGU");
                addBodyText(doc, String.join("   |   ", cv.getLanguages()));
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                doc.write(fos);
            }
        }
    }

    // ── DOCX helpers ─────────────────────────────────────────────────

    private static void addHeading(XWPFDocument doc, String text, String color, int size, boolean bold) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        XWPFRun r = p.createRun();
        r.setText(text); r.setBold(bold); r.setFontSize(size);
        r.setColor(color); r.setFontFamily("Calibri");
    }

    private static void addSectionTitle(XWPFDocument doc, String title) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(240); p.setSpacingAfter(80);
        p.setBorderBottom(Borders.SINGLE);
        XWPFRun r = p.createRun();
        r.setText(title); r.setBold(true); r.setFontSize(11);
        r.setColor("1D4ED8"); r.setFontFamily("Calibri");
    }

    private static void addEntry(XWPFDocument doc, Entry e) {
        XWPFParagraph tp = doc.createParagraph();
        tp.setSpacingAfter(40);
        XWPFRun rt = tp.createRun();
        rt.setText(nz(e.title)); rt.setBold(true); rt.setFontSize(12);
        rt.setFontFamily("Calibri"); rt.setColor("111827");
        if (!nz(e.period).isBlank()) {
            XWPFRun rp = tp.createRun();
            rp.setText("   " + e.period); rp.setFontSize(10);
            rp.setColor("6B7280"); rp.setFontFamily("Calibri");
        }
        if (!nz(e.subtitle).isBlank()) {
            XWPFParagraph sp = doc.createParagraph();
            sp.setSpacingAfter(40);
            XWPFRun rs = sp.createRun();
            rs.setText(e.subtitle); rs.setItalic(true); rs.setFontSize(11);
            rs.setColor("1D4ED8"); rs.setFontFamily("Calibri");
        }
        if (!nz(e.description).isBlank()) {
            for (String line : e.description.split("\\r?\\n")) {
                String t = line.trim();
                if (t.isEmpty()) continue;
                XWPFParagraph dp = doc.createParagraph();
                dp.setSpacingAfter(28);
                if (t.startsWith("-") || t.startsWith("\u2022")) {
                    dp.setIndentationLeft(360);
                    t = "- " + t.substring(1).trim();
                }
                XWPFRun rd = dp.createRun();
                rd.setText(t); rd.setFontSize(11);
                rd.setColor("374151"); rd.setFontFamily("Calibri");
            }
        }
        addSpacer(doc);
    }

    private static void addBodyText(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(80);
        XWPFRun r = p.createRun();
        r.setText(text); r.setFontSize(11);
        r.setColor("374151"); r.setFontFamily("Calibri");
    }

    private static void addHRule(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        p.setBorderBottom(Borders.SINGLE); p.setSpacingAfter(160);
    }

    private static void addSpacer(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph(); p.setSpacingAfter(60);
    }

    private static void appendContact(StringBuilder sb, String... vals) {
        for (String v : vals) {
            if (v != null && !v.isBlank()) {
                if (sb.length() > 0) sb.append("   |   ");
                sb.append(v.trim());
            }
        }
    }

    // ── File util ────────────────────────────────────────────────────
    private static void writeUtf8(File file, String content) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(content);
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
