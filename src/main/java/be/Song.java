package be;

public class Song {
    private int id;
    private String title;
    private String artist;
    private String genre;
    private int duration; // in seconds
    private String filePath;

    // Creates a Song object with all its information.
    public Song(int id, String title, String artist, String genre, int duration, String filePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.duration = duration;
        this.filePath = filePath;
    }
    public int getId() { return id; }

    public String getTitle() { return title; }

    public String getArtist() { return artist; }

    public String getCategory() { return genre; }

    public int getDuration() { return duration; }


    public String getFilePath() { return filePath; }

    // Converts the song duration from seconds into minutes and seconds.
    // Returns 0:00 if the duration is zero or negative.
    public String getFormattedTime() {
        if (duration <= 0)
            return "0:00";
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}