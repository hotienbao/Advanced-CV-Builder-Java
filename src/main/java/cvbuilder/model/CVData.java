package cvbuilder.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model chính chứa toàn bộ dữ liệu CV.
 * Dùng JSON (Gson) để lưu/load — không còn parse text brittle.
 */
public class CVData {

    // ── Thông tin cá nhân ──────────────────────────────────────────
    private String fullName    = "";
    private String jobTitle    = "";
    private String email       = "";
    private String phone       = "";
    private String address     = "";
    private String website     = "";
    private String linkedin    = "";
    private String summary     = "";
    private String avatarPath  = "";

    // ── Nội dung CV (mỗi mục là danh sách Entry) ──────────────────
    private List<Entry> experiences    = new ArrayList<>();
    private List<Entry> educations     = new ArrayList<>();
    private List<Entry> projects       = new ArrayList<>();
    private List<String> skills        = new ArrayList<>();
    private List<String> certifications = new ArrayList<>();
    private List<String> languages     = new ArrayList<>();

    // ── Lựa chọn template ─────────────────────────────────────────
    private String templateId = "modern-red";   // modern-red | classic-blue | minimal-dark

    // ── Inner class: Entry dùng cho kinh nghiệm / học vấn / dự án ─
    public static class Entry {
        public String title       = "";
        public String subtitle    = "";   // công ty / trường / vai trò
        public String period      = "";   // "2021 – 2024"
        public String description = "";

        public Entry() {}
        public Entry(String title, String subtitle, String period, String description) {
            this.title = title;
            this.subtitle = subtitle;
            this.period = period;
            this.description = description;
        }
    }

    // ── Getters / Setters ──────────────────────────────────────────
    public String getFullName()    { return fullName; }
    public void setFullName(String v)    { this.fullName = v; }

    public String getJobTitle()    { return jobTitle; }
    public void setJobTitle(String v)    { this.jobTitle = v; }

    public String getEmail()       { return email; }
    public void setEmail(String v)       { this.email = v; }

    public String getPhone()       { return phone; }
    public void setPhone(String v)       { this.phone = v; }

    public String getAddress()     { return address; }
    public void setAddress(String v)     { this.address = v; }

    public String getWebsite()     { return website; }
    public void setWebsite(String v)     { this.website = v; }

    public String getLinkedin()    { return linkedin; }
    public void setLinkedin(String v)    { this.linkedin = v; }

    public String getSummary()     { return summary; }
    public void setSummary(String v)     { this.summary = v; }

    public String getAvatarPath()  { return avatarPath; }
    public void setAvatarPath(String v)  { this.avatarPath = v; }

    public String getTemplateId()  { return templateId; }
    public void setTemplateId(String v)  { this.templateId = v; }

    public List<Entry>  getExperiences()    { return experiences; }
    public void setExperiences(List<Entry> v)    { this.experiences = v; }

    public List<Entry>  getEducations()     { return educations; }
    public void setEducations(List<Entry> v)     { this.educations = v; }

    public List<Entry>  getProjects()       { return projects; }
    public void setProjects(List<Entry> v)       { this.projects = v; }

    public List<String> getSkills()         { return skills; }
    public void setSkills(List<String> v)        { this.skills = v; }

    public List<String> getCertifications() { return certifications; }
    public void setCertifications(List<String> v){ this.certifications = v; }

    public List<String> getLanguages()      { return languages; }
    public void setLanguages(List<String> v)     { this.languages = v; }
}
