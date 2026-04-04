package com.example.travelling;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anyOf;

import android.os.SystemClock;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;

import com.example.travelling.ui.auth.RegisterActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RegisterOtpFlowTest {

    @Test
    public void sendOtp_shouldShowStatusMessage() {
        try (ActivityScenario<RegisterActivity> ignored = ActivityScenario.launch(RegisterActivity.class)) {
            long unique = System.currentTimeMillis() % 100000;
            String username = "otpuser" + unique;
            String email = "otp" + unique + "@example.com";

            onView(withId(R.id.etFullName)).perform(replaceText("OTP Tester"), closeSoftKeyboard());
            onView(withId(R.id.etUsername)).perform(replaceText(username), closeSoftKeyboard());
            onView(withId(R.id.etEmail)).perform(replaceText(email), closeSoftKeyboard());
            onView(withId(R.id.etPhone)).perform(replaceText("0912345678"), closeSoftKeyboard());
            onView(withId(R.id.etPassword)).perform(replaceText("abc12345"), closeSoftKeyboard());
            onView(withId(R.id.etConfirmPassword)).perform(replaceText("abc12345"), closeSoftKeyboard());
            onView(withId(R.id.etConfirmPassword)).perform(closeSoftKeyboard());
            onView(withId(R.id.btnSendOtp)).perform(scrollTo(), click());

            boolean hasResult = waitForStatusText(20000L);
            if (!hasResult) {
                throw new AssertionError("Timeout waiting OTP status result");
            }

            onView(withId(R.id.tvOtpStatus)).check(matches(anyOf(
                    withText(org.hamcrest.Matchers.containsString("Da gui OTP")),
                    withText(org.hamcrest.Matchers.containsString("Khong gui duoc email OTP"))
            )));
        }
    }

    private boolean waitForStatusText(long timeoutMs) {
        long start = SystemClock.elapsedRealtime();
        while (SystemClock.elapsedRealtime() - start < timeoutMs) {
            try {
                onView(withId(R.id.tvOtpStatus)).check(matches(anyOf(
                        withText(org.hamcrest.Matchers.containsString("Da gui OTP")),
                        withText(org.hamcrest.Matchers.containsString("Khong gui duoc email OTP"))
                )));
                return true;
            } catch (Throwable ignored) {
                SystemClock.sleep(500L);
            }
        }
        return false;
    }
}
