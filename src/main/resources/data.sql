-- ===================================================================
-- CINI TICKET - Comprehensive Seed Data
-- ===================================================================

-- 1. ROLES
INSERT INTO ROLES (role_id, role_name) VALUES (1, 'ROLE_ADMIN');
INSERT INTO ROLES (role_id, role_name) VALUES (2, 'ROLE_VENDOR');
INSERT INTO ROLES (role_id, role_name) VALUES (3, 'ROLE_USER');

-- 2. USERS (BCrypt hash for 'admin123', 'vendor123', 'user123')
-- Password for all seed users is '<DEMO_ACCOUNT_PASSWORD>' ($2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG)
INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (1, 'System Administrator', 'admin@ciniticket.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543210', 'Hyderabad', 1, 0, CURRENT_TIMESTAMP);

INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (2, 'PVR Cinemas Manager', 'pvr.vendor@ciniticket.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543211', 'Hyderabad', 1, 0, CURRENT_TIMESTAMP);

INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (3, 'INOX Multiplex Manager', 'inox.vendor@ciniticket.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543212', 'Bangalore', 1, 0, CURRENT_TIMESTAMP);

INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (4, 'Pending Cinema Owner', 'new.vendor@ciniticket.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543213', 'Chennai', 1, 0, CURRENT_TIMESTAMP);

INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (5, 'Rahul Sharma', 'rahul@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543214', 'Hyderabad', 1, 0, CURRENT_TIMESTAMP);

