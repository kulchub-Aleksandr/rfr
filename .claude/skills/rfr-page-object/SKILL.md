---
name: rfr-page-object
description: Создание и модификация Page Object (PO) в rfr-e2e по проектному стандарту (Playwright + Allure): public final класс, композиция вместо наследования, ui/page и ui/component, локаторы в private final полях, @Step на русском (геттеры можно без @Step), checkThat-проверки, агрегированные бизнес-действия, URL и open() только при разрешённом прямом переходе, запрет сетевого/БД-кода. Использовать при добавлении или изменении любого PO.
---

# Skill: Page Object (rfr-e2e)

Стандарт для создания и модификации Page Object в `rfr-e2e`. Все правила обязательны.

## Раскладка

- Базовый пакет: `io.student.rangiffler`.
- Страницы: `rfr-e2e/src/test/java/io/student/rangiffler/ui/page/**` (`ui/page`).
- Переиспользуемые компоненты: `rfr-e2e/src/test/java/io/student/rangiffler/ui/component/**` (`ui/component`).
- Тесты не живут в `ui/` и не содержат локаторов.

## Обязательные правила класса

1. Класс — `public final`.
2. Только композиция, никакого наследования PO друг от друга и никакого `extends BasePage`.
3. Общая логика нескольких страниц выносится в компонент в `ui/component` и подключается композицией:
   `private final HeaderComponent header;` (инициализируется в конструкторе).
4. Все поля — `private final`. Единственное исключение — URL: `public static final String URL`.
5. `public static final String URL` **обязателен, только если на страницу разрешён прямой переход**:
   - относительный путь страницы (`"/my-travels"`) либо абсолютный URL, собранный из `TestConfig` (`TestConfig.FRONT_URL + "/my-travels"`);
   - URL не хардкодит хост, если он уже есть в `TestConfig`;
   - если прямой переход запрещён (страница открывается только после авторизации или по цепочке действий), `URL` и `open()` могут отсутствовать, а страница создаётся действием другого PO: `return new TargetPage(page);`.
6. Конструктор принимает **только** `Page` и ничего больше. Никаких строк-локаторов, конфигов, клиентов, репозиториев в конструкторе.
7. Все локаторы — поля `private final Locator`, инициализируются в конструкторе из `Page` (или из уже созданного `Locator`).
   Никаких строковых констант-локаторов и никаких `page.locator(...)` внутри методов.
8. Компоненты создаются внутри конструктора PO и хранятся в `private final` полях.

## Методы

### Действия

- Аннотация `@Step` на русском языке обязательна у каждого метода-действия и у методов компонентов. Исключение — геттеры (см. ниже).
- Параметры в шаге — через `{param}`: `@Step("Войти под пользователем `{username}`")`.
- Если после действия остаёмся на странице — `return this;`.
- Если ожидается переход — `return new TargetPage(page);` (тип возврата — целевой PO).
- Действия не возвращают `void` и `boolean`.

### Геттеры

- Геттер — метод без действий, который только возвращает `Locator` или прочитанное значение (например, `page.url()`).
- Геттеры можно не аннотировать `@Step`; отсутствие `@Step` у геттера не является нарушением.
- Геттеры не заменяют `checkThat...`: проверки остаются в `checkThat...` на web-first assertions.
- Геттер не выполняет клики, `fill`, навигацию и другие действия.

### Проверки

- Имя строго начинается с `checkThat...`: `checkThatPageOpened`, `checkThatRegistrationSucceeded`, `checkThatErrorDisplayed`.
- Внутри — **только** Playwright web-first assertions (`assertThat(...)` из `PlaywrightAssertions`).
- Запрещены любые другие операции в `checkThat`: клики, fill, навигация, `if`, циклы, вычисления, ожидания, сбор данных, логирование.
- Возвращают `this`.

### Агрегированные бизнес-действия

Если PO содержит набор действий с единым бизнес-смыслом (например, заполнение всех полей регистрации и отправка), добавь агрегирующий метод, чтобы тест не вызывал атомарные методы по одному:

```java
@Step("Заполнить форму регистрации для `{username}`")
public RegisterPage fillRegistrationForm(String username, String password, String passwordSubmit) { ... }

@Step("Зарегистрировать пользователя `{username}`")
public RegisterPage register(String username, String password, String passwordSubmit) {
  fillRegistrationForm(username, password, passwordSubmit).submitRegistration();
  return this;
}
```

Именование агрегатов: `fill<...>Form`, `<businessAction>` (например `register`, `login`, `createTravel`). Атомарные методы при этом сохраняются.

## Пример страницы

