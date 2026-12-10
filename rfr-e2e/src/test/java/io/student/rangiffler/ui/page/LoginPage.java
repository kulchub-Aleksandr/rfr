package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LoginPage {

  public static final String URL = TestConfig.AUTH_URL + "/login";

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator signInButton;

  public LoginPage(Page page) {
    this.page = page;
    this.usernameInput = page.locator("[name=username]");
    this.passwordInput = page.locator("[name=password]");
    this.signInButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Sign in"));
  }

  @Step("Проверить, что открыта страница входа")
  public LoginPage checkThatPageOpened() {
    assertThat(usernameInput).isVisible();
    return this;
  }

  @Step("Заполнить имя пользователя `{username}`")
  public LoginPage fillUsername(String username) {
    usernameInput.fill(username);
    return this;
  }

  @Step("Заполнить пароль")
  public LoginPage fillPassword(String password) {
    passwordInput.fill(password);
    return this;
  }

  @Step("Нажать кнопку входа")
  public MyTravelsPage submitLogin() {
    signInButton.click();
    return new MyTravelsPage(page);
  }

  @Step("Войти под пользователем `{username}`")
  public MyTravelsPage login(String username, String password) {
    fillUsername(username).fillPassword(password);
    return submitLogin();
  }
}
