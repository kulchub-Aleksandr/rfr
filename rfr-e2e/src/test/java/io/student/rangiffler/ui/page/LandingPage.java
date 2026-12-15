package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LandingPage {

  public static final String URL = TestConfig.frontUrl();

  private final Page page;
  private final Locator loginButton;
  private final Locator registerLink;

  public LandingPage(Page page) {
    this.page = page;
    this.loginButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Login"));
    this.registerLink = page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Register"));
  }

  @Step("Открыть главную страницу приложения")
  public LandingPage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта главная страница приложения")
  public LandingPage checkThatPageOpened() {
    assertThat(loginButton).isVisible();
    return this;
  }

  @Step("Перейти на страницу регистрации")
  public RegisterPage openRegister() {
    registerLink.click();
    return new RegisterPage(page);
  }

  @Step("Перейти на страницу входа")
  public LoginPage openLogin() {
    loginButton.click();
    return new LoginPage(page);
  }
}
