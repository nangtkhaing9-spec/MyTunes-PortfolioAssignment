package bll;

import be.Song;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class PlayerManager {
    private MediaPlayer mediaPlayer;
    private List<Song> queue = new ArrayList<>();
    private int currentIndex = -1;
    private double volume = 0.5;

    private Runnable onStateChanged;

    // Sets a callback that MainController can use to update the GUI
    // when the player's state changes.
    public void setOnStateChanged(Runnable onStateChanged) {
        this.onStateChanged = onStateChanged;
    }

    // Sets the song queue and chooses which song to play first.
    // If the queue is empty, it stops and releases the current player.
    public void setQueue(List<Song> songs, Song startSong) {
        this.queue = songs != null ? new ArrayList<>(songs) : new ArrayList<>();
        if (this.queue.isEmpty()) {
            this.currentIndex = -1;
            stopAndDisposePlayer();
            notifyStateChanged();
            return;
        }

        if (startSong != null) {
            int foundIndex = findSongIndex(startSong);
            this.currentIndex = foundIndex >= 0 ? foundIndex : 0;
        } else if (this.currentIndex < 0 || this.currentIndex >= this.queue.size()) {
            this.currentIndex = 0;
        }

        loadSong(this.queue.get(this.currentIndex), true);
    }

    // Updates the playback queue without restarting the current song.
    public void updateQueue(List<Song> songs) {
        Song currentSong = getCurrentSong();

        this.queue = songs != null
                ? new ArrayList<>(songs)
                : new ArrayList<>();

        if (this.queue.isEmpty()) {
            this.currentIndex = -1;
            stopAndDisposePlayer();
            notifyStateChanged();
            return;
        }

        int foundIndex = findSongIndex(currentSong);

        if (foundIndex >= 0) {
            this.currentIndex = foundIndex;
        } else {
            this.currentIndex = 0;
        }
    }
    // Changes between playing and pausing the current song.
    // If no MediaPlayer exists, it loads the current song first.
    public void changePlayPause() {
        if (mediaPlayer == null) {
            if (!queue.isEmpty()) {
                currentIndex = (currentIndex < 0 || currentIndex >= queue.size()) ? 0 : currentIndex;
                loadSong(queue.get(currentIndex), true);
            }
            return;
        }

        MediaPlayer.Status status = mediaPlayer.getStatus();
        if (status == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }

    // Moves to the next song in the queue.
    // If it reaches the end, it starts again from the first song.
    public void playNext() {
        if (queue.isEmpty()) return;
        currentIndex = (currentIndex < 0) ? 0 : (currentIndex + 1) % queue.size();
        loadSong(queue.get(currentIndex), true);
    }

    // Moves to the previous song in the queue.
    // If it goes before the first song, it moves to the last song.
    public void playPrevious() {
        if (queue.isEmpty()) return;
        currentIndex = (currentIndex < 0) ? 0 : (currentIndex - 1 + queue.size()) % queue.size();
        loadSong(queue.get(currentIndex), true);
    }

    // Sets the volume between 0.0 (silent) and 1.0 (maximum).
    public void setVolume(double normalizedVolume) {
        this.volume = Math.max(0.0, Math.min(1.0, normalizedVolume));
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(this.volume);
        }
    }

    // Changes the playback position to the selected time.
    // Used when the user moves the progress slider.
    public void seekTo(Duration position) {
        if (mediaPlayer != null && position != null) {
            mediaPlayer.seek(position);
        }
    }

    // Checks whether a song is currently playing.
    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    // Returns the song currently selected in the queue.
    public Song getCurrentSong() {
        if (currentIndex >= 0 && currentIndex < queue.size()) {
            return queue.get(currentIndex);
        }
        return null;
    }

    // Returns the current MediaPlayer so other classes can access playback information.
    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

    // Finds a song's position in the queue by comparing song IDs.
    // Returns -1 if the song cannot be found.
    private int findSongIndex(Song target) {

            if (target == null)
                return -1;

            for (int i = 0; i < queue.size(); i++) {
                Song candidate = queue.get(i);

                if (candidate != null && candidate.getId() == target.getId()) {
                    return i;
                }
            }

            return -1;
        }

    // Stops the current player and releases its resources.
    // Sets MediaPlayer to null after disposing of it.
    private void stopAndDisposePlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    // Loads a song into MediaPlayer and optionally starts playing it.
    // Also connects playback events to GUI updates.
    private void loadSong(Song song, boolean autoPlay) {
        if (song == null) return;

        stopAndDisposePlayer();

        String rawPath = song.getFilePath();
        if (rawPath == null || rawPath.trim().isEmpty()) {
            System.err.println("No file path for song: " + song.getTitle());
            notifyStateChanged();
            return;
        }

        File file = new File(rawPath.trim());
        String source = file.exists() ? file.toURI().toString() : rawPath.trim();

        try {
            Media media = new Media(source);
            media.setOnError(() -> System.err.println("Media error (" + source + "): " + media.getError()));

            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(volume);
            mediaPlayer.setOnError(() -> {
                System.err.println("MediaPlayer error (" + source + "): " + mediaPlayer.getError());
                notifyStateChanged();
            });

            // Automatically plays the next song when the current song finishes.
            mediaPlayer.setOnEndOfMedia(this::playNext);

            // Notify the GUI when the playback state changes.
            mediaPlayer.setOnPlaying(this::notifyStateChanged);
            mediaPlayer.setOnPaused(this::notifyStateChanged);
            mediaPlayer.setOnStopped(this::notifyStateChanged);
            mediaPlayer.setOnReady(this::notifyStateChanged);

            if (autoPlay) {
                mediaPlayer.play();
            }
        } catch (Exception e) {
            System.err.println("Failed to load audio from " + source + ": " + e.getMessage());
            mediaPlayer = null;
        }

        notifyStateChanged();
    }

    // Notifies MainController when the player's state changes.
    // Uses Platform.runLater if the callback needs to run on the JavaFX thread.
    private void notifyStateChanged() {
        if (onStateChanged == null) return;
        if (Platform.isFxApplicationThread()) {
            onStateChanged.run();
        } else {
            Platform.runLater(onStateChanged);
        }
    }
}