```java
package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.HeaderComponent;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class MyTravelsPage {

  public static final String URL = TestConfig.FRONT_URL + "/my-travels";

  private final Page page;
  private final HeaderComponent header;
  private final Locator travelsHeading;
  private final Locator profileLink;

  public MyTravelsPage(Page page) {
    this.page = page;
    this.header = new HeaderComponent(page);
    this.travelsHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Travels map"));
    this.profileLink = page.locator(".MuiDrawer-paper")
        .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Profile"));
  }

  @Step("Открыть страницу путешествий")
  public MyTravelsPage open() {
    page.navigate(URL);
    return checkThatPageOpened();
  }

  @Step("Проверить, что открыта страница путешествий")
  public MyTravelsPage checkThatPageOpened() {
    assertThat(travelsHeading).isVisible();
    return this;
  }

  public Locator profileLink() {
    return profileLink;
  }

  @Step("Открыть профиль пользователя")
  public ProfilePage openProfile() {
    profileLink.click();
    return new ProfilePage(page);
  }
}
```

`open()` приводится как пример и не обязателен: если переход на страницу возможен только изнутри приложения, `open()` и `URL` могут не создаваться.

## Пример страницы без прямого перехода

```java
public final class ProfilePage {

  private final Page page;
  private final HeaderComponent header;
  private final Locator profileHeading;

  public ProfilePage(Page page) {
    this.page = page;
    this.header = new HeaderComponent(page);
    this.profileHeading = page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("My profile"));
  }

  @Step("Проверить, что открыта страница профиля")
  public ProfilePage checkThatPageOpened() {
    assertThat(profileHeading).isVisible();
    return this;
  }

  @Step("Перейти на страницу путешествий из шапки")
  public MyTravelsPage openTravels() {
    return header.openTravels();
  }
}
```

## Пример компонента

```java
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
  private final Locator travelsLink;
  private final Locator logoutButton;

  public HeaderComponent(Page page) {
    this.page = page;
    this.profileLink = page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Profile"));
    this.travelsLink = page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Travels"));
    this.logoutButton = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Logout"));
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

  @Step("Перейти на страницу путешествий из шапки")
  public MyTravelsPage openTravels() {
    travelsLink.click();
    return new MyTravelsPage(page);
  }
}
```

## Практические правила (выведены из ревью)

### 1. MUI Select и option

- MUI `Select` — это `combobox` с именем из `InputLabel`, а не `#id` и не `button`. Открывай его через `page.getByRole(AriaRole.COMBOBOX, setName("<Label>"))`.
- Option ищи по флагу, а не по видимому тексту: доступное имя option дублирует страну («France France»), потому что складывается из `alt` картинки и текста.
- Список option держи в `private final Locator` (`page.getByRole(AriaRole.OPTION)`), а конкретный option получай `filter(...)` этого поля по `IMG` с точным `alt`:

```java
private Locator locationOption(String country) {
  return locationOptions.filter(new Locator.FilterOptions()
      .setHas(page.getByRole(AriaRole.IMG,
          new Page.GetByRoleOptions().setName(country).setExact(true))));
}
```

`page.getByRole(...)` внутри такого private-хелпера допустим: он строит относительный `has`-фильтр, а не новый несвязанный локатор. `page.locator(...)` и строки-локаторы в методах по-прежнему запрещены.

### 2. Ожидание результата действия

- Результат действия подтверждай web-first проверкой пользовательского сообщения (например, «Your profile is successfully updated») в `checkThat...`, а не сетевым ответом: PO не работает с сетью и не ждёт GraphQL.
- Если следующий шаг — `reload()`, без такого ожидания он обгонит мутацию и прочитает старые данные. Ассерт видимого сообщения сам ретраится и закрывает гонку.

### 3. Strict mode и дублирующиеся `id`

- Переиспользуемый компонент может рендерить один `id` несколько раз (например, `ImageUpload` с `id="image__input"` в форме и в постоянно смонтированном диалоге с `keepMounted`). Голый `#id` тогда падает по strict mode.
- Не полагайся на `#id`: скоупь локатор по контейнеру/лендмарку, где элемент реально находится, либо бери по label/role, уникальному для инстанса.

```java
this.avatarInput = page.locator("main #image__input");
this.avatarImage = avatarInput.locator("xpath=..").locator("img");
```

### 4. CSS только там, где нет роли

- Локатор по CSS допустим, если у элемента нет доступной роли/имени (например, серверный `.form__error` — это `<p>` без роли).
- В остальных случаях предпочитай role/label; CSS не должен становиться заменой семантике.

### 5. Без секретов в `@Step`

- В текст `@Step` не подставляй пароль, токены и другие секреты.
- Параметры шага — только безопасные значения: `{username}`, `{message}`, `{country}`.

### 6. Локаль серверных сообщений

- Текст серверных страниц (`rfr-auth`, Spring Security) зависит от локали клиента, а не от PO. Не подстраивайся под локаль ОС и не ослабляй ассерт.
- Фиксируй locale браузера вне PO (в опциях Playwright), чтобы сообщение было стабильным: `Bad credentials`, а не локализованный вариант системы.

### 7. Конфиг локали через `PlaywrightOptions`

- Держи одну фабрику опций в `config/PlaywrightOptions` (`implements OptionsFactory`, класс `public final`). В ней задавай только общие для тестов настройки; сейчас — локаль:

```java
public final class PlaywrightOptions implements OptionsFactory {

  @Override
  public Options getOptions() {
    return new Options()
        .setContextOptions(new Browser.NewContextOptions().setLocale("en-US"));
  }
}
```

