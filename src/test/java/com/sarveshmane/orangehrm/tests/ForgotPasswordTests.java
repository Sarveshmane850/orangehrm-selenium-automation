package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.config.ConfigReader;
import com.sarveshmane.orangehrm.pages.ForgotPasswordPage;
import com.sarveshmane.orangehrm.pages.LoginPage;
import org.testng.annotations.Test;

public class ForgotPasswordTests extends BaseTest {

    @Test(groups = "regression", description = "Submitting a reset request leads to the outcome screen")
    public void resetRequestShowsOutcomeScreen() {
        ForgotPasswordPage forgot = openLoginPage().openForgotPassword();
        assertEquals(forgot.getTitle(), "Reset Password");

        forgot.requestReset(ConfigReader.get("admin.username"));

        // The public demo may not send e-mails, so it can answer "sent successfully" or "was not sent".
        // Either way the request must be processed and the outcome screen shown.
        String outcome = forgot.getOutcomeTitle();
        assertTrue(outcome.toLowerCase().startsWith("reset password link"), "Unexpected outcome: " + outcome);
    }

    @Test(groups = "regression", description = "Cancel on the reset screen goes back to login")
    public void cancelReturnsToLogin() {
        LoginPage login = openLoginPage().openForgotPassword().cancel();

        assertTrue(login.isDisplayed(), "Login form should be shown after cancelling");
    }

    @Test(groups = "regression", description = "Username is required to request a reset")
    public void resetRequiresUsername() {
        ForgotPasswordPage forgot = openLoginPage().openForgotPassword().requestReset("");

        assertEquals(forgot.getFieldErrors(), java.util.List.of("Required"));
    }
}
