# 🏦 LoanHub

**LoanHub** — мобильное Android-приложение для оформления и управления кредитными заявками, построенное на принципах Clean Architecture, Multi-module и MVI. Проект демонстрирует продуктовый подход к разработке финтех-приложений: от динамического кредитного калькулятора до полноценной системы черновиков с неразрушающим редактированием.

> Стек: Kotlin · Jetpack Compose · Hilt · Room · Retrofit · Kotlinx Serialization · Coroutines/Flow · Material 3

<p align="center">
  <img src="docs/images/splash_screen.png" width="150" alt="Splash Screen" />
  <img src="docs/images/loan_dashboard.png" width="150" alt="Дашборд" />
  <img src="docs/images/loan_calculator.png" width="150" alt="Калькулятор" />
  <img src="docs/images/text_field_suggestions.png" width="150" alt="Автоподстановка" />
  <img src="docs/images/loan_applications.png" width="150" alt="Заявки" />
  <img src="docs/images/loan_applications_filter.png" width="150" alt="Фильтрация" />
  <img src="docs/images/loan_application_success.png" width="150" alt="Успешная подача" />
</p>

---

## 📑 Содержание

- [Реализация базовых функциональных требований](#-реализация-базовых-функциональных-требований)
- [Дополнительные возможности (Extra Features)](#-дополнительные-возможности-extra-features)
- [Архитектура и качество кода](#-архитектура-и-качество-кода)
- [Тестирование](#-тестирование)
- [Сборка и запуск](#-сборка-и-запуск)

---

## ✅ Реализация базовых функциональных требований

### БФТ-1: Дашборд кредитных продуктов

Главный экран отображает сетку кредитных продуктов (Наличные, Ипотека, Авто, Кредитная карта) с иконками, описаниями и ключевыми параметрами. Данные поступают через абстракцию `LoanOptionsProvider`, что позволяет в будущем заменить статический источник на REST API без изменений в UI-слое.

При переходе на продукт используются **Shared Element Transitions** — заголовок карточки плавно морфится в заголовок формы оформления.

![Дашборд кредитных продуктов](docs/images/loan_dashboard.png)

### БФТ-2: Кредитный калькулятор

Динамический калькулятор с аннуитетной формулой:

```
P = A × [r(1+r)^n] / [(1+r)^n − 1]
```

- Ввод суммы с `ThousandSeparatorTransformation` (визуальное разделение тысяч пробелами).
- Слайдер для выбора срока (мин/макс задаются продуктом).
- **Fluid gradient card** с `AnimatedContent` — ежемесячный платёж анимированно обновляется при каждом изменении параметров.
- Для ипотеки — автоподстановка адреса через DaData. Для автокредита — выбор марки автомобиля.

![Кредитный калькулятор](docs/images/loan_calculator.png)

### БФТ-3: Анкета персональных данных

Пошаговый визард из 6 этапов (`PRODUCT_INFO → LOAN_PARAMS → PERSONAL_DATA → PASSPORT → EMPLOYMENT → SUMMARY`), управляемый через `LoanApplicationStepsFactory`:

- **ФИО** — компонент `IdentityNameSection` с двумя режимами ввода (единая строка / раздельные поля), автоподстановка из DaData API с per-field индикацией загрузки.
- **Телефон** — маска `+7 (###) ###-##-##` через `RussianPhoneNumberVisualTransformation`.
- **СНИЛС** — маска `###-###-### ##` через `SnilsVisualTransformation`.
- **Email** — автоподстановка домена из DaData.
- **Паспорт** — серия/номер (`PassportVisualTransformation`), дата выдачи (`DateVisualTransformation`), код подразделения (`DepartmentCodeVisualTransformation`). Автоподстановка подразделения по коду через API ФМС.
- **Данные о работе** — поиск работодателя по ИНН (`FindPartyByInnUseCase`), валидация ИНН (10/12 цифр), мультивалютный доход с автоконвертацией в RUB через API курсов.

Вся валидация изолирована в доменных классах: `PersonalDataValidator`, `PassportDataValidator`, `EmploymentDataValidator`. UI получает только `UiText?` ошибки — никакой бизнес-логики в Composable.

![Анкета персональных данных](docs/images/text_field_suggestions.png)

### БФТ-4: Экран подтверждения и отправки

Финальный шаг `SUMMARY` отображает все введённые данные в read-only формате с разбивкой по секциям. Включает:

- Детальный расчёт: сумма, срок, ежемесячный платёж, общая сумма выплат, переплата, эффективная ставка.
- Чекбокс подтверждения достоверности данных.
- При отправке — анимированный `AnimatedCheckmark` на Canvas с `LoanSuccessScreen`.
- Навигация после успеха **полностью очищает back stack** формы — невозможно «смахнуть назад» к заполненной заявке.

![Экран подтверждения](docs/images/loan_application_success.png)

### БФТ-5: Список заявок

Экран `ApplicationListScreen` с двумя секциями:

- **Поданные/Архивные заявки** — список с `ApplicationItemCard`, отображающими тип кредита, сумму, дату, статус-бейдж (Подана / Архив / Импортирована).
- **Черновики** — отдельный экран с навигацией. Клик по черновику ведёт в `LoanApplicationEditRoute`, клик по поданной/архивной заявке — в `LoanApplicationViewRoute`.
- **`animateItem()`** на каждом элементе для плавных анимаций при фильтрации и сортировке.
- **`Crossfade`** между состояниями Loading → Empty → List.

![Список заявок](docs/images/loan_applications.png)

### БФТ-6: Фильтрация и сортировка

Реализована через `FilterBottomSheet` с продвинутой серверной (database-level) фильтрацией:

- Фильтр по типу кредита (`FilterChip`), диапазону суммы и срока, флагу импорта.
- 6 вариантов сортировки (по дате / сумме, по возрастанию / убыванию).
- Технически — `ApplicationQueryBuilder` формирует **динамический `SimpleSQLiteQuery`** с параметризованными аргументами (`?`) для защиты от SQL-инъекций.
- DAO использует `@RawQuery(observedEntities = [LoanApplicationEntity::class])` — реактивный `Flow`, обновляющийся автоматически при любых изменениях в таблице.

![Фильтрация заявок](docs/images/loan_applications_filter.png)

---

## 🚀 Дополнительные возможности (Extra Features)

### 📝 Система черновиков (Draft System)

- До 3 черновиков на каждый тип кредита.
- **Автосохранение** при выходе с подтверждением (`showSaveDraftDialog`).
- При повторном выборе кредитного продукта — **диалог восстановления** с выбором: продолжить черновик или начать заново.
- Черновик пропускает статичный шаг `PRODUCT_INFO` и сразу открывается на калькуляторе.

### ✏️ Неразрушающее редактирование (Non-destructive Editing)

Архитектурный паттерн, гарантирующий сохранность данных:

1. При нажатии «Редактировать» на поданной заявке создаётся **новый черновик** (`previousVersionId → оригинал`).
2. Оригинальная заявка **не архивируется** до момента отправки.
3. Если пользователь отменит редактирование — оригинал остаётся нетронутым.
4. При успешной отправке нового черновика оригинал автоматически переходит в статус `ARCHIVED`.
5. Используется **та же самая форма визарда** — zero code duplication.

### 📦 Импорт / Экспорт через SAF

- **Экспорт**: JSON и CSV через `ActivityResultContracts.CreateDocument`. Файл записывается напрямую в выбранный пользователем каталог через `ContentResolver.openOutputStream()`.
- **Импорт**: JSON и CSV с полной валидацией (обязательные поля, неизвестные поля, парсинг ошибок сериализации в локализованные `UiText`).
- **Безопасность**: нулевые runtime-permissions, нативный UX выбора файлов через системный file picker.

### 🔍 DaData API интеграция

Универсальный `AutoCompleteTextField` работает с 4 типами подсказок:
- ФИО (с поддержкой раздельного ввода фамилии, имени, отчества и per-field loading indicators).
- Email (автоподстановка домена).
- Адрес (регистрация и недвижимость).
- Подразделение ФМС (поиск по названию и коду).

Все запросы — с **debounce** (500 мс / 300 мс для email) и автоматической отменой предыдущих job-ов.

### 🌍 Мультивалютная поддержка

Доход можно указать в 5 валютах (RUB, USD, EUR, CNY, USDT). При выборе не-рублёвой валюты автоматически вызывается `ConvertCurrencyUseCase` для конвертации в RUB с отображением эквивалента.

### 🎨 Микроанимации и Shared Elements

- `Modifier.animateItem()` на всех элементах списков.
- `SharedTransitionScope` + `sharedBounds` для плавного перехода заголовков с дашборда в форму.
- `AnimatedContent` для ежемесячного платежа с `slideInVertically / slideOutVertically`.
- Кастомный `AnimatedCheckmark` на Canvas (круг + галочка с пружинной анимацией).
- `Crossfade` для переключения состояний экранов.

---

## 🏗 Архитектура и качество кода

### Модульная структура

```
LoanHub/
├── app/                            # Точка входа, Hilt Application, NavHost
├── buildSrc/                       # Централизованная конфигурация Gradle, шаблоны модулей
├── baselineprofile/                # Baseline Profile генератор (Macrobenchmark)
├── core/
│   ├── common/                     # Утилиты: FinanceCalculator, форматирование, ValidationResult
│   ├── navigation/                 # NavigableRoute, NavigableGraph, NavigationDefinition
│   ├── network/                    # Retrofit Builder, OkHttp, Json-провайдер
│   ├── storage/                    # Room Database, AppDatabase, DAO, Entity, Repository
│   └── ui/                         # Material 3 тема, LoanHubTextField, AutoComplete, VisualTransformations, UiText
├── feature/
│   ├── applications/
│   │   ├── api/                    # ApplicationsGraph, ApplicationsRoute
│   │   └── impl/                   # Data / Domain / Presentation (MVI)
│   └── loans/
│       ├── api/                    # LoansGraph, LoansRoute, LoanApplicationEditRoute, LoanApplicationViewRoute
│       └── impl/                   # Data / Domain / Presentation (MVI + Delegates)
```

### Архитектурные принципы

| Принцип | Реализация |
|---------|-----------|
| **Clean Architecture** | Строгое разделение Data → Domain → Presentation с маппингом на каждом слое |
| **MVI (Model-View-Intent)** | `PatternViewModel<State, Intent, Effect>` с однонаправленным потоком данных |
| **ViewModel Delegates** | Декомпозиция тяжёлых ViewModel через `SuggestionsDelegate`, `EmploymentDelegate`, `DraftDelegate` |
| **SOLID** | Каждый Validator / UseCase — Single Responsibility. Dependency Inversion через Hilt |
| **DRY** | Единая форма визарда для NEW / EDIT / VIEW. Общие UI-компоненты в `:core:ui` |
| **KISS** | Минимум абстракций. `sealed interface ValidationResult` вместо сложных Either-монад |
| **api/impl разделение** | Feature-модули экспонируют только навигационные маршруты. Внутренности скрыты `internal` |
| **Baseline Profiles** | Предкомпилированные CUJ (Critical User Journeys) для AOT-оптимизации старта |
| **Compose Performance** | `@Stable`, `@Immutable`, `ImmutableList`, `drawBehind` вместо `background` |

### Магические константы = 0

Все литералы вынесены в `private const val` или `companion object`:

```kotlin
private const val SUGGESTION_DEBOUNCE_MS = 500L
private const val MIN_QUERY_LENGTH = 3
private const val PHONE_NUMBER_LENGTH = 10
private val VALID_YEAR_RANGE = 1900..2100
```

---

## 🧪 Тестирование

**94 unit-теста** (JUnit 4, Turbine для Flow/Coroutines) покрывают:

| Модуль | Тесты | Описание |
|--------|-------|----------|
| `:core:common` | 20 | `FinanceCalculator` (аннуитет), `NumberFormatter`, `TextFormatter` |
| `:feature:loans:impl` | 18 | `LoanApplicationViewModel` — навигация, валидация полей, MVI-интенты |
| `:feature:loans:impl` | 10+15+12 | `PersonalDataValidator`, `PassportDataValidator`, `EmploymentDataValidator` |
| `:feature:applications:impl` | 10 | `DraftsViewModel` — фильтрация, удаление, навигация |
| `:feature:applications:impl` | 9 | `ApplicationQueryBuilder` — корректность SQL-генерации |

Запуск тестов:

```bash
./gradlew test
```

---

## 🔧 Сборка и запуск

### Требования

- Android Studio Ladybug (2024.2+)
- JDK 17+
- Android SDK 35 (compileSdk), minSdk 26

### Шаги

```bash
git clone https://github.com/mvnh/LoanHub.git
cd LoanHub
./gradlew assembleDebug
```

APK будет в `app/build/outputs/apk/debug/`.

### Baseline Profile

- Сборка
```bash
./gradlew :app:generateBaselineProfile
```

- Принудительная активация профиля при запуске (для тестов производительности):
```bash
adb shell am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE com.mvnh.loanhub/androidx.profileinstaller.ProfileInstallReceiver
adb shell am broadcast -a androidx.profileinstaller.action.SAVE_PROFILE com.mvnh.loanhhub/androidx.profileinstaller.ProfileInstallReceiver
```

## 📜 Лицензия

Проект распространяется под лицензией MIT. Подробности в файле [LICENSE](LICENSE).

## 🛠️ Примечание по использованию AI

Каждая строка кода, сгенерированная с использованием искусственного интеллекта, была тщательно проверена и протестирована человеком с полной осведомленностью. Это гарантирует, что весь код соответствует высоким стандартам качества и надежности.