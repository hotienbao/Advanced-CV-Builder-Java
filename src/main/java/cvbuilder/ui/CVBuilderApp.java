package cvbuilder.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class CVBuilderApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainView mainView = new MainView(primaryStage);
        Scene scene = new Scene(mainView.getRootPane(), 1280, 820);
        scene.getStylesheets().add(getClass().getResource("/cvbuilder/css/app.css").toExternalForm());
        primaryStage.setTitle("CV Builder Pro");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
