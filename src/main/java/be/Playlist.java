package be;

public class Playlist {
    private int id;
    private String name;
    private int songCount;
    private int totalDuration;

    // Creates a Playlist object with all its information.
    public Playlist(int id, String name, int songCount, int totalDuration) {
        this.id = id;
        this.name = name;
        this.songCount = songCount;
        this.totalDuration = totalDuration;
    }

    // Creates a new Playlist with default values.
    // ID, song count and total duration start at 0.
    public Playlist(String name) {
        this(0, name, 0, 0);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Returns how many songs are in the playlist.
    public int getSongCount() { return songCount; }

    // Converts the total duration from seconds into a readable time format.
    // Shows hours if the duration is one hour or more.
    public String getFormattedTime() {
        int hours = totalDuration / 3600;
        int minutes = (totalDuration % 3600) / 60;
        int seconds = totalDuration % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }
}