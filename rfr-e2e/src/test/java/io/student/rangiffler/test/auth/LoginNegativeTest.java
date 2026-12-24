package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.config.PlaywrightOptions;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.utils.RandomDataUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("Authentication")
@Story("Login")
@UsePlaywright(PlaywrightOptions.class)
final class LoginNegativeTest {

  private static final String BAD_CREDENTIALS = "Bad credentials";

  @Test
  @DisplayName("Sign in fails with 'Bad credentials' for a wrong password")
  void rejectsWrongPassword(Page page, @User TestUser user) {
    new LandingPage(page).open()
        .openLogin()
        .checkThatPageOpened()
        .loginExpectingFailure(user.username(), user.password() + "x")
        .checkThatLoginFailed(BAD_CREDENTIALS);
  }

  @Test
  @DisplayName("Sign in fails with 'Bad credentials' for an unknown user")
  void rejectsUnknownUser(Page page) {
    new LandingPage(page).open()
        .openLogin()
        .checkThatPageOpened()
        .loginExpectingFailure(RandomDataUtils.randomUsername(), RandomDataUtils.randomPassword())
        .checkThatLoginFailed(BAD_CREDENTIALS);
  }
}
