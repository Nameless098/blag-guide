-- Тестовые категории
INSERT INTO categories (name, slug, icon_name) VALUES
    ('Памятники', 'monuments', 'ic_monument'),
    ('Набережная', 'embankment', 'ic_embankment'),
    ('Музеи', 'museums', 'ic_museum');

-- Тестовые достопримечательности Благовещенска
INSERT INTO places (
    category_id, name, short_description, history_text, address,
    latitude, longitude, location,
    main_photo_url, historical_photo_url, historical_year
) VALUES
    (
        (SELECT id FROM categories WHERE slug = 'monuments'),
        'Триумфальная арка',
        'Воссозданная арка 1891 года на площади Победы, один из главных символов Благовещенска.',
        'Первоначально возведена в 1891 году к приезду цесаревича Николая Александровича. Разрушена в советское время и воссоздана в 2005 году по архивным чертежам.',
        'пл. Победы / ул. Краснофлотская',
        50.2569, 127.5301,
        ST_SetSRID(ST_MakePoint(127.5301, 50.2569), 4326)::geography,
        '/uploads/places/triumphal_arch_now.jpg',
        '/uploads/places/triumphal_arch_1891.jpg',
        1891
    ),
    (
        (SELECT id FROM categories WHERE slug = 'embankment'),
        'Набережная реки Амур',
        'Прогулочная набережная вдоль пограничной реки Амур с видом на китайский город Хэйхэ.',
        'Исторический фасад Благовещенска, сформировавшийся в конце XIX — начале XX века. Здесь расположены ротонда, памятники основателям города и пограничникам.',
        'ул. Краснофлотская',
        50.2554, 127.5356,
        ST_SetSRID(ST_MakePoint(127.5356, 50.2554), 4326)::geography,
        '/uploads/places/amur_embankment_now.jpg',
        '/uploads/places/amur_embankment_1910.jpg',
        1910
    ),
    (
        (SELECT id FROM categories WHERE slug = 'museums'),
        'Амурский областной краеведческий музей',
        'Один из старейших музеев Дальнего Востока в здании бывшего торгового дома «Кунст и Альберс».',
        'Музей основан в 1891 году. Ныне располагается в памятнике архитектуры начала XX века, построенном немецкими купцами Кунстом и Альберсом.',
        'ул. Ленина, 165',
        50.2586, 127.5364,
        ST_SetSRID(ST_MakePoint(127.5364, 50.2586), 4326)::geography,
        '/uploads/places/museum_now.jpg',
        '/uploads/places/museum_1905.jpg',
        1905
    ),
    (
        (SELECT id FROM categories WHERE slug = 'monuments'),
        'Площадь Победы',
        'Мемориальный комплекс и главная историческая площадь у набережной Амура.',
        'Площадь с мемориалом воинам-амурцам, павшим в годы Великой Отечественной войны, и выходом к Триумфальной арке.',
        'пл. Победы',
        50.2563, 127.5269,
        ST_SetSRID(ST_MakePoint(127.5269, 50.2563), 4326)::geography,
        '/uploads/places/victory_square_now.jpg',
        NULL,
        NULL
    );
