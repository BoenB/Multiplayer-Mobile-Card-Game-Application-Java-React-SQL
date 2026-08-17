package com.example.androidexample;

import android.content.Context;
import android.view.View;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.Description;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


import static org.hamcrest.CoreMatchers.allOf;
import static org.junit.Assert.*;
import static org.junit.matchers.JUnitMatchers.containsString;

@RunWith(AndroidJUnit4.class)
public class GraysonSystemTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);


    public static ViewAction waitFor(final long millis) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isRoot();
            }

            @Override
            public String getDescription() {
                return "Wait for " + millis + " milliseconds.";
            }

            @Override
            public void perform(final UiController uiController, final View view) {
                uiController.loopMainThreadForAtLeast(millis);
            }
        };
    }

    public void login() {
        onView(withId(R.id.main_login_btn)).perform(click());
        onView(withId(R.id.login_username_edt)).perform(typeText("gray1"), closeSoftKeyboard());
        onView(withId(R.id.login_password_edt)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.login_login_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
    }

    @Test
    public void testLogin() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.join_lobby_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testChangeUsername() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(withId(R.id.settings_change_username_btn)).perform(click());
        onView(withId(R.id.old_username_edt)).perform(typeText("gray1"), closeSoftKeyboard());
        onView(withId(R.id.new_username_edt)).perform(typeText("gray2"), closeSoftKeyboard());
        onView(withId(R.id.old_password_edt)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.update_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.settings_change_username_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.settings_change_username_btn)).perform(click());
        onView(withId(R.id.old_username_edt)).perform(typeText("gray2"), closeSoftKeyboard());
        onView(withId(R.id.new_username_edt)).perform(typeText("gray1"), closeSoftKeyboard());
        onView(withId(R.id.old_password_edt)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.update_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.settings_change_username_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testChangePassword() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(withId(R.id.settings_reset_password_btn)).perform(click());
        onView(withId(R.id.new_username_edt)).perform(typeText("gray1"), closeSoftKeyboard());
        onView(withId(R.id.old_password_edt)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.new_password_edt)).perform(typeText("def"), closeSoftKeyboard());
        onView(withId(R.id.update_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.settings_reset_password_btn)).check(matches(isDisplayed()));
        onView(withId(R.id.settings_reset_password_btn)).perform(click());
        onView(withId(R.id.new_username_edt)).perform(typeText("gray1"), closeSoftKeyboard());
        onView(withId(R.id.old_password_edt)).perform(typeText("def"), closeSoftKeyboard());
        onView(withId(R.id.new_password_edt)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.update_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.settings_reset_password_btn)).check(matches(isDisplayed()));
    }


    @Test
    public void testStore() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withText("Store")).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.titleText)).check(matches(isDisplayed()));
        onView(withId(R.id.currencyValue)).check(matches(isDisplayed()));
        onView(isRoot()).perform(waitFor(5000));
        onView(withId(R.id.storeGrid)).check(matches(isDisplayed()));
    }

    @Test
    public void testLeaderboard() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.leaderboard_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.titleLeaderboard)).check(matches(isDisplayed()));
        onView(withId(R.id.friends_btn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.titleLeaderboard)).check(matches(isDisplayed()));
    }

    @Test
    public void testAddAndDeleteFriend() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(withId(R.id.friendsBtn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.addFriendButton)).perform(click());
        onView(withHint("Enter friend username"))
                .perform(replaceText("tim"), closeSoftKeyboard());
        onView(withText("Add")).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.backButton)).check(matches(isDisplayed()));
        onView(withText("tim")).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.popup_title)).check(matches(isDisplayed()));
        onView(withText("OK")).perform(click());
        onView(withId(R.id.deleteFriend)).perform(click());
        onView(withHint("Enter friend username"))
                .perform(replaceText("tim"), closeSoftKeyboard());
        onView(withText("Delete")).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.backButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testCreateAndLeaveLobby() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withText("Create Lobby")).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.lobbyName)).check(matches(isDisplayed()));
        onView(withId(R.id.leaveButton)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.join_lobby_btn)).check(matches(isDisplayed()));
    }


    @Test
    public void testChatHistory() {
        login();
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(withId(R.id.chatHistoryBtn)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.chatHistoryContainer)).check(matches(isDisplayed()));
    }
}
