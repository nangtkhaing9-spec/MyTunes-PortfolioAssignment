package gui;

import BLL.SongManager;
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

public class SongController {

    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> songTitleCol;
    @FXML private TableColumn<Song, String> songArtistCol;
    @FXML private TableColumn<Song, String> songGenreCol;
    @FXML private TableColumn<Song, String> songTimeCol;
    @FXML private TextField filterTextField;

    private final SongManager songManager = new SongManager();
    private final ObservableList<Song> songList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        songTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        songArtistCol.setCellValueFactory(new PropertyValueFactory<>("artist"));
        songGenreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        songTimeCol.setCellValueFactory(new PropertyValueFactory<>("formattedTime"));

        loadSongs();
        setupSearchFilter();
    }

    public SongController(TableView<Song> songTable,
                          TableColumn<Song, String> titleCol,
                          TableColumn<Song, String> artistCol,
                          TableColumn<Song, String> genreCol,
                          TableColumn<Song, String> timeCol,
                          TextField filterTextField,
                          SongManager songManager,
                          ObservableList<Song> songList) {
        this.songTable = songTable;
    }

    public void loadSongs() {
        try {
            songList.setAll(songManager.getAllSongs());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Song getSelectedSong() {
        return songTable.getSelectionModel().getSelectedItem();
    }

    public Song getSelectedOrFirstSong() {
        Song selected = getSelectedSong();
        if (selected == null && !songList.isEmpty()) {
            songTable.getSelectionModel().selectFirst();
            selected = getSelectedSong();
        }
        return selected;
    }

    private void setupSearchFilter() {
        FilteredList<Song> filteredData = new FilteredList<>(songList, b -> true);

        filterTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(song -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                return song.getTitle().toLowerCase().contains(lowerCaseFilter)
                        || song.getArtist().toLowerCase().contains(lowerCaseFilter)
                        || (song.getGenre() != null && song.getGenre().toLowerCase().contains(lowerCaseFilter));
            });
        });

        SortedList<Song> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(songTable.comparatorProperty());
        songTable.setItems(sortedData);
    }

    @FXML
    private void handleNewSong() {
        showSongDialog(null);
    }

    @FXML
    private void handleEditSong() {
        Song selected = getSelectedSong();
        if (selected != null) {
            showSongDialog(selected);
        }
    }

    @FXML
    private void handleDeleteSong() {
        Song selected = getSelectedSong();
        if (selected != null) {
            try {
                songManager.removeSong(selected.getId());
                loadSongs();
            } catch (Exception e) {
                e.printStackTrace();
            }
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
                loadSongs();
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
}