package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class ProfilePage {

  public static final String URL = TestConfig.frontUrl() + "/profile";

  private final Page page;
  private final Locator profileHeading;
  private final Locator usernameInput;

  public ProfilePage(Page page) {
    this.page = page;
    this.profileHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("My profile"));
    this.usernameInput = page.locator("#username");
  }

  @Step("Открыть страницу профиля")
  public ProfilePage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта страница профиля")
  public ProfilePage checkThatPageOpened() {
    assertThat(profileHeading).isVisible();
    return this;
  }

  @Step("Проверить, что профиль принадлежит пользователю `{username}`")
  public ProfilePage checkThatUsernameEquals(String username) {
    assertThat(usernameInput).hasValue(username);
    return this;
  }
}
