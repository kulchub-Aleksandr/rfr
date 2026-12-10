package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.ui.page.ProfilePage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class HeaderComponent {

  private final Page page;
  private final Locator profileLink;

  public HeaderComponent(Page page) {
    this.page = page;
    this.profileLink = page.locator(".MuiDrawer-paper")
        .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Profile"));
  }

  @Step("Проверить, что шапка отображается")
  public HeaderComponent checkThatHeaderVisible() {
    assertThat(profileLink).isVisible();
    return this;
  }

  @Step("Перейти в профиль из шапки")
  public ProfilePage openProfile() {
    profileLink.click();
    return new ProfilePage(page);
  }
}