INSERT INTO USERS (user_id, full_name, email, password_hash, phone_number, city_name, is_active, is_blocked, created_at)
VALUES (6, 'Sneha Patel', 'sneha@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '9876543215', 'Bangalore', 1, 0, CURRENT_TIMESTAMP);

-- 3. USER_ROLES
INSERT INTO USER_ROLES (user_id, role_id) VALUES (1, 1); -- Admin
INSERT INTO USER_ROLES (user_id, role_id) VALUES (2, 2); -- Vendor
INSERT INTO USER_ROLES (user_id, role_id) VALUES (3, 2); -- Vendor
INSERT INTO USER_ROLES (user_id, role_id) VALUES (4, 2); -- Vendor (Pending)
INSERT INTO USER_ROLES (user_id, role_id) VALUES (5, 3); -- User
INSERT INTO USER_ROLES (user_id, role_id) VALUES (6, 3); -- User

-- 4. VENDORS
INSERT INTO VENDORS (vendor_id, user_id, business_name, business_registration_no, contact_person_phone, business_address, approval_status, admin_remarks, created_at)
VALUES (1, 2, 'PVR INOX Limited', 'CIN-L92100MH1995PLC091722', '9876543211', 'Next Galleria Mall, Panjagutta, Hyderabad', 'APPROVED', 'Verified business docs.', CURRENT_TIMESTAMP);

INSERT INTO VENDORS (vendor_id, user_id, business_name, business_registration_no, contact_person_phone, business_address, approval_status, admin_remarks, created_at)
VALUES (2, 3, 'Cinepolis India Pvt Ltd', 'CIN-U92100DL2007PTC168341', '9876543212', 'Forum Mall, Koramangala, Bangalore', 'APPROVED', 'Verified business license.', CURRENT_TIMESTAMP);

INSERT INTO VENDORS (vendor_id, user_id, business_name, business_registration_no, contact_person_phone, business_address, approval_status, admin_remarks, created_at)
VALUES (3, 4, 'Royal Cinemas Chennai', 'CIN-U92100TN2022PTC123456', '9876543213', 'Anna Nagar, Chennai', 'PENDING', 'Awaiting tax clearance document.', CURRENT_TIMESTAMP);

-- 5. CITIES
INSERT INTO CITIES (city_id, city_name, state_name, is_active) VALUES (1, 'Hyderabad', 'Telangana', 1);
INSERT INTO CITIES (city_id, city_name, state_name, is_active) VALUES (2, 'Bangalore', 'Karnataka', 1);
INSERT INTO CITIES (city_id, city_name, state_name, is_active) VALUES (3, 'Chennai', 'Tamil Nadu', 1);
INSERT INTO CITIES (city_id, city_name, state_name, is_active) VALUES (4, 'Mumbai', 'Maharashtra', 1);
INSERT INTO CITIES (city_id, city_name, state_name, is_active) VALUES (5, 'Delhi-NCR', 'Delhi', 1);

-- 6. GENRES
INSERT INTO GENRES (genre_id, genre_name) VALUES (1, 'Action');
INSERT INTO GENRES (genre_id, genre_name) VALUES (2, 'Sci-Fi');
INSERT INTO GENRES (genre_id, genre_name) VALUES (3, 'Drama');
INSERT INTO GENRES (genre_id, genre_name) VALUES (4, 'Thriller');
INSERT INTO GENRES (genre_id, genre_name) VALUES (5, 'Comedy');
INSERT INTO GENRES (genre_id, genre_name) VALUES (6, 'Romance');

-- 7. LANGUAGES
INSERT INTO LANGUAGES (language_id, language_name) VALUES (1, 'Telugu');
INSERT INTO LANGUAGES (language_id, language_name) VALUES (2, 'Hindi');
INSERT INTO LANGUAGES (language_id, language_name) VALUES (3, 'English');
INSERT INTO LANGUAGES (language_id, language_name) VALUES (4, 'Tamil');
INSERT INTO LANGUAGES (language_id, language_name) VALUES (5, 'Kannada');
INSERT INTO LANGUAGES (language_id, language_name) VALUES (6, 'Malayalam');

-- 8. MOVIES
INSERT INTO MOVIES (movie_id, title, description, duration_minutes, release_date, language_id, certificate, poster_url, trailer_url, director, cast_members, status, created_at)
VALUES (1, 'Kalki 2898 AD', 'A modern-day avatar of Vishnu descends to earth to protect the world from evil forces in a dystopian post-apocalyptic future.', 181, DATE '2024-06-27', 1, 'UA', 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80', 'https://www.youtube.com/watch?v=kQDd1AhGIHk', 'Nag Ashwin', 'Prabhas, Amitabh Bachchan, Kamal Haasan, Deepika Padukone', 'NOW_SHOWING', CURRENT_TIMESTAMP);

INSERT INTO MOVIES (movie_id, title, description, duration_minutes, release_date, language_id, certificate, poster_url, trailer_url, director, cast_members, status, created_at)
VALUES (2, 'Devara: Part 1', 'An epic action saga set against coastal lands tracing an unforgiving chieftain fighting for his peoples freedom.', 178, DATE '2024-09-27', 1, 'UA', 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80', 'https://www.youtube.com/watch?v=example2', 'Koratala Siva', 'NTR Jr, Janhvi Kapoor, Saif Ali Khan', 'NOW_SHOWING', CURRENT_TIMESTAMP);

INSERT INTO MOVIES (movie_id, title, description, duration_minutes, release_date, language_id, certificate, poster_url, trailer_url, director, cast_members, status, created_at)
VALUES (3, 'Inception: Re-Release', 'A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.', 148, DATE '2024-08-15', 3, 'UA', 'https://images.unsplash.com/photo-1478720568477-152d9b164e26?auto=format&fit=crop&w=600&q=80', 'https://www.youtube.com/watch?v=YoHD9XEInc0', 'Christopher Nolan', 'Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page', 'NOW_SHOWING', CURRENT_TIMESTAMP);

INSERT INTO MOVIES (movie_id, title, description, duration_minutes, release_date, language_id, certificate, poster_url, trailer_url, director, cast_members, status, created_at)
VALUES (4, 'Pushpa 2: The Rule', 'Pushpa Raj continues to rule the red sanders smuggling syndicate while facing fierce adversaries and law enforcement.', 175, DATE '2024-12-06', 1, 'UA', 'https://images.unsplash.com/photo-1518676599649-7c7e30a5f663?auto=format&fit=crop&w=600&q=80', 'https://www.youtube.com/watch?v=example4', 'Sukumar', 'Allu Arjun, Rashmika Mandanna, Fahadh Faasil', 'UPCOMING', CURRENT_TIMESTAMP);

-- 9. MOVIE_GENRES
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (1, 1);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (1, 2);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (2, 1);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (2, 3);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (3, 2);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (3, 4);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (4, 1);
INSERT INTO MOVIE_GENRES (movie_id, genre_id) VALUES (4, 4);

-- 10. THEATRES
INSERT INTO THEATRES (theatre_id, theatre_name, vendor_id, city_id, address_line, state_name, pincode, contact_phone, is_active, created_at)
VALUES (1, 'PVR: Next Galleria Mall, Panjagutta', 1, 1, 'Next Galleria Mall, Nagarjuna Circle, Panjagutta', 'Telangana', '500082', '040-67890123', 1, CURRENT_TIMESTAMP);

INSERT INTO THEATRES (theatre_id, theatre_name, vendor_id, city_id, address_line, state_name, pincode, contact_phone, is_active, created_at)
VALUES (2, 'PVR: Forum Sujana Mall, Kukatpally', 1, 1, 'Forum Sujana Mall, KPHB Phase 9, Kukatpally', 'Telangana', '500072', '040-67890124', 1, CURRENT_TIMESTAMP);

INSERT INTO THEATRES (theatre_id, theatre_name, vendor_id, city_id, address_line, state_name, pincode, contact_phone, is_active, created_at)
VALUES (3, 'Cinepolis: Forum Mall, Koramangala', 2, 2, 'The Forum Mall, Hosur Road, Koramangala', 'Karnataka', '560095', '080-67890125', 1, CURRENT_TIMESTAMP);

-- 11. SEAT_CATEGORIES
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (1, 1, 'Silver', 150.00, 1);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (2, 1, 'Gold', 220.00, 2);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (3, 1, 'Platinum', 320.00, 3);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (4, 1, 'Recliner', 450.00, 4);

INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (5, 2, 'Silver', 140.00, 1);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (6, 2, 'Gold', 200.00, 2);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (7, 2, 'Platinum', 300.00, 3);

INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (8, 3, 'Gold', 250.00, 1);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (9, 3, 'Platinum', 350.00, 2);
INSERT INTO SEAT_CATEGORIES (category_id, theatre_id, category_name, default_price, display_order)
VALUES (10, 3, 'Recliner', 500.00, 3);

-- 12. SCREENS (screen_type enum values: 'STANDARD_2D', 'STANDARD_3D', 'IMAX', 'FOUR_DX')
INSERT INTO SCREENS (screen_id, theatre_id, screen_name, total_rows, total_columns, total_seats, screen_type, is_active)
VALUES (1, 1, 'Audi 1 (Dolby Atmos 4K)', 6, 8, 48, 'IMAX', 1);

INSERT INTO SCREENS (screen_id, theatre_id, screen_name, total_rows, total_columns, total_seats, screen_type, is_active)
VALUES (2, 1, 'Audi 2 (3D Laser)', 5, 8, 40, 'STANDARD_3D', 1);

INSERT INTO SCREENS (screen_id, theatre_id, screen_name, total_rows, total_columns, total_seats, screen_type, is_active)
VALUES (3, 3, 'Screen 1 (4DX)', 5, 6, 30, 'FOUR_DX', 1);

-- 13. SEATS FOR SCREEN 1 (48 Seats: A1-A8, B1-B8 = Silver, C1-C8, D1-D8 = Gold, E1-E8 = Platinum, F1-F8 = Recliner)
-- Row A (Silver)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (1, 1, 1, 'A', 1, 'A1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (2, 1, 1, 'A', 2, 'A2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (3, 1, 1, 'A', 3, 'A3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (4, 1, 1, 'A', 4, 'A4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (5, 1, 1, 'A', 5, 'A5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (6, 1, 1, 'A', 6, 'A6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (7, 1, 1, 'A', 7, 'A7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (8, 1, 1, 'A', 8, 'A8', 1);

-- Row B (Silver)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (9, 1, 1, 'B', 1, 'B1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (10, 1, 1, 'B', 2, 'B2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (11, 1, 1, 'B', 3, 'B3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (12, 1, 1, 'B', 4, 'B4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (13, 1, 1, 'B', 5, 'B5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (14, 1, 1, 'B', 6, 'B6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (15, 1, 1, 'B', 7, 'B7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (16, 1, 1, 'B', 8, 'B8', 1);

-- Row C (Gold)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (17, 1, 2, 'C', 1, 'C1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (18, 1, 2, 'C', 2, 'C2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (19, 1, 2, 'C', 3, 'C3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (20, 1, 2, 'C', 4, 'C4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (21, 1, 2, 'C', 5, 'C5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (22, 1, 2, 'C', 6, 'C6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (23, 1, 2, 'C', 7, 'C7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (24, 1, 2, 'C', 8, 'C8', 1);

-- Row D (Gold)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (25, 1, 2, 'D', 1, 'D1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (26, 1, 2, 'D', 2, 'D2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (27, 1, 2, 'D', 3, 'D3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (28, 1, 2, 'D', 4, 'D4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (29, 1, 2, 'D', 5, 'D5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (30, 1, 2, 'D', 6, 'D6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (31, 1, 2, 'D', 7, 'D7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (32, 1, 2, 'D', 8, 'D8', 1);

-- Row E (Platinum)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (33, 1, 3, 'E', 1, 'E1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (34, 1, 3, 'E', 2, 'E2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (35, 1, 3, 'E', 3, 'E3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (36, 1, 3, 'E', 4, 'E4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (37, 1, 3, 'E', 5, 'E5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (38, 1, 3, 'E', 6, 'E6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (39, 1, 3, 'E', 7, 'E7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (40, 1, 3, 'E', 8, 'E8', 1);

-- Row F (Recliner)
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (41, 1, 4, 'F', 1, 'F1', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (42, 1, 4, 'F', 2, 'F2', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (43, 1, 4, 'F', 3, 'F3', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (44, 1, 4, 'F', 4, 'F4', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (45, 1, 4, 'F', 5, 'F5', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (46, 1, 4, 'F', 6, 'F6', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (47, 1, 4, 'F', 7, 'F7', 1);
INSERT INTO SEATS (seat_id, screen_id, category_id, row_label, column_number, seat_number, is_active) VALUES (48, 1, 4, 'F', 8, 'F8', 1);

-- 14. SHOWS (Today and Tomorrow)
INSERT INTO SHOWS (show_id, movie_id, theatre_id, screen_id, show_date, start_time, end_time, is_active, created_at)
VALUES (1, 1, 1, 1, CURRENT_DATE, TIMESTAMP '2026-08-31 10:00:00', TIMESTAMP '2026-08-31 13:15:00', 1, CURRENT_TIMESTAMP);

INSERT INTO SHOWS (show_id, movie_id, theatre_id, screen_id, show_date, start_time, end_time, is_active, created_at)
VALUES (2, 1, 1, 1, CURRENT_DATE, TIMESTAMP '2026-08-31 14:30:00', TIMESTAMP '2026-08-31 17:45:00', 1, CURRENT_TIMESTAMP);

INSERT INTO SHOWS (show_id, movie_id, theatre_id, screen_id, show_date, start_time, end_time, is_active, created_at)
VALUES (3, 1, 1, 1, CURRENT_DATE, TIMESTAMP '2026-08-31 19:00:00', TIMESTAMP '2026-08-31 22:15:00', 1, CURRENT_TIMESTAMP);

INSERT INTO SHOWS (show_id, movie_id, theatre_id, screen_id, show_date, start_time, end_time, is_active, created_at)
VALUES (4, 2, 1, 1, CURRENT_DATE + 1, TIMESTAMP '2026-09-01 11:00:00', TIMESTAMP '2026-09-01 14:15:00', 1, CURRENT_TIMESTAMP);

-- 15. SHOW_SEATS FOR SHOW 1 (48 show seats with default category pricing)
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (1, 1, 1, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (2, 1, 2, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (3, 1, 3, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (4, 1, 4, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (5, 1, 5, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (6, 1, 6, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (7, 1, 7, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (8, 1, 8, 150.00, 'AVAILABLE', 0);

INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (9, 1, 9, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (10, 1, 10, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (11, 1, 11, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (12, 1, 12, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (13, 1, 13, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (14, 1, 14, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (15, 1, 15, 150.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (16, 1, 16, 150.00, 'AVAILABLE', 0);

INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (17, 1, 17, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (18, 1, 18, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (19, 1, 19, 220.00, 'BOOKED', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (20, 1, 20, 220.00, 'BOOKED', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (21, 1, 21, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (22, 1, 22, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (23, 1, 23, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (24, 1, 24, 220.00, 'AVAILABLE', 0);

INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (25, 1, 25, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (26, 1, 26, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (27, 1, 27, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (28, 1, 28, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (29, 1, 29, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (30, 1, 30, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (31, 1, 31, 220.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (32, 1, 32, 220.00, 'AVAILABLE', 0);

INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (33, 1, 33, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (34, 1, 34, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (35, 1, 35, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (36, 1, 36, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (37, 1, 37, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (38, 1, 38, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (39, 1, 39, 320.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (40, 1, 40, 320.00, 'AVAILABLE', 0);

INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (41, 1, 41, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (42, 1, 42, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (43, 1, 43, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (44, 1, 44, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (45, 1, 45, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (46, 1, 46, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (47, 1, 47, 450.00, 'AVAILABLE', 0);
INSERT INTO SHOW_SEATS (show_seat_id, show_id, seat_id, price, seat_status, version) VALUES (48, 1, 48, 450.00, 'AVAILABLE', 0);

-- 16. SAMPLE BOOKING & PAYMENT & TICKET (Demo Booking for Rahul Sharma)
INSERT INTO BOOKINGS (booking_id, booking_number, user_id, show_id, booking_date, total_seats, total_amount, booking_status, payment_status, created_at)
VALUES (1, 'CINI-BK-20260831-1001', 5, 1, CURRENT_TIMESTAMP, 2, 440.00, 'CONFIRMED', 'SUCCESS', CURRENT_TIMESTAMP);

INSERT INTO BOOKING_SEATS (booking_seat_id, booking_id, show_seat_id, seat_number, category_name, price_charged)
VALUES (1, 1, 19, 'C3', 'Gold', 220.00);
INSERT INTO BOOKING_SEATS (booking_seat_id, booking_id, show_seat_id, seat_number, category_name, price_charged)
VALUES (2, 1, 20, 'C4', 'Gold', 220.00);

INSERT INTO PAYMENTS (payment_id, booking_id, transaction_id, amount, payment_method, payment_status, payment_date)
VALUES (1, 1, 'CINI-TXN-20260831-998877', 440.00, 'UPI', 'SUCCESS', CURRENT_TIMESTAMP);

INSERT INTO TICKETS (ticket_id, booking_id, ticket_code, qr_payload, is_verified, created_at)
VALUES (1, 1, 'TKT-8f9d12a4-b56e-4c78-9123-abc123456789', 'CINI-BK-20260831-1001|KALKI 2898 AD|PVR PANJAGUTTA|AUDI 1|C3,C4|CONFIRMED', 0, CURRENT_TIMESTAMP);
