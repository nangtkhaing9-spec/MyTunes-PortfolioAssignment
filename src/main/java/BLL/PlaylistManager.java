package BLL;

import DAL.DAO.IPlaylistDAO;
import DAL.DAO.PlaylistDAO;
import BE.Playlist;
import BE.Song;
import java.sql.SQLException;
import java.util.List;

public class PlaylistManager {
    private final IPlaylistDAO playlistDAO = new PlaylistDAO();

    public List<Playlist> getAllPlaylists() throws SQLException {
        return playlistDAO.getAllPlaylists();
    }

    public Playlist createPlaylist(String name) throws SQLException {
        return playlistDAO.createPlaylist(name);
    }

    public void deletePlaylist(int id) throws SQLException {
        playlistDAO.deletePlaylist(id);
    }

    public List<Song> getSongsInPlaylist(int playlistId) throws SQLException {
        return playlistDAO.getSongsForPlaylist(playlistId);
    }

    public void addSongToPlaylist(int playlistId, int songId) throws Exception {
        List<Song> existingSongs = playlistDAO.getSongsForPlaylist(playlistId);

        boolean alreadyExists = existingSongs.stream()
                .anyMatch(s -> s.getId() == songId);

        if (alreadyExists) {
            throw new IllegalStateException("This song is already in the playlist!");
        }

        playlistDAO.addSongToPlaylist(playlistId, songId);
    }

    public void updatePlaylist(Playlist playlist) throws SQLException {
        playlistDAO.updatePlaylist(playlist);
    }
}
