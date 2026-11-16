package BLL;
import DAL.DAO.ISongDAO;
import DAL.DAO.SongDAO;
import BE.Song;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;


public class SongManager {
    private final ISongDAO songDAO = new SongDAO();

    public List<Song> getAllSongs() throws SQLException {
        return songDAO.getAllSongs();
    }

    public List<Song> searchSongs(String query) throws SQLException {
        List<Song> allSongs = songDAO.getAllSongs();

        if (query == null || query.trim().isEmpty()) {
            return allSongs;
        }

        String lowerCaseQuery = query.toLowerCase();


        return allSongs.stream()
                .filter(song ->
                        song.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                                song.getArtist().toLowerCase().contains(lowerCaseQuery) ||
                                (song.getGenre() != null && song.getGenre().toLowerCase().contains(lowerCaseQuery))
                )
                .collect(Collectors.toList());
    }

    public Song addSong(String title, String artist, String genre, int duration, String filePath) throws SQLException {
        return songDAO.createSong(title, artist, genre, duration, filePath);
    }

    public void updateSong(Song song) throws SQLException {
        songDAO.updateSong(song);
    }

    public void removeSong(int songId) throws SQLException {
        songDAO.deleteSong(songId);
    }

    public void getRealDuration(File file, Consumer<Integer> onDurationReady) {
        if (file == null || !file.exists()) return;

        Media media = new Media(file.toURI().toString());
        MediaPlayer tempPlayer = new MediaPlayer(media);

        tempPlayer.setOnReady(() -> {
            int realSeconds = (int) Math.round(media.getDuration().toSeconds());
            onDurationReady.accept(realSeconds);
            tempPlayer.dispose();
        });
    }
}
