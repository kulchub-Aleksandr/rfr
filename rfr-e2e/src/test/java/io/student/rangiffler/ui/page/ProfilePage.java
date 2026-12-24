package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import java.nio.file.Path;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class ProfilePage {

  private final Page page;
  private final Locator profileHeading;
  private final Locator usernameInput;
  private final Locator firstNameInput;
  private final Locator surnameInput;
  private final Locator locationSelect;
  private final Locator locationOptions;
  private final Locator avatarInput;
  private final Locator avatarImage;
  private final Locator saveButton;
  private final Locator resetButton;
  private final Locator successMessage;

  public ProfilePage(Page page) {
    this.page = page;
    this.profileHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("My profile"));
    this.usernameInput = page.getByLabel("Username",
        new Page.GetByLabelOptions().setExact(true));
    this.firstNameInput = page.getByLabel("First Name",
        new Page.GetByLabelOptions().setExact(true));
    this.surnameInput = page.getByLabel("Surname",
        new Page.GetByLabelOptions().setExact(true));
    this.locationSelect = page.getByRole(AriaRole.COMBOBOX,
        new Page.GetByRoleOptions().setName("Location"));
    this.locationOptions = page.getByRole(AriaRole.OPTION);
    this.avatarInput = page.locator("main #image__input");
    this.avatarImage = avatarInput.locator("xpath=..").locator("img");
    this.saveButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Save").setExact(true));
    this.resetButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Reset").setExact(true));
    this.successMessage = page.getByText("Your profile is successfully updated");
  }

  @Step("Проверить, что открыта страница профиля")
  public ProfilePage checkThatPageOpened() {
    assertThat(profileHeading).isVisible();
    return this;
  }

  @Step("Перезагрузить страницу профиля")
  public ProfilePage reload() {
    page.reload();
    return checkThatPageOpened();
  }

  @Step("Проверить, что профиль принадлежит пользователю `{username}`")
  public ProfilePage checkThatUsernameEquals(String username) {
    assertThat(usernameInput).hasValue(username);
    return this;
  }

  @Step("Заполнить имя")
  public ProfilePage fillFirstName(String firstName) {
    firstNameInput.fill(firstName);
    return this;
  }

  @Step("Заполнить фамилию")
  public ProfilePage fillSurname(String surname) {
    surnameInput.fill(surname);
    return this;
  }

  @Step("Выбрать страну `{country}`")
  public ProfilePage selectLocation(String country) {
    locationSelect.click();
    locationOption(country).click();
    return this;
  }

  @Step("Загрузить аватар")
  public ProfilePage uploadAvatar(Path file) {
    avatarInput.setInputFiles(file);
    return this;
  }

  @Step("Сохранить профиль")
  public ProfilePage save() {
    saveButton.click();
    return this;
  }

  @Step("Сбросить несохранённые изменения профиля")
  public ProfilePage reset() {
    resetButton.click();
    return this;
  }

  @Step("Заполнить имя и фамилию в профиле")
  public ProfilePage fillProfileForm(String firstName, String surname) {
    fillFirstName(firstName).fillSurname(surname);
    return this;
  }

  @Step("Проверить, что профиль сохранён")
  public ProfilePage checkThatProfileUpdated() {
    assertThat(successMessage).isVisible();
    return this;
  }

  @Step("Проверить имя `{firstName}`")
  public ProfilePage checkThatFirstNameEquals(String firstName) {
    assertThat(firstNameInput).hasValue(firstName);
    return this;
  }

  @Step("Проверить фамилию `{surname}`")
  public ProfilePage checkThatSurnameEquals(String surname) {
    assertThat(surnameInput).hasValue(surname);
    return this;
  }

  @Step("Проверить страну `{country}`")
  public ProfilePage checkThatLocationEquals(String country) {
    assertThat(locationSelect).hasText(country);
    return this;
  }

  @Step("Проверить, что отображается загруженный аватар")
  public ProfilePage checkThatAvatarEquals(String avatarDataUrl) {
    assertThat(avatarImage).isVisible();
    assertThat(avatarImage).hasAttribute("src", avatarDataUrl);
    return this;
  }

  private Locator locationOption(String country) {
    return locationOptions.filter(new Locator.FilterOptions()
        .setHas(page.getByRole(AriaRole.IMG,
            new Page.GetByRoleOptions().setName(country).setExact(true))));
  }
}
