package com.sarveshmane.orangehrm.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.sarveshmane.orangehrm.base.BaseTest;
import com.sarveshmane.orangehrm.pages.ForgotPasswordPage;
import com.sarveshmane.orangehrm.pages.LoginPage;
import org.testng.annotations.Test;

public class ForgotPasswordTests extends BaseTest {

    @Test(groups = "regression", description = "A reset request shows the confirmation screen")
    public void resetRequestShowsConfirmation() {
        ForgotPasswordPage forgot = openLoginPage().openForgotPassword();
        assertEquals(forgot.getTitle(), "Reset Password");

        forgot.requestReset("qa.automation.user");

        assertEquals(forgot.getTitle(), "Reset Password link sent successfully");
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
