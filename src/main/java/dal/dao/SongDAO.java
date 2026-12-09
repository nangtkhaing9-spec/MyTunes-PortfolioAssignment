package dal.dao;

import be.Song;
import dal.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SongDAO implements ISongDAO {
    private final DBConnector dbConnector = new DBConnector();

    // Gets all songs from the Song table and returns them as a List.
    @Override
    public List<Song> getAllSongs() throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT song_id, title, artist, category, duration, filePath FROM Song";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                songs.add(mapSong(rs));
            }
        }
        return songs;
    }

    // Inserts a new song into the database and gets its generated ID.
    @Override
    public Song createSong(String title, String artist, String genre, int duration, String filePath) throws SQLException {
        String sql = "INSERT INTO Song (title, artist, category, duration, filePath) VALUES (?, ?, ?, ?, ?)";
        int generatedId = 0;

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, title);
            stmt.setString(2, artist);
            stmt.setString(3, genre);
            stmt.setInt(4, duration);
            stmt.setString(5, filePath);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    generatedId = keys.getInt(1);
                }
            }
        }
        return new Song(generatedId, title, artist, genre, duration, filePath);
    }

    // Updates an existing song in the database using its song ID.
    @Override
    public void updateSong(Song song) throws SQLException {
        String sql = "UPDATE Song SET title = ?, artist = ?, category = ?," +
                " duration = ?, filePath = ? WHERE song_id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setInt(4, song.getDuration());
            stmt.setString(5, song.getFilePath());
            stmt.setInt(6, song.getId());
            stmt.executeUpdate();
        }
    }

    // Deletes a song's playlist links first, then deletes the song itself.
    // Uses a transaction so both operations succeed or are rolled back.
    @Override
    public void deleteSong(int songId) throws SQLException {
        String deleteLinksSql = "DELETE FROM PlaylistSong WHERE song_id = ?";
        String deleteSongSql = "DELETE FROM Song WHERE song_id = ?";

        try (Connection conn = dbConnector.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt1 = conn.prepareStatement(deleteLinksSql)) {
                    stmt1.setInt(1, songId);
                    stmt1.executeUpdate();
                }
                try (PreparedStatement stmt2 = conn.prepareStatement(deleteSongSql)) {
                    stmt2.setInt(1, songId);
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

    // Converts one database row into a Song Java object.
    private Song mapSong(ResultSet rs) throws SQLException {
        return new Song(
                rs.getInt("song_id"),
                rs.getString("title"),
                rs.getString("artist"),
                rs.getString("category"),
                rs.getInt("duration"),
                rs.getString("filePath")
        );
    }
}