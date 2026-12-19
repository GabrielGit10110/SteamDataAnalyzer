package model;

public class Game {
    private String name;
    private String year;
    private String month;
    private double avgPlayers;

    public Game(String name, String year, String month, double avgPlayers) {
        this.name = name;
        this.year = year;
        this.month = month;
        this.avgPlayers = avgPlayers;
    }

    public String getName()       { return name; }
    public String getYear()       { return year; }
    public String getMonth()      { return month; }
    public double getAvgPlayers() { return avgPlayers; }

    @Override
    public String toString() {
        return String.format("%-50s %s/%s  %,.2f", name, month, year, avgPlayers);
    }
}
