# CV Builder Pro 2.0

Ứng dụng xây dựng CV chuyên nghiệp viết bằng JavaFX + Maven, nâng cấp hoàn toàn từ phiên bản Swing cũ.

---

## Tính năng mới so với phiên bản cũ

| Tính năng | Cũ (Swing) | Mới (JavaFX) |
|---|---|---|
| Giao diện | JFrame + JTextArea | Dark theme hiện đại, CSS đầy đủ |
| Lưu file | .txt (parse brittle) | **JSON** (chuẩn, không bao giờ vỡ) |
| Template | 1 template đỏ | **3 template**: Modern Red, Classic Blue, Minimal Dark |
| Xuất file | HTML | **HTML + PDF + DOCX** |
| Preview | Mở browser riêng | **Live preview trong app** (WebView) |
| Auto-save | Không | **Tự động mỗi 60 giây** |
| Validate | Không | **Kiểm tra email, phone, tên** |
| Ảnh avatar | Hardcode path | **Chọn file chuẩn, hiển thị preview** |
| Nhập liệu | TextArea dài | **Section tabs gọn gàng + Entry cards** |
| Di chuyển mục | Không | **Lên/Xuống, Xoá từng entry** |

---

## Yêu cầu hệ thống

- **Java 21+** (OpenJDK hoặc Oracle JDK)
- **Maven 3.8+**
- OS: Windows / macOS / Linux

### Kiểm tra Java:
```bash
java -version
# Cần: openjdk version "21..." hoặc cao hơn
```

### Cài Maven nếu chưa có:
- Windows: https://maven.apache.org/download.cgi → giải nén, thêm vào PATH
- macOS: `brew install maven`
- Ubuntu/Debian: `sudo apt install maven`

---

## Cài đặt và chạy

### 1. Clone / Giải nén dự án

```
cvbuilder/
├── pom.xml
├── sample-cv.json          ← File CV mẫu để test
└── src/
    └── main/
        ├── java/cvbuilder/
        │   ├── model/CVData.java
        │   ├── template/TemplateEngine.java
        │   ├── ui/
        │   │   ├── CVBuilderApp.java
        │   │   ├── MainView.java
        │   │   ├── EntryListPanel.java
        │   │   └── TagListPanel.java
        │   └── util/
        │       ├── ExportUtils.java
        │       ├── JsonUtils.java
        │       └── Validator.java
        └── resources/cvbuilder/css/app.css
```

### 2. Chạy với Maven (khuyến nghị)

```bash
cd cvbuilder
mvn javafx:run
```

Lần đầu chạy Maven sẽ tải các thư viện (~200MB). Từ lần 2 trở đi sẽ rất nhanh.

### 3. Build thành JAR có thể chạy độc lập

```bash
mvn package -q
java -jar target/cvbuilder-2.0.0.jar
```

---

## Hướng dẫn sử dụng

### Điền thông tin CV

1. **Sidebar trái** → chọn section (Thông tin cá nhân / Kinh nghiệm / ...)
2. Điền form tương ứng ở giữa
3. Preview tự động cập nhật sau mỗi lần gõ

### Kỹ năng - định dạng đặc biệt

Mỗi dòng 1 kỹ năng. Có thể thêm `|số` để hiển thị thanh tiến độ:

```
Java|90
Spring Boot|85
React|75
Docker
```

Kỹ năng không có `|` sẽ hiển thị thanh 80%.

### Ngôn ngữ - định dạng

```
Tiếng Việt|Bản ngữ
Tiếng Anh|B2 – TOEIC 850
Tiếng Nhật|N3
```

### Kinh nghiệm / Học vấn / Dự án

- Nhấn **"+ Thêm mục"** để thêm entry
- Mô tả chi tiết: mỗi gạch đầu dòng bắt đầu bằng `-`
- Nhấn `↑` `↓` để sắp xếp thứ tự
- Nhấn `✕` để xoá

### Xuất file

| Nút | Định dạng | Dùng cho |
|-----|-----------|---------|
| 🌐 HTML | .html | Gửi link, đăng web |
| 📄 PDF | .pdf | In ấn, nộp HR |
| 📝 DOCX | .docx | Chỉnh sửa thêm trong Word |

### Chọn template

Dropdown **"Template"** trên toolbar:
- **Modern Red** — Sidebar đỏ, 2 cột, style hiện đại
- **Classic Blue** — Header xanh dương, 2 cột, chuyên nghiệp
- **Minimal Dark** — Nền tối, 1 cột, style developer

---

## Lưu ý kỹ thuật

### PDF export
Dùng thư viện **OpenHTMLToPDF** — convert HTML/CSS sang PDF. Hỗ trợ tiếng Việt đầy đủ.

Nếu PDF lỗi font: thêm font embed vào HTML template trong `TemplateEngine.java`:
```java
html.append("@import url('...font-url...');");
```

### Auto-save
File auto-save lưu tại:
- Windows: `%TEMP%\cvbuilder_autosave.json`
- Linux/Mac: `/tmp/cvbuilder_autosave.json`

Khi mở app, nếu có file này sẽ hỏi khôi phục.

---

## Troubleshooting

**Lỗi: "JavaFX runtime components are missing"**
→ Dùng `mvn javafx:run` thay vì `java -jar`

**Lỗi font tiếng Việt trong PDF**
→ Cài font DejaVu hoặc Noto vào hệ thống

**Preview không hiện**
→ Nhấn nút **"👁 Preview"** để force refresh
