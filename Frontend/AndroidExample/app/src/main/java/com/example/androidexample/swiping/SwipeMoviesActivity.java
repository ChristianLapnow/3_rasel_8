package com.example.androidexample.swiping;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.movie.Movie;
import com.example.androidexample.network.ApiConfig;
import com.example.androidexample.network.VolleySingleton;
import com.example.androidexample.network.WebSocketListener;
import com.example.androidexample.network.WebSocketManager;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SwipeMoviesActivity extends AppCompatActivity implements WebSocketListener {

    private static final String TAG = "SwipeMoviesActivity";

    // UI
    private TextView titleText, descriptionText, genreText;
    private Button likeBtn, dislikeBtn;
    private View movieCard;
    private TextView labelLike, labelNope;

    // Animations
    private Animation cardPopInAnim, cardFloatAnim, likePulseAnim, dislikeShakeAnim;

    // Gesture detector for swipe
    private GestureDetectorCompat gestureDetector;

    // Data
    private final List<Movie> movies = new ArrayList<>();
    private int currentIndex = 0;

    private long currentUserId;
    private String currentUsername;
    private String currentSessionId = null;     // UUID from backend
    private long currentFriendshipId = -1;      // Lobby / group id

    private final List<Movie> likedMovies = new ArrayList<>();
    private final List<Movie> dislikedMovies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_swipe_movies);

        // Find views
        titleText       = findViewById(R.id.movie_title);
        descriptionText = findViewById(R.id.movie_description);
        genreText       = findViewById(R.id.movie_genre);
        likeBtn         = findViewById(R.id.like_btn);
        dislikeBtn      = findViewById(R.id.dislike_btn);
        movieCard       = findViewById(R.id.movie_card);
        labelLike       = findViewById(R.id.label_like);
        labelNope       = findViewById(R.id.label_nope);

        // Load animations
        cardPopInAnim    = AnimationUtils.loadAnimation(this, R.anim.card_pop_in);
        cardFloatAnim    = AnimationUtils.loadAnimation(this, R.anim.card_float);
        likePulseAnim    = AnimationUtils.loadAnimation(this, R.anim.like_button_pulse);
        dislikeShakeAnim = AnimationUtils.loadAnimation(this, R.anim.dislike_button_shake);

        // Idle float
        if (movieCard != null) {
            movieCard.startAnimation(cardFloatAnim);
        }

        // Load user info
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = Long.parseLong(prefs.getString("USER_ID", "1"));
        currentUsername = prefs.getString("USERNAME", "Unknown");

        Log.d(TAG, "Logged in as username=" + currentUsername + " userId=" + currentUserId);

        // Read extras from LobbyActivity
        currentSessionId = getIntent().getStringExtra("SWIPE_SESSION_ID");
        currentFriendshipId = getIntent().getLongExtra("FRIENDSHIP_ID", -1);

        Log.d(TAG, "Swipe launched with SWIPE_SESSION_ID=" + currentSessionId +
                " friendshipId=" + currentFriendshipId);

        // Decide how to get a session:
        //  - If lobby already gave us swipeSessionId, use it directly.
        //  - Otherwise, fall back to POST /swipe/start/{friendshipId}
        if (currentSessionId != null && !currentSessionId.isEmpty()) {
            connectWebSocket();   // ✅ Use existing session from lobby START
        } else if (currentFriendshipId != -1) {
            startSwipeSession(currentFriendshipId);  // Fallback path
        } else {
            Toast.makeText(this, "Missing swipe session info", Toast.LENGTH_LONG).show();
        }

        // Fetch movies
        fetchMoviesFromBackend();

        // Buttons
        likeBtn.setOnClickListener(v -> {
            v.startAnimation(likePulseAnim);
            swipeRight();
        });

        dislikeBtn.setOnClickListener(v -> {
            v.startAnimation(dislikeShakeAnim);
            swipeLeft();
        });

        // Gesture detector for flings on card
        gestureDetector = new GestureDetectorCompat(this,
                new GestureDetector.SimpleOnGestureListener() {
                    private static final int SWIPE_THRESHOLD = 100;
                    private static final int SWIPE_VELOCITY_THRESHOLD = 100;

                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;

                        float diffX = e2.getX() - e1.getX();
                        float diffY = e2.getY() - e1.getY();

                        if (Math.abs(diffX) > Math.abs(diffY)
                                && Math.abs(diffX) > SWIPE_THRESHOLD
                                && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                            if (diffX > 0) {
                                swipeRight();
                            } else {
                                swipeLeft();
                            }
                            return true;
                        }
                        return false;
                    }
                });

        if (movieCard != null) {
            movieCard.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
        }
    }

    // 🔁 Swipe helpers

    private void swipeRight() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;

        if (labelLike != null) {
            labelLike.setAlpha(0f);
            labelLike.animate().alpha(1f).setDuration(120).start();
        }
        animateCard(1, this::handleLike);
    }

    private void swipeLeft() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;

        if (labelNope != null) {
            labelNope.setAlpha(0f);
            labelNope.animate().alpha(1f).setDuration(120).start();
        }
        animateCard(-1, this::handleDislike);
    }

    private void animateCard(int direction, Runnable endAction) {
        if (movieCard == null) {
            endAction.run();
            return;
        }

        float width = movieCard.getWidth();
        if (width == 0) {
            width = getResources().getDisplayMetrics().widthPixels;
        }

        movieCard.animate()
                .translationX(direction * width)
                .rotation(direction * 15f)
                .alpha(0f)
                .setDuration(220)
                .withEndAction(() -> {
                    movieCard.setTranslationX(0f);
                    movieCard.setRotation(0f);
                    movieCard.setAlpha(1f);

                    if (labelLike != null) labelLike.setAlpha(0f);
                    if (labelNope != null) labelNope.setAlpha(0f);

                    endAction.run();
                })
                .start();
    }

    // ✅ Start swipe session (fallback if lobby didn't give us one)
    private void startSwipeSession(long friendshipId) {
        String url = ApiConfig.BASE_URL + "swipe/start/" + friendshipId;
        Log.d(TAG, "🎬 Starting swipe session: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    currentSessionId = response.optString("id", null);
                    Log.d(TAG, "✅ Swipe session started: ID=" + currentSessionId);

                    if (currentSessionId != null) {
                        connectWebSocket();
                    } else {
                        Log.e(TAG, "❌ No session ID returned from backend");
                    }
                },
                error -> {
                    Log.e(TAG, "❌ Failed to start swipe session", error);
                    Toast.makeText(this, "Failed to start swipe session", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Finish swipe session
    private void finishSwipeSession() {
        if (currentSessionId == null) {
            Log.w(TAG, "⚠️ No active swipe session to finish.");
            return;
        }

        String url = ApiConfig.BASE_URL + "swipe/finish/" + currentSessionId;
        Log.d(TAG, "🏁 Finishing swipe session: " + url);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> Log.d(TAG, "✅ Swipe session finished successfully: " + response),
                error -> {
                    Log.e(TAG, "❌ Failed to finish swipe session", error);
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        Log.e(TAG, "Error code: " + error.networkResponse.statusCode);
                        Log.e(TAG, "Error body: " + new String(error.networkResponse.data));
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Connect WebSocket using SWIPE_SESSION_ID + USERNAME
    private void connectWebSocket() {
        if (currentSessionId == null) {
            Log.e(TAG, "connectWebSocket called with null sessionId");
            return;
        }

        WebSocketManager manager = WebSocketManager.getInstance();
        manager.setWebSocketListener(this);

        String baseHost;
        if (ApiConfig.BASE_URL.contains("10.0.2.2")) {
            baseHost = "10.0.2.2";
        } else {
            baseHost = ApiConfig.BASE_URL
                    .replace("http://", "")
                    .replace("https://", "")
                    .split(":")[0];
        }

        // 🔑 This MUST be {swipeSessionId}/{username} per backend spec
        String encodedUsername = Uri.encode(currentUsername);
        String socketUrl = "ws://" + baseHost + ":8080/swipe/" + currentSessionId + "/" + encodedUsername;

        Log.d(TAG, "🌐 Connecting to WebSocket: " + socketUrl);
        manager.connectWebSocket(socketUrl);
    }

    // ✅ Handle Like
    private void handleLike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        likedMovies.add(current);

        WebSocketManager.getInstance().sendMessage("LIKE:" + current.getId());
        Log.d(TAG, "➡️ Sent LIKE for movie " + current.getId());

        persistLikedMovie(currentUserId, current.getId());

        Toast.makeText(this, "❤️ Liked " + current.getTitle(), Toast.LENGTH_SHORT).show();
        nextMovie();
    }

    // ✅ Handle Dislike
    private void handleDislike() {
        if (movies.isEmpty() || currentIndex >= movies.size()) return;
        Movie current = movies.get(currentIndex);
        dislikedMovies.add(current);

        WebSocketManager.getInstance().sendMessage("DISLIKE:" + current.getId());
        Log.d(TAG, "➡️ Sent DISLIKE for movie " + current.getId());

        nextMovie();
    }

    // ✅ Persist liked movie via HTTP
    private void persistLikedMovie(long userId, long movieId) {
        String url = ApiConfig.ADD_LIKED_MOVIE + userId + "/add/" + movieId;
        Log.d(TAG, "📡 Saving liked movie: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> Log.d(TAG, "✅ Saved liked movie " + movieId + ": " + response),
                error -> {
                    String msg = (error.networkResponse != null && error.networkResponse.data != null)
                            ? "Error " + error.networkResponse.statusCode + ": " + new String(error.networkResponse.data)
                            : "Network error: " + error.toString();
                    Log.e(TAG, "❌ Failed to save liked movie: " + msg);
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    // ✅ Fetch movies
    private void fetchMoviesFromBackend() {
        String url = ApiConfig.GET_ALL_MOVIES;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    movies.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject movieJson = response.getJSONObject(i);
                            int id = movieJson.optInt("id", -1);
                            String title = movieJson.optString("title", "Untitled");
                            String genre = movieJson.optString("genre", "Unknown");
                            String description = movieJson.optString("description", "No description");
                            movies.add(new Movie(id, title, genre, description));
                        }

                        Collections.shuffle(movies);
                        if (!movies.isEmpty()) showCurrentMovie();

                    } catch (JSONException e) {
                        Log.e(TAG, "❌ JSON parse error: " + e.getMessage());
                        Toast.makeText(this, "Error parsing movies", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "❌ Failed to fetch movies: " + error.toString());
                    Toast.makeText(this, "Failed to fetch movies", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void showCurrentMovie() {
        if (currentIndex < movies.size()) {
            Movie m = movies.get(currentIndex);
            titleText.setText(m.getTitle());
            descriptionText.setText(m.getDescription());
            if (genreText != null) {
                genreText.setText(m.getGenre());
            }

            if (labelLike != null) labelLike.setAlpha(0f);
            if (labelNope != null) labelNope.setAlpha(0f);

            if (movieCard != null) {
                movieCard.startAnimation(cardPopInAnim);
            }
        } else {
            showSummaryDialog();
        }
    }

    private void nextMovie() {
        currentIndex++;
        if (currentIndex < movies.size()) {
            showCurrentMovie();
        } else {
            WebSocketManager.getInstance().sendMessage("DONE");
            finishSwipeSession();
            showSummaryDialog();
        }
    }

    private void showSummaryDialog() {
        StringBuilder summary = new StringBuilder();
        summary.append("👍 Liked Movies:\n");
        if (likedMovies.isEmpty()) summary.append("None\n");
        else for (Movie m : likedMovies) summary.append("• ").append(m.getTitle()).append("\n");

        summary.append("\n👎 Disliked Movies:\n");
        if (dislikedMovies.isEmpty()) summary.append("None\n");
        else for (Movie m : dislikedMovies) summary.append("• ").append(m.getTitle()).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("🎬 Swipe Summary")
                .setMessage(summary.toString())
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    // ✅ WebSocketListener implementation

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.d(TAG, "✅ WebSocket connected");
    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.d(TAG, "📩 WS message: " + message);
        runOnUiThread(() -> {
            if (message.startsWith("LIKE_UPDATE")) {
                Toast.makeText(this, "👍 Someone liked a movie!", Toast.LENGTH_SHORT).show();
            } else if (message.startsWith("SESSION_COMPLETED")) {
                Toast.makeText(this, "🎬 Session completed!", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.w(TAG, "⚠️ WebSocket closed: code=" + code + " reason=" + reason + " remote=" + remote);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e(TAG, "❌ WebSocket error", ex);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        WebSocketManager.getInstance().removeWebSocketListener();
        WebSocketManager.getInstance().disconnectWebSocket();
    }
}
