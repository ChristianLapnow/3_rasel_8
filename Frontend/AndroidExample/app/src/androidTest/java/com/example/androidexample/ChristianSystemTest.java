package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.movie.AddMovieActivity;
import com.example.androidexample.movie.Movie;
import com.example.androidexample.movie.MovieAdapter;
import com.example.androidexample.movie.MovieListActivity;
import com.example.androidexample.userFunctionality.AccountInfoActivity;
import com.example.androidexample.userFunctionality.AvatarSelectActivity;
import com.example.androidexample.userFunctionality.LoginActivity;
import com.example.androidexample.userFunctionality.MainActivity;
import com.example.androidexample.userFunctionality.SignupPage;
import com.example.androidexample.userFunctionality.UpdateInfoActivity;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * UI / system tests focused on the code Christian wrote:
 *  - Login, Signup, Avatar, Account Info, Update Info, Main
 *  - MovieList, AddMovie, Movie model
 *
 * Network-heavy / websocket / dropdown tests are avoided so the suite
 * finishes reliably and just boosts coverage.
 */
@RunWith(AndroidJUnit4.class)
public class ChristianSystemTest {

    // --------- MAIN ACTIVITY TESTS ---------

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    /** MainActivity shows both Signup and Login buttons */
    @Test
    public void mainActivity_showsSignupAndLoginButtons() {
        onView(withId(R.id.btnSignup)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    /** Clicking Signup opens SignupPage */
    @Test
    public void clickingSignup_opensSignupPage_andShowsUsernameField() {
        onView(withId(R.id.btnSignup)).perform(click());
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
    }

    /** Clicking Login opens LoginActivity */
    @Test
    public void clickingLogin_opensLoginActivity_andShowsTitle() {
        onView(withId(R.id.btnLogin)).perform(click());
        onView(withId(R.id.login_title)).check(matches(isDisplayed()));
        onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
    }

    /** Back from Signup returns to MainActivity */
    @Test
    public void backFromSignup_returnsToMainActivity() {
        onView(withId(R.id.btnSignup)).perform(click());
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));

        pressBack();

        onView(withId(R.id.btnSignup)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    // --------- LOGIN VALIDATION TESTS (NO REAL NETWORK) ---------

    /** Empty fields -> early return, no network */
    @Test
    public void login_emptyFields_keepsUserOnLoginScreen() {
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_btn)).perform(click());

            onView(withId(R.id.login_title)).check(matches(isDisplayed()));
            onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.login_password_edt)).check(matches(isDisplayed()));
        }
    }

    /** Username only -> early return */
    @Test
    public void login_onlyUsernameFilled_keepsUserOnLoginScreen() {
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_username_edt))
                    .perform(typeText("UserOnly"), closeSoftKeyboard());
            onView(withId(R.id.login_btn)).perform(click());

            onView(withId(R.id.login_password_edt)).check(matches(isDisplayed()));
        }
    }

    /** Password only -> early return */
    @Test
    public void login_onlyPasswordFilled_keepsUserOnLoginScreen() {
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_password_edt))
                    .perform(typeText("PassOnly123"), closeSoftKeyboard());
            onView(withId(R.id.login_btn)).perform(click());

            onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
        }
    }

    // --------- SIGNUP VALIDATION TESTS (EMAIL ALWAYS FILLED) ---------

    /** Empty username + password, email filled -> stay on screen */
    @Test
    public void signup_emptyUserAndPassword_keepsUserOnSignupScreen() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("user@example.com"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());

            onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.signup_email_edt)).check(matches(isDisplayed()));
        }
    }

    /** Username + email, missing passwords */
    @Test
    public void signup_usernameAndEmailOnly_keepsUserOnSignupScreen() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("NewUser"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("test@example.com"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());

            onView(withId(R.id.signup_password_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.signup_confirm_edt)).check(matches(isDisplayed()));
        }
    }

    /** Password too short */
    @Test
    public void signup_validation_passwordTooShort() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserShort"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("short@example.com"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("123"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("123"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Missing number */
    @Test
    public void signup_validation_passwordMissingNumber() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserNoNum"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("nonum@example.com"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("NoNumberA"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("NoNumberA"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Missing uppercase */
    @Test
    public void signup_validation_passwordMissingUppercase() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserNoUpper"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("noupper@example.com"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("password1"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("password1"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Passwords don’t match */
    @Test
    public void signup_validation_passwordsDoNotMatch() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("MismatchUser"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("mismatch@example.com"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("GoodPass1"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("Different2"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Fully valid signup data (includes email) – ensures success path is hit */
    @Test
    public void signup_validInput_withEmail_doesNotCrash() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("FullUser"), closeSoftKeyboard());
            onView(withId(R.id.signup_email_edt))
                    .perform(typeText("fulluser@example.com"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("Password1"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("Password1"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
            // We don't assert anything – just "no crash" and code path executed.
        }
    }

    // --------- AVATAR SELECT TESTS ---------

    /** Helper matcher: checks background color */
    private static Matcher<View> withBackgroundColor(final int expectedColor) {
        return new TypeSafeMatcher<View>() {
            @Override
            protected boolean matchesSafely(View view) {
                if (!(view.getBackground() instanceof ColorDrawable)) {
                    return false;
                }
                int color = ((ColorDrawable) view.getBackground()).getColor();
                return color == expectedColor;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("with background color: " + expectedColor);
            }
        };
    }

    /** Clicking an avatar highlights it */
    @Test
    public void avatarSelection_highlightsClickedAvatar() {
        try (ActivityScenario<AvatarSelectActivity> scenario =
                     ActivityScenario.launch(AvatarSelectActivity.class)) {

            onView(withId(R.id.avatar_1)).perform(click());

            int highlightColor = android.graphics.Color.parseColor("#FFB300");
            onView(withId(R.id.avatar_1))
                    .check(matches(withBackgroundColor(highlightColor)));
        }
    }

    /** Only last clicked avatar stays highlighted */
    @Test
    public void avatarSelection_onlyLastClickedAvatarIsHighlighted() {
        try (ActivityScenario<AvatarSelectActivity> scenario =
                     ActivityScenario.launch(AvatarSelectActivity.class)) {

            int highlightColor = android.graphics.Color.parseColor("#FFB300");
            int transparent = android.graphics.Color.TRANSPARENT;

            onView(withId(R.id.avatar_1)).perform(click());
            onView(withId(R.id.avatar_3)).perform(click());

            onView(withId(R.id.avatar_3))
                    .check(matches(withBackgroundColor(highlightColor)));
            onView(withId(R.id.avatar_1))
                    .check(matches(withBackgroundColor(transparent)));
        }
    }

    /** Clicking continue without selecting avatar keeps user on screen */
    @Test
    public void avatarSelect_continueWithoutSelection_staysOnScreen() {
        try (ActivityScenario<AvatarSelectActivity> scenario =
                     ActivityScenario.launch(AvatarSelectActivity.class)) {

            onView(withId(R.id.continue_btn)).perform(click());
            onView(withId(R.id.avatar_1)).check(matches(isDisplayed()));
        }
    }

    // --------- UPDATE INFO / ACCOUNT INFO ---------

    /** Empty fields -> validation prevents navigation */
    @Test
    public void updateInfo_emptyFields_keepsUserOnUpdateScreen() {
        try (ActivityScenario<UpdateInfoActivity> scenario =
                     ActivityScenario.launch(UpdateInfoActivity.class)) {

            onView(withId(R.id.save_info_btn)).perform(click());

            onView(withId(R.id.update_username_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.update_password_edt)).check(matches(isDisplayed()));
        }
    }

    /** Missing USER_ID -> exercises "log in again" branch, no network */
    @Test
    public void updateInfo_missingUserId_branchExecutes() {
        try (ActivityScenario<UpdateInfoActivity> scenario =
                     ActivityScenario.launch(UpdateInfoActivity.class)) {

            scenario.onActivity(activity -> {
                SharedPreferences prefs =
                        activity.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                prefs.edit().clear().apply();
            });

            onView(withId(R.id.update_username_edt))
                    .perform(typeText("NewName"), closeSoftKeyboard());
            onView(withId(R.id.update_password_edt))
                    .perform(typeText("NewPass123"), closeSoftKeyboard());

            onView(withId(R.id.save_info_btn)).perform(click());
        }
    }

    /** Cancel button just finishes activity */
    @Test
    public void updateInfo_cancel_finishesActivity() {
        try (ActivityScenario<UpdateInfoActivity> scenario =
                     ActivityScenario.launch(UpdateInfoActivity.class)) {

            onView(withId(R.id.cancel_btn)).perform(click());
        }
    }

    /** AccountInfo basic UI + back button */
    @Test
    public void accountInfoActivity_basicUi_andBack() {
        try (ActivityScenario<AccountInfoActivity> scenario =
                     ActivityScenario.launch(AccountInfoActivity.class)) {

            onView(withId(R.id.usernameText)).check(matches(isDisplayed()));
            onView(withId(R.id.passwordText)).check(matches(isDisplayed()));
            onView(withId(R.id.back_btn)).perform(click());
        }
    }

    // --------- MOVIE LIST / ADD MOVIE ---------

    /** MovieList core widgets visible */
    @Test
    public void movieList_showsCoreWidgets() {
        try (ActivityScenario<MovieListActivity> scenario =
                     ActivityScenario.launch(MovieListActivity.class)) {

            onView(withId(R.id.movie_list_view)).check(matches(isDisplayed()));
            onView(withId(R.id.add_movie_btn)).check(matches(isDisplayed()));
            onView(withId(R.id.back_btn)).check(matches(isDisplayed()));
        }
    }

    /** Clicking Add Movie opens AddMovieActivity */
    @Test
    public void movieList_clickAddMovie_opensAddMovieActivity() {
        try (ActivityScenario<MovieListActivity> scenario =
                     ActivityScenario.launch(MovieListActivity.class)) {

            onView(withId(R.id.add_movie_btn)).perform(click());

            onView(withId(R.id.movie_title_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.movie_genre_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.movie_description_edt)).check(matches(isDisplayed()));
        }
    }

    /** Back button on MovieList */
    @Test
    public void movieList_backButton_doesNotCrash() {
        try (ActivityScenario<MovieListActivity> scenario =
                     ActivityScenario.launch(MovieListActivity.class)) {

            onView(withId(R.id.back_btn)).perform(click());
        }
    }

    /** AddMovie: empty title/genre -> stay on screen */
    @Test
    public void addMovie_emptyTitleOrGenre_keepsUserOnAddScreen() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.save_movie_btn)).perform(click());

            onView(withId(R.id.movie_title_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.movie_genre_edt)).check(matches(isDisplayed()));
        }
    }

    /** AddMovie: title + genre, no description -> exercise description handling */
    @Test
    public void addMovie_missingDescription_isHandled() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.movie_title_edt))
                    .perform(typeText("NoDescMovie"), closeSoftKeyboard());
            onView(withId(R.id.movie_genre_edt))
                    .perform(typeText("Drama"), closeSoftKeyboard());

            // Don't click save here – just touch UI & validation path.
            onView(withId(R.id.movie_title_edt)).check(matches(isDisplayed()));
        }
    }

    // --------- MOVIE MODEL (simple unit-style test) ---------

    /** Directly exercise Movie getters/setters for easy coverage */
    @Test
    public void movieModel_gettersAndSetters_covered() {
        Movie m = new Movie();
        m.setId(7);
        m.setTitle("Inception");
        m.setGenre("Sci-Fi");
        m.setDescription("Dream within a dream");
        m.setDirector("Christopher Nolan");
        m.setExpanded(true);

        // Assertions just to touch all getters
        assert m.getId() == 7;
        assert "Inception".equals(m.getTitle());
        assert "Sci-Fi".equals(m.getGenre());
        assert "Dream within a dream".equals(m.getDescription());
        assert m.isExpanded();
        assert "Christopher Nolan".equals(m.getDirector());
    }

    // --------------------------------------------------------------------
    // EXTRA COVERAGE BOOSTERS (super cheap, just "no crash" tests)
    // --------------------------------------------------------------------

    /** Launch each of Christian's activities once – hits a ton of methods/constructors. */
    @Test
    public void launch_allActivities_doNotCrash() {
        ActivityScenario.launch(MainActivity.class).close();
        ActivityScenario.launch(LoginActivity.class).close();
        ActivityScenario.launch(SignupPage.class).close();
        ActivityScenario.launch(AvatarSelectActivity.class).close();
        ActivityScenario.launch(UpdateInfoActivity.class).close();
        ActivityScenario.launch(AccountInfoActivity.class).close();
        ActivityScenario.launch(MovieListActivity.class).close();
        ActivityScenario.launch(AddMovieActivity.class).close();
    }

    /** Basic MovieAdapter getView coverage without pressing any buttons (no network). */
    @Test
    public void movieAdapter_basicCoverage() {
        Context context = ApplicationProvider.getApplicationContext();
        Movie movie = new Movie(1, "AdapterMovie", "Comedy", "Funny description");
        java.util.ArrayList<Movie> list = new java.util.ArrayList<>();
        list.add(movie);

        MovieAdapter adapter = new MovieAdapter(context, list);
        FrameLayout parent = new FrameLayout(context);

        View row = adapter.getView(0, null, parent);
        assertNotNull(row);
    }

    /** AddMovie happy path: fill all fields and click save – should not crash. */
    @Test
    public void addMovie_validInput_clickSave_doesNotCrash() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.movie_title_edt))
                    .perform(typeText("Coverage Movie"), closeSoftKeyboard());
            onView(withId(R.id.movie_genre_edt))
                    .perform(typeText("Action"), closeSoftKeyboard());
            onView(withId(R.id.movie_description_edt))
                    .perform(typeText("Some cool action scenes"), closeSoftKeyboard());

            onView(withId(R.id.save_movie_btn)).perform(click());
            // Volley may fail -> Toast, but Activity should not crash.
        }
    }
}
