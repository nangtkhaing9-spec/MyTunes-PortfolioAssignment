package DAL.DAO;

import BE.Playlist;
import BE.Song;
import java.sql.SQLException;
import java.util.List;

public interface IPlaylistDAO {
    List<Playlist> getAllPlaylists() throws SQLException;
    Playlist createPlaylist(String name) throws SQLException;
    void deletePlaylist(int playlistId) throws SQLException;
    List<Song> getSongsForPlaylist(int playlistId) throws SQLException;
    void addSongToPlaylist(int playlistId, int songId) throws SQLException;
    void updatePlaylist(Playlist playlist) throws SQLException;
}
