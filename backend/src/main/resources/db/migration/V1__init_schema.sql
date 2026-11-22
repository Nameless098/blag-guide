CREATE EXTENSION IF NOT EXISTS postgis;

-- 1. Пользователи (регистрация и вход)
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- 2. Категории мест
CREATE TABLE categories (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    slug      VARCHAR(50)  NOT NULL UNIQUE,
    icon_name VARCHAR(50)
);

-- 3. Достопримечательности и интересные места
CREATE TABLE places (
    id                   BIGSERIAL PRIMARY KEY,
    category_id          BIGINT                   REFERENCES categories (id),
    name                 VARCHAR(150)             NOT NULL,
    short_description    VARCHAR(300)             NOT NULL,
    history_text         TEXT                     NOT NULL,
    address              VARCHAR(200),
    latitude             DOUBLE PRECISION         NOT NULL,
    longitude            DOUBLE PRECISION         NOT NULL,
    location             GEOGRAPHY(Point, 4326)   NOT NULL,
    main_photo_url       VARCHAR(500),
    historical_photo_url VARCHAR(500),
    historical_year      INTEGER,
    created_at           TIMESTAMP                NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_places_location_gist ON places USING GIST (location);
CREATE INDEX idx_places_category_id ON places (category_id);

-- 4. Галерея фото конкретного места
CREATE TABLE place_photos (
    id            BIGSERIAL PRIMARY KEY,
    place_id      BIGINT       NOT NULL REFERENCES places (id) ON DELETE CASCADE,
    photo_url     VARCHAR(500) NOT NULL,
    is_historical BOOLEAN      NOT NULL DEFAULT FALSE,
    caption       VARCHAR(255)
);

CREATE INDEX idx_place_photos_place_id ON place_photos (place_id);

-- 5. Рекомендованные маршруты (в т.ч. «За 1 день»)
CREATE TABLE routes (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(150) NOT NULL,
    description      TEXT         NOT NULL,
    duration_minutes INTEGER      NOT NULL,
    distance_km      NUMERIC(4,2) NOT NULL,
    is_one_day_tour  BOOLEAN      NOT NULL DEFAULT FALSE,
    cover_photo_url  VARCHAR(500),
    path_geometry    GEOGRAPHY(LineString, 4326)
);

CREATE INDEX idx_routes_path_geometry_gist ON routes USING GIST (path_geometry);

-- 6. Точки внутри маршрута (по порядку)
CREATE TABLE route_places (
    id          BIGSERIAL PRIMARY KEY,
    route_id    BIGINT  NOT NULL REFERENCES routes (id) ON DELETE CASCADE,
    place_id    BIGINT  NOT NULL REFERENCES places (id) ON DELETE CASCADE,
    order_index INTEGER NOT NULL,
    walk_note   VARCHAR(300)
);

CREATE INDEX idx_route_places_route_id ON route_places (route_id);
CREATE INDEX idx_route_places_place_id ON route_places (place_id);

-- 7. Отзывы зарегистрированных пользователей
CREATE TABLE reviews (
    id         BIGSERIAL PRIMARY KEY,
    place_id   BIGINT    NOT NULL REFERENCES places (id) ON DELETE CASCADE,
    user_id    BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    rating     SMALLINT  NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment    TEXT      NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reviews_place_id ON reviews (place_id);
CREATE INDEX idx_reviews_user_id ON reviews (user_id);

-- 8. Фотографии, прикреплённые к отзывам
CREATE TABLE review_photos (
    id          BIGSERIAL PRIMARY KEY,
    review_id   BIGINT       NOT NULL REFERENCES reviews (id) ON DELETE CASCADE,
    photo_url   VARCHAR(500) NOT NULL,
    uploaded_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_review_photos_review_id ON review_photos (review_id);

-- 9. Старые карты города (для переключателя «1910 <-> 2026»)
CREATE TABLE historical_maps (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(150)     NOT NULL,
    year        INTEGER          NOT NULL,
    overlay_url VARCHAR(500)     NOT NULL,
    north_lat   DOUBLE PRECISION NOT NULL,
    south_lat   DOUBLE PRECISION NOT NULL,
    east_lon    DOUBLE PRECISION NOT NULL,
    west_lon    DOUBLE PRECISION NOT NULL
);

-- 10. Отметки «Я здесь был» (синхронизация прогресса)
CREATE TABLE user_visits (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    place_id   BIGINT    NOT NULL REFERENCES places (id) ON DELETE CASCADE,
    visited_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_user_visits_user_place UNIQUE (user_id, place_id)
);
