---
name: rfr-e2e-bundle
description: Эталон учебного задания для rfr-e2e — бандл rfr-l01.bundle (коммит 28b95c2): как его читать, эталонная раскладка config/data/db/jupiter/ui/test/auth и SQL, принятые отличия текущего кода и правило выравнивания API перед новыми задачами. Использовать при сверке rfr-e2e с эталоном или если новое задание может опираться на его API.
---

# Skill: эталон rfr-e2e (rfr-l01.bundle)

## Источник эталона

- Бандл лежит в корне репозитория: `rfr-l01.bundle`, эталонный коммит `28b95c2`.
- Читать только через `git show 28b95c2:<путь>`; рабочую ветку не переключать, бандл не коммитить (он untracked).
- Эталон — источник истины при расхождении требований и кода; текущие принятые отличия перечислены ниже.

## Эталонная раскладка

- `config/TestConfig` — static-методы (`frontUrl()`, `authUrl()`, `authJdbcUrl()`, `apiJdbcUrl()`, `dbUsername()`, `dbPassword()`); приоритет `-Drfr.<ключ>` → `RFR_<КЛЮЧ>` → default.
- `utils/RandomDataUtils` — имя `lynx.<11 символов UUID>`, пароль `<5 символов UUID>zR`.
- `data/TestUser`, `data/UserFixture`, `data/db/Databases` (HikariCP), `data/db/Jdbc` (`client`, `inTransaction`, `sql(Databases, name)`).
- `jupiter/annotation/User` (`@ExtendWith(UserExtension.class)`), `jupiter/extension/UserExtension` (fixture в Store, закрытие через AutoCloseable).
- `ui/page/*`, `ui/component/Header`.
- Тесты — `test/auth/LoginTest`, `test/auth/RegistrationTest`.
- SQL — `src/test/resources/sql/auth` и `sql/api`.

## Принятые отличия текущего кода

Чек-листу не противоречат, менять без необходимости не нужно:

- `model/TestUser` вместо `data/TestUser`.
- Отдельный `data/db/Sql` вместо метода `Jdbc.sql(Databases, name)`.
- Имена методов PO: `openLogin()`/`login()`, `submitRegistration()`/`register()`, `openProfile()` в `MainPage` вместо геттера `header()`.
- `Header.checkThatHeaderVisible()`/`openProfile()` вместо `checkThatUserIsSignedIn()`/`goToProfile()`.
- Статический `UserFixture.create()` вместо instance-метода.
- Дополнительная очистка photo/like/statistics в `UserFixture` (таблицы уже есть в миграции).
- snake_case-имена SQL (`create_user.sql`) вместо kebab-case (`create-user.sql`).
- Тесты размечены Allure (`@Feature`/`@Story`/`@DisplayName`) вместо `@Tag("deep")`.
- Версии зависимостей в `build.gradle` через Spring Boot BOM (включая HikariCP) вместо явных версий.

## Правило выравнивания

Если новое задание (или пример кода к нему) опирается на точный API эталона — `Jdbc.sql(AUTH, "create-user")`, `data.TestUser`, `header().goToProfile()`, `fillRegistrationForm(username, password)`, `@Tag("deep")` — сначала приведи соответствующий код к эталону, затем реализуй задание.

## Чек-лист сверки

- [ ] Прочитан актуальный файл эталона через `git show 28b95c2:<путь>`, ветка не менялась.
- [ ] Проверены `TestConfig`, `RandomDataUtils`, `Databases`, `UserFixture`, `UserExtension`, `User`, PO, `Header`, расположение тестов и SQL.
- [ ] Расхождения либо отсутствуют, либо перечислены выше как принятые.
- [ ] При интеграции нового задания конфликтующий API приведён к эталону.
- [ ] `.\gradlew :rfr-e2e:compileTestJava` проходит.
