package cvbuilder.model;

/**
 * Model chứa toàn bộ dữ liệu CV.
 * Hỗ trợ serialize/deserialize sang JSON thủ công (không cần thư viện ngoài).
 */
public class CVData {
    private PersonalInfo personalInfo;
    private String skills;
    private String experience;
    private String education;
    private String projects;
    private String certifications;
    private String avatarPath;
    private String templateName; // "modern", "classic", "minimal"

    public CVData() {
        this.templateName = "modern";
    }

    // ===== Getters / Setters =====

    public PersonalInfo getPersonalInfo() { return personalInfo; }
    public void setPersonalInfo(PersonalInfo personalInfo) { this.personalInfo = personalInfo; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getProjects() { return projects; }
    public void setProjects(String projects) { this.projects = projects; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }

    // ===== JSON Serialization (không cần Gson/Jackson) =====

    /** Chuyển CVData thành chuỗi JSON để lưu file .cvjson */
    public String toJson() {
        PersonalInfo p = personalInfo != null ? personalInfo : new PersonalInfo();
        return "{\n" +
            "  \"fullName\": " + jsonStr(p.getFullName()) + ",\n" +
            "  \"email\": " + jsonStr(p.getEmail()) + ",\n" +
            "  \"phone\": " + jsonStr(p.getPhone()) + ",\n" +
            "  \"address\": " + jsonStr(p.getAddress()) + ",\n" +
            "  \"summary\": " + jsonStr(p.getSummary()) + ",\n" +
            "  \"skills\": " + jsonStr(skills) + ",\n" +
            "  \"experience\": " + jsonStr(experience) + ",\n" +
            "  \"education\": " + jsonStr(education) + ",\n" +
            "  \"projects\": " + jsonStr(projects) + ",\n" +
            "  \"certifications\": " + jsonStr(certifications) + ",\n" +
            "  \"avatarPath\": " + jsonStr(avatarPath) + ",\n" +
            "  \"templateName\": " + jsonStr(templateName) + "\n" +
            "}";
    }

    /** Đọc CVData từ chuỗi JSON đơn giản (parse thủ công, không dùng reflection) */
    public static CVData fromJson(String json) {
        CVData cv = new CVData();
        PersonalInfo p = new PersonalInfo();
        p.setFullName(parseJsonField(json, "fullName"));
        p.setEmail(parseJsonField(json, "email"));
        p.setPhone(parseJsonField(json, "phone"));
        p.setAddress(parseJsonField(json, "address"));
        p.setSummary(parseJsonField(json, "summary"));
        cv.setPersonalInfo(p);
        cv.setSkills(parseJsonField(json, "skills"));
        cv.setExperience(parseJsonField(json, "experience"));
        cv.setEducation(parseJsonField(json, "education"));
        cv.setProjects(parseJsonField(json, "projects"));
        cv.setCertifications(parseJsonField(json, "certifications"));
        cv.setAvatarPath(parseJsonField(json, "avatarPath"));
        String tmpl = parseJsonField(json, "templateName");
        cv.setTemplateName(tmpl.isEmpty() ? "modern" : tmpl);
        return cv;
    }

    // ===== Helpers =====

    private static String jsonStr(String s) {
        if (s == null || s.isEmpty()) return "\"\"";
        // Escape đặc biệt: \n, \r, \t, \", \\
        String escaped = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n")
            .replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }

    /**
     * Parse một field dạng "key": "value" từ JSON string đơn giản.
     * Hỗ trợ multiline value được encode dưới dạng \n.
     */
    private static String parseJsonField(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return "";
        int colon = json.indexOf(':', idx + pattern.length());
        if (colon < 0) return "";
        int q1 = json.indexOf('"', colon + 1);
        if (q1 < 0) return "";
        // Tìm dấu " đóng, bỏ qua \" escape
        int q2 = q1 + 1;
        while (q2 < json.length()) {
            char c = json.charAt(q2);
            if (c == '\\') { q2 += 2; continue; }
            if (c == '"') break;
            q2++;
        }
        if (q2 >= json.length()) return "";
        String raw = json.substring(q1 + 1, q2);
        // Unescape
        return raw
            .replace("\\n", "\n")
            .replace("\\t", "\t")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
    }

    /** Format text đẹp để hiện trong preview panel */
    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║            CURRICULUM VITAE           ║\n");
        sb.append("╚══════════════════════════════════════╝\n\n");
        if (personalInfo != null) {
            sb.append("👤 HỌ VÀ TÊN : ").append(safe(personalInfo.getFullName())).append("\n");
            sb.append("✉  EMAIL     : ").append(safe(personalInfo.getEmail())).append("\n");
            sb.append("📞 ĐIỆN THOẠI: ").append(safe(personalInfo.getPhone())).append("\n");
            sb.append("📍 ĐỊA CHỈ   : ").append(safe(personalInfo.getAddress())).append("\n\n");
            if (!safe(personalInfo.getSummary()).isEmpty()) {
                sb.append("─────────────────────────────────────────\n");
                sb.append("📝 TÓM TẮT\n");
                sb.append("─────────────────────────────────────────\n");
                sb.append(personalInfo.getSummary()).append("\n\n");
            }
        }
        appendSection(sb, "🛠  KỸ NĂNG", skills);
        appendSection(sb, "💼 KINH NGHIỆM", experience);
        appendSection(sb, "🎓 HỌC VẤN", education);
        appendSection(sb, "🚀 DỰ ÁN", projects);
        appendSection(sb, "🏆 CHỨNG CHỈ", certifications);
        return sb.toString();
    }

    private void appendSection(StringBuilder sb, String title, String content) {
        if (content == null || content.trim().isEmpty()) return;
        sb.append("─────────────────────────────────────────\n");
        sb.append(title).append("\n");
        sb.append("─────────────────────────────────────────\n");
        sb.append(content.trim()).append("\n\n");
    }

    private String safe(String s) { return s == null ? "" : s; }
}
