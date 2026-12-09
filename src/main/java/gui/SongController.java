package gui;

import be.Song;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;


import java.io.File;

public class SongController {

    @FXML private BorderPane dialogRoot;
    @FXML private Label headerLabel;
    @FXML private TextField titleField;
    @FXML private TextField artistField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField timeField;
    @FXML private TextField filePathField;


    private Song editingSong;
    private Song resultSong;
    private boolean saved = false;

    @FXML
    // Initializes the category ComboBox and selects the first category by default.
    public void initialize() {
        categoryComboBox.setItems(FXCollections.observableArrayList(
                "Pop", "Rock", "Rap", "Classical"
        ));
        categoryComboBox.getSelectionModel().selectFirst();
    }

    // Loads existing song information into the form when editing.
    // If the song is null, the form is used to create a new song.
    public void setSong(Song song) {
        this.editingSong = song;
        if (song != null) {
            headerLabel.setText("Edit song");
            titleField.setText(song.getTitle());
            artistField.setText(song.getArtist());
            categoryComboBox.setValue(song.getCategory());
            timeField.setText(song.getFormattedTime());
            filePathField.setText(song.getFilePath());
        } else {
            headerLabel.setText("New song");
        }
    }

    // Returns whether the user successfully saved the song.
    public boolean isSaved() {
        return saved;
    }

    // Returns the new or updated Song object to MainController.
    public Song getResultSong() {
        return resultSong;
    }

    // Opens a file chooser, loads the selected audio file,
    // and automatically gets its duration.
    @FXML
    private void onBtnChooseFile() {
        FileChooser chooser = new FileChooser();

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a")
        );

        File file = chooser.showOpenDialog(dialogRoot.getScene().getWindow());

        if (file != null) {
            filePathField.setText(file.getAbsolutePath());

            Media media = new Media(file.toURI().toString());
            MediaPlayer player = new MediaPlayer(media);

            player.setOnReady(() -> {
                int seconds = (int) media.getDuration().toSeconds();

                int minutes = seconds / 60;
                int remainingSeconds = seconds % 60;

                timeField.setText(String.format("%d:%02d", minutes, remainingSeconds));

                player.dispose();
            });
        }
    }
    @FXML
    private void onBtnCancel() {
        saved = false;
        closeDialog();
    }

    // Validates user input, creates a Song object,
    // and marks the operation as saved.
    @FXML
    private void onBtnSave() {
        String title = titleField.getText().trim();
        String artist = artistField.getText().trim();
        if (title.isEmpty()) {
            showError("Please enter a song title.");
            return;
        }

        if (artist.isEmpty()) {
            showError("Please enter an artist name.");
            return;
        }
        String category = categoryComboBox.getValue() != null ? categoryComboBox.getValue() : "Other";

        int durationSeconds;

        try {
            durationSeconds = parseTimeToSeconds(timeField.getText().trim());
            if (durationSeconds <= 0) {
                showError("Invalid audio duration.");
                return;
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }
        // Continue only if validation is successful
        String filePath = filePathField.getText().trim();
        // Keeps the original ID when editing; new songs start with ID 0.
        int id = editingSong != null ? editingSong.getId() : 0;
        resultSong = new Song(id, title, artist, category, durationSeconds, filePath);
        saved = true;
        closeDialog();
    }

    // Displays an error message when the user's input is invalid.
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText("Invalid Information");
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Converts duration from mm:ss format into total seconds.
    private int parseTimeToSeconds(String formatted) {
        if (formatted == null || formatted.isBlank()) return 0;
        String[] parts = formatted.split(":");
        try {
            if (parts.length == 2) {
                int minutes = Integer.parseInt(parts[0].trim());
                int seconds = Integer.parseInt(parts[1].trim());
                return (minutes * 60) + seconds;
            }
            return Integer.parseInt(formatted.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void closeDialog() {
        Stage stage = (Stage) dialogRoot.getScene().getWindow();
        stage.close();
    }
}