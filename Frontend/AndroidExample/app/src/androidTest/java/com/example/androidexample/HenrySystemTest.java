package com.example.androidexample;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.androidexample.lobby.LobbyActivity;
import com.example.androidexample.reviews.UserReviewsActivity;
import com.example.androidexample.userFunctionality.SignupPage;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import androidx.test.core.app.ActivityScenario;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import com.example.androidexample.reviews.WriteReviewActivity;
import com.example.androidexample.friends.FriendsAdd;
import com.example.androidexample.userFunctionality.User;

import static org.junit.Assert.assertNull;
<<<<<<< HEAD
import org.junit.Ignore; //Henry comment when testing yours out
=======
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.friends.FriendRow;
import com.example.androidexample.friends.RequestItem;
import com.example.androidexample.friends.FriendsAdapter;
import com.example.androidexample.friends.FriendRequestAdapter;
import com.example.androidexample.friends.FriendsListAdapter;
import com.example.androidexample.friends.FriendsRequests;
import com.example.androidexample.userFunctionality.User;

import java.util.ArrayList;

import com.example.androidexample.friends.FriendsList;

import org.json.JSONArray;
import org.json.JSONObject;

import com.example.androidexample.lobby.ChatAdapter;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.test.core.app.ApplicationProvider;

import com.example.androidexample.lobby.ChatAdapter;

import android.view.ViewGroup;
import androidx.test.core.app.ApplicationProvider;

import java.lang.reflect.Field;

import com.example.androidexample.lobby.GroupSession;
import com.example.androidexample.lobby.GroupSelectAdapter;
import com.example.androidexample.friends.FriendRow;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ApplicationProvider;

import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.CheckBox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

import com.example.androidexample.lobby.GroupCreateActivity;
import com.example.androidexample.friends.FriendRow;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.lobby.LobbyActivity;
import com.example.androidexample.lobby.ChatAdapter;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ApplicationProvider;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


import com.example.androidexample.reviews.ReviewAdapter;
import com.example.androidexample.reviews.ReviewItem;

import androidx.test.core.app.ApplicationProvider;
import androidx.recyclerview.widget.RecyclerView;

import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Button;

import java.util.ArrayList;
import java.lang.reflect.Field;





>>>>>>> aefee3e00aff54ca3812bd75332db7c41f39a672

/**
 * System tests for signup + avatar selection + welcome flow.
 */
@Ignore("Disabled for Christian's individual coverage run")  //Henry comment when testing yours out
@RunWith(AndroidJUnit4ClassRunner.class)
@LargeTest
public class HenrySystemTest {

    // backend delay
    private static final String TAG = "HenrySystemTest";
    private static final int SIMULATED_DELAY_MS = 2000;

    @Rule
    public ActivityScenarioRule<SignupPage> activityScenarioRule =
            new ActivityScenarioRule<>(SignupPage.class);

