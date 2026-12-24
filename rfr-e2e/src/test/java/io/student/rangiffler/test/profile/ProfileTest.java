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

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Objects;

@Feature("Profile")
@Story("Profile")
@UsePlaywright
final class ProfileTest {

  private static final String FIRST_NAME = "Alex";
  private static final String SURNAME = "Petrov";
  private static final String COUNTRY = "Germany";
  private static final String UNSAVED_FIRST_NAME = "Temporary";
  private static final String UNSAVED_SURNAME = "TemporarySurname";
  private static final String UNSAVED_COUNTRY = "France";
  private static final String AVATAR = "avatar.png";
  private static final String UPDATED_AVATAR = "avatar_updated.png";

  @Test
  @DisplayName("User can save first name, surname and avatar and see them after reload")
  void savesProfileFieldsAndShowsThemAfterReload(Page page, @User TestUser user) {
    final String avatarDataUrl = avatarDataUrl(AVATAR);
    openProfile(page, user)
        .fillProfileForm(FIRST_NAME, SURNAME)
        .uploadAvatar(avatarImage(AVATAR))
        .checkThatAvatarEquals(avatarDataUrl)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameEquals(FIRST_NAME)
        .checkThatSurnameEquals(SURNAME)
        .checkThatAvatarEquals(avatarDataUrl);
  }

  @Test
  @DisplayName("Reset returns unsaved changes to the last saved values")
  void resetsUnsavedChangesToLastSavedValues(Page page, @User TestUser user) {
    final String savedAvatarDataUrl = avatarDataUrl(AVATAR);
    final ProfilePage profile = openProfile(page, user)
        .fillProfileForm(FIRST_NAME, SURNAME)
        .selectLocation(COUNTRY)
        .uploadAvatar(avatarImage(AVATAR))
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameEquals(FIRST_NAME)
        .checkThatSurnameEquals(SURNAME)
        .checkThatLocationEquals(COUNTRY)
        .checkThatAvatarEquals(savedAvatarDataUrl);

    profile.fillProfileForm(UNSAVED_FIRST_NAME, UNSAVED_SURNAME)
        .selectLocation(UNSAVED_COUNTRY)
        .uploadAvatar(avatarImage(UPDATED_AVATAR))
        .checkThatAvatarEquals(avatarDataUrl(UPDATED_AVATAR))
        .reset()
        .checkThatFirstNameEquals(FIRST_NAME)
        .checkThatSurnameEquals(SURNAME)
        .checkThatLocationEquals(COUNTRY)
        .checkThatAvatarEquals(savedAvatarDataUrl);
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

  private static Path avatarImage(String name) {
    try {
      return Path.of(Objects.requireNonNull(ProfileTest.class.getResource("/images/" + name)).toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Avatar image resource is not available", e);
    }
  }

  private static String avatarDataUrl(String name) {
    try {
      return "data:image/png;base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(avatarImage(name)));
    } catch (IOException e) {
      throw new IllegalStateException("Avatar image resource is not readable", e);
    }
  }
}
