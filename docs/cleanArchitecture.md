# 3. Чистая архитектура: слои и план реструктуризации

> Материал лабораторной №2. Текущее состояние описано в [отчёте лабораторной №4](refactoringResult.md).

**Авторы:** Неверов Никита, Станковский Павел

## 3.1. Краткая идея

Чистая архитектура делит приложение на концентрические слои. Главное правило — **правило зависимостей**: исходный код зависит только «внутрь». Внутренние слои (бизнес-правила) ничего не знают о внешних (CLI, база данных, криптобиблиотеки).

```
┌───────────────────────────────────────────────┐
│  Presentation / Infrastructure (детали)       │
│  ┌─────────────────────────────────────────┐  │
│  │  Application (сценарии использования)   │  │
│  │  ┌───────────────────────────────────┐  │  │
│  │  │  Domain (сущности, правила)       │  │  │
│  │  └───────────────────────────────────┘  │  │
│  └─────────────────────────────────────────┘  │
└───────────────────────────────────────────────┘
        зависимости направлены внутрь →
```

## 3.2. Какие слои можно выделить в проекте

| Слой | Ответственность | Что знает |
|------|----------------|-----------|
| **Domain** | Сущности и бизнес-правила: пользователь, ресурс, права, действия, наследование прав, формат пути | Ничего внешнего |
| **Application** | Сценарий «проверить доступ»; порты (интерфейсы) к данным и безопасности; результат проверки | Domain |
| **Infrastructure** | Реализации портов: хранилища в памяти, SHA-256, генерация соли, начальные данные | Application, Domain |
| **Presentation (CLI)** | Разбор аргументов, справка, преобразование результата в код возврата процесса | Application, Domain |
| **Composition root** | `main` — создаёт реализации и связывает слои | Все слои |

## 3.3. Распределение текущих классов по слоям

### Что есть сейчас и куда это попадёт

| Текущий элемент | Файл | Целевой слой | Куда именно |
|-----------------|------|--------------|-------------|
| `Action` (без `fromString`) | `Model.kt` | Domain | `domain/model/Action.kt` |
| `Action.fromString` | `Model.kt` | Application | `application/ActionParser.kt` (или правило `ParseActionRule`) |
| `Permission` | `Model.kt` | Domain | `domain/model/Permission.kt` |
| `User` | `Data.kt` | Domain | `domain/model/User.kt` |
| `ResourceDef` (+ `ResourceNode`, неиспользуемый) | `Data.kt` | Domain | `domain/model/Resource.kt` |
| `Data.effectivePermission` | `Data.kt` | Domain | `domain/service/PermissionResolver.kt` |
| `isValidResourcePath`, `RESOURCE_NAME_REGEX` | `Main.kt` | Domain | `domain/model/ResourcePath.kt` |
| `Data.users`, `findUser` | `Data.kt` | Infrastructure | `infrastructure/persistence/InMemoryUserRepository.kt` |
| `Data.resources`, `maxVolume` | `Data.kt` | Infrastructure | `infrastructure/persistence/InMemoryResourceRepository.kt` |
| Начальные пользователи/ресурсы (`hashUser`) | `Data.kt` | Infrastructure | `infrastructure/persistence/DemoDataSeeder.kt` |
| `Security.hash`, `hashPassword`, `verify` | `Security.kt` | Infrastructure | `infrastructure/security/Sha256PasswordHasher.kt` |
| Генерация соли | `Security.kt` | Infrastructure | `infrastructure/security/SecureRandomSaltGenerator.kt` |
| `toHex` / `fromHex` | `Security.kt` | Infrastructure | `infrastructure/security/HexCodec.kt` |
| Логика внутри `run()` | `Main.kt` | Application | `application/CheckAccessUseCase.kt` + `application/rule/*` |
| `ExitCodes` | `Main.kt` | Presentation | `presentation/cli/ExitCodes.kt` |
| Разбор аргументов (`ArgParser`) | `Main.kt` | Presentation | `presentation/cli/CliArgumentsParser.kt` |
| `printHelp` | `Main.kt` | Presentation | `presentation/cli/HelpPrinter.kt` |
| `main` | `Main.kt` | Composition root | `Main.kt` (только сборка зависимостей) |

