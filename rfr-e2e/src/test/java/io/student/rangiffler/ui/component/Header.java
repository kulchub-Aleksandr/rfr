package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.ui.page.ProfilePage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class Header {

  private final Page page;
  private final Locator logo;
  private final Locator profileLink;

  public Header(Page page) {
    this.page = page;
    Locator banner = page.getByRole(AriaRole.BANNER);
    this.logo = banner.getByRole(AriaRole.HEADING,
        new Locator.GetByRoleOptions().setName("Rangiffler").setExact(true));
    this.profileLink = banner.getByRole(AriaRole.LINK,
        new Locator.GetByRoleOptions().setName("Profile").setExact(true));
  }

  @Step("Проверить, что шапка отображается")
  public Header checkThatHeaderVisible() {
    assertThat(logo).isVisible();
    assertThat(profileLink).isVisible();
    return this;
  }

  @Step("Перейти в профиль из шапки")
  public ProfilePage openProfile() {
    profileLink.click();
    return new ProfilePage(page);
  }
}
