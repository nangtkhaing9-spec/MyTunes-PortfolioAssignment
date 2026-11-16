package gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dk/sea/gui/MainView.fxml"));
        primaryStage.setScene(new Scene(loader.load(), 1000, 650));
        primaryStage.setTitle("MyTunes");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}