### Новые компоненты

| Компонент | Слой | Назначение |
|-----------|------|-----------|
| `ResourcePath` | Domain | Value object: валидный путь, `segments`, `prefixes` |
| `PermissionResolver` | Domain | Объединение прав по цепочке родитель → потомок |
| `UserRepository` | Application (порт) | `findByLogin(login): User?` |
| `ResourceRepository` | Application (порт) | `findByPath(path): Resource?`, `existsChain(path)` |
| `PasswordHasher` | Application (порт) | `hash(password, salt)` |
| `PasswordVerifier` | Application (порт) | `verify(password, user)` |
| `AccessRequest` | Application | Входные данные: логин, пароль, действие, ресурс, объём |
| `AccessResult` / `DenyReason` | Application | `Granted` или причина отказа (sealed class) |
| `AccessRule` | Application | Один шаг проверки (цепочка правил, OCP) |
| `CheckAccessUseCase` | Application | Выполняет правила по порядку, возвращает `AccessResult` |
| `ExitCodeMapper` | Presentation | `AccessResult` → код 0–8 |

## 3.4. Целевая структура каталогов

Совместима с `kotlinc src` — отдельная система сборки не нужна.

```
src/
└── main/kotlin
    ├── Main.kt                          # composition root
    ├── domain/
    │   ├── model/
    │   │   ├── Action.kt
    │   │   ├── Permission.kt
    │   │   ├── ResourcePath.kt
    │   │   ├── Resource.kt
    │   │   └── User.kt
    │   └── service/
    │       └── PermissionResolver.kt
    ├── application/
    │   ├── AccessRequest.kt
    │   ├── AccessResult.kt              # Granted / Denied(DenyReason)
    │   ├── CheckAccessUseCase.kt
    │   ├── port/
    │   │   ├── UserRepository.kt
    │   │   ├── ResourceRepository.kt
    │   │   ├── PasswordHasher.kt
    │   │   └── PasswordVerifier.kt
    │   └── rule/
    │       ├── AccessRule.kt
    │       ├── ValidateRequestRule.kt   # код 7
    │       ├── ParseActionRule.kt       # код 4
    │       ├── AuthenticateRule.kt      # коды 3 и 2
    │       ├── ResourceExistsRule.kt    # код 6
    │       ├── PermissionRule.kt        # код 5
    │       └── VolumeLimitRule.kt       # код 8
    ├── infrastructure/
    │   ├── persistence/
    │   │   ├── InMemoryUserRepository.kt
    │   │   ├── InMemoryResourceRepository.kt
    │   │   └── DemoDataSeeder.kt
    │   └── security/
    │       ├── Sha256PasswordHasher.kt
    │       ├── SecureRandomSaltGenerator.kt
    │       └── HexCodec.kt
    └── presentation/
        └── cli/
            ├── CliArgumentsParser.kt
            ├── HelpPrinter.kt
            ├── ExitCodes.kt
            └── ExitCodeMapper.kt
test/
└── kotlin/ …                              # зеркальная структура пакетов
```

## 3.5. Граф зависимостей после реструктуризации

```
presentation ──────► application ──────► domain
                          ▲                 ▲
infrastructure ───────────┴─────────────────┘
(реализует порты application, использует domain)

Main.kt (composition root) ──► все слои
```

Допустимые импорты:

| Из пакета | Можно импортировать | Нельзя |
|-----------|--------------------|--------|
| `domain` | только `kotlin.*` | `application`, `infrastructure`, `presentation`, `java.security`, `kotlinx.cli` |
| `application` | `domain` | `infrastructure`, `presentation`, `kotlinx.cli` |
| `infrastructure` | `application.port`, `domain`, `java.security` | `presentation` |
| `presentation` | `application`, `domain`, `kotlinx.cli` | `infrastructure` |
| `Main.kt` | всё | — |

## 3.6. Интерфейсы и абстракции, которые нужно добавить

