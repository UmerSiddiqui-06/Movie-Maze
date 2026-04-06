package com.example.moviemaze;

public class MemberModel {
    private String name;
    private String imageUrl;

    public MemberModel(String name, String imageUrl) {
        this.name = name;
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
