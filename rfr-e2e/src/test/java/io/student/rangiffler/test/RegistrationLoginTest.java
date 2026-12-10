package io.student.rangiffler.test;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("Authentication")
@Story("Registration and login")
@UsePlaywright
class RegistrationLoginTest {

  @Test
  @DisplayName("New user can register an account")
  void registerNewUserTest(Page page) {
    final TestUser user = TestUser.random();

    new LandingPage(page).open()
        .openRegister()
        .checkThatPageOpened()
        .register(user.username(), user.password(), user.password())
        .checkThatRegistrationSucceeded()
        .openSignIn()
        .checkThatPageOpened();
  }

  @Test
  @DisplayName("New user can register and sign in with the created account")
  void registerAndLoginTest(Page page) {
    final TestUser user = TestUser.random();

    final LandingPage landingPage = new LandingPage(page).open();
    landingPage.openRegister()
        .checkThatPageOpened()
        .register(user.username(), user.password(), user.password())
        .checkThatRegistrationSucceeded()
        .openSignIn()
        .checkThatPageOpened()
        .openLogin()
        .checkThatPageOpened()
        .login(user.username(), user.password())
        .checkThatPageOpened()
        .openProfile()
        .checkThatPageOpened()
        .checkThatUsernameEquals(user.username());
  }
}
