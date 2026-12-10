package io.student.rangiffler.test;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.jupiter.extension.UserExtension;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@Feature("Authentication")
@Story("Registration and login")
@UsePlaywright
@ExtendWith(UserExtension.class)
class RegistrationLoginTest {

  @Test
  @DisplayName("User created by UserExtension can sign in and open own profile")
  void registerAndLoginTest(Page page, @User TestUser user) {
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
