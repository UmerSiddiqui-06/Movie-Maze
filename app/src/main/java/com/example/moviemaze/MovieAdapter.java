package com.example.moviemaze;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.util.List;
public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {
    private final List<Movie> movies;
    private final String category;
    private final OnImageClickListener clickListener;

    public MovieAdapter(List<Movie> movies, String category, OnImageClickListener clickListener) {
        this.movies = movies;
        this.category = category;
        this.clickListener = clickListener;
    }
    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        Glide.with(holder.itemView.getContext()).load(movie.getImageUrl()).into(holder.imageView);
        holder.movieTitle.setText(movie.getOriginalTitle());
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.imageView.getLayoutParams();
        params.setMargins(16, 16, 16, 16);
        holder.imageView.setLayoutParams(params);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onImageClick(movie, category, position);
            }
        });
    }


    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView movieTitle;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_movie);
            movieTitle = itemView.findViewById(R.id.movie_title);
        }
    }

    public interface OnImageClickListener {
        void onImageClick(Movie movie, String category, int index);
    }
}