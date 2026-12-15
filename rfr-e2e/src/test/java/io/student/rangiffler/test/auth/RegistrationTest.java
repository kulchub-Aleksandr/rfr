package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.data.UserFixture;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("Authentication")
@Story("Registration")
@UsePlaywright
final class RegistrationTest {

  @Test
  @DisplayName("Newly registered user can sign in and open own profile")
  void letsNewUserSignInRightAfterRegistration(Page page) {
    try (UserFixture fixture = new UserFixture(TestUser.random())) {
      final TestUser user = fixture.user();
      new RegisterPage(page)
          .open()
          .fillRegistrationForm(user.username(), user.password(), user.password())
          .submitRegistration()
          .checkThatRegistrationSucceeded()
          .openSignIn()
          .openLogin()
          .checkThatPageOpened()
          .login(user.username(), user.password())
          .checkThatMainElementsVisible()
          .openProfile()
          .checkThatPageOpened()
          .checkThatUsernameEquals(user.username());
    }
  }
}
