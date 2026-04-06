package com.example.moviemaze;
public class Movie {
    private String imageUrl;
    private String originalTitle;

    public Movie(String imageUrl, String originalTitle) {
        this.imageUrl = imageUrl;
        this.originalTitle = originalTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }
}
