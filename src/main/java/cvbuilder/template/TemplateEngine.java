package cvbuilder.template;

import cvbuilder.model.CVData;
import cvbuilder.model.CVData.Entry;
import java.util.List;

/**
 * 3 template CV chất lượng cao — typography đẹp, print-ready, chuyên nghiệp.
 *
 * Template 1: Elegant Blue  — sidebar xanh navy, 2 cột, corporate
 * Template 2: Modern Slate  — header gradient, timeline, clean
 * Template 3: Classic White — 1 cột, serif, academic/traditional
 */
public class TemplateEngine {

    // Google Fonts CDN cho đẹp — fallback về system font nếu offline
    private static final String FONT_INTER =
        "@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');";
    private static final String FONT_PLAYFAIR =
        "@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;600;700&family=Source+Sans+3:wght@300;400;600&display=swap');";
    private static final String FONT_LATO =
        "@import url('https://fonts.googleapis.com/css2?family=Lato:wght@300;400;700&family=Merriweather:wght@400;700&display=swap');";

    public static String build(CVData cv) {
        if (cv == null) cv = new CVData();
        String id = cv.getTemplateId();
        if ("classic-blue".equals(id))  return buildModernSlate(cv);
        if ("minimal-dark".equals(id))  return buildClassicWhite(cv);
        return buildElegantBlue(cv);
    }