```kotlin
// application/port
interface UserRepository { fun findByLogin(login: String): User? }

interface ResourceRepository {
    /** Возвращает ресурс или null, если ресурс или любой из его родителей не существует. */
    fun findByPath(path: ResourcePath): ResourceChain?
}

interface PasswordHasher  { fun hash(password: String, saltHex: String): String }
interface PasswordVerifier { fun verify(password: String, user: User): Boolean }

// application/rule
interface AccessRule {
    /** null — правило пройдено, иначе итоговый отказ. */
    fun check(ctx: AccessContext): AccessResult.Denied?
}

// application
sealed class AccessResult {
    object Granted : AccessResult()
    data class Denied(val reason: DenyReason) : AccessResult()
}

enum class DenyReason {
    BAD_FORMAT, UNKNOWN_ACTION, BAD_LOGIN, BAD_PASSWORD, NO_RESOURCE, NO_ACCESS, VOLUME_EXCEEDED
}
```

Контракт `ResourceRepository.findByPath` должен однозначно описывать «ресурс существует» (весь путь, а не только лист) — это закрывает контрактный риск L-1 из отчёта по SOLID.

Дополнительно:

- `Console`/`PrintStream` — для вывода справки (тестируемость).
- `Clock` — не нужен сейчас, но пригодится, если появятся правила по времени.

## 3.7. План реструктуризации (по шагам)

| № | Шаг | Результат |
|---|-----|-----------|
| 1 | Создать каталоги пакетов, перенести файлы **без изменения логики**; обновить `package` и `import` | Сборка и `test.sh` зелёные |
| 2 | Вынести `ResourcePath`, `PermissionResolver`; `Permission` → `Set<Action>` | Чистый домен |
| 3 | Описать порты и `AccessResult`; написать `CheckAccessUseCase` и правила | Логика отделена от CLI |
| 4 | Перенести `Data`/`Security` в `infrastructure` как реализации портов | Нет `object Data`/`object Security` |
| 5 | Вынести CLI: `CliArgumentsParser`, `HelpPrinter`, `ExitCodeMapper` | `Main.kt` — только сборка |
| 6 | Добавить unit-тесты слоёв `domain` и `application` с фейками | Быстрые тесты |
| 7 | Добавить в `test.sh` проверку правила зависимостей (`grep` запрещённых импортов) | Архитектура защищена от деградации |

Пример проверки правила зависимостей в `test.sh`:

```bash
# domain не должен импортировать внешние слои
if grep -rE "import ((application|infrastructure|presentation)|java\.security|kotlinx\.cli)" src/main/kotlin/domain; then
  echo "FAIL: нарушено правило зависимостей в domain"; exit 1
fi
```

## 3.8. Сборка без систем сборки

- `build.sh`: `kotlinc src …` обходит каталоги рекурсивно, менять компиляцию не придётся.
- Тесты компилируются отдельным вызовом `kotlinc src test -cp <jar'ы тестовых библиотек>`, а запускаются через `java -jar junit-platform-console-standalone.jar`.
- Все внешние jar'ы лежат в `libs/`; их скачивание автоматизируется в скрипте (в Gradle/Maven нужды нет).

## 3.9. Что даёт реструктуризация

| Было | Станет |
|------|--------|
| Вся логика в `run()`; проверить можно только запуском JVM | Use case проверяется unit-тестами с фейками |
| Смена хранилища/алгоритма хеширования затрагивает логику | Подменяется реализация порта в `main` |
| Новое действие — правка 5+ мест | Новое значение `enum Action` |
| Новая проверка — правка `run()` | Новый класс `AccessRule` в списке |
| Логика знает про коды процесса | Только `ExitCodeMapper` знает про коды |

## 3.10. Сквозной пример: путь запроса

```
CLI args ──► CliArgumentsParser ──► AccessRequest
                                      │
                                      ▼
                           CheckAccessUseCase
                  (правила по порядку: 7→4→3→2→6→5→8)
                    │          │            │
               UserRepository  │      PermissionResolver
               PasswordVerifier│      ResourceRepository
                                      ▼
                               AccessResult
                                      │
                                      ▼
                              ExitCodeMapper ──► exitProcess(код)
```
