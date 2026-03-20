package cvbuilder.ui;

import cvbuilder.model.CVData.Entry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class EntryListPanel {

    private final String heading;
    private final String titleLabel;
    private final String subtitleLabel;
    private final Runnable onChanged;

    private final VBox root;
    private VBox entryContainer;
    private final ObservableList<EntryRow> rows = FXCollections.observableArrayList();

    public EntryListPanel(String heading, String titleLabel, String subtitleLabel, Runnable onChanged) {
        this.heading = heading;
        this.titleLabel = titleLabel;
        this.subtitleLabel = subtitleLabel;
        this.onChanged = onChanged;
        this.root = buildRoot();
    }

    public Node getRoot() { return root; }

    public List<Entry> getEntries() {
        List<Entry> result = new ArrayList<>();
        for (EntryRow row : rows)
            result.add(new Entry(row.fTitle.getText().trim(), row.fSubtitle.getText().trim(),
                                 row.fPeriod.getText().trim(), row.fDesc.getText().trim()));
        return result;
    }

    public void setEntries(List<Entry> entries) {
        rows.clear();
        if (entries != null) entries.forEach(e -> rows.add(new EntryRow(e)));
        rebuildContainer();
    }

    public void clear() { rows.clear(); rebuildContainer(); }

    private VBox buildRoot() {
        VBox pane = new VBox(16);
        pane.getStyleClass().add("section-pane");
        pane.setPadding(new Insets(24, 28, 24, 28));

        Label hdr = new Label(heading);
        hdr.getStyleClass().add("section-header");
        Separator sep = new Separator();
        sep.getStyleClass().add("section-sep");

        entryContainer = new VBox(10);

        Button btnAdd = new Button("+ Them muc");
        btnAdd.getStyleClass().add("btn-add");
        btnAdd.setOnAction(e -> addNewRow());

        pane.getChildren().addAll(hdr, sep, entryContainer, btnAdd);
        rebuildContainer();
        return pane;
    }

    private void rebuildContainer() {
        if (entryContainer == null) return;
        entryContainer.getChildren().clear();
        for (int i = 0; i < rows.size(); i++)
            entryContainer.getChildren().add(buildEntryCard(i));
        if (rows.isEmpty()) {
            Label empty = new Label("Chua co muc nao. Nhan \"+ Them muc\" de bat dau.");
            empty.getStyleClass().add("empty-label");
            entryContainer.getChildren().add(empty);
        }
    }

    private Node buildEntryCard(int index) {
        EntryRow row = rows.get(index);
        VBox card = new VBox(10);
        card.getStyleClass().add("entry-card");
        card.setPadding(new Insets(14, 16, 14, 16));

        Label num = new Label("#" + (index + 1));
        num.getStyleClass().add("entry-num");
        Button btnUp   = iconBtn("^");
        Button btnDown = iconBtn("v");
        Button btnDel  = iconBtn("X");
        btnDel.getStyleClass().add("btn-delete");
        btnUp.setDisable(index == 0);
        btnDown.setDisable(index == rows.size() - 1);
        btnUp.setOnAction(e   -> { swap(index, index-1); });
        btnDown.setOnAction(e -> { swap(index, index+1); });
        btnDel.setOnAction(e  -> { rows.remove(index); rebuildContainer(); onChanged.run(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerRow = new HBox(8, num, spacer, btnUp, btnDown, btnDel);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        row.fTitle.setPromptText(titleLabel);
        row.fSubtitle.setPromptText(subtitleLabel);
        row.fPeriod.setPromptText("Thoi gian (vd: 2021 - 2024)");
        row.fDesc.setPromptText("Mo ta (moi dong gach dau dong, bat dau bang - )");
        row.fTitle.getStyleClass().add("cv-field");
        row.fSubtitle.getStyleClass().add("cv-field");
        row.fPeriod.getStyleClass().add("cv-field");
        row.fDesc.getStyleClass().add("cv-area");
        row.fDesc.setWrapText(true);
        row.fDesc.setPrefRowCount(4);

        VBox col1 = fieldCol("Tieu de *", row.fTitle);
        VBox col2 = fieldCol("Phu de", row.fSubtitle);
        HBox row1 = new HBox(12, col1, col2);

        List.of(row.fTitle, row.fSubtitle, row.fPeriod)
            .forEach(tf -> tf.textProperty().addListener((o, ov, nv) -> onChanged.run()));
        row.fDesc.textProperty().addListener((o, ov, nv) -> onChanged.run());

        card.getChildren().addAll(headerRow, row1, fieldCol("Thoi gian", row.fPeriod), fieldCol("Mo ta chi tiet", row.fDesc));
        return card;
    }

    private void addNewRow() { rows.add(new EntryRow(new Entry())); rebuildContainer(); onChanged.run(); }

    private void swap(int a, int b) {
        EntryRow tmp = rows.get(a); rows.set(a, rows.get(b)); rows.set(b, tmp);
        rebuildContainer(); onChanged.run();
    }

    private VBox fieldCol(String lbl, Node field) {
        Label l = new Label(lbl);
        l.getStyleClass().add("field-label");
        VBox col = new VBox(4, l, field);
        HBox.setHgrow(col, Priority.ALWAYS);
        return col;
    }

    private Button iconBtn(String t) { Button b = new Button(t); b.getStyleClass().add("btn-icon"); return b; }

    private static class EntryRow {
        final TextField fTitle = new TextField(), fSubtitle = new TextField(), fPeriod = new TextField();
        final TextArea fDesc = new TextArea();
        EntryRow(Entry e) {
            fTitle.setText(e.title == null ? "" : e.title);
            fSubtitle.setText(e.subtitle == null ? "" : e.subtitle);
            fPeriod.setText(e.period == null ? "" : e.period);
            fDesc.setText(e.description == null ? "" : e.description);
        }
    }
}
