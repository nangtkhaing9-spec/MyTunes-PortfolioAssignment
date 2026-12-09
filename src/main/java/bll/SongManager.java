package bll;
import dal.dao.ISongDAO;
import dal.dao.SongDAO;
import be.Song;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;


public class SongManager {
    private final ISongDAO songDAO;

    public SongManager() {
        this.songDAO = new SongDAO();
    }

    // Gets all songs from the database through SongDAO.
    public List<Song> getAllSongs() throws Exception {
        return songDAO.getAllSongs();
    }

    // Gets all songs and filters them by title or artist.
    // Returns only songs that contain the search text.
    public List<Song> filterSongs(String query) throws Exception {
        List<Song> all = songDAO.getAllSongs();

        if (query == null || query.isBlank()) {
            return all;
        }

        String lower = query.trim().toLowerCase();

        List<Song> filteredSongs = new ArrayList<>();

        for (Song song : all) {

            if ((song.getTitle() != null &&
                    song.getTitle().toLowerCase().contains(lower))
                    ||
                    (song.getArtist() != null &&
                            song.getArtist().toLowerCase().contains(lower))) {

                filteredSongs.add(song);
            }
        }

        return filteredSongs;
    }

    // Validates the song and sends its information to SongDAO
    // to create a new song in the database.
    public Song createSong(Song song) throws Exception {
        validateSong(song);
        return songDAO.createSong(
                song.getTitle(),
                song.getArtist(),
                song.getCategory(),
                song.getDuration(),
                song.getFilePath()
        );
    }

    // Validates the song before sending it to SongDAO for updating.
    public void updateSong(Song song) throws Exception {
        validateSong(song);
        songDAO.updateSong(song);
    }

    // Deletes a song from the database using its ID.
    public void deleteSong(int songId) throws Exception {
        songDAO.deleteSong(songId);
    }

    // Checks that the Song object, title and artist are valid.
    // Throws an error if required information is missing.
    private void validateSong(Song song) {
        if (song == null || song.getTitle() == null || song.getTitle().isBlank()) {
            throw new IllegalArgumentException("Song title cannot be empty.");
        }
        if (song.getArtist() == null || song.getArtist().isBlank()) {
            throw new IllegalArgumentException("Artist cannot be empty.");
        }
    }
}
