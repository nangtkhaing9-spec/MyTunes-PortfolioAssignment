package bll;

import dal.dao.IPlaylistDAO;
import dal.dao.PlaylistDAO;
import be.Playlist;
import be.Song;

import java.util.List;

public class PlaylistManager {
    private final IPlaylistDAO playlistDAO;

    public PlaylistManager() {
        this.playlistDAO = new PlaylistDAO();
    }

    // Gets all playlists from the database through PlaylistDAO.
    public List<Playlist> getAllPlaylists() throws Exception {
        return playlistDAO.getAllPlaylists();
    }

    // Validates the playlist name and creates a new Playlist object.
    // Then sends it to PlaylistDAO to save in the database.
    public Playlist createPlaylist(String name) throws Exception {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Playlist name cannot be empty.");
        }
        return playlistDAO.createPlaylist(new Playlist(name.trim()));
    }

    // Validates and trims the playlist name before updating it in the database.
    public void updatePlaylist(Playlist playlist) throws Exception {
        if (playlist == null || playlist.getName() == null || playlist.getName().isBlank()) {
            throw new IllegalArgumentException("Playlist name cannot be empty.");
        }
        playlist.setName(playlist.getName().trim());
        playlistDAO.updatePlaylist(playlist);
    }

    // Checks that the playlist ID is valid before deleting the playlist.
    public void deletePlaylist(int playlistId) throws Exception {
        if (playlistId <= 0) {
            throw new IllegalArgumentException("Invalid playlist ID.");
        }
        playlistDAO.deletePlaylist(playlistId);
    }

    // Gets all songs belonging to a specific playlist.
    public List<Song> getSongsInPlaylist(int playlistId) throws Exception {
        return playlistDAO.getSongsInPlaylist(playlistId);
    }

    // Adds a song to a playlist using their IDs.
    public void addSongToPlaylist(int playlistId, int songId) throws Exception {
        playlistDAO.addSongToPlaylist(playlistId, songId);
    }

    // Removes a song from a playlist using their IDs.
    public void removeSongFromPlaylist(int playlistId, int songId) throws Exception {
        playlistDAO.removeSongFromPlaylist(playlistId, songId);
    }

    // Updates the order of songs in a playlist.
    // Sends the playlist ID and the new ordered song list to PlaylistDAO.
    public void updatePlaylistSongOrder(int playlistId, List<Song> orderedSongs) throws Exception {
        playlistDAO.updatePlaylistSongOrder(playlistId, orderedSongs);
    }
}
