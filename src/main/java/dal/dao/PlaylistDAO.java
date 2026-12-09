package dal.dao;

import be.Playlist;
import be.Song;
import dal.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO implements IPlaylistDAO {
    private final DBConnector dbConnector = new DBConnector();

    // Gets all playlists from the database, including their song count
    // and total duration, and converts the results into Playlist objects.
    @Override
    public List<Playlist> getAllPlaylists() throws SQLException {
        List<Playlist> playlists = new ArrayList<>();
        String sql = """
                SELECT p.playlist_id, p.name,
                       COUNT(ps.song_id) AS SongCount,
                       COALESCE(SUM(s.duration), 0) AS TotalDuration
                FROM Playlist p
                LEFT JOIN PlaylistSong ps ON p.playlist_id = ps.playlist_id
                LEFT JOIN Song s ON ps.song_id = s.song_id
                GROUP BY p.playlist_id, p.name
                ORDER BY p.name
                """;

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                playlists.add(new Playlist(
                        rs.getInt("playlist_id"),
                        rs.getString("name"),
                        rs.getInt("SongCount"),
                        rs.getInt("TotalDuration")
                ));
            }
        }
        return playlists;
    }

    // Inserts a new playlist into the database and retrieves its generated ID.
    @Override
    public Playlist createPlaylist(Playlist playlist) throws SQLException {
        String sql = "INSERT INTO Playlist (name) VALUES (?)";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, playlist.getName());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    playlist.setId(keys.getInt(1));
                }
            }
        }
        return playlist;
    }

    // Updates an existing playlist name in the database using its ID.
    @Override
    public void updatePlaylist(Playlist playlist) throws SQLException {
        String sql = "UPDATE Playlist SET name = ? WHERE playlist_id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlist.getId());
            stmt.executeUpdate();
        }
    }

    // Deletes all song connections first, then deletes the playlist itself.
    // Uses a transaction so both operations succeed together or are rolled back.
    @Override
    public void deletePlaylist(int playlistId) throws SQLException {
        String deleteLinksSql = "DELETE FROM PlaylistSong WHERE playlist_id = ?";
        String deletePlaylistSql = "DELETE FROM Playlist WHERE playlist_id = ?";

        try (Connection conn = dbConnector.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt1 = conn.prepareStatement(deleteLinksSql)) {
                    stmt1.setInt(1, playlistId);
                    stmt1.executeUpdate();
                }
                try (PreparedStatement stmt2 = conn.prepareStatement(deletePlaylistSql)) {
                    stmt2.setInt(1, playlistId);
                    stmt2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                    // Preserve original exception if connection is already closed
                }
            }
        }
    }

    // Gets all songs belonging to a specific playlist using a JOIN
    // between the Song and PlaylistSong tables.
    @Override
    public List<Song> getSongsInPlaylist(int playlistId) throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = """
                SELECT s.song_id, s.title, s.artist, s.category, s.duration, s.filePath
                FROM Song s
                JOIN PlaylistSong ps ON s.song_id = ps.song_id
                WHERE ps.playlist_id = ?
                ORDER BY ps.position ASC
                """;

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    songs.add(new Song(
                            rs.getInt("song_id"),
                            rs.getString("title"),
                            rs.getString("artist"),
                            rs.getString("category"),
                            rs.getInt("duration"),
                            rs.getString("filePath")
                    ));
                }
            }
        }
        return songs;
    }

    // Adds a song at the end of the playlist.
    @Override
    public void addSongToPlaylist(int playlistId, int songId) throws Exception {
        String sql = """
        INSERT INTO PlaylistSong (playlist_id, song_id, position)
        SELECT ?, ?, COALESCE(MAX(position), 0) + 1
        FROM PlaylistSong
        WHERE playlist_id = ?
        """;

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.setInt(3, playlistId);

            stmt.executeUpdate();
        }
    }

    // Removes the connection between a specific playlist and song.
    // It does not delete the actual song from the Song table.
    @Override
    public void removeSongFromPlaylist(int playlistId, int songId) throws SQLException {
        String sql = "DELETE FROM PlaylistSong WHERE playlist_id = ? AND song_id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.executeUpdate();
        }
    }

    /// Saves the new song order in the database.
    @Override
    public void updatePlaylistSongOrder(int playlistId, List<Song> orderedSongs) throws Exception {
        String sql = "UPDATE PlaylistSong SET position = ? " +
                "WHERE playlist_id = ? AND song_id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < orderedSongs.size(); i++) {
                Song song = orderedSongs.get(i);

                stmt.setInt(1, i + 1);
                stmt.setInt(2, playlistId);
                stmt.setInt(3, song.getId());

                stmt.addBatch();
            }

            stmt.executeBatch();
        }
    }
}