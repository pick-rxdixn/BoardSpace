--
-- PostgreSQL database dump
--

\restrict NbVKRk9Wfn6OIZNPqih3cMf1qeYpRALN1FVFTcyiRA1FeAW7eqJVWWfGxSMgS3y

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-17 16:35:24

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 5492 (class 0 OID 20167)
-- Dependencies: 226
-- Data for Name: customers; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 'Иванов Александр Дмитриевич', '+70000000001', 'ivanov@example.com', true, '2026-12-17 14:47:14.580964+03');
INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 'Смирнова Анна Олеговна', '+70000000002', 'smirnova@example.com', true, '2026-12-17 14:47:14.580964+03');
INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 'Кузнецов Максим Андреевич', '+70000000003', 'kuznetsov@example.com', true, '2026-12-17 14:47:14.580964+03');
INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (4, 'Попова Екатерина Игоревна', '+70000000004', 'popova@example.com', true, '2026-12-17 14:47:14.580964+03');
INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (5, 'Волков Дмитрий Сергеевич', '+70000000005', NULL, true, '2026-12-17 14:47:14.580964+03');
INSERT INTO public.customers (id, full_name, phone, email, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (6, 'Соколова Мария Алексеевна', '+70000000006', NULL, true, '2026-12-17 14:47:14.580964+03');


--
-- TOC entry 5494 (class 0 OID 20186)
-- Dependencies: 228
-- Data for Name: game_tables; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 1, 2, 200.00, 'Компактный стол для двух игроков', true, '2026-12-17 14:48:28.951703+03');
INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 2, 2, 200.00, 'Компактный стол для двух игроков', true, '2026-12-17 14:48:28.951703+03');
INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 3, 4, 350.00, 'Стандартный игровой стол', true, '2026-12-17 14:48:28.951703+03');
INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (4, 4, 4, 350.00, 'Стандартный игровой стол', true, '2026-12-17 14:48:28.951703+03');
INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (5, 5, 6, 500.00, 'Большой стол для компаний', true, '2026-12-17 14:48:28.951703+03');
INSERT INTO public.game_tables (id, table_number, capacity, hourly_rate, description, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (6, 6, 8, 650.00, 'Большой стол для командных и ролевых игр', true, '2026-12-17 14:48:28.951703+03');


--
-- TOC entry 5496 (class 0 OID 20933)
-- Dependencies: 230
-- Data for Name: bookings; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.bookings (id, customer_id, table_id, start_at, end_at, guest_count, status, notes, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 1, 3, '2026-12-18 14:00:00+03', '2026-12-18 16:00:00+03', 4, 'confirmed', NULL, '2026-12-17 14:51:19.375247+03');
INSERT INTO public.bookings (id, customer_id, table_id, start_at, end_at, guest_count, status, notes, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 2, 1, '2026-12-18 12:00:00+03', '2026-12-18 14:00:00+03', 2, 'confirmed', NULL, '2026-12-17 14:51:19.375247+03');
INSERT INTO public.bookings (id, customer_id, table_id, start_at, end_at, guest_count, status, notes, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 3, 5, '2026-12-18 15:00:00+03', '2026-12-18 18:00:00+03', 6, 'confirmed', NULL, '2026-12-17 14:51:19.375247+03');
INSERT INTO public.bookings (id, customer_id, table_id, start_at, end_at, guest_count, status, notes, created_at) OVERRIDING SYSTEM VALUE VALUES (4, 4, 3, '2026-12-18 16:00:00+03', '2026-12-18 18:00:00+03', 3, 'confirmed', NULL, '2026-12-17 14:51:19.375247+03');


--
-- TOC entry 5488 (class 0 OID 20122)
-- Dependencies: 222
-- Data for Name: categories; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (1, 'Стратегические', 'Игры на планирование и управление ресурсами');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (2, 'Семейные', 'Игры для всей семьи');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (3, 'Кооперативные', 'Игры с общей целью участников');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (4, 'Карточные', 'Игры с использованием карт');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (5, 'Детективные', 'Игры на расследование и дедукцию');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (6, 'Для вечеринок', 'Игры для больших компаний');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (7, 'Абстрактные', 'Игры с абстрактными механиками');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (8, 'Ролевые', 'Настольные ролевые игры');
INSERT INTO public.categories (id, name, description) OVERRIDING SYSTEM VALUE VALUES (9, 'Детские', 'Игры для детей');


--
-- TOC entry 5490 (class 0 OID 20134)
-- Dependencies: 224
-- Data for Name: games; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 1, 'Колонизаторы', 'Hobby World', NULL, 3, 4, 10, 90, 3990.00, 10, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (7, 6, 'Кодовые имена', 'Czech Games Edition', NULL, 2, 8, 10, 15, 2490.00, 14, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (8, 2, 'Диксит', 'Libellud', NULL, 3, 8, 8, 30, 4490.00, 7, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (9, 1, 'Покорение Марса', 'FryxGames', NULL, 1, 5, 12, 120, 5990.00, 5, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (10, 4, 'Взрывные котята', 'Exploding Kittens', NULL, 2, 5, 7, 15, 1990.00, 18, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 2, 'Каркассон', 'Hobby World', NULL, 2, 5, 7, 40, 2490.00, 14, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (6, 4, 'Манчкин', 'Hobby World', NULL, 3, 6, 12, 60, 1990.00, 18, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (5, 7, 'Азул', 'Next Move Games', NULL, 2, 4, 8, 45, 3990.00, 11, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 1, 'Крылья', 'Lavka Games', NULL, 1, 5, 10, 70, 6490.00, 7, true, '2026-12-17 14:46:05.48753+03');
INSERT INTO public.games (id, category_id, title, publisher, description, min_players, max_players, min_age, duration_minutes, price, stock, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (4, 3, 'Пандемия', 'Z-Man Games', NULL, 2, 4, 8, 45, 3490.00, 5, true, '2026-12-17 14:46:05.48753+03');


--
-- TOC entry 5500 (class 0 OID 21006)
-- Dependencies: 234
-- Data for Name: play_games; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 1, 3, 0, 'Хорошее состояние', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 2, 2, 0, 'Полная комплектация', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 3, 2, 1, 'В одном экземпляре отсутствуют компоненты', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (4, 4, 2, 0, 'Хорошее состояние', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (5, 5, 3, 0, 'Хорошее состояние', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (6, 6, 4, 1, 'Один экземпляр требует замены карт', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (7, 7, 3, 0, 'Полная комплектация', true, '2026-12-17 14:54:07.611832+03');
INSERT INTO public.play_games (id, game_id, quantity, unavailable_quantity, notes, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (8, 8, 2, 0, 'Хорошее состояние', true, '2026-12-17 14:54:07.611832+03');


--
-- TOC entry 5502 (class 0 OID 21033)
-- Dependencies: 236
-- Data for Name: sales; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.sales (id, customer_id, sold_at, payment_method, notes) OVERRIDING SYSTEM VALUE VALUES (2, 1, '2026-12-17 16:02:07.410673+03', 'card', NULL);
INSERT INTO public.sales (id, customer_id, sold_at, payment_method, notes) OVERRIDING SYSTEM VALUE VALUES (3, NULL, '2026-12-17 16:02:23.134315+03', 'cash', NULL);
INSERT INTO public.sales (id, customer_id, sold_at, payment_method, notes) OVERRIDING SYSTEM VALUE VALUES (4, 3, '2026-12-17 16:02:31.253262+03', 'sbp', NULL);


--
-- TOC entry 5504 (class 0 OID 21051)
-- Dependencies: 238
-- Data for Name: sale_items; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.sale_items (id, sale_id, game_id, quantity, unit_price) OVERRIDING SYSTEM VALUE VALUES (1, 2, 1, 1, 2490.00);
INSERT INTO public.sale_items (id, sale_id, game_id, quantity, unit_price) OVERRIDING SYSTEM VALUE VALUES (2, 2, 6, 2, 1990.00);
INSERT INTO public.sale_items (id, sale_id, game_id, quantity, unit_price) OVERRIDING SYSTEM VALUE VALUES (3, 3, 5, 1, 3990.00);
INSERT INTO public.sale_items (id, sale_id, game_id, quantity, unit_price) OVERRIDING SYSTEM VALUE VALUES (4, 4, 2, 1, 6490.00);
INSERT INTO public.sale_items (id, sale_id, game_id, quantity, unit_price) OVERRIDING SYSTEM VALUE VALUES (5, 4, 4, 1, 3490.00);


--
-- TOC entry 5498 (class 0 OID 20966)
-- Dependencies: 232
-- Data for Name: sessions; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.sessions (id, booking_id, customer_id, table_id, guest_count, start_at, end_at, hourly_rate, total, status, created_at) OVERRIDING SYSTEM VALUE VALUES (1, NULL, 1, 3, 4, '2026-12-16 12:52:53.010385+03', '2026-12-16 14:52:53.010385+03', 350.00, 700.00, 'completed', '2026-12-17 14:52:53.010385+03');
INSERT INTO public.sessions (id, booking_id, customer_id, table_id, guest_count, start_at, end_at, hourly_rate, total, status, created_at) OVERRIDING SYSTEM VALUE VALUES (2, NULL, 2, 1, 2, '2026-12-15 11:52:53.010385+03', '2026-12-15 14:52:53.010385+03', 200.00, 600.00, 'completed', '2026-12-17 14:52:53.010385+03');
INSERT INTO public.sessions (id, booking_id, customer_id, table_id, guest_count, start_at, end_at, hourly_rate, total, status, created_at) OVERRIDING SYSTEM VALUE VALUES (3, NULL, 3, 5, 6, '2026-12-14 12:22:53.010385+03', '2026-12-14 14:52:53.010385+03', 500.00, 1250.00, 'completed', '2026-12-17 14:52:53.010385+03');
INSERT INTO public.sessions (id, booking_id, customer_id, table_id, guest_count, start_at, end_at, hourly_rate, total, status, created_at) OVERRIDING SYSTEM VALUE VALUES (4, NULL, 4, 4, 3, '2026-12-17 14:22:53.010385+03', NULL, 350.00, NULL, 'active', '2026-12-17 14:52:53.010385+03');


--
-- TOC entry 5510 (class 0 OID 0)
-- Dependencies: 229
-- Name: bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.bookings_id_seq', 5, true);


--
-- TOC entry 5511 (class 0 OID 0)
-- Dependencies: 221
-- Name: categories_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.categories_id_seq', 9, true);


--
-- TOC entry 5512 (class 0 OID 0)
-- Dependencies: 225
-- Name: customers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.customers_id_seq', 8, true);


--
-- TOC entry 5513 (class 0 OID 0)
-- Dependencies: 227
-- Name: game_tables_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.game_tables_id_seq', 6, true);


--
-- TOC entry 5514 (class 0 OID 0)
-- Dependencies: 223
-- Name: games_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.games_id_seq', 10, true);


--
-- TOC entry 5515 (class 0 OID 0)
-- Dependencies: 233
-- Name: play_games_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.play_games_id_seq', 8, true);


--
-- TOC entry 5516 (class 0 OID 0)
-- Dependencies: 237
-- Name: sale_items_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sale_items_id_seq', 5, true);


--
-- TOC entry 5517 (class 0 OID 0)
-- Dependencies: 235
-- Name: sales_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sales_id_seq', 4, true);


--
-- TOC entry 5518 (class 0 OID 0)
-- Dependencies: 231
-- Name: sessions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sessions_id_seq', 4, true);


-- Completed on 2026-12-17 16:35:24

--
-- PostgreSQL database dump complete
--

\unrestrict NbVKRk9Wfn6OIZNPqih3cMf1qeYpRALN1FVFTcyiRA1FeAW7eqJVWWfGxSMgS3y

