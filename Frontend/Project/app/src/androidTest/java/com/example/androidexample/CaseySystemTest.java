package com.example.androidexample;

import android.content.Context;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withTagValue;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.JMock1Matchers.equalTo;
import static org.junit.Assert.*;
import static org.junit.matchers.JUnitMatchers.containsString;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class CaseySystemTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    public void login() {
        onView(withId(R.id.main_login_btn)).perform(click());
        onView(withId(R.id.login_username_edt)).perform(typeText("casey"), closeSoftKeyboard());
        onView(withId(R.id.login_password_edt)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.login_login_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
    }

    public static String getText(final Matcher<View> matcher) {
        final String[] text = new String[1];
        onView(matcher).perform(new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TextView.class);
            }

            @Override
            public String getDescription() {
                return "getting text from a TextView";
            }

            @Override
            public void perform(UiController uiController, View view) {
                TextView tv = (TextView) view;
                text[0] = tv.getText().toString();
            }
        });
        return text[0];
    }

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


    @Test
    public void testLogin() {
        login();
        onView(withId(R.id.join_lobby_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testSignupAndDeleteAccount() {
        onView(withId(R.id.main_signup_btn)).perform(click());
        onView(withId(R.id.old_username_edt)).perform(typeText("newAccount4"), closeSoftKeyboard());
        onView(withId(R.id.new_username_edt)).perform(typeText("newAccount4@gmail.com"), closeSoftKeyboard());
        onView(withId(R.id.old_password_edt)).perform(typeText("12345"), closeSoftKeyboard());
        onView(withId(R.id.new_password_edt)).perform(typeText("12345"), closeSoftKeyboard());
        onView(withId(R.id.signup_signup_btn)).perform(click());
        onView(withId(R.id.update_btn)).perform(click());
        onView(withId(R.id.login_username_edt)).perform(typeText("newAccount4"), closeSoftKeyboard());
        onView(withId(R.id.login_password_edt)).perform(typeText("12345"), closeSoftKeyboard());
        onView(withId(R.id.login_login_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(withId(R.id.settings_delete_account_btn)).perform(click());
        onView(withId(R.id.main_login_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void testCardStats() {
        login();
        onView(withId(R.id.main_cards_btn)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(withId(R.id.cards_availablezero_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withText(containsString("Longhorn"))).inRoot(isDialog()).check(matches(isDisplayed()));
    }

    @Test
    public void testSwitchCardsBattleDeck() {
        login();
        onView(withId(R.id.main_cards_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_availablezero_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("Switch to Battle Deck")).inRoot(isDialog()).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_battlenine_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_availablenine_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("Switch to Battle Deck")).inRoot(isDialog()).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_battlenine_btn)).perform(click());
    }

    @Test
    public void testAdminCards() {
        login();
        onView(withId(R.id.main_cards_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_admin_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_unlock_all_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_add_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withId(R.id.card_name)).perform(typeText("Goblin"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_attack)).perform(typeText("10"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_defense)).perform(typeText("5"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_health)).perform(typeText("20"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_image)).perform(typeText("cy_card.png"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.character_image)).perform(typeText("cy_character.png"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("OK")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_unlock_all_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_back_btn)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(withId(R.id.cards_availableten_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withText(containsString("Goblin"))).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(isRoot()).perform(waitFor(500));
        onView(withText("OK")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_admin_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_id_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        String text = getText(withId(R.id.card_id_id));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_update_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_id)).perform(typeText(text), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_name)).perform(typeText("Goblins"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_attack)).perform(typeText("10"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_defense)).perform(typeText("5"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_health)).perform(typeText("20"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_image)).perform(typeText("cy_card.png"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.character_image)).perform(typeText("cy_character.png"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("OK")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_back_btn)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(withId(R.id.cards_availableten_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withText(containsString("Goblins"))).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(isRoot()).perform(waitFor(500));
        onView(withText("OK")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_admin_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cards_delete_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.card_id)).perform(typeText(text), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("OK")).perform(click());
    }

    @Test
    public void testBans() {
        login();
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.bans_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withTagValue(is((Object)"thebanButton"))).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.dialogReason)).perform(typeText("testing"), closeSoftKeyboard());
        onView(withText("OK")).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withTagValue(is((Object)"unbanButton"))).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withTagValue(is((Object)"thebanButton"))).check(matches(isDisplayed()));
    }

    @Test
    public void testRequests() {
        login();
        onView(withId(R.id.main_settings_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.request_access_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.requests_admin_checkbox)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.requests_moderator_checkbox)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.requests_create_btn)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.requests_admin_btn)).perform(click());
        onView(isRoot()).perform(waitFor(3000));
        onView(withTagValue(is((Object)"rejectButton"))).check(matches(isDisplayed()));
        onView(withTagValue(is((Object)"acceptButton"))).perform(click());
        onView(isRoot()).perform(waitFor(500));
    }
}