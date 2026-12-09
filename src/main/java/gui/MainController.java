package gui;

import be.Playlist;
import be.Song;
import bll.PlayerManager;
import bll.PlaylistManager;
import bll.SongManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;


public class MainController {

    private static final String PLAYLIST_VIEW_FXML = "/dk/sea/gui/PlaylistView.fxml";
    private static final String SONG_VIEW_FXML = "/dk/sea/gui/SongView.fxml";
    private static final String MAIN_CSS = "/dk/sea/gui/main.css";

    @FXML private BorderPane rootPane;

    // Top bar: playback buttons, track info, progress/volume sliders and search filter
    @FXML private Button playPauseButton;
    @FXML private Label currentTitleLabel;
    @FXML private Label currentArtistLabel;
    @FXML private Label currentTimeLabel;
    @FXML private Slider seekSlider;
    @FXML private Label totalTimeLabel;
    @FXML private Slider volumeSlider;
    @FXML private TextField filterField;
    @FXML private Button filterButton;

    // Column 1: List of playlists and buttons to create, edit or delete
    @FXML private TableView<Playlist> playlistTable;
    @FXML private TableColumn<Playlist, String> playlistNameCol;
    @FXML private TableColumn<Playlist, String> playlistSongsCol;
    @FXML private TableColumn<Playlist, String> playlistTimeCol;

    // Column 2: Songs inside the selected playlist, plus reorder and remove buttons
    @FXML private Label selectedPlaylistLabel;
    @FXML private ListView<Song> playlistSongsListView;

    // Column 3: Song library table and buttons to add, edit or delete songs
    @FXML private Label songCountLabel;
    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> songTitleCol;
    @FXML private TableColumn<Song, String> songArtistCol;
    @FXML private TableColumn<Song, String> songCategoryCol;
    @FXML private TableColumn<Song, String> songTimeCol;

    // BLL that handle data and audio playback
    private final SongManager songManager = new SongManager();
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final PlayerManager playerManager = new PlayerManager();

    // Observable lists automatically update the UI tables lists when modified
    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private final ObservableList<Song> songsInPlaylist = FXCollections.observableArrayList();
    private final ObservableList<Song> allSongs = FXCollections.observableArrayList();

    private final java.util.Set<MediaPlayer> wiredPlayers = new java.util.HashSet<>();
    private boolean filterActive = false;

    // Automatically called by JavaFX right after the FXML file is loaded
    @FXML
    public void initialize() {
        setupTables();
        setupPlaylistListView();
        setupPlayerControls();
        refreshAllData();
    }