    // ═══════════════════════════════════════════════════════════════
    // TEMPLATE 1: Elegant Blue
    // Sidebar xanh navy đậm, main content trắng, 2 cột cân đối
    // Skill bars màu cam, contact icons, typography Inter
    // ═══════════════════════════════════════════════════════════════
    public static String buildElegantBlue(CVData cv) {
        String avatar = avatarSrc(cv);
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='vi'><head>")
          .append("<meta charset='utf-8'>")
          .append("<meta name='viewport' content='width=device-width,initial-scale=1'>")
          .append("<title>").append(esc(nz(cv.getFullName()))).append(" - CV</title>")
          .append("<style>")
          .append(FONT_INTER)
          .append("*{box-sizing:border-box;margin:0;padding:0}")
          .append("body{font-family:'Inter',system-ui,sans-serif;background:#f8f9fa;color:#1a1a2e;font-size:14px;line-height:1.6;-webkit-print-color-adjust:exact;print-color-adjust:exact}")
          .append(".page{display:grid;grid-template-columns:300px 1fr;min-height:297mm;max-width:210mm;margin:0 auto;background:#fff;box-shadow:0 4px 32px rgba(0,0,0,0.12)}")

          // Sidebar
          .append(".side{background:linear-gradient(180deg,#1e3a5f 0%,#162d4a 100%);color:#fff;padding:40px 28px;display:flex;flex-direction:column;gap:32px}")
          .append(".av-wrap{display:flex;flex-direction:column;align-items:center;gap:16px}")
          .append(".av-img{width:130px;height:130px;border-radius:50%;object-fit:cover;border:4px solid rgba(255,255,255,0.3);box-shadow:0 4px 16px rgba(0,0,0,0.3)}")
          .append(".av-ph{width:130px;height:130px;border-radius:50%;background:rgba(255,255,255,0.15);display:flex;align-items:center;justify-content:center;font-size:44px;font-weight:700;color:rgba(255,255,255,0.9);border:4px solid rgba(255,255,255,0.2);letter-spacing:-1px}")
          .append(".name-area{text-align:center}")
          .append(".name-area h1{font-size:20px;font-weight:700;line-height:1.2;margin-bottom:6px;color:#fff}")
          .append(".name-area h2{font-size:12px;font-weight:500;color:rgba(255,255,255,0.75);letter-spacing:1.5px;text-transform:uppercase}")
          .append(".s-block h3{font-size:10px;font-weight:700;letter-spacing:2px;text-transform:uppercase;color:#f59e0b;border-bottom:1px solid rgba(245,158,11,0.4);padding-bottom:7px;margin-bottom:12px}")
          .append(".ct-item{display:flex;align-items:flex-start;gap:10px;margin-bottom:9px}")
          .append(".ct-icon{font-size:13px;opacity:0.7;margin-top:1px;flex-shrink:0}")
          .append(".ct-text{font-size:12.5px;color:rgba(255,255,255,0.88);line-height:1.4;word-break:break-word}")
          .append(".sk-item{margin-bottom:10px}")
          .append(".sk-label{display:flex;justify-content:space-between;font-size:12.5px;color:rgba(255,255,255,0.9);margin-bottom:4px}")
          .append(".sk-track{height:5px;background:rgba(255,255,255,0.15);border-radius:3px;overflow:hidden}")
          .append(".sk-fill{height:5px;background:linear-gradient(90deg,#f59e0b,#fbbf24);border-radius:3px}")
          .append(".lang-item{display:flex;justify-content:space-between;align-items:center;padding:6px 0;border-bottom:1px solid rgba(255,255,255,0.08);font-size:12.5px}")
          .append(".lang-name{color:rgba(255,255,255,0.9);font-weight:500}")
          .append(".lang-level{background:rgba(245,158,11,0.25);color:#fcd34d;padding:2px 8px;border-radius:10px;font-size:11px;font-weight:600}")

          // Main
          .append(".main{padding:44px 44px 40px;display:flex;flex-direction:column;gap:28px}")
          .append(".sec{}")
          .append(".sec-title{font-size:13px;font-weight:700;color:#1e3a5f;letter-spacing:1.5px;text-transform:uppercase;display:flex;align-items:center;gap:10px;margin-bottom:16px}")
          .append(".sec-title::after{content:'';flex:1;height:2px;background:linear-gradient(90deg,#1e3a5f,rgba(30,58,95,0.1))}")
          .append(".sum-text{font-size:14.5px;line-height:1.85;color:#374151;font-weight:400}")
          .append(".entry{margin-bottom:18px;padding-bottom:18px;border-bottom:1px solid #f1f5f9}")
          .append(".entry:last-child{border-bottom:none;margin-bottom:0;padding-bottom:0}")
          .append(".entry-top{display:flex;justify-content:space-between;align-items:flex-start;gap:12px;margin-bottom:4px;flex-wrap:wrap}")
          .append(".entry-title{font-weight:700;font-size:15px;color:#111827}")
          .append(".entry-badge{background:#eff6ff;color:#1d4ed8;font-size:11px;font-weight:600;padding:3px 10px;border-radius:12px;white-space:nowrap;border:1px solid #bfdbfe}")
          .append(".entry-sub{font-size:13px;color:#1e3a5f;font-weight:600;margin-bottom:6px}")
          .append(".entry-desc{font-size:13.5px;color:#4b5563;line-height:1.75}")
          .append(".entry-desc ul{padding-left:18px;margin-top:4px}")
          .append(".entry-desc li{margin-bottom:3px}")
          .append(".cert-grid{display:flex;flex-wrap:wrap;gap:8px}")
          .append(".cert-tag{background:#f0fdf4;color:#15803d;border:1px solid #bbf7d0;border-radius:20px;padding:5px 14px;font-size:12.5px;font-weight:600}")
          .append("@media print{body{background:#fff;font-size:12px}.page{box-shadow:none;max-width:100%;min-height:auto}.main{padding:36px 40px}}")
          .append("@page{margin:0;size:A4}")
          .append("</style></head><body><div class='page'>");

        // ── Sidebar ──
        sb.append("<div class='side'><div class='av-wrap'>");
        if (!avatar.isBlank())
            sb.append("<img class='av-img' src='").append(esc(avatar)).append("' alt='avatar'>");
        else
            sb.append("<div class='av-ph'>").append(initials(cv.getFullName())).append("</div>");
        sb.append("<div class='name-area'><h1>").append(esc(nz(cv.getFullName()))).append("</h1>");
        if (!nz(cv.getJobTitle()).isBlank())
            sb.append("<h2>").append(esc(cv.getJobTitle())).append("</h2>");
        sb.append("</div></div>");

        // Contact
        sb.append("<div class='s-block'><h3>Lien he</h3>");
        if (!nz(cv.getEmail()).isBlank())    sb.append(ctItem("@", cv.getEmail()));
        if (!nz(cv.getPhone()).isBlank())    sb.append(ctItem("#", cv.getPhone()));
        if (!nz(cv.getAddress()).isBlank())  sb.append(ctItem("o", cv.getAddress()));
        if (!nz(cv.getWebsite()).isBlank())  sb.append(ctItem("W", cv.getWebsite()));
        if (!nz(cv.getLinkedin()).isBlank()) sb.append(ctItem("in", cv.getLinkedin()));
        sb.append("</div>");

        // Skills
        if (!cv.getSkills().isEmpty()) {
            sb.append("<div class='s-block'><h3>Ky nang</h3>");
            for (String s : cv.getSkills()) {
                String[] p = s.split("\\|");
                String name = p[0].trim();
                int pct = p.length > 1 ? parsePct(p[1]) : 80;
                sb.append("<div class='sk-item'><div class='sk-label'><span>").append(esc(name))
                  .append("</span></div><div class='sk-track'><div class='sk-fill' style='width:")
                  .append(pct).append("%'></div></div></div>");
            }
            sb.append("</div>");
        }

        // Languages
        if (!cv.getLanguages().isEmpty()) {
            sb.append("<div class='s-block'><h3>Ngon ngu</h3>");
            for (String l : cv.getLanguages()) {
                String[] p = l.split("\\|");
                sb.append("<div class='lang-item'><span class='lang-name'>").append(esc(p[0].trim())).append("</span>");
                if (p.length > 1)
                    sb.append("<span class='lang-level'>").append(esc(p[1].trim())).append("</span>");
                sb.append("</div>");
            }
            sb.append("</div>");
        }
        sb.append("</div>"); // end sidebar

        // ── Main ──
        sb.append("<div class='main'>");
        if (!nz(cv.getSummary()).isBlank())
            sb.append("<div class='sec'><div class='sec-title'>Tom tat</div><p class='sum-text'>").append(nl2br(cv.getSummary())).append("</p></div>");

        appendElegantSection(sb, "Kinh nghiem", cv.getExperiences());
        appendElegantSection(sb, "Hoc van",     cv.getEducations());
        appendElegantSection(sb, "Du an",       cv.getProjects());

        if (!cv.getCertifications().isEmpty()) {
            sb.append("<div class='sec'><div class='sec-title'>Chung chi</div><div class='cert-grid'>");
            for (String c : cv.getCertifications())
                sb.append("<span class='cert-tag'>").append(esc(c)).append("</span>");
            sb.append("</div></div>");
        }
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    // ═══════════════════════════════════════════════════════════════
    // TEMPLATE 2: Modern Slate
    // Header gradient, timeline bên trái, màu slate-gray, hiện đại
    // ═══════════════════════════════════════════════════════════════
    public static String buildModernSlate(CVData cv) {
        String avatar = avatarSrc(cv);
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='vi'><head>")
          .append("<meta charset='utf-8'>")
          .append("<title>").append(esc(nz(cv.getFullName()))).append(" - CV</title>")
          .append("<style>")
          .append(FONT_LATO)
          .append("*{box-sizing:border-box;margin:0;padding:0}")
          .append("body{font-family:'Lato',system-ui,sans-serif;background:#f1f5f9;color:#1e293b;font-size:14px;line-height:1.65;-webkit-print-color-adjust:exact;print-color-adjust:exact}")
          .append(".page{max-width:210mm;margin:0 auto;background:#fff;box-shadow:0 4px 32px rgba(0,0,0,0.12)}")

          // Header
          .append(".hdr{background:linear-gradient(135deg,#0f172a 0%,#1e3a5f 50%,#0e4d6e 100%);padding:44px 56px;display:flex;align-items:center;gap:36px;position:relative;overflow:hidden}")
          .append(".hdr::before{content:'';position:absolute;top:-60px;right:-60px;width:220px;height:220px;border-radius:50%;background:rgba(255,255,255,0.04)}")
          .append(".hdr::after{content:'';position:absolute;bottom:-40px;right:140px;width:140px;height:140px;border-radius:50%;background:rgba(255,255,255,0.03)}")
          .append(".hdr-av{flex-shrink:0;position:relative;z-index:1}")
          .append(".hdr-av img{width:110px;height:110px;border-radius:50%;object-fit:cover;border:4px solid rgba(255,255,255,0.35);box-shadow:0 4px 20px rgba(0,0,0,0.4)}")
          .append(".hdr-av-ph{width:110px;height:110px;border-radius:50%;background:rgba(255,255,255,0.12);border:4px solid rgba(255,255,255,0.25);display:flex;align-items:center;justify-content:center;font-size:38px;font-weight:700;color:#fff}")
          .append(".hdr-info{flex:1;z-index:1}")
          .append(".hdr-info h1{font-size:32px;font-weight:700;color:#fff;margin-bottom:6px;line-height:1.15;letter-spacing:-0.5px}")
          .append(".hdr-info h2{font-size:14px;color:#94a3b8;font-weight:300;margin-bottom:16px;letter-spacing:1px;text-transform:uppercase}")
          .append(".hdr-ct{display:flex;flex-wrap:wrap;gap:6px 22px}")
          .append(".hdr-ct span{font-size:12.5px;color:rgba(255,255,255,0.75);display:flex;align-items:center;gap:5px}")
          .append(".hdr-ct .dot{width:4px;height:4px;border-radius:50%;background:#f59e0b;flex-shrink:0}")

          // Body 2 col
          .append(".body{display:grid;grid-template-columns:1fr 260px;gap:0}")
          .append(".col-main{padding:36px 44px;border-right:1px solid #f1f5f9}")
          .append(".col-side{padding:36px 28px;background:#f8fafc}")

          // Sections
          .append(".sec-title{font-size:12px;font-weight:700;letter-spacing:2px;text-transform:uppercase;color:#0e4d6e;margin-bottom:18px;display:flex;align-items:center;gap:8px}")
          .append(".sec-title .line{flex:1;height:1.5px;background:linear-gradient(90deg,#0e4d6e,rgba(14,77,110,0.1))}")
          .append(".sec{margin-bottom:28px}")
          .append(".sum-text{font-size:14.5px;color:#374151;line-height:1.85}")

          // Timeline entries
          .append(".tl{position:relative;padding-left:22px}")
          .append(".tl::before{content:'';position:absolute;left:5px;top:6px;bottom:0;width:1.5px;background:linear-gradient(180deg,#0e4d6e,rgba(14,77,110,0.1))}")
          .append(".tl-item{position:relative;margin-bottom:20px}")
          .append(".tl-item::before{content:'';position:absolute;left:-18px;top:6px;width:9px;height:9px;border-radius:50%;background:#0e4d6e;border:2px solid #fff;box-shadow:0 0 0 2px #0e4d6e}")
          .append(".tl-top{display:flex;justify-content:space-between;align-items:flex-start;gap:8px;flex-wrap:wrap}")
          .append(".tl-title{font-weight:700;font-size:15px;color:#0f172a}")
          .append(".tl-date{font-size:11.5px;color:#64748b;font-weight:600;background:#f1f5f9;padding:3px 9px;border-radius:10px;white-space:nowrap;border:1px solid #e2e8f0}")
          .append(".tl-sub{font-size:13px;color:#0e4d6e;font-weight:600;margin:3px 0 7px}")
          .append(".tl-desc{font-size:13.5px;color:#475569;line-height:1.75}")
          .append(".tl-desc ul{padding-left:18px}")
          .append(".tl-desc li{margin-bottom:3px}")

          // Side content
          .append(".sk-item{margin-bottom:12px}")
          .append(".sk-label{font-size:13px;color:#374151;font-weight:600;margin-bottom:5px;display:flex;justify-content:space-between}")
          .append(".sk-pct{font-size:11px;color:#64748b}")
          .append(".sk-track{height:6px;background:#e2e8f0;border-radius:3px;overflow:hidden}")
          .append(".sk-fill{height:6px;background:linear-gradient(90deg,#0e4d6e,#0ea5e9);border-radius:3px}")
          .append(".tag{display:inline-block;background:#f0f9ff;color:#0369a1;border:1px solid #bae6fd;border-radius:6px;padding:3px 11px;font-size:12.5px;font-weight:600;margin:3px 3px 0 0}")
          .append(".ci{padding:7px 0;border-bottom:1px solid #f1f5f9;font-size:13px;color:#374151;display:flex;align-items:flex-start;gap:6px}")
          .append(".ci::before{content:'*';color:#0e4d6e;font-weight:700;margin-top:1px;flex-shrink:0}")
          .append(".side-sec{margin-bottom:24px}")
          .append(".side-title{font-size:11px;font-weight:700;letter-spacing:2px;text-transform:uppercase;color:#0e4d6e;border-bottom:1.5px solid #bae6fd;padding-bottom:6px;margin-bottom:12px}")
          .append(".lang-row{display:flex;justify-content:space-between;align-items:center;padding:5px 0;border-bottom:1px solid #f1f5f9;font-size:13px}")
          .append(".lang-badge{background:#eff6ff;color:#1d4ed8;border:1px solid #bfdbfe;border-radius:10px;padding:2px 8px;font-size:11px;font-weight:600}")
          .append("@media print{body{background:#fff;font-size:12px}.page{box-shadow:none;max-width:100%}}")
          .append("@page{margin:0;size:A4}")
          .append("</style></head><body><div class='page'>");

        // Header
        sb.append("<div class='hdr'><div class='hdr-av'>");
        if (!avatar.isBlank())
            sb.append("<img src='").append(esc(avatar)).append("' alt='av'>");
        else
            sb.append("<div class='hdr-av-ph'>").append(initials(cv.getFullName())).append("</div>");
        sb.append("</div><div class='hdr-info'><h1>").append(esc(nz(cv.getFullName()))).append("</h1>");
        if (!nz(cv.getJobTitle()).isBlank())
            sb.append("<h2>").append(esc(cv.getJobTitle())).append("</h2>");
        sb.append("<div class='hdr-ct'>");
        appendDotSpan(sb, cv.getEmail());
        appendDotSpan(sb, cv.getPhone());
        appendDotSpan(sb, cv.getAddress());
        appendDotSpan(sb, cv.getWebsite());
        appendDotSpan(sb, cv.getLinkedin());
        sb.append("</div></div></div>");

        // Body
        sb.append("<div class='body'><div class='col-main'>");

        if (!nz(cv.getSummary()).isBlank())
            sb.append("<div class='sec'><div class='sec-title'>Ve toi <span class='line'></span></div><p class='sum-text'>")
              .append(nl2br(cv.getSummary())).append("</p></div>");

        appendSlateSection(sb, "Kinh nghiem lam viec", cv.getExperiences());
        appendSlateSection(sb, "Du an noi bat",        cv.getProjects());
        appendSlateSection(sb, "Hoc van",              cv.getEducations());

        sb.append("</div><div class='col-side'>");

        if (!cv.getSkills().isEmpty()) {
            sb.append("<div class='side-sec'><div class='side-title'>Ky nang</div>");
            for (String s : cv.getSkills()) {
                String[] p = s.split("\\|");
                int pct = p.length > 1 ? parsePct(p[1]) : 80;
                sb.append("<div class='sk-item'><div class='sk-label'><span>").append(esc(p[0].trim()))
                  .append("</span><span class='sk-pct'>").append(pct).append("%</span></div>")
                  .append("<div class='sk-track'><div class='sk-fill' style='width:").append(pct).append("%'></div></div></div>");
            }
            sb.append("</div>");
        }

        if (!cv.getLanguages().isEmpty()) {
            sb.append("<div class='side-sec'><div class='side-title'>Ngon ngu</div>");
            for (String l : cv.getLanguages()) {
                String[] p = l.split("\\|");
                sb.append("<div class='lang-row'><span>").append(esc(p[0].trim())).append("</span>");
                if (p.length > 1) sb.append("<span class='lang-badge'>").append(esc(p[1].trim())).append("</span>");
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        if (!cv.getCertifications().isEmpty()) {
            sb.append("<div class='side-sec'><div class='side-title'>Chung chi</div>");
            for (String c : cv.getCertifications())
                sb.append("<div class='ci'>").append(esc(c)).append("</div>");
            sb.append("</div>");
        }

        sb.append("</div></div></div></body></html>");
        return sb.toString();
    }

    // ═══════════════════════════════════════════════════════════════
    // TEMPLATE 3: Classic White
    // 1 cột, serif font, đường kẻ mảnh, academic/truyền thống
    // Phù hợp ngành giáo dục, nghiên cứu, tài chính
    // ═══════════════════════════════════════════════════════════════
    public static String buildClassicWhite(CVData cv) {
        String avatar = avatarSrc(cv);
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='vi'><head>")
          .append("<meta charset='utf-8'>")
          .append("<title>").append(esc(nz(cv.getFullName()))).append(" - CV</title>")
          .append("<style>")
          .append(FONT_PLAYFAIR)
          .append("*{box-sizing:border-box;margin:0;padding:0}")
          .append("body{font-family:'Source Sans 3','Source Sans Pro',system-ui,sans-serif;background:#fafaf8;color:#1a1a1a;font-size:14px;line-height:1.7;-webkit-print-color-adjust:exact;print-color-adjust:exact}")
          .append(".page{max-width:800px;margin:0 auto;background:#fff;box-shadow:0 2px 20px rgba(0,0,0,0.08)}")

          // Header
          .append(".hdr{padding:48px 56px 36px;border-bottom:3px double #1a1a1a;display:flex;align-items:flex-start;gap:32px}")
          .append(".hdr-av img{width:100px;height:100px;border-radius:4px;object-fit:cover;box-shadow:0 2px 8px rgba(0,0,0,0.15)}")
          .append(".hdr-av-ph{width:100px;height:100px;border-radius:4px;background:#f0ebe0;display:flex;align-items:center;justify-content:center;font-family:'Playfair Display',serif;font-size:32px;font-weight:700;color:#6b5a3e;border:2px solid #d4c5a9}")
          .append(".hdr-info{flex:1}")
          .append(".hdr-info h1{font-family:'Playfair Display',serif;font-size:34px;font-weight:700;color:#1a1a1a;margin-bottom:5px;letter-spacing:-0.5px;line-height:1.15}")
          .append(".hdr-info h2{font-size:14px;color:#6b5a3e;font-weight:600;margin-bottom:14px;letter-spacing:0.5px;font-style:italic}")
          .append(".hdr-ct{display:flex;flex-wrap:wrap;gap:4px 20px}")
          .append(".hdr-ct span{font-size:12.5px;color:#555;display:inline-flex;align-items:center;gap:4px}")

          // Body
          .append(".body{padding:36px 56px 48px;columns:1}")
          .append(".sec{margin-bottom:28px}")
          .append(".sec-title{font-family:'Playfair Display',serif;font-size:17px;font-weight:700;color:#1a1a1a;margin-bottom:12px;padding-bottom:6px;border-bottom:1px solid #1a1a1a;letter-spacing:0.3px}")
          .append(".sum-text{font-size:14.5px;color:#333;line-height:1.9}")

          .append(".entry{margin-bottom:16px;display:grid;grid-template-columns:1fr auto;gap:0 12px;align-items:start}")
          .append(".entry-left{}")
          .append(".entry-title{font-weight:700;font-size:15px;color:#1a1a1a}")
          .append(".entry-sub{font-size:13px;color:#6b5a3e;font-style:italic;font-weight:600;margin:2px 0 7px}")
          .append(".entry-date{font-size:12px;color:#888;font-style:italic;text-align:right;white-space:nowrap;padding-top:2px}")
          .append(".entry-desc{font-size:13.5px;color:#444;line-height:1.75;margin-top:4px;grid-column:1/-1}")
          .append(".entry-desc ul{padding-left:20px}")
          .append(".entry-desc li{margin-bottom:3px}")

          .append(".two-col{display:grid;grid-template-columns:1fr 1fr;gap:24px}")
          .append(".sk-row{display:flex;justify-content:space-between;align-items:center;padding:4px 0;border-bottom:1px solid #f0ebe0;font-size:13.5px}")
          .append(".sk-name{color:#1a1a1a;font-weight:600}")
          .append(".sk-dots{display:flex;gap:3px}")
          .append(".dot-fill{width:9px;height:9px;border-radius:50%;background:#6b5a3e}")
          .append(".dot-empty{width:9px;height:9px;border-radius:50%;background:#e8e0d0;border:1px solid #d4c5a9}")
          .append(".cert-item{padding:5px 0;border-bottom:1px solid #f0ebe0;font-size:13.5px;color:#333}")
          .append(".lang-item{display:flex;justify-content:space-between;padding:5px 0;border-bottom:1px solid #f0ebe0;font-size:13.5px}")
          .append("@media print{body{background:#fff;font-size:12px}.page{box-shadow:none;max-width:100%}}")
          .append("@page{margin:15mm 15mm;size:A4}")
          .append("</style></head><body><div class='page'>");

        // Header
        sb.append("<div class='hdr'>");
        if (!avatar.isBlank())
            sb.append("<div class='hdr-av'><img src='").append(esc(avatar)).append("' alt='av'></div>");
        else
            sb.append("<div class='hdr-av'><div class='hdr-av-ph'>").append(initials(cv.getFullName())).append("</div></div>");

        sb.append("<div class='hdr-info'><h1>").append(esc(nz(cv.getFullName()))).append("</h1>");
        if (!nz(cv.getJobTitle()).isBlank())
            sb.append("<h2>").append(esc(cv.getJobTitle())).append("</h2>");
        sb.append("<div class='hdr-ct'>");
        appendSpan(sb, cv.getEmail());
        appendSpan(sb, cv.getPhone());
        appendSpan(sb, cv.getAddress());
        appendSpan(sb, cv.getWebsite());
        appendSpan(sb, cv.getLinkedin());
        sb.append("</div></div></div>");

        // Body
        sb.append("<div class='body'>");

        if (!nz(cv.getSummary()).isBlank())
            sb.append("<div class='sec'><div class='sec-title'>Tom tat</div><p class='sum-text'>")
              .append(nl2br(cv.getSummary())).append("</p></div>");

        appendClassicSection(sb, "Kinh nghiem lam viec", cv.getExperiences());
        appendClassicSection(sb, "Hoc van",               cv.getEducations());
        appendClassicSection(sb, "Du an noi bat",         cv.getProjects());

        // Skills + Languages 2 col
        boolean hasSkills = !cv.getSkills().isEmpty();
        boolean hasLang   = !cv.getLanguages().isEmpty();
        boolean hasCerts  = !cv.getCertifications().isEmpty();

        if (hasSkills || hasLang) {
            sb.append("<div class='two-col'>");
            if (hasSkills) {
                sb.append("<div class='sec'><div class='sec-title'>Ky nang</div>");
                for (String s : cv.getSkills()) {
                    String[] p = s.split("\\|");
                    int pct = p.length > 1 ? parsePct(p[1]) : 80;
                    int dots = Math.round(pct / 20f);
                    sb.append("<div class='sk-row'><span class='sk-name'>").append(esc(p[0].trim()))
                      .append("</span><div class='sk-dots'>");
                    for (int i = 0; i < 5; i++)
                        sb.append(i < dots ? "<div class='dot-fill'></div>" : "<div class='dot-empty'></div>");
                    sb.append("</div></div>");
                }
                sb.append("</div>");
            }
            if (hasLang) {
                sb.append("<div class='sec'><div class='sec-title'>Ngon ngu</div>");
                for (String l : cv.getLanguages()) {
                    String[] p = l.split("\\|");
                    sb.append("<div class='lang-item'><span style='font-weight:600'>").append(esc(p[0].trim())).append("</span>");
                    if (p.length > 1) sb.append("<span style='color:#6b5a3e;font-style:italic'>").append(esc(p[1].trim())).append("</span>");
                    sb.append("</div>");
                }
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        if (hasCerts) {
            sb.append("<div class='sec'><div class='sec-title'>Chung chi &amp; Giai thuong</div>");
            for (String c : cv.getCertifications())
                sb.append("<div class='cert-item'>").append(esc(c)).append("</div>");
            sb.append("</div>");
        }

        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    // ── Shared append helpers ────────────────────────────────────────

    private static void appendElegantSection(StringBuilder sb, String heading, List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return;
        sb.append("<div class='sec'><div class='sec-title'>").append(heading).append("</div>");
        for (Entry e : entries) {
            sb.append("<div class='entry'><div class='entry-top'>")
              .append("<span class='entry-title'>").append(esc(nz(e.title))).append("</span>");
            if (!nz(e.period).isBlank())
                sb.append("<span class='entry-badge'>").append(esc(e.period)).append("</span>");
            sb.append("</div><div class='entry-sub'>").append(esc(nz(e.subtitle))).append("</div>");
            if (!nz(e.description).isBlank())
                sb.append("<div class='entry-desc'>").append(descHtml(e.description)).append("</div>");
            sb.append("</div>");
        }
        sb.append("</div>");
    }

    private static void appendSlateSection(StringBuilder sb, String heading, List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return;
        sb.append("<div class='sec'><div class='sec-title'>").append(heading).append(" <span class='line'></span></div><div class='tl'>");
        for (Entry e : entries) {
            sb.append("<div class='tl-item'><div class='tl-top'>")
              .append("<span class='tl-title'>").append(esc(nz(e.title))).append("</span>");
            if (!nz(e.period).isBlank())
                sb.append("<span class='tl-date'>").append(esc(e.period)).append("</span>");
            sb.append("</div><div class='tl-sub'>").append(esc(nz(e.subtitle))).append("</div>");
            if (!nz(e.description).isBlank())
                sb.append("<div class='tl-desc'>").append(descHtml(e.description)).append("</div>");
            sb.append("</div>");
        }
        sb.append("</div></div>");
    }

    private static void appendClassicSection(StringBuilder sb, String heading, List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return;
        sb.append("<div class='sec'><div class='sec-title'>").append(heading).append("</div>");
        for (Entry e : entries) {
            sb.append("<div class='entry'><div class='entry-left'>")
              .append("<div class='entry-title'>").append(esc(nz(e.title))).append("</div>")
              .append("<div class='entry-sub'>").append(esc(nz(e.subtitle))).append("</div>")
              .append("</div>");
            if (!nz(e.period).isBlank())
                sb.append("<div class='entry-date'>").append(esc(e.period)).append("</div>");
            if (!nz(e.description).isBlank())
                sb.append("<div class='entry-desc'>").append(descHtml(e.description)).append("</div>");
            sb.append("</div>");
        }
        sb.append("</div>");
    }

    // ── Micro helpers ────────────────────────────────────────────────

    private static String ctItem(String icon, String value) {
        return "<div class='ct-item'><span class='ct-icon'>" + esc(icon)
             + "</span><span class='ct-text'>" + esc(value) + "</span></div>";
    }

    private static void appendDotSpan(StringBuilder sb, String value) {
        if (value == null || value.isBlank()) return;
        sb.append("<span><span class='dot'></span>").append(esc(value.trim())).append("</span>");
    }

    private static void appendSpan(StringBuilder sb, String value) {
        if (value == null || value.isBlank()) return;
        sb.append("<span>").append(esc(value.trim())).append("</span>");
    }

    private static String descHtml(String text) {
        if (text == null || text.isBlank()) return "";
        String[] lines = text.split("\\r?\\n");
        boolean hasBullet = false;
        for (String l : lines)
            if (l.trim().startsWith("-") || l.trim().startsWith("\u2022")) { hasBullet = true; break; }
        if (!hasBullet) return "<p style='margin:0'>" + nl2br(text) + "</p>";
        StringBuilder sb = new StringBuilder("<ul>");
        for (String l : lines) {
            String t = l.trim();
            if (t.isEmpty()) continue;
            if (t.startsWith("-") || t.startsWith("\u2022")) t = t.substring(1).trim();
            sb.append("<li>").append(esc(t)).append("</li>");
        }
        return sb.append("</ul>").toString();
    }

    private static String avatarSrc(CVData cv) {
        String p = cv.getAvatarPath();
        if (p == null || p.isBlank()) return "";
        if (!p.startsWith("http")) return new java.io.File(p).toURI().toString();
        return p;
    }

    private static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    private static int parsePct(String s) {
        try { int v = Integer.parseInt(s.trim().replace("%", "")); return Math.min(100, Math.max(10, v)); }
        catch (Exception e) { return 80; }
    }

    static String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }

    static String nl2br(String s) {
        if (s == null) return "";
        return esc(s).replace("\r\n","<br>").replace("\n","<br>").replace("\r","<br>");
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
