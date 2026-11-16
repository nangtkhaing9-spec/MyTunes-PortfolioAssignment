package DAL.DAO;
import BE.Song;
import java.sql.SQLException;
import java.util.List;

public interface ISongDAO {
    List<Song> getAllSongs() throws SQLException;
    Song createSong(String title, String artist, String genre, int duration, String filePath) throws SQLException;
    void deleteSong(int songId) throws SQLException;
    void updateSong(Song song) throws SQLException;
}