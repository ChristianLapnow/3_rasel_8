package cinematch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import io.restassured.RestAssured;
import io.restassured.response.Response;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AkshatSystemTest {

    @LocalServerPort
    int port;

    @Before
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    // ---------- helper methods ----------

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

    // ---------- tests for UserController ----------

    @Test
    public void createUserAndLogin_success() {
        String username = uniqueName("systemUser");
        String password = "Password123!";

        int userId = createTestUser(username, password);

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

    // ---------- tests for MovieController ----------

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

    // ---------- tests for FavoriteMovieController ----------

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

    // ---------- tests for LikedMovieController ----------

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
}