    // Configures the playlist table and all-songs table, including selection and double-click playback
    private void setupTables() {
        // Tell each playlist column which property of Playlist to display
        playlistNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        playlistSongsCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getSongCount())));
        playlistTimeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedTime()));
        playlistTable.setItems(playlists);

        // Whenever a different playlist is selected, load its songs into Column 2
        playlistTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                setSelectedPlaylistText(newVal.getName());
                loadSongsForPlaylist(newVal);
            } else {
                setSelectedPlaylistText("");
                songsInPlaylist.clear();
            }
        });

        // Tell each song column which property of Song to display
        songTitleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));
        songArtistCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getArtist()));
        songCategoryCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        songTimeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedTime()));
        songTable.setItems(allSongs);

        // Double-clicking a song in the library starts playing from the full song list
        songTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && songTable.getSelectionModel().getSelectedItem() != null) {
                Song selected = songTable.getSelectionModel().getSelectedItem();
                playerManager.setQueue(allSongs, selected);
            }
        });
    }

    // Configures how songs in the selected playlist look and play when double-clicked
    private void setupPlaylistListView() {
        playlistSongsListView.setItems(songsInPlaylist);

        // Custom cell formatting
        playlistSongsListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                if (empty || song == null) {
                    setText(null);
                } else {
                    setText((getIndex() + 1) + ". " + song.getTitle()
                            + "\n     " + song.getArtist());
                }
            }
        });

        // Double-clicking a song in the playlist plays starting from that song within the playlist
        playlistSongsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && playlistSongsListView.getSelectionModel().getSelectedItem() != null) {
                Song selected = playlistSongsListView.getSelectionModel().getSelectedItem();
                playerManager.setQueue(songsInPlaylist, selected);
            }
        });
    }

    // Connects sliders and playback state updates from PlayerManager to the UI
    private void setupPlayerControls() {
        // Convert slider range (0–100) to MediaPlayer volume range (0.0–1.0)
        if (volumeSlider != null) {
            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                    playerManager.setVolume(newVal.doubleValue() / 100.0));
        }

        // Seek to the clicked/dragged position when the user releases the seek slider
        if (seekSlider != null) {
            seekSlider.setOnMouseReleased(event -> {
                MediaPlayer mp = playerManager.getMediaPlayer();
                if (mp != null && mp.getTotalDuration() != null && mp.getTotalDuration().toMillis() > 0) {
                    double fraction = seekSlider.getValue() / 100.0;
                    Duration target = mp.getTotalDuration().multiply(fraction);
                    playerManager.seekTo(target);
                }
            });
        }

        // Runs whenever the current song or play/pause state changes
        playerManager.setOnStateChanged(() -> {
        updateCurrentSongUI(playerManager.getCurrentSong());
            if (playPauseButton != null) {
                playPauseButton.setText(playerManager.isPlaying() ? "⏸" : "▶");
            }
            attachProgressListener(playerManager.getMediaPlayer());
        });
    }

    // Updates labels and list selection for the currently active song
    private void updateCurrentSongUI(Song current) {
        if (current == null) return;

        if (currentTitleLabel != null) currentTitleLabel.setText(current.getTitle());
        if (currentArtistLabel != null) currentArtistLabel.setText(current.getArtist());
        if (totalTimeLabel != null) totalTimeLabel.setText(current.getFormattedTime());

        // Highlight and scroll to the currently playing song if it belongs to the shown playlist
        if (playlistSongsListView != null && !songsInPlaylist.isEmpty()) {
            int idx = findSongIndex(songsInPlaylist, current);
            if (idx >= 0) {
                playlistSongsListView.getSelectionModel().select(idx);
                playlistSongsListView.scrollTo(idx);
            }
        }
    }

    // Finds a matching song's index by ID
    private int findSongIndex(ObservableList<Song> list, Song target) {

        if (target == null) return -1;

        for (int i = 0; i < list.size(); i++) {

            Song item = list.get(i);

            if (item != null && item.getId() == target.getId()) {
                return i;
            }
        }

        return -1;
    }




    // Updates the remaining time label and seek slider as the track plays
    private void attachProgressListener(MediaPlayer mp) {
        if (mp == null || wiredPlayers.contains(mp)) return;
        wiredPlayers.add(mp);

        mp.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (newTime == null) return;

            Duration total = mp.getTotalDuration();
            if (total != null && !total.isUnknown() && total.greaterThan(Duration.ZERO)) {
                Duration remaining = total.subtract(newTime);
                int remSec = Math.max(0, (int) Math.floor(remaining.toSeconds()));

                // Show remaining time in "-m:ss" format
                if (currentTimeLabel != null) {
                    currentTimeLabel.setText(String.format("-%d:%02d", remSec / 60, remSec % 60));
                }
                // Move seek slider unless the user is actively dragging it
                if (seekSlider != null && !seekSlider.isValueChanging()) {
                    double pct = (newTime.toMillis() / total.toMillis()) * 100.0;
                    seekSlider.setValue(Math.max(0.0, Math.min(100.0, pct)));
                }
            } else if (currentTimeLabel != null) {
                // Fallback to elapsed time if total duration isn't known yet
                int sec = (int) Math.floor(newTime.toSeconds());
                currentTimeLabel.setText(String.format("%d:%02d", sec / 60, sec % 60));
            }
        });
    }

    // Reloads playlists and songs from the managers while preserving selection where possible
    private void refreshAllData() {
        try {
            Playlist selectedPlaylist = playlistTable.getSelectionModel().getSelectedItem();
            playlists.setAll(playlistManager.getAllPlaylists());
            allSongs.setAll(songManager.getAllSongs());
            updateSongCount(allSongs.size());

            // Preload the first song in a paused state on initial startup
            if (!allSongs.isEmpty() && playerManager.getCurrentSong() == null) {
                playerManager.setQueue(allSongs, allSongs.get(0));
                if (playerManager.getMediaPlayer() != null) {
                    playerManager.getMediaPlayer().pause();
                }
            }

            // Reselect the previously chosen playlist or select the first one by default
            if (selectedPlaylist != null) {
                playlists.stream()
                        .filter(p -> p.getId() == selectedPlaylist.getId())
                        .findFirst()
                        .ifPresent(p -> {
                            playlistTable.getSelectionModel().select(p);
                            setSelectedPlaylistText(p.getName());
                            loadSongsForPlaylist(p);
                        });
            } else if (!playlists.isEmpty()) {
                playlistTable.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            showError("Failed to load library data", e.getMessage());
        }
    }

    // Fetches all songs belonging to a given playlist
    private void loadSongsForPlaylist(Playlist playlist) {
        try {
            songsInPlaylist.setAll(playlistManager.getSongsInPlaylist(playlist.getId()));
        } catch (Exception e) {
            showError("Failed to load playlist songs", e.getMessage());
        }
    }

    // Updates the total song count label above the library table
    private void updateSongCount(int count) {
        if (songCountLabel != null) {
            songCountLabel.setText(count + " songs");
        }
    }

    // Updates the header label for the currently selected playlist
    private void setSelectedPlaylistText(String text) {
        if (selectedPlaylistLabel != null) {
            selectedPlaylistLabel.setText(text);
        }
    }

    // Applies the main CSS stylesheet to a Scene if it isn't already attached
    private void attachStylesheet(Scene scene) {
        URL cssUrl = getClass().getResource(MAIN_CSS);
        if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }


    @FXML private void onBtnPrevious() { playerManager.playPrevious(); }
    @FXML private void onBtnPlayPause() { playerManager.changePlayPause(); }
    @FXML private void onBtnNext() { playerManager.playNext(); }



    // Changes between filtering the song table by search text and clearing the filter
    @FXML
    private void onBtnFilter() {
        if (!filterActive) {
            String query = filterField != null ? filterField.getText() : "";

            if (query == null || query.isBlank()) {
                clearFilter();
                return;
            }

            try {
                List<Song> matchedSongs = songManager.filterSongs(query);
                songTable.setItems(FXCollections.observableArrayList(matchedSongs));
                filterActive = true;
                if (filterButton != null) {
                    filterButton.setText("Clear");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            clearFilter();
        }
    }

    // Resets the search box and restores the full song list in songTable
    private void clearFilter() {
        if (filterField != null) {
            filterField.clear();
        }
        songTable.setItems(allSongs);
        filterActive = false;
        if (filterButton != null) {
            filterButton.setText("Filter");
        }
    }

    // Playlist CRUD handlers
    @FXML
    private void onBtnNewPlaylist() {
        openPlaylistDialog(null);
    }

    @FXML
    private void onBtnEditPlaylist() {
        Playlist selected = playlistTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openPlaylistDialog(selected);
    }

    @FXML
    private void onBtnDeletePlaylist() {
        Playlist selected = playlistTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!confirmDelete(
                "Delete Playlist",
                "Are you sure you want to delete the playlist \"" + selected.getName() + "\"?"
        )) {
            return;
        }

        try {
            playlistManager.deletePlaylist(selected.getId());
            refreshAllData();
        } catch (Exception e) {
            showError("Could not delete playlist", e.getMessage());
        }
    }

    // Opens a modal dialog to create a new playlist or edit an existing one
    private void openPlaylistDialog(Playlist existing) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PLAYLIST_VIEW_FXML));
            Parent root = loader.load();
            PlaylistController controller = loader.getController();
            controller.setPlaylist(existing);

            Scene scene = new Scene(root);
            attachStylesheet(scene);

            Stage dialog = new Stage();
            dialog.setTitle(existing == null ? "New / Edit Playlist" : "Edit Playlist");
            dialog.initModality(Modality.APPLICATION_MODAL); // Blocks parent window until closed
            dialog.initOwner(rootPane.getScene().getWindow());
            dialog.setScene(scene);
            dialog.showAndWait();

            // Persist changes only if the user clicked Save
            if (controller.isSaved()) {
                if (existing == null) {
                    playlistManager.createPlaylist(controller.getPlaylistName());
                } else {
                    existing.setName(controller.getPlaylistName());
                    playlistManager.updatePlaylist(existing);
                }
                refreshAllData();
            }
        } catch (Exception e) {
            showError("Could not open playlist dialog", e.getMessage());
        }
    }

    // Adds the selected song from Column 3 into the selected playlist in Column 1
    @FXML
    private void onBtnAddSongToPlaylist() {
        Playlist selectedPlaylist = playlistTable.getSelectionModel().getSelectedItem();
        Song selectedSong = songTable.getSelectionModel().getSelectedItem();
        if (selectedPlaylist == null || selectedSong == null) return;

        try {
            playlistManager.addSongToPlaylist(selectedPlaylist.getId(), selectedSong.getId());
            refreshAllData();
        } catch (Exception e) {
            showError("Could not add song to playlist", e.getMessage());
        }
    }

    // Removes the selected song from the currently selected playlist after confirmation
    @FXML
    private void onBtnRemoveSongFromPlaylist() {
        Playlist selectedPlaylist = playlistTable.getSelectionModel().getSelectedItem();
        Song selectedSong = playlistSongsListView.getSelectionModel().getSelectedItem();
        if (selectedPlaylist == null || selectedSong == null) return;

        if (!confirmDelete(
                "Remove Song from Playlist",
                "Are you sure you want to remove \"" + selectedSong.getTitle() + "\" from \"" + selectedPlaylist.getName() + "\"?"
        )) {
            return;
        }

        try {
            playlistManager.removeSongFromPlaylist(selectedPlaylist.getId(), selectedSong.getId());
            refreshAllData();
        } catch (Exception e) {
            showError("Could not remove song from playlist", e.getMessage());
        }
    }

    // Moves the selected song one position up in the playlist and saves the new order
    @FXML
    private void onBtnMoveSongUp() {
        moveSelectedSong(-1);
    }

    @FXML
    private void onBtnMoveSongDown() {
        moveSelectedSong(1);
    }

    // Moves a song and updates the displayed playlist, database and playback queue.
    private void moveSelectedSong(int delta) {
        int index = playlistSongsListView.getSelectionModel().getSelectedIndex();
        Playlist selectedPlaylist = playlistTable.getSelectionModel().getSelectedItem();
        int targetIndex = index + delta;

        if (selectedPlaylist == null || index < 0 ||
                targetIndex < 0 || targetIndex >= songsInPlaylist.size()) {
            return;
        }

        Song item = songsInPlaylist.remove(index);
        songsInPlaylist.add(targetIndex, item);

        playlistSongsListView.getSelectionModel().select(targetIndex);

        savePlaylistOrder(selectedPlaylist);

        // Update playback order after moving a song.
        playerManager.updateQueue(songsInPlaylist);
    }

    // Persists the reordered playlist song list through PlaylistManager
    private void savePlaylistOrder(Playlist playlist) {
        try {
            playlistManager.updatePlaylistSongOrder(playlist.getId(), songsInPlaylist);
        } catch (Exception e) {
            showError("Could not save song order", e.getMessage());
        }
    }

    // Song library CRUD handlers
    @FXML
    private void onBtnNewSong() {
        openSongDialog(null);
    }

    @FXML
    private void onBtnEditSong() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openSongDialog(selected);
    }

    @FXML
    private void onBtnDeleteSong() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!confirmDelete(
                "Delete Song",
                "Are you sure you want to delete \"" + selected.getTitle() + "\"?"
        )) {
            return;
        }

        try {
            songManager.deleteSong(selected.getId());
            refreshAllData();
        } catch (Exception e) {
            showError("Could not delete song", e.getMessage());
        }
    }

    // Shows a confirmation dialog and returns true only if the user clicks OK
    private boolean confirmDelete(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (rootPane != null && rootPane.getScene() != null) {
            alert.initOwner(rootPane.getScene().getWindow());
        }
        return alert.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .isPresent();
    }

    // Opens the Song dialog for creating a new song or editing an existing song.
    // After the dialog closes, it checks whether the user saved and calls the appropriate
    // SongManager method to create or update the song.
    private void openSongDialog(Song existing) {
        try {
            // Load the SongView.fxml file.
            FXMLLoader loader = new FXMLLoader(getClass().getResource(SONG_VIEW_FXML));
            Parent root = loader.load();

            // Get the SongController and pass the existing song to it.
            // If existing is null, the dialog creates a new song.
            SongController controller = loader.getController();
            controller.setSong(existing);

            // Create the scene and attach the CSS stylesheet.
            Scene scene = new Scene(root);
            attachStylesheet(scene);

            // Create a modal dialog that must be closed before returning to the main window.
            Stage dialog = new Stage();
            dialog.setTitle(existing == null ? "New / Edit Song" : "Edit Song");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(rootPane.getScene().getWindow());
            dialog.setScene(scene);
            dialog.showAndWait();

            // Save the created or updated song if confirmed in the dialog
            if (controller.isSaved()) {
                Song result = controller.getResultSong();
                if (existing == null) {
                    songManager.createSong(result);
                } else {
                    songManager.updateSong(result);
                }
                refreshAllData();
            }
        } catch (Exception e) {
            showError("Could not open song dialog", e.getMessage());
        }
    }

    // Displays an error alert dialog when an operation throws an exception
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


}
