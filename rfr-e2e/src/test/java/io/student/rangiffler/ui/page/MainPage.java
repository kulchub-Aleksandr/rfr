package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.HeaderComponent;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class MainPage {

  public static final String URL = TestConfig.FRONT_URL + "/my-travels";

  private final Page page;
  private final HeaderComponent header;
  private final Locator travelsHeading;
  private final Locator photosHeading;
  private final Locator onlyMyTravelsButton;
  private final Locator withFriendsButton;
  private final Locator addPhotoButton;

  public MainPage(Page page) {
    this.page = page;
    this.header = new HeaderComponent(page);
    this.travelsHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Travels map").setExact(true));
    this.photosHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Photos").setExact(true));
    this.onlyMyTravelsButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Only my travels").setExact(true));
    this.withFriendsButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("With friends").setExact(true));
    this.addPhotoButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Add photo").setExact(true));
  }

  @Step("Открыть главную страницу")
  public MainPage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта главная страница")
  public MainPage checkThatPageOpened() {
    assertThat(page).hasURL(Pattern.compile(".*/my-travels"));
    assertThat(travelsHeading).isVisible();
    return this;
  }

  @Step("Проверить, что на главной странице видны карта путешествий, фильтр и кнопка добавления фото")
  public MainPage checkThatMainElementsVisible() {
    assertThat(travelsHeading).isVisible();
    assertThat(photosHeading).isVisible();
    assertThat(onlyMyTravelsButton).isVisible();
    assertThat(onlyMyTravelsButton).hasAttribute("aria-pressed", "true");
    assertThat(withFriendsButton).isVisible();
    assertThat(addPhotoButton).isVisible();
    return this;
  }

  @Step("Открыть профиль пользователя")
  public ProfilePage openProfile() {
    return header.openProfile();
  }
}