- Подключай её аннотацией на классе теста: `@UsePlaywright(PlaywrightOptions.class)`. Не смешивай с `DefaultOptions` в одном классе — иначе локаль сбросится.
- Почему через контекст: `setLocale` выставляет `Accept-Language` во всех запросах контекста, а сервер (`DispatcherServlet` → `AcceptHeaderLocaleResolver`) по нему выбирает бандл `messages_*.properties`. Поэтому английский текст Spring Security (`Bad credentials`) стабилен на любой ОС.
- Не фиксируй локаль в `rfr-auth` (`spring.web.locale` и т.п.): это меняет продукт для всех клиентов и маскирует локализацию. Локаль — часть эмуляции клиента в тесте, а не PO.
- Нужна только тестам, проверяющим серверный текст; для клиентских текстов SPA не обязательна.

## Явные запреты внутри PO

Внутри PO запрещено всё, кроме `Page`, `Locator`, Playwright-ассертов, `@Step` и собственных PO/компонентов. В частности, **нельзя**:

- выполнять сетевые запросы: HTTP-клиенты, REST/GraphQL-вызовы, `APIRequestContext`, `OkHttp`, `HttpClient`, `RestTemplate`, `WebClient`, gRPC;
- работать с БД: JDBC, `DataSource`, `JdbcTemplate`, репозитории, SQL, ORM;
- читать/писать файлы, JSON, properties, ресурсы;
- использовать `Thread.sleep`, `page.waitForTimeout`, самописные ретраи и polling;
- внедрять бизнес-логику, валидацию данных, генерацию пользователей, авторизацию токенами;
- держать ассерты вне `checkThat...` и держать логику внутри `checkThat...`;
- наследоваться от других PO, `BasePage` или делать PO абстрактными;
- принимать в конструкторе что-либо кроме `Page`.

Подготовка данных, авторизация по API, работа с БД — только в фикстурах/хелперах вне PO.

## Порядок работы

### Создание PO

1. Определи пакет: `ui/page` для страницы, `ui/component` для переиспользуемого блока.
2. Создай `public final` класс с `private final Page page`, локаторами и компонентами. `public static final String URL` добавляй, только если на страницу разрешён прямой переход.
3. Инициализируй все поля в единственном конструкторе `MyPage(Page page)`.
4. Добавь `checkThat...` методы (только ассерты) и методы-действия (`this` или новый PO). `open()` добавляй вместе с `URL`; без прямого перехода страница создаётся действием другого PO.
5. Добавь агрегированный метод, если есть бизнес-сценарий из нескольких атомарных действий.
6. Все методы-действия — с `@Step` на русском; геттеры можно оставлять без `@Step`.

### Модификация существующего PO

1. Прочитай PO и его использование в тестах.
2. Убери наследование (`extends BasePage` и т.п.), переведи на композицию.
3. Замени строковые константы-локаторы на `private final Locator`, создаваемые в конструкторе.
4. Переименуй `assertOpened`/`assert...` → `checkThat...`, оставь внутри только ассерты.
5. Переведи все `@Step` на русский, параметры — через `{...}` (геттеры можно оставить без `@Step`).
6. Убедись, что все поля `private final` (кроме `URL`), `URL` и `open()` есть при прямом переходе и могут отсутствовать, если он запрещён.
7. Вынеси повторяющиеся блоки в `ui/component` и подключи композицией.
8. Не меняй смысл тестов и не добавляй в PO сеть/БД/файлы.

## Чек-лист перед завершением

- [ ] `public final class`, без наследования.
- [ ] `public static final String URL` и `open()` присутствуют, если разрешён прямой переход; при запрете прямого перехода они могут отсутствовать; хост не захардкожен при наличии `TestConfig`.
- [ ] Конструктор принимает только `Page`.
- [ ] Все поля `private final`; все локаторы — `private final Locator` из конструктора.
- [ ] Действия возвращают `this` или `new TargetPage(page)`.
- [ ] Проверки называются `checkThat...` и содержат только ассерты.
- [ ] Агрегированный метод для бизнес-сценария добавлен.
- [ ] Все методы-действия аннотированы `@Step` на русском; геттеры — по необходимости.
- [ ] MUI `Select` открывается через `combobox`, опция выбирается `filter` по `IMG` с точным `alt`, не по тексту.
- [ ] Результат действия подтверждён web-first проверкой видимого сообщения; `reload()` не выполняется до подтверждения.
- [ ] Локаторы не опираются на дублирующиеся `id`; при strict mode — скоуп по контейнеру или label/role.
- [ ] CSS применяется только к элементам без роли; где есть роль/имя — используется role/label.
- [ ] В `@Step` нет паролей и секретов, только безопасные параметры.
- [ ] Тексты серверных сообщений не зависят от локали ОС: локаль зафиксирована через `PlaywrightOptions` и `@UsePlaywright(PlaywrightOptions.class)`.
- [ ] Нет сети, БД, файлов, sleep и прочей логики вне `Page`/`Locator`.
- [ ] Код компилируется: `.\gradlew :rfr-e2e:compileTestJava` из корня репозитория.
