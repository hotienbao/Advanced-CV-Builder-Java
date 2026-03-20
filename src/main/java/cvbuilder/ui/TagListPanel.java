package cvbuilder.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel đơn giản: TextArea mỗi dòng = 1 item (kỹ năng / chứng chỉ / ngôn ngữ).
 * Có hướng dẫn định dạng rõ ràng.
 */
public class TagListPanel {

    private final VBox root;
    private final TextArea area;

    public TagListPanel(String heading, String hint, Runnable onChanged) {
        area = new TextArea();
        area.setPromptText(hint);
        area.setWrapText(true);
        area.setPrefRowCount(10);
        area.getStyleClass().add("cv-area");
        area.textProperty().addListener((o, ov, nv) -> onChanged.run());

        VBox pane = new VBox(14);
        pane.getStyleClass().add("section-pane");
        pane.setPadding(new Insets(24, 28, 24, 28));

        Label header = new Label(heading);
        header.getStyleClass().add("section-header");
        Separator sep = new Separator();
        sep.getStyleClass().add("section-sep");

        Label hintLabel = new Label(hint);
        hintLabel.getStyleClass().add("hint-label");
        hintLabel.setWrapText(true);

        pane.getChildren().addAll(header, sep, hintLabel, area);
        this.root = pane;
    }

    public Node getRoot() { return root; }

    public List<String> getItems() {
        return Arrays.stream(area.getText().split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public void setItems(List<String> items) {
        area.setText(items == null ? "" : String.join("\n", items));
    }

    public void clear() { area.setText(""); }
}
