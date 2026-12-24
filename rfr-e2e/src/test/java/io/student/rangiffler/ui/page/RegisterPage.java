package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class RegisterPage {

  public static final String URL = TestConfig.authUrl() + "/register";

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator passwordSubmitInput;
  private final Locator signUpButton;
  private final Locator signInLink;
  private final Locator successMessage;

  public RegisterPage(Page page) {
    this.page = page;
    this.usernameInput = page.getByLabel("Username",
        new Page.GetByLabelOptions().setExact(true));
    this.passwordInput = page.getByLabel("Password",
        new Page.GetByLabelOptions().setExact(true));
    this.passwordSubmitInput = page.getByLabel("Confirm password",
        new Page.GetByLabelOptions().setExact(true));
    this.signUpButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Sign up"));
    this.signInLink = page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Sign in"));
    this.successMessage = page.getByText("Congratulations! You've registered!");
  }

  @Step("Открыть страницу регистрации")
  public RegisterPage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта страница регистрации")
  public RegisterPage checkThatPageOpened() {
    assertThat(usernameInput).isVisible();
    return this;
  }

  @Step("Заполнить форму регистрации для `{username}`")
  public RegisterPage fillRegistrationForm(String username, String password, String passwordSubmit) {
    usernameInput.fill(username);
    passwordInput.fill(password);
    passwordSubmitInput.fill(passwordSubmit);
    return this;
  }

  @Step("Отправить форму регистрации")
  public RegisterPage submitRegistration() {
    signUpButton.click();
    return this;
  }

  @Step("Зарегистрировать пользователя `{username}`")
  public RegisterPage register(String username, String password, String passwordSubmit) {
    fillRegistrationForm(username, password, passwordSubmit).submitRegistration();
    return this;
  }

  @Step("Проверить, что регистрация прошла успешно")
  public RegisterPage checkThatRegistrationSucceeded() {
    assertThat(successMessage).isVisible();
    return this;
  }

  @Step("Вернуться в приложение для входа")
  public LandingPage openSignIn() {
    signInLink.click();
    return new LandingPage(page);
  }
}
