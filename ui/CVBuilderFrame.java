package cvbuilder.ui;

import cvbuilder.model.CVData;
import cvbuilder.model.PersonalInfo;
import cvbuilder.util.FileUtils;
import cvbuilder.util.HtmlUtils;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * CVBuilder – Giao diện chính nâng cấp toàn diện.
 *
 * Thay đổi so với phiên bản cũ:
 *   [G1] Xoá hardcode path ảnh, validate email & phone trước khi generate
 *   [G1] Dùng FileUtils cho mọi thao tác file
 *   [G2] Lưu/mở định dạng JSON (.cvjson) — parse chính xác, không brittle
 *   [G2] Auto-save nháp mỗi 60 giây vào thư mục temp
 *   [G2] Chọn 3 template HTML (Modern / Classic / Minimal)
 *   [G2] Live preview HTML trong JEditorPane ngay trong app
 *   [G3] Sidebar navigation với CardLayout — không cuộn form dài
 *   [G3] Status bar hiển thị trạng thái + lần auto-save cuối
 *   [G3] FlatLaf-ready: áp theme hiện đại nếu thư viện có mặt trên classpath
 */
public class CVBuilderFrame extends JFrame {

    // ── Sidebar navigation ──────────────────────────────────────────────────
    private static final String[] NAV_ITEMS = {
        "👤  Cá nhân", "🛠  Kỹ năng", "💼  Kinh nghiệm",
        "🎓  Học vấn", "🚀  Dự án", "🏆  Chứng chỉ"
    };
    private JList<String> navList;
    private CardLayout cardLayout;
    private JPanel cardPanel;

    // ── Trường nhập liệu ────────────────────────────────────────────────────
    private JTextField txtFullName, txtEmail, txtPhone, txtAddress, txtAvatarPath;
    private JTextArea  txtSummary, txtSkills, txtExperience, txtEducation, txtProjects, txtCertifications;

    // ── Template chọn ───────────────────────────────────────────────────────
    private JComboBox<String> cmbTemplate;
    private static final String[] TEMPLATE_LABELS  = {"🔴 Modern (Đỏ)", "🔵 Classic (Navy)", "⚪ Minimal (Tech)"};
    private static final String[] TEMPLATE_KEYS    = {"modern", "classic", "minimal"};

    // ── Preview ─────────────────────────────────────────────────────────────
    private JEditorPane editorPreview;   // live HTML preview
    private JTextArea   txtTextPreview;  // text preview (tab 2)
    private JTabbedPane tabPreview;

    // ── Status bar ──────────────────────────────────────────────────────────
    private JLabel lblStatus;

    // ── Auto-save timer ─────────────────────────────────────────────────────
    private Timer autoSaveTimer;
    private boolean dirty = false; // có thay đổi chưa lưu

