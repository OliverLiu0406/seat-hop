CREATE DATABASE IF NOT EXISTS seathop DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE `users` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `username` varchar(100) UNIQUE NOT NULL,
    `password_hash` varchar(100) NOT NULL,
    `email` varchar(255) UNIQUE NOT NULL,
    `role` ENUM(
        'SUPER_ADMIN',
        'ADMIN',
        'DRIVER',
        'PASSENGER'
    ) NOT NULL,
    `no_show_count` int NOT NULL DEFAULT 0,
    `suspended_until` datetime,
    `token_version` int NOT NULL DEFAULT 0,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE `stops` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `name` varchar(100) NOT NULL,
    `latitude` decimal(9, 6) NOT NULL,
    `longitude` decimal(9, 6) NOT NULL,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE (`latitude`, `longitude`)
);

CREATE TABLE `routes` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `name` varchar(100) UNIQUE NOT NULL,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE `route_stops` (
    `route_id` bigint NOT NULL,
    `stop_id` bigint NOT NULL,
    `sequence` int NOT NULL,
    `minutes_from_start` int NOT NULL,
    PRIMARY KEY (`route_id`, `stop_id`)
);

CREATE TABLE `trips` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `timetable_entry_id` bigint NULL,
    `driver_id` bigint,
    `capacity` int NOT NULL,
    `service_date` date NOT NULL,
    `status` ENUM(
        'SCHEDULED',
        'IN_TRANSIT',
        'COMPLETED',
        'CANCELED'
    ) NOT NULL,
    `cancel_reason` text,
    `route_id` bigint NOT NULL,
    `departure_time` time NOT NULL,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE `trip_segments` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `trip_id` bigint NOT NULL,
    `from_stop_id` bigint NOT NULL,
    `to_stop_id` bigint NOT NULL,
    `sequence` int NOT NULL,
    `remaining_seats` int NOT NULL,
    `departs_at` datetime NOT NULL,
    `arrives_at` datetime NOT NULL,
    CHECK (`remaining_seats` >= 0)
);

CREATE TABLE `bookings` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `request_key` varchar(64) NOT NULL,
    `passenger_id` bigint NOT NULL,
    `trip_id` bigint NOT NULL,
    `boarding_stop_id` bigint NOT NULL,
    `drop_off_stop_id` bigint NOT NULL,
    `seats` int NOT NULL,
    `status` ENUM(
        'CONFIRMED',
        'BOARDED',
        'CANCELED',
        'NO_SHOW'
    ) NOT NULL,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CHECK (`seats` BETWEEN 1 AND 4)
);

CREATE TABLE `notifications` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `content` text NOT NULL,
    `is_read` boolean NOT NULL DEFAULT false,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE `timetable_entries` (
    `id` bigint PRIMARY KEY AUTO_INCREMENT,
    `route_id` bigint NOT NULL,
    `weekday` ENUM(
        'MONDAY',
        'TUESDAY',
        'WEDNESDAY',
        'THURSDAY',
        'FRIDAY',
        'SATURDAY',
        'SUNDAY'
    ) NOT NULL,
    `departure_time` time NOT NULL,
    `capacity` int NOT NULL,
    `is_active` boolean NOT NULL DEFAULT true,
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE (
        route_id,
        weekday,
        departure_time
    )
);

CREATE UNIQUE INDEX `route_stops_index_0` ON `route_stops` (`route_id`, `sequence`);

CREATE INDEX `idx_trips_timetable_entry` ON `trips` (`timetable_entry_id`);

CREATE UNIQUE INDEX `trips_index_1` ON `trips` (
    (
        CASE
            WHEN `status` = 'CANCELED' THEN NULL
            ELSE `route_id`
        END
    ),
    `service_date`,
    `departure_time`
);

CREATE UNIQUE INDEX `trip_segments_index_2` ON `trip_segments` (`trip_id`, `sequence`);

CREATE UNIQUE INDEX `bookings_index_3` ON `bookings` (`passenger_id`, `request_key`);

ALTER TABLE `route_stops`
ADD FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`);

ALTER TABLE `route_stops`
ADD FOREIGN KEY (`stop_id`) REFERENCES `stops` (`id`);

ALTER TABLE `trips`
ADD FOREIGN KEY (`timetable_entry_id`) REFERENCES `timetable_entries` (`id`);

ALTER TABLE `trips`
ADD FOREIGN KEY (`driver_id`) REFERENCES `users` (`id`);

ALTER TABLE `trips`
ADD FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`);

ALTER TABLE `trip_segments`
ADD FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`);

ALTER TABLE `trip_segments`
ADD FOREIGN KEY (`from_stop_id`) REFERENCES `stops` (`id`);

ALTER TABLE `trip_segments`
ADD FOREIGN KEY (`to_stop_id`) REFERENCES `stops` (`id`);

ALTER TABLE `bookings`
ADD FOREIGN KEY (`passenger_id`) REFERENCES `users` (`id`);

ALTER TABLE `bookings`
ADD FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`);

ALTER TABLE `bookings`
ADD FOREIGN KEY (`boarding_stop_id`) REFERENCES `stops` (`id`);

ALTER TABLE `bookings`
ADD FOREIGN KEY (`drop_off_stop_id`) REFERENCES `stops` (`id`);

ALTER TABLE `notifications`
ADD FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `timetable_entries`
ADD FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`);