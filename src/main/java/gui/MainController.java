package gui;

import BLL.PlaylistManager;
import BLL.SongManager;
import BLL.PlayerManager;
import BE.Playlist;
import BE.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.Optional;
import javafx.scene.control.Alert;

public class MainController {
    @FXML private TableView<Playlist> playlistTable;
    @FXML private TableColumn<Playlist, String> plNameCol;
    @FXML private TableColumn<Playlist, Integer> plSongsCol;
    @FXML private TableColumn<Playlist, String> plTimeCol;

    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> songTitleCol;
    @FXML private TableColumn<Song, String> songArtistCol;
    @FXML private TableColumn<Song, String> songGenreCol;
    @FXML private TableColumn<Song, String> songTimeCol;

    @FXML private TextField filterTextField;
    @FXML private Slider volumeSlider;
    @FXML private Slider progressSlider;

    private final SongManager songManager = new SongManager();
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final PlayerManager playerManager = new PlayerManager();

    private final ObservableList<Song> songList = FXCollections.observableArrayList();
    private final ObservableList<Playlist> playlistList = FXCollections.observableArrayList();
    private PlaylistController playlistController;
    private SongController songController;

    @FXML
    public void initialize() {
        plNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        plSongsCol.setCellValueFactory(new PropertyValueFactory<>("songCount"));
        plTimeCol.setCellValueFactory(new PropertyValueFactory<>("formattedTime"));

        songTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        songArtistCol.setCellValueFactory(new PropertyValueFactory<>("artist"));
        songGenreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        songTimeCol.setCellValueFactory(new PropertyValueFactory<>("formattedTime"));

        playerManager.setProgressSlider(progressSlider);

        playlistController = new PlaylistController(playlistTable, plNameCol, plSongsCol, plTimeCol, playlistManager, playlistList);
        songController = new SongController(songTable, songTitleCol, songArtistCol, songGenreCol, songTimeCol, filterTextField, songManager, songList);

        loadData();
        setupSearchFilter();

        if (volumeSlider != null) {
            volumeSlider.setValue(50);
            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                    playerManager.setVolume(newVal.doubleValue() / 100.0)
            );
        }
    }

    private void loadData() {
        try {
            songList.setAll(songManager.getAllSongs());
            playlistList.setAll(playlistManager.getAllPlaylists());
            playlistTable.setItems(playlistList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void setupSearchFilter() {
        FilteredList<Song> filteredData = new FilteredList<>(songList, b -> true);

        filterTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(song -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();

                if (song.getTitle().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (song.getArtist().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (song.getGenre() != null && song.getGenre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        SortedList<Song> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(songTable.comparatorProperty());
        songTable.setItems(sortedData);
    }


    @FXML
    private void handlePlay() {
        Song selectedSong = songTable.getSelectionModel().getSelectedItem();
        if (selectedSong == null && !songList.isEmpty()) {
            songTable.getSelectionModel().selectFirst();
            selectedSong = songTable.getSelectionModel().getSelectedItem();
        }
        if (selectedSong != null) {
            playerManager.playSong(selectedSong);
        }
    }

    @FXML
    private void handlePause() {
        playerManager.pause();
    }

    @FXML
    private void handleStop() {
        playerManager.stop();
    }


    @FXML
    private void handleNewPlaylist() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Playlist");
        dialog.setHeaderText("Create a new playlist");
        dialog.setContentText("Playlist name:");

        dialog.showAndWait().ifPresent(name -> {
            try {
                playlistManager.createPlaylist(name);
                playlistList.setAll(playlistManager.getAllPlaylists());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    private void handleEditPlaylist() {
        Playlist selected = playlistTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getName());
            dialog.setTitle("Edit Playlist");
            dialog.setHeaderText("Edit playlist name");
            dialog.setContentText("New name:");

            dialog.showAndWait().ifPresent(newName -> {
                try {
                    Playlist updated = new Playlist(selected.getId(), newName, selected.getSongCount(), selected.getTotalDuration());
                    playlistManager.updatePlaylist(updated);
                    playlistList.setAll(playlistManager.getAllPlaylists());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    @FXML
    private void handleDeletePlaylist() {
        Playlist selected = playlistTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                playlistManager.deletePlaylist(selected.getId());
                playlistList.setAll(playlistManager.getAllPlaylists());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @FXML
    private void handleNewSong() {
        showSongDialog(null);
    }

    @FXML
    private void handleEditSong() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showSongDialog(selected);
        }
    }

    private void showSongDialog(Song existingSong) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingSong == null ? "New Song" : "Edit Song");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveButtonType);

        TextField titleField = new TextField(existingSong != null ? existingSong.getTitle() : "");
        titleField.setPrefWidth(250);
        TextField artistField = new TextField(existingSong != null ? existingSong.getArtist() : "Unknown Artist");
        TextField genreField = new TextField(existingSong != null ? existingSong.getGenre() : "Pop");
        TextField timeField = new TextField(existingSong != null ? existingSong.getFormattedTime() : "");
        timeField.setPrefWidth(80);
        TextField fileField = new TextField(existingSong != null ? existingSong.getFilePath() : "");
        fileField.setPromptText("Path");
        fileField.setPrefWidth(190);

        Button chooseBtn = new Button("Choose");
        chooseBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Audio File");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a"));
            File file = chooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                fileField.setText(file.getAbsolutePath());
                if (titleField.getText().isEmpty()) {
                    titleField.setText(file.getName().replaceFirst("[.][^.]+$", ""));
                }
                // Automatically read real audio duration
                Media media = new Media(file.toURI().toString());
                MediaPlayer tempPlayer = new MediaPlayer(media);
                tempPlayer.setOnReady(() -> {
                    int totalSec = (int) Math.round(media.getDuration().toSeconds());
                    timeField.setText(String.format("%d:%02d", totalSec / 60, totalSec % 60));
                    tempPlayer.dispose();
                });
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 20));
        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Artist:"), 0, 1);
        grid.add(artistField, 1, 1);
        grid.add(new Label("Genre:"), 0, 2);
        grid.add(genreField, 1, 2);
        grid.add(new Label("Time:"), 0, 3);
        grid.add(timeField, 1, 3);
        grid.add(new Label("File:"), 0, 4);
        grid.add(new HBox(8, fileField, chooseBtn), 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == saveButtonType) {
            try {
                int durationSeconds = parseTimeToSeconds(timeField.getText());

                if (existingSong == null) {
                    songManager.addSong(
                            titleField.getText(),
                            artistField.getText(),
                            genreField.getText(),
                            durationSeconds,
                            fileField.getText()
                    );
                } else {
                    Song updated = new Song(
                            existingSong.getId(),
                            titleField.getText(),
                            artistField.getText(),
                            genreField.getText(),
                            durationSeconds,
                            fileField.getText()
                    );
                    songManager.updateSong(updated);
                }
                songList.setAll(songManager.getAllSongs());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private int parseTimeToSeconds(String timeText) {
        if (timeText == null || timeText.trim().isEmpty()) return 180;
        String trimmed = timeText.trim();
        try {
            if (trimmed.contains(":")) {
                String[] parts = trimmed.split(":");
                return (Integer.parseInt(parts[0]) * 60) + Integer.parseInt(parts[1]);
            }
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            return 180;
        }
    }

    @FXML
    private void handleDeleteSong() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                songManager.removeSong(selected.getId());
                songList.setAll(songManager.getAllSongs());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleAddToCart() {
        Playlist selectedPlaylist = playlistController.getSelectedPlaylist();
        Song selectedSong = songController.getSelectedSong();

        if (selectedPlaylist != null && selectedSong != null) {
            try {
                playlistManager.addSongToPlaylist(selectedPlaylist.getId(), selectedSong.getId());
                playlistList.setAll(playlistManager.getAllPlaylists());
            } catch (Exception e) {
                // This pops up a warning box inside your MyTunes app window!
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Cannot Add Song");
                alert.setHeaderText(null);
                alert.setContentText("This song is already in the playlist!");
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selection Required");
            alert.setHeaderText(null);
            alert.setContentText("Please select both a playlist and a song.");
            alert.showAndWait();
        }
    }
}