    // ════════════════════════════════════════════════════════════════════════
    public CVBuilderFrame() {
        super("CVBuilder Pro");
        applyTheme();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setIconImage(buildAppIcon());

        setLayout(new BorderLayout(0, 0));
        add(buildToolbar(),  BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
        add(buildStatusBar(),BorderLayout.SOUTH);

        setupAutoSave();
        restoreAutoSave();
        registerDirtyListeners();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI BUILDING
    // ════════════════════════════════════════════════════════════════════════

    /** Toolbar trên cùng */
    private JToolBar buildToolbar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        tb.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        tb.add(toolBtn("💾 Lưu JSON",    "Lưu file .cvjson",        this::onSave));
        tb.add(toolBtn("📂 Mở JSON",     "Mở file .cvjson",         this::onOpen));
        tb.addSeparator();
        tb.add(toolBtn("✨ Tạo CV",      "Tạo & xem trước CV",      this::onGenerate));
        tb.add(toolBtn("🌐 Xuất HTML",   "Xuất ra file HTML",        this::onExportHtml));
        tb.add(toolBtn("👁 Preview",     "Mở preview trong trình duyệt", this::onPreviewBrowser));
        tb.addSeparator();
        tb.add(toolBtn("🗑 Xoá form",    "Xoá toàn bộ form",        this::onClear));
        tb.addSeparator(new Dimension(16, 0));

        tb.add(new JLabel("Template: "));
        cmbTemplate = new JComboBox<>(TEMPLATE_LABELS);
        cmbTemplate.setMaximumSize(new Dimension(180, 32));
        cmbTemplate.setToolTipText("Chọn mẫu giao diện CV");
        cmbTemplate.addActionListener(e -> onTemplateChanged());
        tb.add(cmbTemplate);

        tb.addSeparator(new Dimension(16, 0));
        tb.add(toolBtn("📷 Chọn ảnh",   "Chọn ảnh đại diện",       this::onChooseAvatar));

        return tb;
    }

    /** Vùng trung tâm: sidebar nav | form cards | preview */
    private JSplitPane buildCenter() {
        // --- Left: sidebar + form ---
        JSplitPane leftSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildNavSidebar(), buildFormArea());
        leftSplit.setDividerLocation(160);
        leftSplit.setDividerSize(4);

        // --- Right: preview tabs ---
        JPanel previewWrap = buildPreviewPanel();

        // --- Main split ---
        JSplitPane main = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSplit, previewWrap);
        main.setDividerLocation(520);
        main.setResizeWeight(0.45);
        main.setDividerSize(5);
        return main;
    }

    /** Sidebar danh mục */
    private JPanel buildNavSidebar() {
        navList = new JList<>(NAV_ITEMS);
        navList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        navList.setSelectedIndex(0);
        navList.setFixedCellHeight(48);
        navList.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        navList.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        navList.setCellRenderer(new NavCellRenderer());
        navList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cardLayout.show(cardPanel, String.valueOf(navList.getSelectedIndex()));
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(navList,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);

        JLabel title = new JLabel("  Mục CV");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        title.setForeground(new Color(120, 120, 120));
        title.setBorder(BorderFactory.createEmptyBorder(10, 8, 6, 0));
        panel.add(title, BorderLayout.NORTH);
        return panel;
    }

    /** Vùng form dùng CardLayout */
    private JPanel buildFormArea() {
        // Khởi tạo các field
        txtFullName  = field();
        txtEmail     = field();
        txtPhone     = field();
        txtAddress   = field();
        txtAvatarPath = field();
        txtSummary       = area(6);
        txtSkills        = area(10);
        txtExperience    = area(14);
        txtEducation     = area(10);
        txtProjects      = area(12);
        txtCertifications= area(8);

        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);

        // Card 0: Cá nhân
        JPanel cardPersonal = formCard();
        cardPersonal.add(formRow("Họ và tên *", txtFullName));
        cardPersonal.add(formRow("Email *",      txtEmail));
        cardPersonal.add(formRow("Điện thoại *", txtPhone));
        cardPersonal.add(formRow("Địa chỉ",      txtAddress));
        cardPersonal.add(formRow("Đường dẫn ảnh", txtAvatarPath));
        cardPersonal.add(formAreaRow("Tóm tắt bản thân", txtSummary));
        cardPersonal.add(Box.createVerticalGlue());

        // Card 1–5: các section còn lại
        cardPanel.add(scrollCard(cardPersonal), "0");
        cardPanel.add(scrollCard(areaCard("Kỹ năng",
            "Mỗi dòng = 1 kỹ năng. Ví dụ:\nJava (Spring Boot)\nSQL / MySQL\nGit, Docker",
            txtSkills)), "1");
        cardPanel.add(scrollCard(areaCard("Kinh nghiệm làm việc",
            "Phân cách bằng dòng trống giữa các vị trí.\nDòng 1: Tên vị trí\nDòng 2: @Công ty | Thời gian\nCác dòng sau: Mô tả công việc\n\nVí dụ:\nBackend Developer\n@FPT Software | 2022 – 2024\nPhát triển API RESTful với Spring Boot\nTối ưu truy vấn SQL, giảm 40% thời gian tải",
            txtExperience)), "2");
        cardPanel.add(scrollCard(areaCard("Học vấn",
            "Dòng 1: Tên trường / Bằng cấp\nDòng 2: @Chuyên ngành | Năm tốt nghiệp\n\nVí dụ:\nĐại học Bách Khoa TP.HCM\n@Công nghệ thông tin | 2022\nTốt nghiệp loại Giỏi, GPA 3.6/4.0",
            txtEducation)), "3");
        cardPanel.add(scrollCard(areaCard("Dự án",
            "Dòng 1: Tên dự án\nDòng 2: @Vai trò | Thời gian\nCác dòng sau: Mô tả, công nghệ, kết quả\n\nVí dụ:\nHệ thống quản lý nhân sự\n@Lead Backend | 2023\nXây dựng REST API cho 500+ người dùng\nSpring Boot, PostgreSQL, Docker",
            txtProjects)), "4");
        cardPanel.add(scrollCard(areaCard("Chứng chỉ & Giải thưởng",
            "Mỗi dòng = 1 chứng chỉ / giải thưởng.\n\nVí dụ:\nAWS Certified Solutions Architect\nOracle Java SE 11 Developer\nToeic 850",
            txtCertifications)), "5");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(cardPanel, BorderLayout.CENTER);
        return wrapper;
    }

    /** Panel preview bên phải */
    private JPanel buildPreviewPanel() {
        // HTML preview
        editorPreview = new JEditorPane("text/html", "<i>Nhấn ✨ Tạo CV để xem trước</i>");
        editorPreview.setEditable(false);

        // Text preview
        txtTextPreview = new JTextArea();
        txtTextPreview.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtTextPreview.setEditable(false);
        txtTextPreview.setLineWrap(true);
        txtTextPreview.setWrapStyleWord(true);

        tabPreview = new JTabbedPane(JTabbedPane.TOP);
        tabPreview.addTab("🌐 Xem trước HTML", new JScrollPane(editorPreview));
        tabPreview.addTab("📄 Xem trước text", new JScrollPane(txtTextPreview));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(220, 220, 220)));
        panel.add(tabPreview, BorderLayout.CENTER);
        return panel;
    }

    /** Status bar dưới cùng */
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        lblStatus = new JLabel("Sẵn sàng. Chưa có thay đổi.");
        lblStatus.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        lblStatus.setForeground(new Color(120, 120, 120));
        bar.add(lblStatus, BorderLayout.WEST);
        JLabel hint = new JLabel("Tip: Phân cách entries bằng dòng trống | Dòng 2 bắt đầu @ = sub-title");
        hint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        hint.setForeground(new Color(160, 160, 160));
        bar.add(hint, BorderLayout.EAST);
        return bar;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  FORM HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private JPanel formCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        return p;
    }

    private JScrollPane scrollCard(JPanel card) {
        JScrollPane sp = new JScrollPane(card,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Card đơn giản chỉ có 1 JTextArea lớn + gợi ý */
    private JPanel areaCard(String title, String hint, JTextArea area) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));

        JTextArea hintArea = new JTextArea(hint);
        hintArea.setEditable(false);
        hintArea.setOpaque(false);
        hintArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        hintArea.setForeground(new Color(140, 140, 140));
        hintArea.setLineWrap(true);
        hintArea.setWrapStyleWord(true);
        hintArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JScrollPane areaScroll = new JScrollPane(area,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        areaScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(lbl, BorderLayout.NORTH);
        top.add(hintArea, BorderLayout.CENTER);

        p.add(top, BorderLayout.NORTH);
        p.add(areaScroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel formRow(String label, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(130, 24));
        lbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return row;
    }

    private JPanel formAreaRow(String label, JTextArea area) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(130, 24));
        lbl.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        lbl.setVerticalAlignment(SwingConstants.TOP);
        JScrollPane sp = new JScrollPane(area,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        row.add(lbl, BorderLayout.WEST);
        row.add(sp, BorderLayout.CENTER);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return row;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        return f;
    }

    private JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 0);
        a.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    private JButton toolBtn(String text, String tooltip, ActionListener listener) {
        JButton b = new JButton(text);
        b.setToolTipText(tooltip);
        b.setFocusable(false);
        b.addActionListener(listener);
        return b;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  EVENT HANDLERS
    // ════════════════════════════════════════════════════════════════════════

    private void onChooseAvatar(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn ảnh đại diện");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Ảnh (JPG, PNG, GIF, WEBP)", "jpg", "jpeg", "png", "gif", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtAvatarPath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
        // Không hardcode path mặc định — để trống là dùng avatar SVG built-in
    }

    private void onTemplateChanged() {
        // Nếu đã có nội dung preview, cập nhật ngay
        if (!txtTextPreview.getText().isEmpty()) {
            refreshHtmlPreview(collectCVData());
        }
    }

    private void onGenerate(ActionEvent e) {
        if (!validateForm()) return;
        CVData cv = collectCVData();
        txtTextPreview.setText(cv.toFormattedString());
        txtTextPreview.setCaretPosition(0);
        refreshHtmlPreview(cv);
        tabPreview.setSelectedIndex(0); // hiện HTML preview
        setStatus("✅ CV đã tạo thành công – Template: " + TEMPLATE_LABELS[cmbTemplate.getSelectedIndex()]);
    }

    private void onSave(ActionEvent e) {
        CVData cv = collectCVData();
        FileUtils.saveCvJson(cv, this);
        FileUtils.deleteAutoSave();
        dirty = false;
        setStatus("💾 Đã lưu file .cvjson");
    }

    private void onOpen(ActionEvent e) {
        CVData cv = FileUtils.openCvJson(this);
        if (cv == null) return;
        populateForm(cv);
        // Cũng cập nhật template combobox
        String tmpl = cv.getTemplateName();
        for (int i = 0; i < TEMPLATE_KEYS.length; i++) {
            if (TEMPLATE_KEYS[i].equals(tmpl)) { cmbTemplate.setSelectedIndex(i); break; }
        }
        dirty = false;
        setStatus("📂 Đã mở file CV");
    }

    private void onClear(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xoá toàn bộ thông tin đã nhập?", "Xác nhận",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        clearForm();
        txtTextPreview.setText("");
        editorPreview.setText("<i>Form đã được xoá.</i>");
        FileUtils.deleteAutoSave();
        dirty = false;
        setStatus("🗑 Đã xoá form");
    }

    private void onExportHtml(ActionEvent e) {
        if (!validateForm()) return;
        HtmlUtils.exportHtmlAndOpen(collectCVData(), this);
        setStatus("🌐 Đã xuất HTML");
    }

    private void onPreviewBrowser(ActionEvent e) {
        CVData cv = collectCVData();
        HtmlUtils.previewHtml(cv);
        setStatus("👁 Đang mở preview trong trình duyệt...");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  VALIDATION
    // ════════════════════════════════════════════════════════════════════════

    private boolean validateForm() {
        String name  = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        StringBuilder errors = new StringBuilder();
        if (name.isEmpty())
            errors.append("• Họ và tên không được để trống\n");
        if (!email.isEmpty() && !FileUtils.isValidEmail(email))
            errors.append("• Email không đúng định dạng (vd: abc@gmail.com)\n");
        if (!phone.isEmpty() && !FileUtils.isValidPhone(phone))
            errors.append("• Số điện thoại không hợp lệ (vd: 0901234567)\n");

        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                errors.toString(), "Thông tin chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
            navList.setSelectedIndex(0); // chuyển về tab Cá nhân
            return false;
        }
        return true;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DATA COLLECTION & POPULATION
    // ════════════════════════════════════════════════════════════════════════

    private CVData collectCVData() {
        PersonalInfo pi = new PersonalInfo(
            safe(txtFullName.getText()),
            safe(txtEmail.getText()),
            safe(txtPhone.getText()),
            safe(txtAddress.getText()),
            safe(txtSummary.getText())
        );
        CVData cv = new CVData();
        cv.setPersonalInfo(pi);
        cv.setSkills(safe(txtSkills.getText()));
        cv.setExperience(safe(txtExperience.getText()));
        cv.setEducation(safe(txtEducation.getText()));
        cv.setProjects(safe(txtProjects.getText()));
        cv.setCertifications(safe(txtCertifications.getText()));
        cv.setAvatarPath(safe(txtAvatarPath.getText()));
        cv.setTemplateName(TEMPLATE_KEYS[Math.max(0, cmbTemplate.getSelectedIndex())]);
        return cv;
    }

    private void populateForm(CVData cv) {
        PersonalInfo p = cv.getPersonalInfo();
        if (p != null) {
            txtFullName.setText(safe(p.getFullName()));
            txtEmail.setText(safe(p.getEmail()));
            txtPhone.setText(safe(p.getPhone()));
            txtAddress.setText(safe(p.getAddress()));
            txtSummary.setText(safe(p.getSummary()));
        }
        txtSkills.setText(safe(cv.getSkills()));
        txtExperience.setText(safe(cv.getExperience()));
        txtEducation.setText(safe(cv.getEducation()));
        txtProjects.setText(safe(cv.getProjects()));
        txtCertifications.setText(safe(cv.getCertifications()));
        txtAvatarPath.setText(safe(cv.getAvatarPath()));
    }

    private void clearForm() {
        txtFullName.setText(""); txtEmail.setText(""); txtPhone.setText("");
        txtAddress.setText(""); txtAvatarPath.setText(""); txtSummary.setText("");
        txtSkills.setText(""); txtExperience.setText(""); txtEducation.setText("");
        txtProjects.setText(""); txtProjects.setText(""); txtCertifications.setText("");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  AUTO-SAVE
    // ════════════════════════════════════════════════════════════════════════

    private void setupAutoSave() {
        autoSaveTimer = new Timer(60_000, e -> {
            if (dirty) {
                FileUtils.autoSave(collectCVData());
                setStatus("💡 Tự động lưu nháp lúc " + new java.util.Date().toString().substring(11, 19));
            }
        });
        autoSaveTimer.start();
    }

    private void restoreAutoSave() {
        CVData draft = FileUtils.loadAutoSave();
        if (draft == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
            "Tìm thấy bản nháp tự động. Khôi phục dữ liệu?",
            "Khôi phục nháp", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            populateForm(draft);
            String tmpl = draft.getTemplateName();
            for (int i = 0; i < TEMPLATE_KEYS.length; i++) {
                if (TEMPLATE_KEYS[i].equals(tmpl)) { cmbTemplate.setSelectedIndex(i); break; }
            }
            setStatus("♻ Đã khôi phục bản nháp tự động");
        }
    }

    private void registerDirtyListeners() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { dirty = true; }
            public void removeUpdate(DocumentEvent e)  { dirty = true; }
            public void changedUpdate(DocumentEvent e) { dirty = true; }
        };
        for (JTextField f : new JTextField[]{ txtFullName, txtEmail, txtPhone, txtAddress, txtAvatarPath })
            f.getDocument().addDocumentListener(dl);
        for (JTextArea a : new JTextArea[]{ txtSummary, txtSkills, txtExperience, txtEducation, txtProjects, txtCertifications })
            a.getDocument().addDocumentListener(dl);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PREVIEW
    // ════════════════════════════════════════════════════════════════════════

    private void refreshHtmlPreview(CVData cv) {
        String html = HtmlUtils.buildHtml(cv);
        // JEditorPane hỗ trợ HTML cơ bản — đủ để xem layout
        editorPreview.setContentType("text/html");
        editorPreview.setText(html);
        editorPreview.setCaretPosition(0);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MISC HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private void setStatus(String msg) {
        lblStatus.setText(msg);
    }

    private static String safe(String s) { return (s == null) ? "" : s.trim(); }

    /** Thử áp FlatLaf theme nếu có trên classpath, không thì dùng Nimbus */
    private static void applyTheme() {
        // Thử FlatDarkLaf hoặc FlatLightLaf (FlatLaf library)
        String[] flatThemes = {
            "com.formdev.flatlaf.FlatLightLaf",
            "com.formdev.flatlaf.themes.FlatMacLightLaf",
        };
        for (String cls : flatThemes) {
            try {
                UIManager.setLookAndFeel(cls);
                return;
            } catch (Exception ignored) {}
        }
        // Fallback: Nimbus
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {}
    }

    /** Icon app nhỏ (vẽ bằng code, không cần file ảnh) */
    private Image buildAppIcon() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(32, 32,
            java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(192, 57, 43));
        g.fillRoundRect(0, 0, 32, 32, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("CV", 5, 22);
        g.dispose();
        return img;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  INNER: Custom cell renderer cho sidebar
    // ════════════════════════════════════════════════════════════════════════

    private static class NavCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JLabel lbl = (JLabel) super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            lbl.setFont(new Font(Font.SANS_SERIF, isSelected ? Font.BOLD : Font.PLAIN, 14));
            if (isSelected) {
                lbl.setBackground(new Color(192, 57, 43));
                lbl.setForeground(Color.WHITE);
            } else {
                lbl.setBackground(list.getBackground());
                lbl.setForeground(list.getForeground());
            }
            return lbl;
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CVBuilderFrame().setVisible(true));
    }
}
