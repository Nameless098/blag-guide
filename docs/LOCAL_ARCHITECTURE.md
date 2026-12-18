# Локальная архитектура и стек `blag-guide` (без сервера)

Документ описывает актуальное устройство Android-приложения в ветке `dev/arte` после перехода на полностью автономную работу без обязательного подключения к внешнему серверу.

---

## 1. Что изменилось

Ранее каталог мест, геопоиск (PostGIS) и авторизация работали через Spring Boot + PostgreSQL 17 на сервере.  
Сейчас основная логика перенесена внутрь Android-приложения:

- Приложение **полностью работает офлайн** сразу после установки, без зависимости от доступности сервера и интернета для базовых функций.
- Папка `backend/` в репозитории сохранена как резерв / эталон серверной части (если позже понадобится синхронизация или общие отзывы).

---

## 2. Актуальный стек технологий (`android-app/`)

- **Язык и платформа:** Java 11 (Android SDK `compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`).
- **UI:** XML-разметка, Material Components, `Fragments` (`PlacesFragment`, `MapFragment`, `RoutesFragment`, `ProfileFragment`), `AuthActivity`.
- **Локальная БД:** **Room 2.8.5** (`androidx.room:room-runtime`, `room-compiler`) — хранение категорий и достопримечательностей в SQLite (`blag_guide_local.db`).
- **Первичные данные:** `assets/catalog.json` + **Gson** (через `converter-gson:3.0.0`).
- **Карта:** **MapLibre Native (`org.maplibre.gl:android-sdk:13.0.1`)** + локальный оверлей исторической карты `res/drawable-nodpi/map_blag_1910.png`.
- **Медиа и сеть (вспомогательно):** **Glide 5.0.10**, **Retrofit 3.0.0** (классы `ApiService` / `RetrofitClient` оставлены в проекте, но каталог и авторизация ими больше не пользуются).
- **Тесты:** JUnit, Espresso.

---

## 3. Как теперь работают данные на телефоне

### Каталог мест и категорий
1. Исходные данные лежат в `android-app/app/src/main/assets/catalog.json` (категории и достопримечательности Благовещенска).
2. При первом запуске `LocalCatalogLoader.ensureSeeded(...)` проверяет таблицы `categories` и `places` в Room (`AppDatabase`). Если таблицы пустые — загружает данные из `catalog.json` в SQLite.
3. `PlaceRepository` (`loadCategories`, `loadPlaces`) читает данные напрямую из `PlaceDao` в фоновом потоке и возвращает результат в главный поток через `Handler`.

### Поиск ближайших мест («Рядом со мной»)
- Реализован в `PlaceRepository.loadNearbyPlaces(lat, lon, radiusMeters, callback)`.
- Вместо серверного PostGIS (`ST_DWithin`) расстояние до каждой точки из Room считается локально встроенным методом Android `Location.distanceBetween(...)`, затем список фильтруется по радиусу и сортируется по возрастанию `distanceMeters`.

### Авторизация и настройки
- `PrefsManager` хранит локальные аккаунты (логин + SHA-256 хэш пароля) и текущий токен/сессию в `SharedPreferences` (`blag_guide_prefs`), а также выбранный язык (`app_language`).
- По умолчанию при инициализации создаётся тестовый пользователь `Dmitrid` (пароль `123456`).
- `AuthActivity` выполняет вход (`prefsManager.loginLocal(...)`) и регистрацию (`prefsManager.registerLocal(...)`) локально, без HTTP-запросов.

### Карта и исторический слой
- `MapFragment` использует MapLibre Native и берёт точки мест из `PlaceRepository`.
- Исторический план города хранится локально в `res/drawable-nodpi/map_blag_1910.png`.

---

## 4. Как добавлять новые места, фото и маршруты

- **Новые места и категории:** добавлять прямо в `android-app/app/src/main/assets/catalog.json`. Если приложение уже было установлено на эмуляторе/телефоне, после обновления `catalog.json` нужно очистить данные приложения (или переустановить APK / увеличить версию БД), чтобы `LocalCatalogLoader` заново засидил обновлённый JSON.
- **Локальные фото и оверлеи:** класть в `res/drawable/` (или `assets/`), чтобы карточки мест и маршруты открывались без интернета.
- **Маршруты:** для готовых экскурсий можно добавить `assets/routes.json` (или сущности Room `RouteEntity` / `RoutePlaceEntity`), а для пользовательского конструктора маршрутов — либо считать пешеходную дистанцию/время локально, либо использовать публичный OSRM без API-ключа (при наличии интернета).

---

## 5. Сборка и проверка

Из папки `android-app/`:

```bat
gradlew.bat testDebugUnitTest assembleDebug
```

Для установки на подключённый эмулятор/устройство:

```bat
gradlew.bat installDebug
```
