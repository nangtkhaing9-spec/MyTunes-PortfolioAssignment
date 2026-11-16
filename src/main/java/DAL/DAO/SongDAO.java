package DAL.DAO;

import DAL.DBConnector;
import BE.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO implements ISongDAO {
    private final DBConnector connector = new DBConnector();

    @Override
    public List<Song> getAllSongs() throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT * FROM Songs;";
        try (Connection conn = connector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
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
    public Song createSong(String title, String artist, String genre, int duration, String filePath) throws SQLException {
        String sql = "INSERT INTO Songs(title, artist, genre, duration, file_path) VALUES(?,?,?,?,?);";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, artist);
            stmt.setString(3, genre);
            stmt.setInt(4, duration);
            stmt.setString(5, filePath);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                return new Song(keys.getInt(1), title, artist, genre, duration, filePath);
            }
        }
        return null;
    }

    @Override
    public void deleteSong(int songId) throws SQLException {
        String sql = "DELETE FROM Songs WHERE song_id = ?;";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, songId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void updateSong(Song song) throws SQLException {
        String sql = "UPDATE Songs SET title = ?, artist = ?, genre = ?, duration = ?, file_path = ? WHERE song_id = ?;";
        try (Connection conn = connector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getGenre());
            stmt.setInt(4, song.getDuration());
            stmt.setString(5, song.getFilePath());
            stmt.setInt(6, song.getId());
            stmt.executeUpdate();
        }
    }
}