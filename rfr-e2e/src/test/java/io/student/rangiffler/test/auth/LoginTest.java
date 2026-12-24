package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("Authentication")
@Story("Login")
@UsePlaywright
final class LoginTest {

  @Test
  @DisplayName("Existing user can sign in and open own profile")
  void letsExistingUserSignIn(Page page, @User TestUser user) {
    new LandingPage(page).open()
        .openLogin()
        .checkThatPageOpened()
        .login(user.username(), user.password())
        .checkThatPageOpened()
        .openProfile()
        .checkThatPageOpened()
        .checkThatUsernameEquals(user.username());
  }
}
