package com.example.moviemaze;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.widget.SearchView;

import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity2 extends AppCompatActivity {
    private RecyclerView recyclerNowPlaying, recyclerPopular, recyclerTopRated, recyclerUpcoming;

    private RecyclerView recyclerSuggestions;
    private SearchView search;
    private SuggestionsAdapter suggestionsAdapter;
    private List<Movies> suggestionsList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        setContentView(R.layout.activity_main2);
        recyclerNowPlaying = findViewById(R.id.recycler_now_playing);
        recyclerPopular = findViewById(R.id.recycler_popular);
        recyclerTopRated = findViewById(R.id.recycler_top_rated);
        recyclerUpcoming = findViewById(R.id.recycler_upcoming);
        recyclerSuggestions = findViewById(R.id.recyclerView);
        search = findViewById(R.id.searchView);
        suggestionsAdapter = new SuggestionsAdapter(suggestionsList, this);
        recyclerSuggestions.setLayoutManager(new LinearLayoutManager(this));
        recyclerSuggestions.setAdapter(suggestionsAdapter);
        fetchNowPlayingMovies();
        fetchpopularMovies();
        fetchtopratedopularMovies();
        fetchupcomingMovies();
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                fetchSuggestions(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                fetchSuggestions(newText);
                return true;
            }
        });

    }
    @SuppressLint("SuspiciousIndentation")
    private void fetchSuggestions(String query) {
        if (query.isEmpty()) {
            runOnUiThread(() -> {
                suggestionsList.clear();
                suggestionsAdapter.notifyDataSetChanged();
            });
            return;
        }

        new Thread(() -> {
            try {
                String urlString = "https://api.themoviedb.org/3/search/movie?api_key=" +
                        "a86630d58496c309671ddb777faafd1e&query=" + query;
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // Log the response for debugging
                Log.d("API Response", response.toString());

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.optJSONArray("results");

                List<Movies> movies = new ArrayList<>();
                if (results != null) {
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject movieObject = results.getJSONObject(i);
                        String title = movieObject.optString("original_title", "Unknown Title");
                        String posterPath = movieObject.optString("poster_path", null);
                        String imageUrl = null;
                        int movieId = movieObject.optInt("id", 0);
                        if (posterPath != null && !posterPath.isEmpty()) {
                            imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;

                            movies.add(new Movies(imageUrl, title, movieId));
                        }
                        if(posterPath.equals("null")){
                            posterPath = movieObject.optString("backdrop_path", null);
                            if (posterPath != null && !posterPath.isEmpty()) {
                            imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;

                                movies.add(new Movies(imageUrl, title, movieId));
                        }
                        else{
                                movies.add(new Movies("null", title,movieId));

                            }}
                    }
                }

                runOnUiThread(() -> {
                    suggestionsList.clear();
                    suggestionsList.addAll(movies);
                    Log.d("Updated Suggestions", suggestionsList.toString());
                    suggestionsAdapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }




    private void fetchNowPlayingMovies() {
        new Thread(() -> {
            try {
                String urlString = "https://api.themoviedb.org/3/movie/now_playing?api_key=a86630d58496c309671ddb777faafd1e";
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.getJSONArray("results");

                List<Movie> movies = new ArrayList<>();
                for (int i = 0; i < results.length(); i++) {
                    JSONObject movieObject = results.getJSONObject(i);
                    String posterPath = movieObject.getString("poster_path");
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;
                    String title = movieObject.getString("original_title");

                    movies.add(new Movie(imageUrl, title));
                }

                runOnUiThread(() -> setupRecyclerView(recyclerNowPlaying, movies, "Now Playing"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void fetchpopularMovies() {
        new Thread(() -> {
            try {
                String urlString = "https://api.themoviedb.org/3/movie/popular?api_key=a86630d58496c309671ddb777faafd1e";
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.getJSONArray("results");

                List<Movie> movies = new ArrayList<>();
                for (int i = 0; i <  results.length(); i++) {
                    JSONObject movieObject = results.getJSONObject(i);
                    String posterPath = movieObject.getString("poster_path");
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;
                    String title = movieObject.getString("original_title");
                    movies.add(new Movie(imageUrl, title));
                }
                runOnUiThread(() -> setupRecyclerView(recyclerPopular, movies, "Popular"));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    private void fetchtopratedopularMovies() {
        new Thread(() -> {
            try {
                String urlString = "https://api.themoviedb.org/3/movie/top_rated?api_key=a86630d58496c309671ddb777faafd1e";
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.getJSONArray("results");

                List<Movie> movies = new ArrayList<>();
                for (int i = 0; i < results.length(); i++) {
                    JSONObject movieObject = results.getJSONObject(i);
                    String posterPath = movieObject.getString("poster_path");
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;
                    String title = movieObject.getString("original_title");
                    movies.add(new Movie(imageUrl, title));
                }
                runOnUiThread(() -> setupRecyclerView(recyclerTopRated, movies, "Top Rated"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    private void fetchupcomingMovies() {
        new Thread(() -> {
            try {
                String urlString = "https://api.themoviedb.org/3/movie/upcoming?api_key=a86630d58496c309671ddb777faafd1e";
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.getJSONArray("results");

                List<Movie> movies = new ArrayList<>();
                for (int i = 0; i <results.length(); i++) {
                    JSONObject movieObject = results.getJSONObject(i);
                    String posterPath = movieObject.getString("poster_path");
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;
                    String title = movieObject.getString("original_title");
                    movies.add(new Movie(imageUrl, title));
                }

                runOnUiThread(() -> setupRecyclerView(recyclerUpcoming, movies, "Upcoming"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void setupRecyclerView(RecyclerView recyclerView, List<Movie> movies, String category) {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(new MovieAdapter(movies, category, (movie, cat, index) -> {
            Intent intent = new Intent(MainActivity2.this, MovieDetailsActivity.class);
            intent.putExtra("category", cat);
            intent.putExtra("index", index);
            startActivity(intent);
        }));
    }



}