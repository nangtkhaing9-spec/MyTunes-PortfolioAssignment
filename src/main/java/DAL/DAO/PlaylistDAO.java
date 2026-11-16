package DAL.DAO;

import DAL.DBConnector;
import BE.Playlist;
import BE.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO implements IPlaylistDAO {
    private final DBConnector connector = new DBConnector();

    @Override
    public List<Playlist> getAllPlaylists() throws SQLException {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT p.playlist_id, p.playlist_name, " +
                "COUNT(ps.song_id) AS song_count, " +
                "COALESCE(SUM(s.duration), 0) AS total_duration " +
                "FROM Playlists p " +
                "LEFT JOIN PlaylistSongs ps ON p.playlist_id = ps.playlist_id " +
                "LEFT JOIN Songs s ON ps.song_id = s.song_id " +
                "GROUP BY p.playlist_id, p.playlist_name;";

        try (Connection conn = connector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                playlists.add(new Playlist(
                        rs.getInt("playlist_id"),
                        rs.getString("playlist_name"),
                        rs.getInt("song_count"),
                        rs.getInt("total_duration")
                ));
            }
        }
        return playlists;
    }

    @Override
    public Playlist createPlaylist(String name) throws SQLException {
        String sql = "INSERT INTO Playlists(playlist_name) VALUES(?);";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                return new Playlist(keys.getInt(1), name, 0, 0);
            }
        }
        return null;
    }

    @Override
    public void deletePlaylist(int playlistId) throws SQLException {
        String sql = "DELETE FROM Playlists WHERE playlist_id = ?;";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Song> getSongsForPlaylist(int playlistId) throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT s.* FROM Songs s " +
                "JOIN PlaylistSongs ps ON s.song_id = ps.song_id " +
                "WHERE ps.playlist_id = ?;";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                songs.add(new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("artist"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getString("file_path")
                ));
            }
        }
        return songs;
    }

    @Override
    public void addSongToPlaylist(int playlistId, int songId) {
        String sql = "INSERT INTO PlaylistSongs (playlist_id, song_id) VALUES (?, ?);";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace(); // Prints any SQL error to your console
        }
    }

    @Override
    public void updatePlaylist(Playlist playlist) throws SQLException {
        String sql = "UPDATE Playlists SET playlist_name = ? WHERE playlist_id = ?;";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlist.getId());
            stmt.executeUpdate();
        }
    }
}