    /**
     * signup test:
     *  - Fill in valid username, email, password, and confirm
     *  - Tap signup
     *  - Wait for the request to complete
     *  - Verify SharedPreferences contains USERNAME and USER_ID
     *
     * Requires backend server running and reachable at ApiConfig.CREATE_USER.
     */
    @Test
    public void signupValidUser_savesToSharedPreferences() {
        // Unique username so test can be run multiple times
        String username = "henry_test_" + System.currentTimeMillis();
        String email = username + "@example.com";
        String password = "Password1";
        Log.d(TAG, "username: " + username + " email: " + email);

        // Fill out the signup form
        onView(withId(R.id.signup_username_edt))
                .perform(typeText(username), closeSoftKeyboard());
        onView(withId(R.id.signup_email_edt))
                .perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.signup_password_edt))
                .perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.signup_confirm_edt))
                .perform(typeText(password), closeSoftKeyboard());

        // Click the signup button
        onView(withId(R.id.signup_signup_btn)).perform(click());

        // Allow time for Volley + backend + SharedPreferences write
        pause();

        // Used to get activity instance
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Verify SharedPreferences were updated
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        String storedUsername = prefs.getString("USERNAME", null);
        String storedUserId = prefs.getString("USER_ID", null);
        Log.d(TAG, "storedUsername: " + storedUsername + " storedUserId: " + storedUserId);

        // just check that values exist
        assertNotNull("USERNAME should be saved after signup", storedUsername);
        assertNotNull("USER_ID should be set after signup", storedUserId);

    }

    /**
     * review test:
     *  - Seed SharedPreferences with a fake user
     *  - Launch WriteReviewActivity in "create" mode
     *  - Click the rating bar, type a comment, press Submit
     *  - Test passes if no validation error / crash occurs
     */
    @Test
    public void createReview_simple() {
        // Seed SharedPreferences with a fake user so WriteReviewActivity has a userId
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        // Build an Intent to launch WriteReviewActivity in "create review" mode
        // (no REVIEW_ID extra => isEditMode = false)
        Intent intent = new Intent(appContext, WriteReviewActivity.class);
        intent.putExtra("movieId", 123);              // any valid id
        intent.putExtra("movieTitle", "Test Movie");  // just for display

        // Launch the activity
        ActivityScenario<WriteReviewActivity> scenario =
                ActivityScenario.launch(intent);

        // Tap on the rating bar (any non-zero rating is fine)
        onView(withId(R.id.rating_bar)).perform(click());

        // Type a short review comment
        onView(withId(R.id.review_input))
                .perform(typeText("Great test movie!"), closeSoftKeyboard());

        // Click the submit button
        onView(withId(R.id.submit_review_btn)).perform(click());

        // Optional tiny pause to let Volley fire; we don't assert anything on it
        pause();
    }

    /**
     * friends test:
     *  - Seed SharedPreferences with a fake USER_ID
     *  - Launch FriendsAdd activity
     *  - Verify basic UI elements are visible
     */
    @Test
    public void friendsAdd_basicUiLoads() {
        // Seed SharedPreferences so FriendsAdd can read USER_ID without crashing
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")  // any non-null, parseable value
                .apply();

        // Launch FriendsAdd directly
        ActivityScenario<FriendsAdd> scenario =
                ActivityScenario.launch(FriendsAdd.class);

        // Check that main UI widgets are visible
        onView(withId(R.id.searchView)).check(matches(isDisplayed()));
        onView(withId(R.id.recyclerViewFriends)).check(matches(isDisplayed()));
        onView(withId(R.id.tvEmpty)).check(matches(isDisplayed()));
    }

    /**
     * Simplest possible logout test:
     *  - Seed SharedPreferences with a fake logged-in user
     *  - "Log out" by clearing UserPrefs (same as logoutUser())
     *  - Verify USER_ID and USERNAME are null
     *
     * No UI, no activities, just prefs.
     */
    @Test
    public void logout_clearsUserPrefs() {
        // Get app context
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed prefs as if a user is logged in
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "123")
                .putString("USERNAME", "LoggedInUser")
                .apply();

        // "Logout" — this is exactly what WelcomeActivity.logoutUser() does
        prefs.edit().clear().apply();

        // Assert that the user is logged out (no USER_ID / USERNAME)
        String userIdAfter = prefs.getString("USER_ID", null);
        String usernameAfter = prefs.getString("USERNAME", null);

        assertNull("USER_ID should be null after logout", userIdAfter);
        assertNull("USERNAME should be null after logout", usernameAfter);
    }

    /**
     * Directly invoke the private filter(String) method via reflection.
     * We manually populate allUsers with a few dummy users,
     * call filter("ali"), and then just check that tvEmpty is hidden
     * (meaning at least one match was found).
     */
    @Test
    public void filter_withMatchingUser_hidesEmptyLabel() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed SharedPreferences so FriendsAdd.onCreate() doesn't crash
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<FriendsAdd> scenario =
                ActivityScenario.launch(FriendsAdd.class);

        scenario.onActivity(activity -> {
            try {
                // --- Get and populate private field allUsers ---
                Field allUsersField = FriendsAdd.class.getDeclaredField("allUsers");
                allUsersField.setAccessible(true);

                @SuppressWarnings("unchecked")
                List<User> allUsers = (List<User>) allUsersField.get(activity);
                allUsers.clear();
                allUsers.add(new User(1L, "Alice", "alice@example.com"));
                allUsers.add(new User(2L, "Bob", "bob@example.com"));

                // --- Call private method filter("ali") ---
                Method filterMethod = FriendsAdd.class.getDeclaredMethod("filter", String.class);
                filterMethod.setAccessible(true);
                filterMethod.invoke(activity, "ali");

                // --- Verify tvEmpty is hidden (we found a match) ---
                TextView tvEmpty = activity.findViewById(R.id.tvEmpty);
                assertEquals(View.GONE, tvEmpty.getVisibility());

            } catch (Exception e) {
                // If anything goes wrong, fail the test
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Invoke the private sendFriendRequest(User) method via reflection.
     * We don't assert on network/WebSocket behavior, we only care that
     * it does not crash when called with a simple User.
     */
    @Test
    public void sendFriendRequest_doesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed SharedPreferences so currentUserId in FriendsAdd is valid
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<FriendsAdd> scenario =
                ActivityScenario.launch(FriendsAdd.class);

        scenario.onActivity(activity -> {
            try {
                // Prepare reflection call
                Method sendFriendRequestMethod =
                        FriendsAdd.class.getDeclaredMethod("sendFriendRequest", User.class);
                sendFriendRequestMethod.setAccessible(true);

                // Dummy target user
                User target = new User(2L, "Target User", "target@example.com");

                // Call the method; test passes as long as it doesn't throw
                sendFriendRequestMethod.invoke(activity, target);

            } catch (Exception e) {
                // If it throws, mark test as failed
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    public void friendRow_constructorsWork() {
        FriendRow row1 = new FriendRow(10L, 20L, "Alice");
        assertEquals(10L, row1.friendshipId);
        assertEquals(20L, row1.userId);
        assertEquals("Alice", row1.name);

        // name null should become ""
        FriendRow row2 = new FriendRow(30L, 40L, null, null);
        assertEquals(30L, row2.friendshipId);
        assertEquals(40L, row2.userId);
        assertEquals("", row2.name);
    }

    @Test
    public void requestItem_constructorWorks() {
        RequestItem item = new RequestItem(
                1L,     // requestId
                2L,     // friendshipId
                3L,     // senderId
                null,   // senderName -> should become ""
                4L,     // recipientId
                null    // recipientName -> should become ""
        );

        assertEquals(1L, item.requestId);
        assertEquals(2L, item.friendshipId);
        assertEquals(3L, item.senderId);
        assertEquals("", item.senderName);
        assertEquals(4L, item.recipientId);
        assertEquals("", item.recipientName);
    }

    @Test
    public void friendsAdapter_setItems_basicCoverage() {
        FriendsAdapter adapter = new FriendsAdapter(user -> {
            // no-op for test
        });

        // null list should be handled
        adapter.setItems(null);
        assertEquals(0, adapter.getItemCount());

        // non-empty list
        List<User> users = new ArrayList<>();
        users.add(new User(1L, "TestUser", "test@example.com"));
        adapter.setItems(users);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void friendRequestAdapter_setItems_basicCoverage() {
        FriendRequestAdapter adapter = new FriendRequestAdapter(
                FriendRequestAdapter.Mode.RECEIVED,
                1L,
                new FriendRequestAdapter.Listener() {
                    @Override public void onAccept(RequestItem item) { /* no-op */ }
                    @Override public void onDecline(RequestItem item) { /* no-op */ }
                }
        );

        // start empty
        adapter.setItems(null);
        assertEquals(0, adapter.getItemCount());

        // one item
        List<RequestItem> list = new ArrayList<>();
        list.add(new RequestItem(1L, 0L, 2L, "Alice", 3L, "Bob"));
        adapter.setItems(list);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void friendsListAdapter_setItems_basicCoverage() {
        FriendsListAdapter adapter = new FriendsListAdapter((row, position) -> {
            // no-op delete callback
        });

        adapter.setItems(null);
        assertEquals(0, adapter.getItemCount());

        List<FriendRow> list = new ArrayList<>();
        list.add(new FriendRow(1L, 2L, "Charlie"));
        adapter.setItems(list);
        assertEquals(1, adapter.getItemCount());
    }

    /**
     * friends requests test:
     *  - Seed SharedPreferences with a fake USER_ID
     *  - Launch FriendsRequests activity
     *  - Verify one of the RecyclerViews is visible
     */
    @Test
    public void friendsRequests_basicUiLoads() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed current user id so FriendsRequests doesn't crash
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<FriendsRequests> scenario =
                ActivityScenario.launch(FriendsRequests.class);

        // Just check that at least one recycler is present
        onView(withId(R.id.rvReceived)).check(matches(isDisplayed()));
    }

    /**
     * FriendsList:
     *  - Seed SharedPreferences with a fake USER_ID
     *  - Launch FriendsList
     *  - Verify basic UI elements are visible
     */
    @Test
    public void friendsList_basicUiLoads() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed current user id so FriendsList.onCreate() can parse it
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<FriendsList> scenario =
                ActivityScenario.launch(FriendsList.class);

        // Recycler and back button visible is good enough for this test
        onView(withId(R.id.rvFriends)).check(matches(isDisplayed()));
        onView(withId(R.id.back_btn)).check(matches(isDisplayed()));
    }

    /**
     * FriendsList.deleteFriend:
     *  - Seed USER_ID
     *  - Launch FriendsList
     *  - Call private deleteFriend(...) via reflection with a dummy FriendRow
     *  - Test passes as long as it doesn't crash
     */
    @Test
    public void friendsList_deleteFriend_doesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed current user id
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<FriendsList> scenario =
                ActivityScenario.launch(FriendsList.class);

        scenario.onActivity(activity -> {
            try {
                // Dummy friend row to "delete"
                FriendRow row = new FriendRow(99L, 2L, "Test Friend");

                java.lang.reflect.Method m =
                        FriendsList.class.getDeclaredMethod("deleteFriend", FriendRow.class, int.class);
                m.setAccessible(true);

                // Position 0 is fine; we don't care about adapter contents here
                m.invoke(activity, row, 0);
            } catch (Exception e) {
                // If anything goes wrong, fail the test
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    public void chatAdapter_addMessage_increasesCount() {
        ChatAdapter adapter = new ChatAdapter();

        assertEquals(0, adapter.getItemCount());

        adapter.addMessage("Hello");
        assertEquals(1, adapter.getItemCount());

        adapter.addMessage("World");
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void chatAdapter_onCreateViewHolder_createsHolder() {
        ChatAdapter adapter = new ChatAdapter();

        ViewGroup parent = new FrameLayout(
                ApplicationProvider.getApplicationContext()
        );

        // Use the public supertype, not ChatAdapter.ViewHolder
        RecyclerView.ViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        assertNotNull(holder);
    }

    @Test
    public void chatAdapter_onBindViewHolder_setsText() throws Exception {
        ChatAdapter adapter = new ChatAdapter();
        adapter.addMessage("Test Message");

        ViewGroup parent = new FrameLayout(
                ApplicationProvider.getApplicationContext()
        );

        // Create a holder using the adapter's override
        RecyclerView.ViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        // Call onBindViewHolder using raw Adapter type so we don't need ChatAdapter.ViewHolder
        RecyclerView.Adapter rawAdapter = adapter; // raw type erases generics
        rawAdapter.onBindViewHolder(holder, 0);

        // Reflection to access the package-private field "messageText"
        Field msgField = holder.getClass().getDeclaredField("messageText");
        msgField.setAccessible(true);

        TextView tv = (TextView) msgField.get(holder);
        assertEquals("Test Message", tv.getText().toString());
    }

    // ==========================================================
    //      GROUP TESTING
    // ==========================================================

    @Test
    public void groupSession_defaultConstructor_allowsFieldUse() {
        GroupSession session = new GroupSession();
        assertNotNull(session);  // just make sure it can be created

        // You can set fields manually with the default constructor
        session.sessionId = "abc";
        session.matchMovieId = 42;
        // No assertions needed beyond "no crash", but we'll do a tiny check:
        assertEquals("abc", session.sessionId);
        assertEquals(Integer.valueOf(42), session.matchMovieId);
    }

    @Test
    public void groupSession_paramConstructor_setsFields_andInitializesLikes() {
        List<Long> members = Arrays.asList(1L, 2L, 3L);

        GroupSession session = new GroupSession("session123", members);

        assertEquals("session123", session.sessionId);
        assertEquals(members, session.memberIds);
        // likes should be initialized as an empty map
        assertNotNull(session.likes);
    }

    @Test
    public void groupSelectAdapter_setItems_updatesCount() {
        final FriendRow[] lastToggled = new FriendRow[1];

        GroupSelectAdapter adapter = new GroupSelectAdapter(friend -> {
            // record which friend was toggled
            lastToggled[0] = friend;
        });

        assertEquals(0, adapter.getItemCount());

        List<FriendRow> list = new ArrayList<>();
        list.add(new FriendRow(1L, 10L, "Alice"));
        list.add(new FriendRow(2L, 20L, "Bob"));

        adapter.setItems(list);
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void groupSelectAdapter_bind_bindsName_andCallsListenerOnToggle() throws Exception {
        final FriendRow[] toggled = new FriendRow[1];

        GroupSelectAdapter adapter = new GroupSelectAdapter(friend -> {
            toggled[0] = friend;
        });

        List<FriendRow> list = new ArrayList<>();
        list.add(new FriendRow(1L, 10L, "Charlie"));
        adapter.setItems(list);

        // Create a real parent view
        ViewGroup parent = new FrameLayout(
                ApplicationProvider.getApplicationContext()
        );

        // Create and bind a ViewHolder
        RecyclerView.ViewHolder holder = adapter.onCreateViewHolder(parent, 0);
        adapter.onBindViewHolder((GroupSelectAdapter.ViewHolder) holder, 0);

        // Access the CheckBox via reflection (field is not public)
        Field checkBoxField = holder.getClass().getDeclaredField("checkBox");
        checkBoxField.setAccessible(true);
        CheckBox checkBox = (CheckBox) checkBoxField.get(holder);

        // Text on checkbox should match friend name
        assertEquals("Charlie", checkBox.getText().toString());

        // Toggling should call the listener with that FriendRow
        checkBox.setChecked(true);
        assertNotNull(toggled[0]);
        assertEquals("Charlie", toggled[0].name);
    }

    /**
     * GroupCreateActivity:
     *  - Seed USER_ID
     *  - Launch activity
     *  - Verify main UI elements exist
     */
    @Test
    public void groupCreate_basicUiLoads() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Seed current user id so Long.parseLong(...) works
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<GroupCreateActivity> scenario =
                ActivityScenario.launch(GroupCreateActivity.class);

        onView(withId(R.id.rvFriendsSelect)).check(matches(isDisplayed()));
        onView(withId(R.id.start_match_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.join_group_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.back_btn)).check(matches(isDisplayed()));
    }

    /**
     * GroupCreateActivity.startSession:
     *  - With no selected friends, it should just show a Toast and return.
     *  - We don't assert on the Toast, only that no crash occurs.
     */
    @Test
    public void groupCreate_startSession_withNoSelection_doesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<GroupCreateActivity> scenario =
                ActivityScenario.launch(GroupCreateActivity.class);

        scenario.onActivity(activity -> {
            try {
                Method m = GroupCreateActivity.class.getDeclaredMethod("startSession");
                m.setAccessible(true);
                m.invoke(activity);  // selectedFriendIds is empty by default
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    // =================================
    // Lobby Test
    // =================================

    /**
     * LobbyActivity:
     *  - Launch with NO friendshipId extra
     *  - Activity should show the error Toast and finish without crashing.
     *  - We don't assert anything, just "no crash".
     */
    @Test
    public void lobby_missingFriendshipId_doesNotCrash() {
        ActivityScenario<LobbyActivity> scenario =
                ActivityScenario.launch(LobbyActivity.class);
        // If we reach here without exceptions, test passes.
    }

    /**
     * LobbyActivity.updateActiveUserList:
     *  - Fill activeUsers with two names
     *  - Call private updateActiveUserList()
     *  - Verify the users_list has two children and first child has correct text/icon.
     */
    @Test
    public void lobby_updateActiveUserList_populatesViews() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // USERNAME/USER_ID for the "normal" path
        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USERNAME", "TestUser")
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, LobbyActivity.class);
        intent.putExtra("friendshipId", 456L);

        ActivityScenario<LobbyActivity> scenario =
                ActivityScenario.launch(intent);

        scenario.onActivity(activity -> {
            try {
                // Get the private Set<String> activeUsers
                Field activeField = LobbyActivity.class.getDeclaredField("activeUsers");
                activeField.setAccessible(true);

                @SuppressWarnings("unchecked")
                Set<String> activeUsers =
                        (Set<String>) activeField.get(activity);

                activeUsers.clear();
                activeUsers.add("Alice");
                activeUsers.add("Bob");

                // Call private updateActiveUserList()
                Method m = LobbyActivity.class.getDeclaredMethod("updateActiveUserList");
                m.setAccessible(true);
                m.invoke(activity);

                LinearLayout usersList = activity.findViewById(R.id.users_list);
                // We expect 2 child views (order of iteration in a HashSet is not guaranteed,
                // but we can at least check count and that text is one of the two names).
                assertEquals(2, usersList.getChildCount());

                // Check the first child has either Alice or Bob with correct icon
                android.view.View first = usersList.getChildAt(0);
                TextView nameView = first.findViewById(R.id.user_name);
                TextView iconView = first.findViewById(R.id.user_icon);

                String nameText = nameView.getText().toString();
                String iconText = iconView.getText().toString();

                // Name should be non-empty and icon should be first letter uppercase
                assertTrue(nameText.equals("Alice") || nameText.equals("Bob"));
                assertEquals(nameText.substring(0, 1).toUpperCase(), iconText);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * LobbyActivity.onWebSocketMessage:
     *  - Launch LobbyActivity with a valid friendshipId
     *  - Call onWebSocketMessage("Hello")
     *  - Verify the ChatAdapter item count increases.
     */
    @Test
    public void lobby_onWebSocketMessage_addsChatMessage() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USERNAME", "TestUser")
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, LobbyActivity.class);
        intent.putExtra("friendshipId", 789L);

        ActivityScenario<LobbyActivity> scenario =
                ActivityScenario.launch(intent);

        scenario.onActivity(activity -> {
            try {
                // Get private chatAdapter
                Field adapterField = LobbyActivity.class.getDeclaredField("chatAdapter");
                adapterField.setAccessible(true);
                ChatAdapter adapter = (ChatAdapter) adapterField.get(activity);

                int before = adapter.getItemCount();

                // Call the WebSocket callback; runOnUiThread will execute immediately
                // since we're already on the UI thread via onActivity.
                activity.onWebSocketMessage("Hello from test");

                int after = adapter.getItemCount();
                assertEquals(before + 1, after);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    // =============================
    // Reviews
    // =============================

    @Test
    public void reviewItem_basicFunctionality() {
        ReviewItem item = new ReviewItem(10L, "Movie", 4, "Great!");

        assertEquals(10L, item.getReviewId());
        assertEquals("Movie", item.getMovieTitle());
        assertEquals(4, item.getStars());
        assertEquals("Great!", item.getComment());

        assertFalse(item.isExpanded());
        item.setExpanded(true);
        assertTrue(item.isExpanded());
    }

    @Test
    public void reviewAdapter_itemCountMatchesList() {
        ArrayList<ReviewItem> list = new ArrayList<>();
        list.add(new ReviewItem(1L, "A", 3, "ok"));

        ReviewAdapter adapter = new ReviewAdapter(
                ApplicationProvider.getApplicationContext(),
                list,
                new ReviewAdapter.ReviewClickListener() {
                    @Override public void onEditReview(ReviewItem r) {}
                    @Override public void onDeleteReview(ReviewItem r) {}
                });

        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void reviewAdapter_onCreateViewHolder_createsHolder() {
        ReviewAdapter adapter = new ReviewAdapter(
                ApplicationProvider.getApplicationContext(),
                new ArrayList<>(),
                new ReviewAdapter.ReviewClickListener() {
                    @Override public void onEditReview(ReviewItem r) {}
                    @Override public void onDeleteReview(ReviewItem r) {}
                });

        ViewGroup parent = new FrameLayout(ApplicationProvider.getApplicationContext());
        RecyclerView.ViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        assertNotNull(holder);
    }

    /**
     * UserReviewsActivity:
     *  - Seed USER_ID
     *  - Launch activity
     *  - Verify main UI widgets are visible.
     */
    @Test
    public void userReviews_basicUiLoads() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<UserReviewsActivity> scenario =
                ActivityScenario.launch(UserReviewsActivity.class);

        onView(withId(R.id.reviews_recycler)).check(matches(isDisplayed()));
        onView(withId(R.id.back_btn)).check(matches(isDisplayed()));
    }

    /**
     * UserReviewsActivity.deleteReview:
     *  - Call private deleteReview(...) via reflection.
     *  - We don't assert on network; test passes if no crash.
     */
    @Test
    public void userReviews_deleteReview_doesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        ActivityScenario<UserReviewsActivity> scenario =
                ActivityScenario.launch(UserReviewsActivity.class);

        scenario.onActivity(activity -> {
            try {
                Method m = UserReviewsActivity.class.getDeclaredMethod(
                        "deleteReview", long.class);
                m.setAccessible(true);

                m.invoke(activity, 123L); // arbitrary id
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }


    /**
     * WriteReviewActivity (create mode):
     *  - Launch with movieId/movieTitle only (no REVIEW_ID).
     *  - Button text should be "Submit Review".
     */
    @Test
    public void writeReview_createMode_basicUi() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, WriteReviewActivity.class);
        intent.putExtra("movieId", 42);
        intent.putExtra("movieTitle", "Test Movie");

        ActivityScenario<WriteReviewActivity> scenario =
                ActivityScenario.launch(intent);

        onView(withId(R.id.submit_review_btn))
                .check(matches(withText("Submit Review")));
    }

    /**
     * WriteReviewActivity.submitReview (create mode):
     *  - With rating=0 and empty comment, the method should just show a Toast and return.
     *  - We only ensure no crash.
     */
    @Test
    public void writeReview_createMode_submitReview_emptyDoesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, WriteReviewActivity.class);
        intent.putExtra("movieId", 42);
        intent.putExtra("movieTitle", "Test Movie");

        ActivityScenario<WriteReviewActivity> scenario =
                ActivityScenario.launch(intent);

        scenario.onActivity(activity -> {
            try {
                Method m = WriteReviewActivity.class.getDeclaredMethod("submitReview");
                m.setAccessible(true);
                m.invoke(activity); // ratingBar default 0, reviewInput empty
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * WriteReviewActivity (edit mode):
     *  - Launch with REVIEW_ID, STARS, COMMENT extras.
     *  - Should prefill rating/comment and set button text to "Update Review".
     */
    @Test
    public void writeReview_editMode_prefillsFields() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, WriteReviewActivity.class);
        intent.putExtra("movieId", 42);
        intent.putExtra("movieTitle", "Edit Movie");
        intent.putExtra("REVIEW_ID", 99L);
        intent.putExtra("STARS", 3);
        intent.putExtra("COMMENT", "Old comment");

        ActivityScenario<WriteReviewActivity> scenario =
                ActivityScenario.launch(intent);

        scenario.onActivity(activity -> {
            RatingBar ratingBar = activity.findViewById(R.id.rating_bar);
            EditText reviewInput = activity.findViewById(R.id.review_input);
            Button submit = activity.findViewById(R.id.submit_review_btn);

            assertEquals(3f, ratingBar.getRating(), 0.01f);
            assertEquals("Old comment", reviewInput.getText().toString());
            assertEquals("Update Review", submit.getText().toString());
        });
    }

    /**
     * WriteReviewActivity.updateReview (edit mode):
     *  - With nonzero rating and non-empty comment, issuing PATCH requests should not crash.
     */
    @Test
    public void writeReview_editMode_updateReview_validDoesNotCrash() {
        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        SharedPreferences prefs = appContext.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("USER_ID", "1")
                .apply();

        Intent intent = new Intent(appContext, WriteReviewActivity.class);
        intent.putExtra("movieId", 42);
        intent.putExtra("movieTitle", "Edit Movie");
        intent.putExtra("REVIEW_ID", 77L);
        intent.putExtra("STARS", 2);
        intent.putExtra("COMMENT", "Initial");

        ActivityScenario<WriteReviewActivity> scenario =
                ActivityScenario.launch(intent);

        scenario.onActivity(activity -> {
            try {
                RatingBar ratingBar = activity.findViewById(R.id.rating_bar);
                EditText reviewInput = activity.findViewById(R.id.review_input);

                ratingBar.setRating(5f);
                reviewInput.setText("Updated comment");

                Method m = WriteReviewActivity.class.getDeclaredMethod(
                        "updateReview", long.class);
                m.setAccessible(true);
                m.invoke(activity, 77L);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }



    /** Simple helper to sleep between async steps. */
    private void pause() {
        try {
            Thread.sleep(SIMULATED_DELAY_MS);
        } catch (InterruptedException ignored) {
        }
    }
}