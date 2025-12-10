package com.example.androidexample;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner;
import androidx.test.platform.app.InstrumentationRegistry;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import androidx.test.core.app.ActivityScenario;
import android.content.Intent;
import com.example.androidexample.reviews.WriteReviewActivity;
import com.example.androidexample.friends.FriendsAdd;

import static org.junit.Assert.assertNull;
import org.junit.Ignore; //Henry comment when testing yours out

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

    /** Simple helper to sleep between async steps. */
    private void pause() {
        try {
            Thread.sleep(SIMULATED_DELAY_MS);
        } catch (InterruptedException ignored) {
        }
    }
}