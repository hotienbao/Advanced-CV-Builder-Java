package cvbuilder.ui;

import cvbuilder.model.CVData;
import cvbuilder.template.TemplateEngine;
import cvbuilder.util.ExportUtils;
import cvbuilder.util.JsonUtils;
import cvbuilder.util.Validator;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.*;
import javafx.util.Duration;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;

public class MainView {

    private final Stage stage;
    private CVData cv = new CVData();
    private File currentFile = null;
    private boolean dirty = false;

    private BorderPane root;
    private WebView preview;
    private StackPane formArea;
    private ToggleGroup navGroup = new ToggleGroup();

    private final String[] NAV_ITEMS = {
        "Thong tin ca nhan", "Kinh nghiem", "Hoc van",
        "Du an", "Ky nang", "Chung chi", "Ngon ngu"
    };

    private TextField fFullName, fJobTitle, fEmail, fPhone, fAddress, fWebsite, fLinkedin;
    private TextArea fSummary;
    private TextField fAvatar;
    private ImageView avatarPreview;

    private EntryListPanel expPanel, eduPanel, projPanel;
    private TagListPanel skillPanel, certPanel, langPanel;

    private ComboBox<String> templateCombo;
    private Label statusLabel;
    private Timeline autoSaveTimer;
    private Timeline previewDebounce;

    public MainView(Stage stage) {
        this.stage = stage;
        buildUI();
        setupAutoSave();
        checkAutoSaveRestore();
    }

