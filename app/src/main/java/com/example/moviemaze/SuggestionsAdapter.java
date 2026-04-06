package com.example.moviemaze;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class SuggestionsAdapter extends RecyclerView.Adapter<SuggestionsAdapter.ViewHolder> {

    private List<Movies> movieList;
    private Context context;

    public SuggestionsAdapter(List<Movies> movieList, Context context) {
        this.movieList = movieList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movies movie = movieList.get(position);

        holder.titleTextView.setText(movie.getOriginalTitle());
        if (movie.getImageUrl() != null) {
            Glide.with(context).load(movie.getImageUrl()).into(holder.posterImageView);
        } else {
            holder.posterImageView.setImageResource(R.drawable.no_profile_photo);
        }
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, second_movie_details.class);
            intent.putExtra("movie_id", movie.getMovieId());
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void updateList(List<Movies> newMovies) {
        movieList.clear();
        movieList.addAll(newMovies);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView posterImageView;
        TextView titleTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            posterImageView = itemView.findViewById(R.id.moviePosterImageView);
            titleTextView = itemView.findViewById(R.id.movieTitleTextView);
        }
    }
}