# ReminderApp v1.0

Android приложение для управления напоминаниями, созданное с использованием Jetpack Compose и современных Android технологий.

## Версия 1.0 - Стабильный релиз

🎉 **Первый стабильный релиз ReminderApp!** Все основные функции протестированы и готовы к использованию.

## Функциональность

- ✅ Создание и редактирование напоминаний
- ✅ Установка даты и времени напоминаний
- ✅ Различные приоритеты (низкий, средний, высокий, критический)
- ✅ Повторяющиеся напоминания (ежедневно, еженедельно, ежемесячно)
- ✅ Push-уведомления
- ✅ Голосовой ввод для создания напоминаний
- ✅ Виджет для главного экрана
- ✅ Темная и светлая темы
- ✅ Многоязычная поддержка (русский, английский)

## Технологии

- **Jetpack Compose** - современный UI toolkit
- **Hilt** - dependency injection
- **Room** - локальная база данных
- **WorkManager** - фоновые задачи и уведомления
- **Navigation Compose** - навигация
- **Material Design 3** - дизайн система
- **Coroutines & Flow** - асинхронное программирование

## Архитектура

Проект следует принципам Clean Architecture и MVVM паттерна:

```
app/
├── data/           # Слой данных (Room, репозитории)
├── domain/         # Бизнес-логика (use cases, модели)
├── presentation/   # UI слой (Compose, ViewModels)
├── di/            # Dependency Injection
├── scheduler/     # Планировщик напоминаний
└── worker/        # Background работа
```

## Требования

- Android 7.0 (API level 24) или выше
- Разрешения:
  - `POST_NOTIFICATIONS` - для отправки уведомлений
  - `RECORD_AUDIO` - для голосового ввода
  - `SCHEDULE_EXACT_ALARM` - для точных напоминаний

## Установка

1. Клонируйте репозиторий:
```bash
git clone https://github.com/your-username/ReminderApp.git
```

2. Откройте проект в Android Studio

3. Соберите и запустите приложение:
```bash
./gradlew assembleDebug
```

## Сборка

```bash
# Debug сборка
./gradlew assembleDebug

# Release сборка
./gradlew assembleRelease

# Запуск тестов
./gradlew test

# Lint проверка
./gradlew lintDebug
```

## Лицензия

MIT License

## Автор

basic-dimon - https://github.com/basic-dimon