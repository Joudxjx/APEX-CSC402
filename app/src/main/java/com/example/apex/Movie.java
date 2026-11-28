package com.example.apex;

public class Movie {
    private int movieId;
    private String title;
    private int duration;
    private String genre;
    private double rating;
    private String posterImage;
    private String description;

    public Movie(int movieId, String title, int duration, String genre,
                 double rating, String posterImage, String description) {
        this.movieId = movieId;
        this.title = title;
        this.duration = duration;
        this.genre = genre;
        this.rating = rating;
        this.posterImage = posterImage;
        this.description = description;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public int getDuration() { return duration; }
    public String getGenre() { return genre; }
    public double getRating() { return rating; }
    public String getPosterImage() { return posterImage; }
    public String getDescription() { return description; }
}
