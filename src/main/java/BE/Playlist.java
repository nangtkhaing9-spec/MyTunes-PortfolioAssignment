package BE;

public class Playlist {
    private int id;
    private String name;
    private int songCount;
    private int totalDuration;

    public Playlist(int id, String name, int songCount, int totalDuration) {
        this.id = id;
        this.name = name;
        this.songCount = songCount;
        this.totalDuration = totalDuration;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getSongCount() { return songCount; }
    public int getTotalDuration() { return totalDuration; }

    public String getFormattedTime() {
        int minutes = totalDuration / 60;
        int seconds = totalDuration % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
