package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LoginPage {

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator signInButton;
  private final Locator errorMessage;

  public LoginPage(Page page) {
    this.page = page;
    this.usernameInput = page.getByLabel("Username",
        new Page.GetByLabelOptions().setExact(true));
    this.passwordInput = page.getByLabel("Password",
        new Page.GetByLabelOptions().setExact(true));
    this.signInButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Sign in"));
    this.errorMessage = page.locator(".form__error");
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
  public MainPage submitLogin() {
    signInButton.click();
    return new MainPage(page);
  }

  @Step("Войти под пользователем `{username}`")
  public MainPage login(String username, String password) {
    fillUsername(username).fillPassword(password);
    return submitLogin();
  }

  @Step("Попытаться войти под пользователем `{username}`")
  public LoginPage loginExpectingFailure(String username, String password) {
    fillUsername(username).fillPassword(password);
    signInButton.click();
    return this;
  }

  @Step("Проверить, что вход отклонён с сообщением `{message}`")
  public LoginPage checkThatLoginFailed(String message) {
    assertThat(errorMessage).isVisible();
    assertThat(errorMessage).hasText(message);
    return this;
  }
}
