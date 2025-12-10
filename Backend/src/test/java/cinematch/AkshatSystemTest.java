package cinematch;

import cinematch.FavoriteMovies.FavoriteMovie;
import cinematch.FavoriteMovies.FavoriteMovieRepository;
import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipController;
import cinematch.Friends.FriendshipRepository;
import cinematch.LikedMovies.LikedMovieRepository;
import cinematch.Messages.Chat;
import cinematch.Messages.ChatController;
import cinematch.Messages.ChatRepository;
import cinematch.Messages.Message;
import cinematch.Messages.MessageRepository;
import cinematch.Lobby.LobbySocket;
import cinematch.Movies.Movie;
import cinematch.Movies.MovieController;
import cinematch.Movies.MovieRepository;
import cinematch.Swiping.SwipeMovieVote;
import cinematch.Swiping.SwipeMovieVoteRepository;
import cinematch.Swiping.SwipeSession;
import cinematch.Swiping.SwipeSessionController;
import cinematch.Swiping.SwipeSessionRepository;
import cinematch.Swiping.SwipeSocket;
import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Messages.ChatSocket;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AkshatSystemTest {

    @LocalServerPort
    int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private FriendshipController friendshipController;

    @Autowired
    private ChatController chatController;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private MovieController movieController;

    @Autowired
    private FavoriteMovieRepository favoriteMovieRepository;

    @Autowired
    private LikedMovieRepository likedMovieRepository;

    @Autowired
    private SwipeSessionRepository swipeSessionRepository;

    @Autowired
    private SwipeSessionController swipeSessionController;

    @Autowired
    private SwipeMovieVoteRepository swipeMovieVoteRepository;

    @Autowired
    private SwipeSocket autowiredSwipeSocket;

    @Before
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    private String uniqueName(String base) {
        return base + "_" + System.nanoTime();
    }

    private int createTestUser(String name, String password) {
        String body = """
            {
              "name": "%s",
              "password": "%s"
            }
            """.formatted(name, password);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post("/api/users/");

        assertEquals(200, response.getStatusCode());

        try {
            JSONObject obj = new JSONObject(response.getBody().asString());
            return obj.getInt("id");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private long createTestMovie(String title, String director, String genre) {
        String body = """
            {
              "title": "%s",
              "director": "%s",
              "genre": "%s"
            }
            """.formatted(title, director, genre);

        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post("/api/movie/");

        assertEquals(200, response.getStatusCode());

        try {
            JSONObject obj = new JSONObject(response.getBody().asString());
            return obj.getLong("id");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void createUserAndLogin_success() {
        String username = uniqueName("systemUser");
        String password = "Password123!";

        int userId = createTestUser(username, password);
        assertTrue(userId > 0);

        Response loginResponse = RestAssured.given()
                .when()
                .get("/api/users/login?username=" + username + "&password=" + password);

        assertEquals(200, loginResponse.getStatusCode());

        try {
            JSONObject obj = new JSONObject(loginResponse.getBody().asString());
            assertEquals(userId, obj.getInt("id"));
            assertEquals(username, obj.getString("name"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void updateUserInfoAndCheck_success() {
        String originalName = uniqueName("originalName");
        int userId = createTestUser(originalName, "oldPass");

        String updateBody = """
            {
              "name": "updatedName",
              "password": "newPass"
            }
            """;

        Response updateResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(updateBody)
                .when()
                .put("/api/users/updateInfo/" + userId);

        assertEquals(200, updateResponse.getStatusCode());
        assertEquals("{\"message\":\"success\"}", updateResponse.getBody().asString());

        Response getResponse = RestAssured.given()
                .when()
                .get("/api/users/" + userId);

        assertEquals(200, getResponse.getStatusCode());

        try {
            JSONObject obj = new JSONObject(getResponse.getBody().asString());
            assertEquals("updatedName", obj.getString("name"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addQueryAndDeleteMovie_success() {
        long movieId = createTestMovie("SystemTestMovie", "SystemDirector", "SystemGenre");

        Response byIdResponse = RestAssured.given()
                .when()
                .get("/api/movie/id/" + movieId);

        assertEquals(200, byIdResponse.getStatusCode());
        try {
            JSONObject obj = new JSONObject(byIdResponse.getBody().asString());
            assertEquals("SystemTestMovie", obj.getString("title"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        String editBody = """
            {
              "id": %d,
              "title": "SystemTestMovie",
              "director": "NewDirector",
              "genre": "NewGenre"
            }
            """.formatted(movieId);

        Response editResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(editBody)
                .when()
                .put("/api/movie/editMovie");

        assertEquals(200, editResponse.getStatusCode());

        Response deleteResponse = RestAssured.given()
                .when()
                .delete("/api/movie/id/" + movieId);

        assertEquals(200, deleteResponse.getStatusCode());

        Response afterDelete = RestAssured.given()
                .when()
                .get("/api/movie/id/" + movieId);

        String body = afterDelete.getBody().asString();
        assertTrue(body.equals("") || body.equals("null"));
    }

    @Test
    public void favoriteMovies_fullFlow_success() {
        String username = uniqueName("favUser");
        int userId = createTestUser(username, "favPass");
        long movieId = createTestMovie("FavMovie", "FavDirector", "FavGenre");

        Response addFavResponse = RestAssured.given()
                .when()
                .post("/api/favoriteMovies/" + userId + "/add/" + movieId);

        assertEquals(200, addFavResponse.getStatusCode());

        Response listResponse = RestAssured.given()
                .when()
                .get("/api/favoriteMovies/" + userId);

        assertEquals(200, listResponse.getStatusCode());

        try {
            JSONArray arr = new JSONArray(listResponse.getBody().asString());
            assertEquals(1, arr.length());
            JSONObject movieObj = arr.getJSONObject(0);
            assertEquals("FavMovie", movieObj.getString("title"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        Response deleteResponse = RestAssured.given()
                .when()
                .delete("/api/favoriteMovies/" + userId + "/remove/" + movieId);

        assertEquals(200, deleteResponse.getStatusCode());

        Response listAfterDelete = RestAssured.given()
                .when()
                .get("/api/favoriteMovies/" + userId);

        assertEquals(200, listAfterDelete.getStatusCode());
        try {
            JSONArray arr = new JSONArray(listAfterDelete.getBody().asString());
            assertEquals(0, arr.length());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void likedMovies_fullFlow_success() {
        String username = uniqueName("likedUser");
        int userId = createTestUser(username, "likedPass");
        long movieId = createTestMovie("LikedMovie", "LikedDirector", "LikedGenre");

        Response addLikedResponse = RestAssured.given()
                .when()
                .post("/api/likedMovies/" + userId + "/add/" + movieId);

        assertEquals(200, addLikedResponse.getStatusCode());

        long likedId;
        try {
            JSONObject obj = new JSONObject(addLikedResponse.getBody().asString());
            likedId = obj.getLong("id");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        Response listResponse = RestAssured.given()
                .when()
                .get("/api/likedMovies/" + userId);

        assertEquals(200, listResponse.getStatusCode());
        try {
            JSONArray arr = new JSONArray(listResponse.getBody().asString());
            assertEquals(1, arr.length());
            JSONObject movieObj = arr.getJSONObject(0);
            assertEquals("LikedMovie", movieObj.getString("title"));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        Response deleteResponse = RestAssured.given()
                .when()
                .delete("/api/likedMovies/" + userId + "/remove/" + likedId);

        assertEquals(200, deleteResponse.getStatusCode());

        Response listAfterDelete = RestAssured.given()
                .when()
                .get("/api/likedMovies/" + userId);

        assertEquals(200, listAfterDelete.getStatusCode());
        try {
            JSONArray arr = new JSONArray(listAfterDelete.getBody().asString());
            assertEquals(0, arr.length());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- extra Movie controller coverage ----------

    @Test
    public void movieController_additionalQueries_success() {
        Movie m1 = new Movie();
        m1.setTitle(uniqueName("TitleA"));
        m1.setDirector("DirA");
        m1.setGenre("GenreA");
        movieRepository.save(m1);

        Movie m2 = new Movie();
        m2.setTitle(uniqueName("TitleB"));
        m2.setDirector("DirB");
        m2.setGenre("GenreB");
        movieRepository.save(m2);

        List<Movie> all = movieController.getAllMovies();
        assertTrue(all.size() >= 2);

        Movie byTitle = movieController.getMovieByTitle(m1.getTitle());
        assertNotNull(byTitle);
        assertEquals(m1.getTitle(), byTitle.getTitle());

        List<Movie> byDirector = movieController.getMovieByDirector("DirA");
        assertFalse(byDirector.isEmpty());

        List<Movie> byGenre = movieController.getMovieByGenre("GenreB");
        assertFalse(byGenre.isEmpty());

        Movie deleted = movieController.deleteMovieByTitle(m2.getTitle());
        assertNotNull(deleted);
    }


    // ---------- Chat socket coverage (direct method call with mocks) ----------

    @Test
    public void chatSocket_persistsMessages_success() throws Exception {
        int u1Id = createTestUser(uniqueName("socketChatU1"), "p1");
        int u2Id = createTestUser(uniqueName("socketChatU2"), "p2");

        User u1 = userRepository.findById(u1Id);
        User u2 = userRepository.findById(u2Id);

        Friendship friendship = new Friendship(Arrays.asList(u1, u2));
        friendshipRepository.save(friendship);
        long friendshipId = friendship.getId();

        ChatSocket chatSocket = new ChatSocket();
        chatSocket.setMessageRepository(messageRepository);
        chatSocket.setChatRepository(chatRepository);
        chatSocket.setFriendshipRepository(friendshipRepository);

        Session s1 = Mockito.mock(Session.class);
        Session s2 = Mockito.mock(Session.class);
        RemoteEndpoint.Basic remote1 = Mockito.mock(RemoteEndpoint.Basic.class);
        RemoteEndpoint.Basic remote2 = Mockito.mock(RemoteEndpoint.Basic.class);
        when(s1.getBasicRemote()).thenReturn(remote1);
        when(s2.getBasicRemote()).thenReturn(remote2);

        chatSocket.onOpen(s1, friendshipId, "User1");
        chatSocket.onOpen(s2, friendshipId, "User2");

        chatSocket.onMessage(s1, friendshipId, "hello");
        chatSocket.onMessage(s2, friendshipId, "hi");

        chatSocket.onClose(s1, friendshipId);

        Chat storedChat = chatRepository.findByFriendshipId(friendshipId);
        assertNotNull(storedChat);
        List<Message> messages = messageRepository.findByChat_Id(storedChat.getId());
        assertEquals(2, messages.size());
    }

    // ---------- Lobby socket coverage (pure in memory) ----------

    @Test
    public void lobbySocket_basicFlow_success() throws Exception {
        LobbySocket lobbySocket = new LobbySocket();

        Session s1 = mock(Session.class);
        Session s2 = mock(Session.class);
        RemoteEndpoint.Basic r1 = mock(RemoteEndpoint.Basic.class);
        RemoteEndpoint.Basic r2 = mock(RemoteEndpoint.Basic.class);

        when(s1.getBasicRemote()).thenReturn(r1);
        when(s2.getBasicRemote()).thenReturn(r2);
        when(s1.isOpen()).thenReturn(true);
        when(s2.isOpen()).thenReturn(true);

        String lobbyId = "lobby-" + System.nanoTime();

        lobbySocket.onOpen(s1, lobbyId, "adminUser");
        lobbySocket.onOpen(s2, lobbyId, "memberUser");

        lobbySocket.onMessage("{\"type\":\"READY\"}", s1, lobbyId, "adminUser");
        lobbySocket.onMessage("{\"type\":\"READY\"}", s2, lobbyId, "memberUser");

        lobbySocket.onMessage("{\"type\":\"START\"}", s1, lobbyId, "adminUser");

        lobbySocket.onClose(s2, lobbyId, "memberUser");

        verify(r1, atLeastOnce()).sendText(Mockito.anyString());
        verify(r2, atLeastOnce()).sendText(Mockito.anyString());
    }

    // ---------- Favorite movie controller extra direct coverage ----------

    @Test
    public void favoriteMovieController_directUsage_success() {
        int uId = createTestUser(uniqueName("favDirectU"), "p1");
        User u = userRepository.findById(uId);

        Movie m = new Movie();
        m.setTitle(uniqueName("FavDirectMovie"));
        m.setDirector("DirZ");
        m.setGenre("GenreZ");
        movieRepository.save(m);

        FavoriteMovie fm = new FavoriteMovie();
        fm.setUser(u);
        fm.setMovie(m);
        favoriteMovieRepository.save(fm);

        List<FavoriteMovie> stored = favoriteMovieRepository.findByUser_Id(u.getId());
        assertFalse(stored.isEmpty());
    }
}