    public Node getRoot() { return root; }
    public BorderPane getRootPane() { return root; }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("root-pane");
        root.setTop(buildToolbar());
        root.setLeft(buildNavSidebar());
        root.setCenter(buildCenter());
        root.setBottom(buildStatusBar());
    }

    private Node buildToolbar() {
        ToolBar bar = new ToolBar();
        bar.getStyleClass().add("main-toolbar");

        Button btnNew  = toolBtn("+ Moi",    "btn-toolbar");
        Button btnOpen = toolBtn("Mo file",  "btn-toolbar");
        Button btnSave = toolBtn("Luu",      "btn-toolbar");
        Separator sep1 = new Separator(Orientation.VERTICAL);
        Button btnHtml = toolBtn("HTML",     "btn-export");
        Button btnPdf  = toolBtn("PDF",      "btn-export");
        Button btnDocx = toolBtn("DOCX",     "btn-export");
        Button btnPrev = toolBtn("Preview",  "btn-preview");
        Separator sep2 = new Separator(Orientation.VERTICAL);

        Label lblTmpl = new Label("Template:");
        lblTmpl.getStyleClass().add("toolbar-label");

        templateCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Elegant Blue", "Modern Slate", "Classic White"));
        templateCombo.setValue("Elegant Blue");
        templateCombo.getStyleClass().add("template-combo");
        templateCombo.setOnAction(e -> { syncTemplateId(); refreshPreview(); });

        bar.getItems().addAll(btnNew, btnOpen, btnSave, sep1,
                btnHtml, btnPdf, btnDocx, btnPrev, sep2, lblTmpl, templateCombo);

        btnNew.setOnAction(e  -> onNew());
        btnOpen.setOnAction(e -> onOpen());
        btnSave.setOnAction(e -> onSave());
        btnHtml.setOnAction(e -> onExport("html"));
        btnPdf.setOnAction(e  -> onExport("pdf"));
        btnDocx.setOnAction(e -> onExport("docx"));
        btnPrev.setOnAction(e -> onPreview());
        return bar;
    }

    private Node buildNavSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("nav-sidebar");
        sidebar.setPrefWidth(190);
        sidebar.setPadding(new Insets(20, 10, 20, 10));

        Label title = new Label("CV Builder Pro");
        title.getStyleClass().add("sidebar-title");
        VBox.setMargin(title, new Insets(0, 0, 16, 8));
        sidebar.getChildren().add(title);

        for (int i = 0; i < NAV_ITEMS.length; i++) {
            ToggleButton btn = new ToggleButton(NAV_ITEMS[i]);
            btn.setToggleGroup(navGroup);
            btn.getStyleClass().add("nav-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            final int idx = i;
            btn.setOnAction(e -> showSection(idx));
            sidebar.getChildren().add(btn);
            if (i == 0) btn.setSelected(true);
        }
        return sidebar;
    }

    private Node buildCenter() {
        formArea = new StackPane();
        formArea.getStyleClass().add("form-area");

        buildAllSections();

        ScrollPane formScroll = new ScrollPane(formArea);
        formScroll.setFitToWidth(true);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.getStyleClass().add("form-scroll");
        formScroll.setPrefWidth(500);

        preview = new WebView();
        preview.setMinWidth(400);
        preview.getEngine().loadContent(
            "<html><body style='background:#1a1a1a;color:#666;font-family:sans-serif;"
            + "display:flex;align-items:center;justify-content:center;height:100vh;margin:0'>"
            + "<p>Nhan Preview hoac sua du lieu de xem CV</p></body></html>");

        VBox previewBox = new VBox();
        previewBox.getStyleClass().add("preview-box");
        Label previewLabel = new Label("  Xem truoc CV");
        previewLabel.getStyleClass().add("preview-header");
        VBox.setVgrow(preview, Priority.ALWAYS);
        previewBox.getChildren().addAll(previewLabel, preview);

        SplitPane split = new SplitPane(formScroll, previewBox);
        split.setDividerPositions(0.45);
        SplitPane.setResizableWithParent(formScroll, false);
        return split;
    }

    private Node buildStatusBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("status-bar");
        bar.setPadding(new Insets(4, 16, 4, 16));
        statusLabel = new Label("San sang");
        statusLabel.getStyleClass().add("status-label");
        bar.getChildren().add(statusLabel);
        return bar;
    }

    private void buildAllSections() {
        formArea.getChildren().add(buildPersonalInfoPane());

        expPanel = new EntryListPanel("Kinh nghiem lam viec",
                "Ten cong ty / Du an", "Vi tri / Vai tro", this::onFormChanged);
        formArea.getChildren().add(expPanel.getRoot());

        eduPanel = new EntryListPanel("Hoc van",
                "Ten truong", "Nganh hoc / Bang cap", this::onFormChanged);
        formArea.getChildren().add(eduPanel.getRoot());

        projPanel = new EntryListPanel("Du an noi bat",
                "Ten du an", "Vai tro / Cong nghe", this::onFormChanged);
        formArea.getChildren().add(projPanel.getRoot());

        skillPanel = new TagListPanel("Ky nang",
                "Moi dong 1 ky nang. Dinh dang: TenKyNang|PhanTram (vd: Java|90)",
                this::onFormChanged);
        formArea.getChildren().add(skillPanel.getRoot());

        certPanel = new TagListPanel("Chung chi & Giai thuong",
                "Moi dong 1 chung chi. Vi du: AWS Certified Developer 2024",
                this::onFormChanged);
        formArea.getChildren().add(certPanel.getRoot());

        langPanel = new TagListPanel("Ngon ngu",
                "Moi dong 1 ngon ngu. Vi du: Tieng Anh|B2",
                this::onFormChanged);
        formArea.getChildren().add(langPanel.getRoot());

        showSection(0);
    }

    private Node buildPersonalInfoPane() {
        VBox pane = new VBox(14);
        pane.getStyleClass().add("section-pane");
        pane.setPadding(new Insets(24, 28, 24, 28));
        pane.getChildren().add(sectionHeader("Thong tin ca nhan"));

        avatarPreview = new ImageView();
        avatarPreview.setFitWidth(80);
        avatarPreview.setFitHeight(80);
        avatarPreview.setPreserveRatio(true);

        fAvatar = field("Duong dan anh dai dien...");
        fAvatar.setEditable(false);

        Button btnChoose = new Button("Chon anh");
        btnChoose.getStyleClass().add("btn-secondary");
        btnChoose.setOnAction(e -> onChooseAvatar());

        Button btnClear = new Button("X");
        btnClear.getStyleClass().add("btn-icon");
        btnClear.setOnAction(e -> {
            fAvatar.setText("");
            avatarPreview.setImage(null);
            onFormChanged();
        });

        VBox avatarRight = new VBox(8, fAvatar, new HBox(8, btnChoose, btnClear));
        HBox.setHgrow(avatarRight, Priority.ALWAYS);
        HBox avatarRow = new HBox(16, avatarPreview, avatarRight);
        avatarRow.setAlignment(Pos.CENTER_LEFT);

        pane.getChildren().addAll(label("Anh dai dien"), avatarRow);

        fFullName = field("Ho va ten *");
        fJobTitle = field("Chuc danh (vd: Software Engineer)");
        fEmail    = field("Email *");
        fPhone    = field("So dien thoai");
        fAddress  = field("Dia chi");
        fWebsite  = field("Website / Portfolio");
        fLinkedin = field("LinkedIn");
        fSummary  = area("Viet vai dong gioi thieu ban than...", 5);

        for (TextField tf : List.of(fFullName, fJobTitle, fEmail, fPhone, fAddress, fWebsite, fLinkedin))
            tf.textProperty().addListener((o, ov, nv) -> { dirty = true; schedulePreviewRefresh(); });
        fSummary.textProperty().addListener((o, ov, nv) -> { dirty = true; schedulePreviewRefresh(); });

        pane.getChildren().addAll(
            formRow("Ho va ten *", fFullName, "Chuc danh", fJobTitle),
            formRow("Email *",     fEmail,    "Dien thoai", fPhone),
            formRow("Dia chi",     fAddress,  "Website",    fWebsite),
            formRow("LinkedIn",    fLinkedin, null,         null),
            label("Tom tat ban than"),
            fSummary
        );
        return pane;
    }

    private void showSection(int idx) {
        for (int i = 0; i < formArea.getChildren().size(); i++)
            formArea.getChildren().get(i).setVisible(i == idx);
        var buttons = navGroup.getToggles();
        if (idx < buttons.size())
            buttons.get(idx).setSelected(true);
    }

    private void schedulePreviewRefresh() {
        if (previewDebounce != null) previewDebounce.stop();
        previewDebounce = new Timeline(new KeyFrame(Duration.millis(600), e -> refreshPreview()));
        previewDebounce.play();
    }

    private void onFormChanged() {
        dirty = true;
        schedulePreviewRefresh();
    }

    private void refreshPreview() {
        collectCVData();
        String html = TemplateEngine.build(cv);
        preview.getEngine().loadContent(html, "text/html");
    }

    private void onChooseAvatar() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Chon anh dai dien");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Anh", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.webp"));
        File f = fc.showOpenDialog(stage);
        if (f != null) {
            fAvatar.setText(f.getAbsolutePath());
            try {
                Image img = new Image(new FileInputStream(f), 80, 80, true, true);
                avatarPreview.setImage(img);
            } catch (Exception ignored) {}
            onFormChanged();
        }
    }

    private void onNew() {
        if (dirty && !confirmDiscard()) return;
        cv = new CVData();
        currentFile = null;
        dirty = false;
        clearForm();
        status("CV moi da duoc tao.");
    }

    private void onOpen() {
        if (dirty && !confirmDiscard()) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Mo CV (.json)");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CV JSON", "*.json"));
        File f = fc.showOpenDialog(stage);
        if (f != null) {
            try {
                cv = JsonUtils.load(f);
                currentFile = f;
                dirty = false;
                populateForm();
                refreshPreview();
                status("Da mo: " + f.getName());
            } catch (Exception ex) {
                showError("Khong the mo file: " + ex.getMessage());
            }
        }
    }

    private void onSave() {
        if (currentFile == null) {
            FileChooser fc = new FileChooser();
            fc.setTitle("Luu CV");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CV JSON", "*.json"));
            fc.setInitialFileName("my-cv.json");
            File f = fc.showSaveDialog(stage);
            if (f == null) return;
            if (!f.getName().endsWith(".json")) f = new File(f.getAbsolutePath() + ".json");
            currentFile = f;
        }
        try {
            collectCVData();
            JsonUtils.save(cv, currentFile);
            dirty = false;
            stage.setTitle("CV Builder Pro - " + currentFile.getName());
            status("Da luu: " + currentFile.getName());
        } catch (Exception ex) {
            showError("Loi luu file: " + ex.getMessage());
        }
    }

    private void onExport(String format) {
        collectCVData();
        Validator.ValidationResult result = Validator.validate(cv);
        if (!result.valid()) {
            showError("Vui long kiem tra lai:\n" + String.join("\n", result.errors()));
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Xuat CV ra " + format.toUpperCase());
        String ext = "." + format;
        String desc;
        if ("html".equals(format))      desc = "HTML File";
        else if ("pdf".equals(format))  desc = "PDF Document";
        else if ("docx".equals(format)) desc = "Word Document";
        else                            desc = format.toUpperCase();

        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, "*" + ext));
        fc.setInitialFileName("cv" + ext);

        File f = fc.showSaveDialog(stage);
        if (f == null) return;
        if (!f.getName().endsWith(ext)) f = new File(f.getAbsolutePath() + ext);

        final File outFile = f;
        status("Dang xuat " + format.toUpperCase() + "...");

        new Thread(() -> {
            try {
                if ("html".equals(format))      ExportUtils.exportHtml(cv, outFile);
                else if ("pdf".equals(format))  ExportUtils.exportPdfViaBrowser(cv, outFile.getParentFile(), outFile.getName());
                else if ("docx".equals(format)) ExportUtils.exportDocx(cv, outFile);
                Platform.runLater(() -> {
                    status("Da xuat: " + outFile.getName());
                    showInfo("Xuat thanh cong!\nFile da luu tai:\n" + outFile.getAbsolutePath());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> showError("Loi xuat " + format + ": " + ex.getMessage()));
            }
        }).start();
    }

    private void onPreview() {
        collectCVData();
        try {
            ExportUtils.previewHtml(cv);
        } catch (Exception ex) {
            showError("Khong the mo preview: " + ex.getMessage());
        }
    }

    private void collectCVData() {
        cv.setFullName(safeText(fFullName));
        cv.setJobTitle(safeText(fJobTitle));
        cv.setEmail(safeText(fEmail));
        cv.setPhone(safeText(fPhone));
        cv.setAddress(safeText(fAddress));
        cv.setWebsite(safeText(fWebsite));
        cv.setLinkedin(safeText(fLinkedin));
        cv.setSummary(fSummary.getText().trim());
        cv.setAvatarPath(fAvatar.getText().trim());
        cv.setExperiences(expPanel.getEntries());
        cv.setEducations(eduPanel.getEntries());
        cv.setProjects(projPanel.getEntries());
        cv.setSkills(skillPanel.getItems());
        cv.setCertifications(certPanel.getItems());
        cv.setLanguages(langPanel.getItems());
        syncTemplateId();
    }

    private void syncTemplateId() {
        String val = templateCombo.getValue();
        if ("Modern Slate".equals(val))       cv.setTemplateId("classic-blue");
        else if ("Classic White".equals(val))  cv.setTemplateId("minimal-dark");
        else                                  cv.setTemplateId("modern-red");
    }

    private void populateForm() {
        fFullName.setText(nz(cv.getFullName()));
        fJobTitle.setText(nz(cv.getJobTitle()));
        fEmail.setText(nz(cv.getEmail()));
        fPhone.setText(nz(cv.getPhone()));
        fAddress.setText(nz(cv.getAddress()));
        fWebsite.setText(nz(cv.getWebsite()));
        fLinkedin.setText(nz(cv.getLinkedin()));
        fSummary.setText(nz(cv.getSummary()));
        fAvatar.setText(nz(cv.getAvatarPath()));

        if (!cv.getAvatarPath().isBlank()) {
            try {
                Image img = new Image(new FileInputStream(cv.getAvatarPath()), 80, 80, true, true);
                avatarPreview.setImage(img);
            } catch (Exception ignored) {}
        }

        expPanel.setEntries(cv.getExperiences());
        eduPanel.setEntries(cv.getEducations());
        projPanel.setEntries(cv.getProjects());
        skillPanel.setItems(cv.getSkills());
        certPanel.setItems(cv.getCertifications());
        langPanel.setItems(cv.getLanguages());

        String tmplId = cv.getTemplateId();
        if ("classic-blue".equals(tmplId))     templateCombo.setValue("Modern Slate");
        else if ("minimal-dark".equals(tmplId)) templateCombo.setValue("Classic White");
        else                                    templateCombo.setValue("Elegant Blue");
    }

    private void clearForm() {
        for (TextField tf : List.of(fFullName, fJobTitle, fEmail, fPhone, fAddress, fWebsite, fLinkedin))
            tf.setText("");
        fSummary.setText("");
        fAvatar.setText("");
        avatarPreview.setImage(null);
        expPanel.clear(); eduPanel.clear(); projPanel.clear();
        skillPanel.clear(); certPanel.clear(); langPanel.clear();
        preview.getEngine().loadContent("");
    }

    private void setupAutoSave() {
        autoSaveTimer = new Timeline(new KeyFrame(Duration.seconds(60), e -> {
            if (dirty) { collectCVData(); JsonUtils.autoSave(cv); status("Auto-saved"); }
        }));
        autoSaveTimer.setCycleCount(Timeline.INDEFINITE);
        autoSaveTimer.play();
    }

    private void checkAutoSaveRestore() {
        if (!JsonUtils.hasAutoSave()) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Khoi phuc");
        alert.setHeaderText("Tim thay ban nhap chua luu");
        alert.setContentText("Ban co muon khoi phuc lan lam viec truoc khong?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                CVData restored = JsonUtils.loadAutoSave();
                if (restored != null) { cv = restored; populateForm(); refreshPreview(); }
            }
            JsonUtils.clearAutoSave();
        });
    }

    // ── UI helpers ─────────────────────────────────────────────────

    private static Node sectionHeader(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-header");
        Separator sep = new Separator();
        sep.getStyleClass().add("section-sep");
        VBox box = new VBox(6, l, sep);
        VBox.setMargin(box, new Insets(0, 0, 8, 0));
        return box;
    }

    private static Label label(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        return l;
    }

    private static TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("cv-field");
        return tf;
    }

    private static TextArea area(String prompt, int rows) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(rows);
        ta.setWrapText(true);
        ta.getStyleClass().add("cv-area");
        return ta;
    }

    private static HBox formRow(String l1, Node f1, String l2, Node f2) {
        VBox col1 = new VBox(4, label(l1), f1);
        HBox.setHgrow(col1, Priority.ALWAYS);
        if (l2 == null) return new HBox(col1);
        VBox col2 = new VBox(4, label(l2), f2);
        HBox.setHgrow(col2, Priority.ALWAYS);
        HBox row = new HBox(16, col1, col2);
        row.setFillHeight(true);
        return row;
    }

    private Button toolBtn(String text, String style) {
        Button btn = new Button(text);
        btn.getStyleClass().add(style);
        return btn;
    }

    private void status(String msg) {
        Platform.runLater(() -> statusLabel.setText(msg));
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Loi");
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle("Thanh cong");
        a.showAndWait();
    }

    private boolean confirmDiscard() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "CV hien tai chua duoc luu. Tiep tuc?", ButtonType.YES, ButtonType.NO);
        a.setTitle("Xac nhan");
        return a.showAndWait().map(b -> b == ButtonType.YES).orElse(false);
    }

    private static String safeText(TextField tf) {
        return tf.getText() == null ? "" : tf.getText().trim();
    }
    private static String nz(String s) { return s == null ? "" : s; }
}
