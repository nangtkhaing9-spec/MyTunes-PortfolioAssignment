package gui;

import BE.Playlist;
import BLL.PlaylistManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

public class PlaylistController {

    @FXML private TableView<Playlist> playlistTable;
    @FXML private TableColumn<Playlist, String> plNameCol;
    @FXML private TableColumn<Playlist, Integer> plSongsCol;
    @FXML private TableColumn<Playlist, String> plTimeCol;

    private final PlaylistManager playlistManager = new PlaylistManager();
    private final ObservableList<Playlist> playlistList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        plNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        plSongsCol.setCellValueFactory(new PropertyValueFactory<>("songCount"));
        plTimeCol.setCellValueFactory(new PropertyValueFactory<>("formattedTime"));

        loadPlaylists();
    }

    public PlaylistController(TableView<Playlist> playlistTable,
                              TableColumn<Playlist, String> nameCol,
                              TableColumn<Playlist, Integer> songsCol,
                              TableColumn<Playlist, String> timeCol,
                              PlaylistManager playlistManager,
                              ObservableList<Playlist> playlistList) {
        this.playlistTable = playlistTable; // <-- Make sure this line exists!

    }

    public void loadPlaylists() {
        try {
            playlistList.setAll(playlistManager.getAllPlaylists());
            playlistTable.setItems(playlistList);
            playlistTable.refresh();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Playlist getSelectedPlaylist() {
        return playlistTable.getSelectionModel().getSelectedItem();
    }

    public void addSongToPlaylist(int playlistId, int songId) {
        try {
            playlistManager.addSongToPlaylist(playlistId, songId);
            loadPlaylists();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNewPlaylist() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Playlist");
        dialog.setHeaderText("Create a new playlist");
        dialog.setContentText("Playlist name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                try {
                    playlistManager.createPlaylist(name.trim());
                    loadPlaylists();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleEditPlaylist() {
        Playlist selected = getSelectedPlaylist();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getName());
            dialog.setTitle("Edit Playlist");
            dialog.setHeaderText("Edit playlist name");
            dialog.setContentText("New name:");

            dialog.showAndWait().ifPresent(newName -> {
                if (!newName.trim().isEmpty()) {
                    try {
                        Playlist updated = new Playlist(
                                selected.getId(),
                                newName.trim(),
                                selected.getSongCount(),
                                selected.getTotalDuration()
                        );
                        playlistManager.updatePlaylist(updated);
                        loadPlaylists();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @FXML
    private void handleDeletePlaylist() {
        Playlist selected = getSelectedPlaylist();
        if (selected != null) {
            try {
                playlistManager.deletePlaylist(selected.getId());
                loadPlaylists();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}