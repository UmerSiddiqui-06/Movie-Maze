package com.example.moviemaze;
public class Movies{
    private String originalTitle;
    private String imageUrl;
    private int movieId;

    public Movies(String imageUrl, String originalTitle, int movieId) {
        this.imageUrl = imageUrl;
        this.originalTitle = originalTitle;
        this.movieId = movieId;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getMovieId() {
        return movieId;
    }
}

