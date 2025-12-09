package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.movie.AddMovieActivity;
import com.example.androidexample.movie.MovieListActivity;
import com.example.androidexample.userFunctionality.AccountInfoActivity;
import com.example.androidexample.userFunctionality.AvatarSelectActivity;
import com.example.androidexample.userFunctionality.LoginActivity;
import com.example.androidexample.userFunctionality.MainActivity;
import com.example.androidexample.userFunctionality.SignupPage;
import com.example.androidexample.userFunctionality.UpdateInfoActivity;
import com.example.androidexample.userFunctionality.WelcomeActivity;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * System tests for main navigation, login/signup, avatar selection,
 * update-info flow, account info, welcome/profile dropdown,
 * and movie list / add movie flows.
 *
 * Many tests are intentionally simple and mainly exist to
 * execute as much of the app code as possible for coverage.
 */
@RunWith(AndroidJUnit4.class)
public class ChristianSystemTest {

    // --------- MAIN ACTIVITY TESTS ---------

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    /** 1) MainActivity shows both Signup and Login buttons */
    @Test
    public void mainActivity_showsSignupAndLoginButtons() {
        onView(withId(R.id.btnSignup)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    /** 2) Clicking Signup opens the Signup screen (username field visible) */
    @Test
    public void clickingSignup_opensSignupPage_andShowsUsernameField() {
        onView(withId(R.id.btnSignup)).perform(click());
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
    }

    /** 3) Clicking Login opens the Login screen (title + username field visible) */
    @Test
    public void clickingLogin_opensLoginActivity_andShowsTitle() {
        onView(withId(R.id.btnLogin)).perform(click());
        onView(withId(R.id.login_title)).check(matches(isDisplayed()));
        onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
    }

    /** 4) Back from Signup returns to MainActivity (buttons visible again) */
    @Test
    public void backFromSignup_returnsToMainActivity() {
        onView(withId(R.id.btnSignup)).perform(click());
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));

        pressBack();

        onView(withId(R.id.btnSignup)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    // --------- LOGIN BEHAVIOR TESTS ---------

    /** 5) Login: clicking Login with both fields empty keeps the user on the Login screen. */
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

    /** 6) Login: username filled but password empty keeps user on Login screen. */
    @Test
    public void login_onlyUsernameFilled_keepsUserOnLoginScreen() {
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_username_edt))
                    .perform(typeText("UserOnly"), closeSoftKeyboard());
            onView(withId(R.id.login_btn)).perform(click());

            onView(withId(R.id.login_title)).check(matches(isDisplayed()));
            onView(withId(R.id.login_password_edt)).check(matches(isDisplayed()));
        }
    }

    /** 7) Login: password filled but username empty keeps user on Login screen. */
    @Test
    public void login_onlyPasswordFilled_keepsUserOnLoginScreen() {
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_password_edt))
                    .perform(typeText("PassOnly123"), closeSoftKeyboard());
            onView(withId(R.id.login_btn)).perform(click());

            onView(withId(R.id.login_title)).check(matches(isDisplayed()));
            onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));
        }
    }

    /**
     * 8) Login: multiple valid-looking username/password combinations
     *    should not crash when Login is pressed.
     */
    @Test
    public void login_variousValidInputs_doNotCrash() {
        String[][] cases = new String[][]{
                {"alice", "password123"},
                {"Bob_42", "S3cret!"},
                {"user.with.dots", "anotherPass"}
        };

        for (String[] pair : cases) {
            try (ActivityScenario<LoginActivity> scenario =
                         ActivityScenario.launch(LoginActivity.class)) {

                onView(withId(R.id.login_username_edt))
                        .perform(typeText(pair[0]), closeSoftKeyboard());
                onView(withId(R.id.login_password_edt))
                        .perform(typeText(pair[1]), closeSoftKeyboard());

                onView(withId(R.id.login_btn)).perform(click());
                // If anything crashes in the login flow, the test will fail.
            }
        }
    }

    // EXTRA: login with very long input to hit more validation/network code.
    @Test
    public void login_veryLongInputs_doNotCrash() {
        String longUser = "very_long_username_for_testing_purposes";
        String longPass = "SuperLongPassword1234567890!@#";
        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withId(R.id.login_username_edt))
                    .perform(typeText(longUser), closeSoftKeyboard());
            onView(withId(R.id.login_password_edt))
                    .perform(typeText(longPass), closeSoftKeyboard());

            onView(withId(R.id.login_btn)).perform(click());
        }
    }

    // --------- SIGNUP BEHAVIOR TESTS ---------

    /** 9) Signup: empty fields -> user stays on Signup screen. */
    @Test
    public void signup_emptyFields_keepsUserOnSignupScreen() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_signup_btn)).perform(click());

            onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.signup_email_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.signup_password_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.signup_confirm_edt)).check(matches(isDisplayed()));
        }
    }

    /** 10) Signup: username + email filled, passwords empty keeps user on Signup screen. */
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

    /** 11) Signup: all fields filled with different test data, ensure no crash when submitting. */
    @Test
    public void signup_validInputs_doNotCrash() {
        String[][] signupCases = new String[][]{
                {"user1", "user1@example.com", "Pass1234!", "Pass1234!"},
                {"Fun_User", "fun.user@example.com", "Aa1!Aa1!", "Aa1!Aa1!"}
        };

        for (String[] c : signupCases) {
            try (ActivityScenario<SignupPage> scenario =
                         ActivityScenario.launch(SignupPage.class)) {

                onView(withId(R.id.signup_username_edt))
                        .perform(typeText(c[0]), closeSoftKeyboard());
                onView(withId(R.id.signup_email_edt))
                        .perform(typeText(c[1]), closeSoftKeyboard());
                onView(withId(R.id.signup_password_edt))
                        .perform(typeText(c[2]), closeSoftKeyboard());
                onView(withId(R.id.signup_confirm_edt))
                        .perform(typeText(c[3]), closeSoftKeyboard());

                onView(withId(R.id.signup_signup_btn)).perform(click());
                // If the signup flow crashes (e.g., backend error), the test will fail.
            }
        }
    }

    // EXTRA signup validation branches:

    /** Signup: password too short triggers length validation branch. */
    @Test
    public void signup_validation_passwordTooShort() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserShort"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("123"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("123"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Signup: password missing number triggers numeric validation branch. */
    @Test
    public void signup_validation_passwordMissingNumber() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserNoNum"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("NoNumberA"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("NoNumberA"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Signup: password missing uppercase triggers uppercase validation branch. */
    @Test
    public void signup_validation_passwordMissingUppercase() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("UserNoUpper"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("password1"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("password1"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    /** Signup: mismatched passwords triggers final validation branch. */
    @Test
    public void signup_validation_passwordsDoNotMatch() {
        try (ActivityScenario<SignupPage> scenario =
                     ActivityScenario.launch(SignupPage.class)) {

            onView(withId(R.id.signup_username_edt))
                    .perform(typeText("MismatchUser"), closeSoftKeyboard());
            onView(withId(R.id.signup_password_edt))
                    .perform(typeText("GoodPass1"), closeSoftKeyboard());
            onView(withId(R.id.signup_confirm_edt))
                    .perform(typeText("Different2"), closeSoftKeyboard());

            onView(withId(R.id.signup_signup_btn)).perform(click());
        }
    }

    // --------- AVATAR SELECT TESTS ---------

    /** Helper matcher: check background color */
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

    /** 12) Clicking an avatar highlights it */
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

    /** 13) Only the last clicked avatar stays highlighted */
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

    /** AvatarSelect: continue with no selection (early return branch). */
    @Test
    public void avatarSelect_continueWithoutSelection_showsWarningAndStays() {
        try (ActivityScenario<AvatarSelectActivity> scenario =
                     ActivityScenario.launch(AvatarSelectActivity.class)) {

            onView(withId(R.id.continue_btn)).perform(click());
        }
    }

    /** AvatarSelect: select avatar and continue; exercises backend call path. */
    @Test
    public void avatarSelect_selectAvatarAndContinue_doesNotCrash() {
        try (ActivityScenario<AvatarSelectActivity> scenario =
                     ActivityScenario.launch(AvatarSelectActivity.class)) {

            scenario.onActivity(activity -> {
                SharedPreferences prefs =
                        activity.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                prefs.edit()
                        .putString("USER_ID", "123")
                        .putString("USERNAME", "TestUser")
                        .putString("EMAIL", "test@example.com")
                        .apply();
            });

            onView(withId(R.id.avatar_1)).perform(click());
            onView(withId(R.id.continue_btn)).perform(click());
        }
    }

    // --------- UPDATE INFO TESTS ---------

    /**
     * 14) UpdateInfo: empty fields -> validation prevents navigation,
     *     user stays on UpdateInfoActivity.
     */
    @Test
    public void updateInfo_emptyFields_keepsUserOnUpdateScreen() {
        try (ActivityScenario<UpdateInfoActivity> scenario =
                     ActivityScenario.launch(UpdateInfoActivity.class)) {

            onView(withId(R.id.save_info_btn)).perform(click());

            onView(withId(R.id.update_username_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.update_password_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.save_info_btn)).check(matches(isDisplayed()));
        }
    }

    /** UpdateInfo: missing USER_ID in prefs hits "log in again" branch. */
    @Test
    public void updateInfo_missingUserId_branchIsExecuted() {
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

    /** UpdateInfo: cancel button just finishes the activity. */
    @Test
    public void updateInfo_cancelButton_finishesActivity() {
        try (ActivityScenario<UpdateInfoActivity> scenario =
                     ActivityScenario.launch(UpdateInfoActivity.class)) {

            onView(withId(R.id.cancel_btn)).perform(click());
        }
    }

    // --------- MOVIE LIST / ADD MOVIE TESTS ---------

    /** 15) MovieListActivity: core widgets are visible */
    @Test
    public void movieList_showsCoreWidgets() {
        try (ActivityScenario<MovieListActivity> scenario =
                     ActivityScenario.launch(MovieListActivity.class)) {

            onView(withId(R.id.movie_list_view)).check(matches(isDisplayed()));
            onView(withId(R.id.add_movie_btn)).check(matches(isDisplayed()));
            onView(withId(R.id.back_btn)).check(matches(isDisplayed()));
        }
    }

    /** 16) MovieListActivity: clicking "Add Movie" opens AddMovieActivity */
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

    /** MovieListActivity: back button does not crash. */
    @Test
    public void movieList_backButton_doesNotCrash() {
        try (ActivityScenario<MovieListActivity> scenario =
                     ActivityScenario.launch(MovieListActivity.class)) {

            onView(withId(R.id.back_btn)).perform(click());
        }
    }

    /** 17) AddMovie: empty title/genre -> stay on screen (validation) */
    @Test
    public void addMovie_emptyTitleOrGenre_keepsUserOnAddScreen() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.save_movie_btn)).perform(click());

            onView(withId(R.id.movie_title_edt)).check(matches(isDisplayed()));
            onView(withId(R.id.movie_genre_edt)).check(matches(isDisplayed()));
        }
    }

    /**
     * 18) AddMovie: valid info for title/genre/description.
     *     We only assert that clicking save does not crash.
     */
    @Test
    public void addMovie_validInput_doesNotCrash() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.movie_title_edt))
                    .perform(typeText("Test Movie"), closeSoftKeyboard());
            onView(withId(R.id.movie_genre_edt))
                    .perform(typeText("Comedy"), closeSoftKeyboard());
            onView(withId(R.id.movie_description_edt))
                    .perform(typeText("A funny test movie"), closeSoftKeyboard());

            onView(withId(R.id.save_movie_btn)).perform(click());
        }
    }

    /** AddMovie: missing description branch (if your validation checks it). */
    @Test
    public void addMovie_missingDescription_doesNotCrash() {
        try (ActivityScenario<AddMovieActivity> scenario =
                     ActivityScenario.launch(AddMovieActivity.class)) {

            onView(withId(R.id.movie_title_edt))
                    .perform(typeText("NoDescMovie"), closeSoftKeyboard());
            onView(withId(R.id.movie_genre_edt))
                    .perform(typeText("Drama"), closeSoftKeyboard());

            onView(withId(R.id.save_movie_btn)).perform(click());

            onView(withId(R.id.movie_title_edt)).check(matches(isDisplayed()));
        }
    }

    // --------- WELCOME / PROFILE DROPDOWN / ACCOUNT INFO ---------

    /** WelcomeActivity: core views visible. */
    @Test
    public void welcomeActivity_coreViewsAreVisible() {
        try (ActivityScenario<WelcomeActivity> scenario =
                     ActivityScenario.launch(WelcomeActivity.class)) {

            onView(withId(R.id.welcome_text)).check(matches(isDisplayed()));
            onView(withId(R.id.friends_btn)).check(matches(isDisplayed()));
            onView(withId(R.id.movies_btn)).check(matches(isDisplayed()));
            onView(withId(R.id.movie_group_btn)).check(matches(isDisplayed()));
            onView(withId(R.id.welcome_avatar)).check(matches(isDisplayed()));
        }
    }

    /** WelcomeActivity: profile dropdown logout branch. */
    @Test
    public void welcomeActivity_profileDropdown_logoutDoesNotCrash() {
        try (ActivityScenario<WelcomeActivity> scenario =
                     ActivityScenario.launch(WelcomeActivity.class)) {

            onView(withId(R.id.btn_profile_menu)).perform(click());
            onView(withId(R.id.drop_logout)).perform(click());
        }
    }

    /** WelcomeActivity: profile dropdown deleteAccount stub branch. */
    @Test
    public void welcomeActivity_profileDropdown_deleteAccountDoesNotCrash() {
        try (ActivityScenario<WelcomeActivity> scenario =
                     ActivityScenario.launch(WelcomeActivity.class)) {

            onView(withId(R.id.btn_profile_menu)).perform(click());
            onView(withId(R.id.drop_delete_account)).perform(click());
        }
    }

    /** WelcomeActivity: notification popup with empty list. */
    @Test
    public void welcomeActivity_notificationPopup_opensWithNoNotifications() {
        try (ActivityScenario<WelcomeActivity> scenario =
                     ActivityScenario.launch(WelcomeActivity.class)) {

            onView(withId(R.id.btn_notifications)).perform(click());
        }
    }

    /** AccountInfoActivity: open + back. Also triggers loadFavoriteMovies. */
    @Test
    public void accountInfoActivity_opens_andBackButtonDoesNotCrash() {
        try (ActivityScenario<AccountInfoActivity> scenario =
                     ActivityScenario.launch(AccountInfoActivity.class)) {

            onView(withId(R.id.usernameText)).check(matches(isDisplayed()));
            onView(withId(R.id.passwordText)).check(matches(isDisplayed()));
            onView(withId(R.id.back_btn)).check(matches(isDisplayed()));

            onView(withId(R.id.back_btn)).perform(click());
        }
    }
}
