package BLL;

import BE.Song;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import java.io.File;

public class PlayerManager {
    private MediaPlayer mediaPlayer;
    private Song currentSong;
    private Slider progressSlider;

    public void setProgressSlider(Slider progressSlider) {
        this.progressSlider = progressSlider;
    }

    public void playSong(Song song) {
        if (song == null) return;

        // Resume if the same song is already paused
        if (currentSong != null && currentSong.getId() == song.getId() && mediaPlayer != null) {
            MediaPlayer.Status status = mediaPlayer.getStatus();
            if (status == MediaPlayer.Status.PAUSED || status == MediaPlayer.Status.READY || status == MediaPlayer.Status.STOPPED) {
                mediaPlayer.play();
                return;
            }
        }

        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        currentSong = song;
        File file = new File(song.getFilePath());
        Media media = new Media(file.toURI().toString());
        mediaPlayer = new MediaPlayer(media);

        // Progress Slider logic
        if (progressSlider != null) {
            mediaPlayer.setOnReady(() -> {
                progressSlider.setMin(0);
                progressSlider.setMax(mediaPlayer.getTotalDuration().toSeconds());
            });

            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (!progressSlider.isValueChanging()) {
                    progressSlider.setValue(newTime.toSeconds());
                }
            });

            progressSlider.setOnMouseReleased(e ->
                    mediaPlayer.seek(Duration.seconds(progressSlider.getValue()))
            );
        }

        mediaPlayer.play();
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            currentSong = null;
            if (progressSlider != null) {
                progressSlider.setValue(0);
            }
        }
    }

    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume);
        }
    }
}