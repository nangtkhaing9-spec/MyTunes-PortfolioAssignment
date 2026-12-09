package dal.dao;

import be.Playlist;
import be.Song;
import java.util.List;

public interface IPlaylistDAO {
    List<Playlist> getAllPlaylists() throws Exception;
    Playlist createPlaylist(Playlist playlist) throws Exception;
    void updatePlaylist(Playlist playlist) throws Exception;
    void deletePlaylist(int playlistId) throws Exception;

    List<Song> getSongsInPlaylist(int playlistId) throws Exception;
    void addSongToPlaylist(int playlistId, int songId) throws Exception;
    void removeSongFromPlaylist(int playlistId, int songId) throws Exception;
    void updatePlaylistSongOrder(int playlistId, List<Song> orderedSongs) throws Exception;
}
