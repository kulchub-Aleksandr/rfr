# AGENTS.md

Rangiffler (rfr) — дипломный проект QA.GURU Advanced: GraphQL-приложение для путешествий (карта, лента фото, друзья). Детали по модулям — в README и AGENTS.md соответствующих модулей.

## Модули (проверка wf)
| Модуль | Роль | Порт |
|---|---|---|
| [rfr-api](rfr-api/README.md) ([AGENTS.md](rfr-api/AGENTS.md)) | GraphQL-бэкенд, OAuth 2.0 Resource Server | 8081 |
| [rfr-auth](rfr-auth/README.md) ([AGENTS.md](rfr-auth/AGENTS.md)) | OAuth 2.1 / OIDC authorization server, аккаунты пользователей | 9001 |
| [rfr-gql-client](rfr-gql-client/README.md) ([AGENTS.md](rfr-gql-client/AGENTS.md)) | SPA-фронтенд на React + TypeScript | 3001 |
| [rfr-e2e](rfr-e2e/AGENTS.md) | E2E-тесты (JUnit 6 + Playwright + Allure) | — |

## Структура репозитория
- Многопроектная сборка Gradle (корневой `settings.gradle` включает **только** `rfr-api`, `rfr-auth`, `rfr-e2e`).
- `rfr-gql-client/` — **отдельный** npm/Vite-проект (React 19 + TS + Apollo), НЕ входит в Gradle-сборку.
- Java 25 (Gradle toolchain), Gradle 9.7.1 (использовать `./gradlew`), Spring Boot 4.1; MySQL 8.4 на 3306 (root/secret).

## Стиль кода
- Без комментариев и Javadoc в коде (Java, TypeScript, SQL, конфиги). Предпочитать понятные имена, небольшие методы и явные типы; удалять устаревшие комментарии при редактировании файла. Аннотации (`@Step`, `@Test`, ...) комментариями не считаются.

## Команды
- БД: `docker compose up -d --wait mysql` (из корня) — запускает MySQL через `compose.yaml` и ждёт healthcheck.
- Порядок запуска: MySQL → `rfr-auth` → `rfr-api` → фронтенд. Точные команды — в README/AGENTS каждого модуля.
- Оба бэкенда (из корня): `./gradlew runAll` — параллельно запускает `:rfr-auth:bootRun` и `:rfr-api:bootRun` (требуется `org.gradle.parallel=true` в `gradle.properties`).
- E2E (из корня): `./gradlew e2e` — запускает все тесты `rfr-e2e` (`:rfr-e2e:test`, Playwright UI-тесты); юнит-тестов бэкендов нет. Когда это можно запускать — см. «Запуск тестов».
- Фронтенд (из корня): `cd rfr-gql-client && npm ci && npm run dev` (порт 3001). `npm ci` ставит строго по `package-lock.json` для чистых/воспроизводимых установок; при добавлении или обновлении зависимостей использовать `npm install <pkg>`.

## Проверки компиляции
- Общий скрипт: `.claude/hooks/compile-java.sh` принимает путь к файлу (или JSON-полезную нагрузку Claude на stdin), запускает `:module:compileTestJava`/`:module:compileJava` для `.java` и `npx tsc --noEmit` для `.ts`/`.tsx` внутри `rfr-gql-client`, печатает `[compile-check] ...: OK|FAILED`. Флаг `--strict` завершает с ненулевым кодом при ошибке; `--claude` печатает JSON-объект `PostToolUse` с `hookSpecificOutput.additionalContext`, чтобы вывод попал в цикл агента Claude (Kilo получает тот же вывод через плагин, добавляющий его к результату инструмента).
- Claude Code вызывает его через `PostToolUse` (`Edit|Write|MultiEdit`) в `.claude/settings.json`. Kilo вызывает отслеживаемый плагин `.kilo/plugin/compile-check.ts` (`tool.execute.after` для `edit`/`write`/`patch`). Другим агентам нужна своя конфигурация хуков.
- Ручной запуск (Windows Git Bash): `"C:\Program Files\Git\bin\bash.exe" .claude/hooks/compile-java.sh <path>`; `--strict` для ненулевого кода выхода.
- Хук — быстрая локальная проверка, а не единственный барьер: CI `.github/workflows/build.yml` всё равно компилирует модули и собирает фронтенд в чистом окружении.

## Запуск тестов
- **Не** запускать `./gradlew e2e` / `./gradlew :rfr-e2e:test` и не поднимать e2e-стенд (MySQL, `rfr-auth`, `rfr-api`, фронтенд) без явного разрешения пользователя.
- Явное разрешение = задача просит запустить/исправить тесты или пользователь подтвердил. «Написать/добавить тест» — не разрешение запускать набор.
- Можно без спроса: `./gradlew :rfr-e2e:compileTestJava`, `./gradlew build` (Gradle-модули) и `npm run build` / `npm run lint` в `rfr-gql-client`.
- Причины: e2e нужен живой стенд и изменяет схемы `rangiffler-*` через фикстуры.

## Git / PR
- `origin` — личный форк `kulchub-Aleksandr/rfr`; `upstream` — `qa-guru/rfr`. Ветки пушить в `origin`; PR по домашкам — в форк, не в upstream.
- `AGENTS.md` (корневой и модульные), `.claude/**`, `.kilo/plugin/compile-check.ts` и `.kilo/kilo.json` отслеживаются. Локально остаются только `docs/` и остальное в `.kilo/`.
