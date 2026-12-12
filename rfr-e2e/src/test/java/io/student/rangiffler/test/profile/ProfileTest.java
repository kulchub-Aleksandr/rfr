package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.ProfilePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

@Feature("Profile")
@Story("Profile")
@UsePlaywright
final class ProfileTest {

  private static final String FIRST_NAME = "Alex";
  private static final String SURNAME = "Petrov";
  private static final String COUNTRY = "Germany";
  private static final String UNSAVED_FIRST_NAME = "Temporary";

  @Test
  @DisplayName("User can save first name, surname and avatar and see them after reload")
  void savesProfileFieldsAndShowsThemAfterReload(Page page, @User TestUser user) {
    openProfile(page, user)
        .fillProfileForm(FIRST_NAME, SURNAME)
        .uploadAvatar(avatarImage())
        .checkThatAvatarDisplayed()
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameEquals(FIRST_NAME)
        .checkThatSurnameEquals(SURNAME)
        .checkThatAvatarDisplayed();
  }

  @Test
  @DisplayName("Reset returns unsaved changes to the last saved values")
  void resetsUnsavedChangesToLastSavedValues(Page page, @User TestUser user) {
    final ProfilePage profile = openProfile(page, user)
        .fillFirstName(FIRST_NAME)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameEquals(FIRST_NAME);

    profile.fillFirstName(UNSAVED_FIRST_NAME)
        .reset()
        .checkThatFirstNameEquals(FIRST_NAME);
  }

  @Test
  @DisplayName("User can change the country and see it after reload")
  void changesCountryDeterministically(Page page, @User TestUser user) {
    openProfile(page, user)
        .selectLocation(COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationEquals(COUNTRY);
  }

  private static ProfilePage openProfile(Page page, TestUser user) {
    return new LandingPage(page).open()
        .openLogin()
        .checkThatPageOpened()
        .login(user.username(), user.password())
        .checkThatPageOpened()
        .openProfile()
        .checkThatPageOpened()
        .checkThatUsernameEquals(user.username());
  }

  private static Path avatarImage() {
    try {
      return Path.of(Objects.requireNonNull(ProfileTest.class.getResource("/images/avatar.png")).toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Avatar image resource is not available", e);
    }
  }
}
