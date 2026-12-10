package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.HeaderComponent;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class MyTravelsPage {

  public static final String URL = TestConfig.FRONT_URL + "/my-travels";

  private final Page page;
  private final HeaderComponent header;
  private final Locator travelsHeading;

  public MyTravelsPage(Page page) {
    this.page = page;
    this.header = new HeaderComponent(page);
    this.travelsHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Travels map"));
  }

  @Step("Открыть страницу путешествий")
  public MyTravelsPage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта страница путешествий")
  public MyTravelsPage checkThatPageOpened() {
    assertThat(page).hasURL(Pattern.compile(".*/my-travels"));
    assertThat(travelsHeading).isVisible();
    return this;
  }

  @Step("Открыть профиль пользователя")
  public ProfilePage openProfile() {
    return header.openProfile();
  }
}
