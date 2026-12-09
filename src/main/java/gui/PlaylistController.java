package gui;

import be.Playlist;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class PlaylistController {

    @FXML private BorderPane dialogRoot;
    @FXML private Label headerLabel;
    @FXML private TextField nameField;


    private String playlistName;
    private boolean saved = false;

    // Loads the existing playlist name when editing.
    // If the playlist is null, the form is used to create a new playlist.
    public void setPlaylist(Playlist playlist) {
        if (playlist != null) {
            headerLabel.setText("Edit playlist");
            nameField.setText(playlist.getName());
        } else {
            headerLabel.setText("New playlist");
        }
    }

    // Returns whether the user successfully saved the playlist.
    public boolean isSaved() {
        return saved;
    }

    // Returns the playlist name entered by the user to MainController.
    public String getPlaylistName() {
        return playlistName;
    }

    @FXML
    private void onBtnCancel() {
        saved = false;
        closeDialog();
    }

    // Validates the playlist name, removes unnecessary spaces,
    // saves the name and closes the dialog.
    @FXML
    private void onBtnSave() {
        String trimmed;

        if (nameField.getText() != null) {
            trimmed = nameField.getText().trim();
        } else {
            trimmed = "";
        }

        // Do not allow an empty playlist name.
        if (trimmed.isEmpty()) {
            nameField.requestFocus();//Moves the cursor back to the name field if it is empty.
            return;
        }
        playlistName = trimmed;
        saved = true;
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) dialogRoot.getScene().getWindow();
        stage.close();
    }
}