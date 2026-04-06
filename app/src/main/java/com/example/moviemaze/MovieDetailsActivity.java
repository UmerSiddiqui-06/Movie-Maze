package com.example.moviemaze;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class MovieDetailsActivity extends AppCompatActivity {
    RecyclerView recyclerViewGenres;
    GenreAdapter genreAdapter;
    List<String> genres;
    LinearLayout la;
    AtomicInteger id = new AtomicInteger();
    private RecyclerView recyclerViewDirectors, recyclerViewWriters, recyclerViewCast;
    private MemberAdapter directorsAdapter, writersAdapter, castAdapter;
    private List<MemberModel> directorsList, writersList, castList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        setContentView(R.layout.activity_movie_details);
        TextView imageNameTextView = findViewById(R.id.imageNameTextView);
        TextView releasedate= findViewById(R.id.releaseYearTextView);
        AtomicReference<String> trailerKey = new AtomicReference<>("");
        TextView rating=findViewById(R.id.ratingTextView);
        TextView discirption=findViewById(R.id.movieDescriptionText);
        recyclerViewDirectors = findViewById(R.id.recyclerViewDirectors);
        recyclerViewWriters = findViewById(R.id.recyclerViewWriters);
        recyclerViewCast = findViewById(R.id.recyclerViewCast);
        la=findViewById(R.id.addToWatchlistButton);
        // Find views
        ImageView movieImageView = findViewById(R.id.movieImageView);
        FrameLayout trailerContainer = findViewById(R.id.trailerContainer);
        Intent intent = getIntent();
        String category = intent.getStringExtra("category");
        AtomicInteger index = new AtomicInteger(intent.getIntExtra("index", -1));
        recyclerViewGenres = findViewById(R.id.recyclerViewGenres);
        recyclerViewGenres.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        la.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i=new Intent(MovieDetailsActivity.this,watch_movie.class);
                int val=id.get();
                i.putExtra("id",val);
                startActivity(i);
            }
        });
        if (Objects.equals(category, "Now Playing")) {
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

                    JSONObject movieObject = results.getJSONObject(index.get());
                    String title = movieObject.optString("original_title", "Unknown Title");
                    String date = movieObject.optString("release_date", "N/A");
                    runOnUiThread(() -> {
                        imageNameTextView.setText(title);

                        if (!date.equals("N/A") && date.length() >= 4) {
                            releasedate.setText(date.substring(0, 4));
                        } else {
                            releasedate.setText("");
                        }
                    });


                    id.set(movieObject.getInt("id"));
                    loadSampleData(id);
                    String disc=movieObject.getString("overview");
                    runOnUiThread(()->discirption.setText(disc));
                    double ratings=movieObject.getDouble("vote_average") ;
                    ratings/=2;
                    String formattedRating = String.format(Locale.getDefault(), "%.1f/5", ratings);
                    runOnUiThread(()->rating.setText(formattedRating));
                    genres = fetchGenresByMovieId(id);
                    runOnUiThread(()->genreAdapter = new GenreAdapter(genres));
                    runOnUiThread(()->recyclerViewGenres.setAdapter(genreAdapter));
                    String backdropPath = null;
                    if (movieObject.has("backdrop_path") && !movieObject.isNull("backdrop_path")) {
                        backdropPath = movieObject.getString("backdrop_path");
                    } else if (movieObject.has("poster_path") && !movieObject.isNull("poster_path")) {
                        backdropPath = movieObject.getString("poster_path");
                    }
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + backdropPath;
                    runOnUiThread(() -> Glide.with(this).load(imageUrl).into(movieImageView));
                    new Thread(() -> {
                        try {
                            String trailerUrl = "https://api.themoviedb.org/3/movie/" + id.get() + "/videos?api_key=a86630d58496c309671ddb777faafd1e";
                            URL trailerApiUrl = new URL(trailerUrl);
                            HttpURLConnection trailerConnection = (HttpURLConnection) trailerApiUrl.openConnection();
                            trailerConnection.setRequestMethod("GET");

                            BufferedReader trailerReader = new BufferedReader(new InputStreamReader(trailerConnection.getInputStream()));
                            StringBuilder trailerResponse = new StringBuilder();
                            String trailerLine;

                            while ((trailerLine = trailerReader.readLine()) != null) {
                                trailerResponse.append(trailerLine);
                            }
                            trailerReader.close();

                            JSONObject trailerJsonResponse = new JSONObject(trailerResponse.toString());
                            JSONArray trailerResults = trailerJsonResponse.getJSONArray("results");
                            for (int i = 0; i < trailerResults.length(); i++) {
                                JSONObject trailerObject = trailerResults.getJSONObject(i);
                                if (trailerObject.has("type") && trailerObject.getString("type").equalsIgnoreCase("Trailer")) {
                                    trailerKey.set(trailerObject.getString("key"));
                                    break;
                                }
                            }
                            if (trailerKey.get().isEmpty()) {
                                runOnUiThread(() -> {
                                    Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
                                });
                            }
                            else {
                                runOnUiThread(() -> {
                                    if (!trailerKey.get().isEmpty()) {
                                        trailerContainer.setOnClickListener(v -> {
                                            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + trailerKey.get()));
                                            startActivity(youtubeIntent);
                                        });
                                    }
                                });
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
        else if (Objects.equals(category, "Popular")) {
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

                    JSONObject movieObject = results.getJSONObject(index.get());

                    String title = movieObject.optString("original_title", "Unknown Title");
                    String date = movieObject.optString("release_date", "N/A");
                    runOnUiThread(() -> {
                        imageNameTextView.setText(title);

                        if (!date.equals("N/A") && date.length() >= 4) {
                            releasedate.setText(date.substring(0, 4));
                        } else {
                            releasedate.setText("");
                        }
                    });
                    id.set(movieObject.getInt("id"));
                    loadSampleData(id);
                    String disc=movieObject.getString("overview");
                    runOnUiThread(()->discirption.setText(disc));
                    double ratings=movieObject.getDouble("vote_average") ;
                    ratings/=2;
                    String formattedRating = String.format(Locale.getDefault(), "%.1f/5", ratings);
                    runOnUiThread(()->rating.setText(formattedRating));
                    genres = fetchGenresByMovieId(id);
                    runOnUiThread(()->genreAdapter = new GenreAdapter(genres));
                    runOnUiThread(()->recyclerViewGenres.setAdapter(genreAdapter));
                    runOnUiThread(()->releasedate.setText(date.substring(0,4)));
                    String backdropPath = null;
                    if (movieObject.has("backdrop_path") && !movieObject.isNull("backdrop_path")) {
                        backdropPath = movieObject.getString("backdrop_path");
                    } else if (movieObject.has("poster_path") && !movieObject.isNull("poster_path")) {
                        backdropPath = movieObject.getString("poster_path");
                    }
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + backdropPath;
                    runOnUiThread(() -> Glide.with(this).load(imageUrl).into(movieImageView));
                    new Thread(() -> {
                        try {
                            String trailerUrl = "https://api.themoviedb.org/3/movie/" + id.get() + "/videos?api_key=a86630d58496c309671ddb777faafd1e";
                            URL trailerApiUrl = new URL(trailerUrl);
                            HttpURLConnection trailerConnection = (HttpURLConnection) trailerApiUrl.openConnection();
                            trailerConnection.setRequestMethod("GET");

                            BufferedReader trailerReader = new BufferedReader(new InputStreamReader(trailerConnection.getInputStream()));
                            StringBuilder trailerResponse = new StringBuilder();
                            String trailerLine;

                            while ((trailerLine = trailerReader.readLine()) != null) {
                                trailerResponse.append(trailerLine);
                            }
                            trailerReader.close();

                            JSONObject trailerJsonResponse = new JSONObject(trailerResponse.toString());
                            JSONArray trailerResults = trailerJsonResponse.getJSONArray("results");
                            for (int i = 0; i < trailerResults.length(); i++) {
                                JSONObject trailerObject = trailerResults.getJSONObject(i);
                                if (trailerObject.has("type") && trailerObject.getString("type").equalsIgnoreCase("Trailer")) {
                                    trailerKey.set(trailerObject.getString("key"));
                                    break;
                                }
                            }

                            if (trailerKey.get().isEmpty()) {
                                runOnUiThread(() -> {
                                    Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
                                });
                            }
                            else {
                                runOnUiThread(() -> {
                                    if (!trailerKey.get().isEmpty()) {
                                        trailerContainer.setOnClickListener(v -> {
                                            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + trailerKey.get()));
                                            startActivity(youtubeIntent);
                                        });
                                    }
                                });
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        }
        else if (Objects.equals(category, "Top Rated")) {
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
                    JSONObject movieObject = results.getJSONObject(index.get());

                    String title = movieObject.optString("original_title", "Unknown Title");
                    String date = movieObject.optString("release_date", "N/A");
                    runOnUiThread(() -> {
                        imageNameTextView.setText(title);

                        if (!date.equals("N/A") && date.length() >= 4) {
                            releasedate.setText(date.substring(0, 4));
                        } else {
                            releasedate.setText("");
                        }
                    });
                    id.set(movieObject.getInt("id"));
                    loadSampleData(id);
                    String disc=movieObject.getString("overview");
                    runOnUiThread(()->discirption.setText(disc));
                    double ratings=movieObject.getDouble("vote_average") ;
                    ratings/=2;
                    String formattedRating = String.format(Locale.getDefault(), "%.1f/5", ratings);
                    runOnUiThread(()->rating.setText(formattedRating));
                    genres = fetchGenresByMovieId(id);
                    runOnUiThread(()->genreAdapter = new GenreAdapter(genres));
                    runOnUiThread(()->recyclerViewGenres.setAdapter(genreAdapter));
                    runOnUiThread(()->releasedate.setText(date.substring(0,4)));
                    String backdropPath = null;
                    if (movieObject.has("backdrop_path") && !movieObject.isNull("backdrop_path")) {
                        backdropPath = movieObject.getString("backdrop_path");
                    } else if (movieObject.has("poster_path") && !movieObject.isNull("poster_path")) {
                        backdropPath = movieObject.getString("poster_path");
                    }
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + backdropPath;
                    runOnUiThread(() -> Glide.with(this).load(imageUrl).into(movieImageView));

                    new Thread(() -> {
                        try {
                            String trailerUrl = "https://api.themoviedb.org/3/movie/" + id.get() + "/videos?api_key=a86630d58496c309671ddb777faafd1e";
                            URL trailerApiUrl = new URL(trailerUrl);
                            HttpURLConnection trailerConnection = (HttpURLConnection) trailerApiUrl.openConnection();
                            trailerConnection.setRequestMethod("GET");

                            BufferedReader trailerReader = new BufferedReader(new InputStreamReader(trailerConnection.getInputStream()));
                            StringBuilder trailerResponse = new StringBuilder();
                            String trailerLine;

                            while ((trailerLine = trailerReader.readLine()) != null) {
                                trailerResponse.append(trailerLine);
                            }
                            trailerReader.close();

                            JSONObject trailerJsonResponse = new JSONObject(trailerResponse.toString());
                            JSONArray trailerResults = trailerJsonResponse.getJSONArray("results");
                            for (int i = 0; i < trailerResults.length(); i++) {
                                JSONObject trailerObject = trailerResults.getJSONObject(i);
                                if (trailerObject.has("type") && trailerObject.getString("type").equalsIgnoreCase("Trailer")) {
                                    trailerKey.set(trailerObject.getString("key"));
                                    break;
                                }
                            }
                            if (trailerKey.get().isEmpty()) {
                                runOnUiThread(() -> {
                                    Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
                                });
                            }
                            else {
                                runOnUiThread(() -> {
                                    if (!trailerKey.get().isEmpty()) {
                                        trailerContainer.setOnClickListener(v -> {
                                            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + trailerKey.get()));
                                            startActivity(youtubeIntent);
                                        });
                                    }
                                });

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        }
        else if (Objects.equals(category, "Upcoming")) {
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

                    JSONObject movieObject = results.getJSONObject(index.get());

                    String title = movieObject.optString("original_title", "Unknown Title");
                    String date = movieObject.optString("release_date", "N/A");
                    runOnUiThread(() -> {
                        imageNameTextView.setText(title);

                        if (!date.equals("N/A") && date.length() >= 4) {
                            releasedate.setText(date.substring(0, 4));
                        } else {
                            releasedate.setText("");
                        }
                    });
                    id.set(movieObject.getInt("id"));
                    loadSampleData(id);
                    String disc=movieObject.getString("overview");
                    runOnUiThread(()->discirption.setText(disc));
                    double ratings=movieObject.getDouble("vote_average") ;
                    ratings/=2;
                    String formattedRating = String.format(Locale.getDefault(), "%.1f/5", ratings);
                    runOnUiThread(()->rating.setText(formattedRating));
                    genres = fetchGenresByMovieId(id);
                    runOnUiThread(()->genreAdapter = new GenreAdapter(genres));
                    runOnUiThread(()->recyclerViewGenres.setAdapter(genreAdapter));
                    runOnUiThread(()->releasedate.setText(date.substring(0,4)));
                    String backdropPath = null;
                    if (movieObject.has("backdrop_path") && !movieObject.isNull("backdrop_path")) {
                        backdropPath = movieObject.getString("backdrop_path");
                    } else if (movieObject.has("poster_path") && !movieObject.isNull("poster_path")) {
                        backdropPath = movieObject.getString("poster_path");
                    }
                    String imageUrl = "https://image.tmdb.org/t/p/w500" + backdropPath;
                    runOnUiThread(() -> Glide.with(this).load(imageUrl).into(movieImageView));
                    new Thread(() -> {
                        try {
                            String trailerUrl = "https://api.themoviedb.org/3/movie/" + id.get() + "/videos?api_key=a86630d58496c309671ddb777faafd1e";
                            URL trailerApiUrl = new URL(trailerUrl);
                            HttpURLConnection trailerConnection = (HttpURLConnection) trailerApiUrl.openConnection();
                            trailerConnection.setRequestMethod("GET");

                            BufferedReader trailerReader = new BufferedReader(new InputStreamReader(trailerConnection.getInputStream()));
                            StringBuilder trailerResponse = new StringBuilder();
                            String trailerLine;

                            while ((trailerLine = trailerReader.readLine()) != null) {
                                trailerResponse.append(trailerLine);
                            }
                            trailerReader.close();

                            JSONObject trailerJsonResponse = new JSONObject(trailerResponse.toString());
                            JSONArray trailerResults = trailerJsonResponse.getJSONArray("results");
                            for (int i = 0; i < trailerResults.length(); i++) {
                                JSONObject trailerObject = trailerResults.getJSONObject(i);
                                if (trailerObject.has("type") && trailerObject.getString("type").equalsIgnoreCase("Trailer")) {
                                    trailerKey.set(trailerObject.getString("key"));
                                    break;
                                }
                            }

                            if (trailerKey.get().isEmpty()) {
                                runOnUiThread(() -> {
                                    Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
                                });
                            }
                            else {
                                runOnUiThread(() -> {
                                    if (!trailerKey.get().isEmpty()) {
                                        trailerContainer.setOnClickListener(v -> {
                                            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + trailerKey.get()));
                                            startActivity(youtubeIntent);
                                        });
                                    }
                                });
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        }
    }

    public static List<String> fetchGenresByMovieId(AtomicInteger movieId) {
        List<String> genres = new ArrayList<>();
        try {

            String apiUrl = "https://api.themoviedb.org/3/movie/"+ movieId + "?api_key=" + "a86630d58496c309671ddb777faafd1e";
            URL url = new URL(apiUrl);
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
            JSONArray genresArray = jsonResponse.getJSONArray("genres");
            for (int i = 0; i < genresArray.length(); i++) {
                JSONObject genre = genresArray.getJSONObject(i);
                genres.add(genre.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return genres;
    }

    private void loadSampleData(AtomicInteger id) {
        directorsList = new ArrayList<>();
        writersList = new ArrayList<>();
        castList = new ArrayList<>();

        try {
            String apiUrl = "https://api.themoviedb.org/3/movie/" + id + "/credits?api_key=a86630d58496c309671ddb777faafd1e";
            URL url = new URL(apiUrl);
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
            JSONArray castarray = jsonResponse.optJSONArray("cast");
            JSONArray genresArray = jsonResponse.optJSONArray("crew");

            if (castarray != null) {
                for (int i = 0; i < castarray.length(); i++) {
                    JSONObject castMember = castarray.getJSONObject(i);
                    String castName = castMember.optString("name", "Unknown Cast");
                    String castProfilePath = castMember.optString("profile_path", null);

                    if (castProfilePath == null || castProfilePath.equals("null")) {
                        castList.add(new MemberModel(castName, "null"));
                    } else {
                        castList.add(new MemberModel(castName, "https://image.tmdb.org/t/p/original" + castProfilePath));
                    }
                }
            } else {
                castList.add(new MemberModel("No cast information available", "null"));
            }

            if (genresArray != null) {
                for (int i = 0; i < genresArray.length(); i++) {
                    JSONObject crewMember = genresArray.getJSONObject(i);
                    String department = crewMember.optString("department", "Unknown Department");
                    String job = crewMember.optString("job", "Unknown Job");
                    String name = crewMember.optString("name", "Unknown Person");
                    String profilePath = crewMember.optString("profile_path", null);
                    if ("Directing".equals(department) && "Director".equals(job)) {
                        if (profilePath == null || profilePath.equals("null")) {
                            directorsList.add(new MemberModel(name, "null"));
                        } else {
                            directorsList.add(new MemberModel(name, "https://image.tmdb.org/t/p/original" + profilePath));
                        }
                    }
                    if ("Writing".equals(department) && (job.equals("Writer") || job.equals("Novel") || job.equals("Screenplay"))) {
                        if (profilePath == null || profilePath.equals("null")) {
                            writersList.add(new MemberModel(name, "null"));
                        } else {
                            writersList.add(new MemberModel(name, "https://image.tmdb.org/t/p/original" + profilePath));
                        }
                    }
                }
            } else {
                directorsList.add(new MemberModel("No directors information available", "null"));
                writersList.add(new MemberModel("No writers information available", "null"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        runOnUiThread(() -> setupRecyclerViews());
    }




    private void setupRecyclerViews() {
        recyclerViewDirectors.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        directorsAdapter = new MemberAdapter(directorsList);
        recyclerViewDirectors.setAdapter(directorsAdapter);
        recyclerViewWriters.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        writersAdapter = new MemberAdapter(writersList);
        recyclerViewWriters.setAdapter(writersAdapter);
        recyclerViewCast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        castAdapter = new MemberAdapter(castList);
        recyclerViewCast.setAdapter(castAdapter);
    }
}
