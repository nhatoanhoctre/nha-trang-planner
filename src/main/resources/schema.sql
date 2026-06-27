CREATE TABLE IF NOT EXISTS trips (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    arrival_time TIME,
    departure_time TIME,
    hero_image_url VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS places (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    place_type VARCHAR(30) NOT NULL,
    address VARCHAR(500) NOT NULL,
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    short_description VARCHAR(700),
    full_description TEXT,
    highlights TEXT,
    opening_hours VARCHAR(255),
    phone VARCHAR(80),
    website_url VARCHAR(1000),
    map_url VARCHAR(1000),
    average_price DECIMAL(15,2),
    price_unit VARCHAR(80),
    google_rating DECIMAL(2,1),
    tripadvisor_rating DECIMAL(2,1),
    foody_rating DECIMAL(2,1),
    review_count INT,
    image_keyword VARCHAR(255),
    cover_image_url VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_places_type (place_type),
    INDEX idx_places_rating (google_rating),
    INDEX idx_places_price (average_price)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS trip_days (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    day_number INT NOT NULL,
    travel_date DATE NOT NULL,
    title VARCHAR(180) NOT NULL,
    summary TEXT,
    hotel_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_trip_days_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE,
    CONSTRAINT fk_trip_days_hotel FOREIGN KEY (hotel_id) REFERENCES places(id) ON DELETE SET NULL,
    UNIQUE KEY uk_trip_day (trip_id, day_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS schedule_blocks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_day_id BIGINT NOT NULL,
    block_type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    description TEXT,
    primary_place_id BIGINT,
    estimated_cost DECIMAL(15,2),
    travel_distance VARCHAR(80),
    travel_duration VARCHAR(80),
    notes TEXT,
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedule_day FOREIGN KEY (trip_day_id) REFERENCES trip_days(id) ON DELETE CASCADE,
    CONSTRAINT fk_schedule_place FOREIGN KEY (primary_place_id) REFERENCES places(id) ON DELETE SET NULL,
    INDEX idx_schedule_day_order (trip_day_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS schedule_place_options (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    schedule_block_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    option_order INT NOT NULL,
    selection_reason TEXT,
    recommended_dishes TEXT,
    estimated_price_per_person DECIMAL(15,2),
    distance_from_previous_place VARCHAR(100),
    travel_duration VARCHAR(100),
    is_recommended BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_option_block FOREIGN KEY (schedule_block_id) REFERENCES schedule_blocks(id) ON DELETE CASCADE,
    CONSTRAINT fk_option_place FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE,
    INDEX idx_option_block_order (schedule_block_id, option_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS place_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    place_id BIGINT NOT NULL,
    image_url VARCHAR(1000) NOT NULL,
    thumbnail_url VARCHAR(1000),
    source VARCHAR(50),
    source_page_url VARCHAR(1000),
    photographer_name VARCHAR(180),
    alt_text VARCHAR(500),
    display_order INT NOT NULL DEFAULT 0,
    is_cover BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_image_place FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE,
    INDEX idx_image_place_order (place_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS place_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    place_id BIGINT NOT NULL,
    tag_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_tag_place FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE,
    UNIQUE KEY uk_place_tag (place_id, tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS specialty_dishes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    slug VARCHAR(160) NOT NULL UNIQUE,
    name VARCHAR(180) NOT NULL,
    category VARCHAR(40) NOT NULL,
    short_description VARCHAR(700) NOT NULL,
    how_to_enjoy TEXT,
    typical_price DECIMAL(15,2),
    price_unit VARCHAR(80),
    image_url VARCHAR(1000),
    image_alt VARCHAR(500),
    recommended_place_id BIGINT,
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_specialty_dish_place FOREIGN KEY (recommended_place_id) REFERENCES places(id) ON DELETE SET NULL,
    INDEX idx_specialty_category_order (category, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
