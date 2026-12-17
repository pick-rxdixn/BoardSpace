--
-- PostgreSQL database dump
--

\restrict 4HnKYblYQgfkgjatBDSvGxzmyLoD13ySdnZ0v2qzCDnWf4OvK2hGgB3nMMwtZN1

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-17 16:32:11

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
-- TOC entry 3 (class 3079 OID 20206)
-- Name: btree_gist; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA public;


--
-- TOC entry 5535 (class 0 OID 0)
-- Dependencies: 3
-- Name: EXTENSION btree_gist; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION btree_gist IS 'support for indexing common datatypes in GiST';


--
-- TOC entry 2 (class 3079 OID 21136)
-- Name: pg_trgm; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA public;


--
-- TOC entry 5536 (class 0 OID 0)
-- Dependencies: 2
-- Name: EXTENSION pg_trgm; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pg_trgm IS 'text similarity measurement and index searching based on trigrams';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 230 (class 1259 OID 20933)
-- Name: bookings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bookings (
    id integer NOT NULL,
    customer_id integer NOT NULL,
    table_id integer NOT NULL,
    start_at timestamp with time zone NOT NULL,
    end_at timestamp with time zone NOT NULL,
    guest_count integer NOT NULL,
    status character varying(20) DEFAULT 'confirmed'::character varying NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_booking_guests CHECK ((guest_count > 0)),
    CONSTRAINT chk_booking_status CHECK (((status)::text = ANY ((ARRAY['confirmed'::character varying, 'completed'::character varying, 'cancelled'::character varying])::text[]))),
    CONSTRAINT chk_booking_time CHECK ((end_at > start_at))
);


--
-- TOC entry 229 (class 1259 OID 20932)
-- Name: bookings_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.bookings ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.bookings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 222 (class 1259 OID 20122)
-- Name: categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.categories (
    id integer NOT NULL,
    name character varying(100) NOT NULL,
    description text
);


--
-- TOC entry 221 (class 1259 OID 20121)
-- Name: categories_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.categories ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.categories_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 226 (class 1259 OID 20167)
-- Name: customers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customers (
    id integer NOT NULL,
    full_name character varying(150) NOT NULL,
    phone character varying(20) NOT NULL,
    email character varying(254),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_customer_name CHECK ((length(TRIM(BOTH FROM full_name)) > 0)),
    CONSTRAINT chk_customer_phone CHECK (((phone)::text ~ '^[+][0-9]{10,15}$'::text))
);


--
-- TOC entry 225 (class 1259 OID 20166)
-- Name: customers_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.customers ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.customers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 228 (class 1259 OID 20186)
-- Name: game_tables; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.game_tables (
    id integer NOT NULL,
    table_number integer NOT NULL,
    capacity integer NOT NULL,
    hourly_rate numeric(10,2) NOT NULL,
    description text,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_table_capacity CHECK ((capacity > 0)),
    CONSTRAINT chk_table_hourly_rate CHECK ((hourly_rate > (0)::numeric)),
    CONSTRAINT chk_table_number CHECK ((table_number > 0))
);


--
-- TOC entry 227 (class 1259 OID 20185)
-- Name: game_tables_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.game_tables ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.game_tables_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 224 (class 1259 OID 20134)
-- Name: games; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.games (
    id integer NOT NULL,
    category_id integer NOT NULL,
    title character varying(200) NOT NULL,
    publisher character varying(150),
    description text,
    min_players integer NOT NULL,
    max_players integer NOT NULL,
    min_age integer NOT NULL,
    duration_minutes integer NOT NULL,
    price numeric(10,2) NOT NULL,
    stock integer DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_players_range CHECK ((max_players >= min_players)),
    CONSTRAINT games_duration_minutes_check CHECK ((duration_minutes > 0)),
    CONSTRAINT games_min_age_check CHECK ((min_age >= 0)),
    CONSTRAINT games_min_players_check CHECK ((min_players > 0)),
    CONSTRAINT games_price_check CHECK ((price >= (0)::numeric)),
    CONSTRAINT games_stock_check CHECK ((stock >= 0))
);


--
-- TOC entry 223 (class 1259 OID 20133)
-- Name: games_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.games ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.games_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 234 (class 1259 OID 21006)
-- Name: play_games; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.play_games (
    id integer NOT NULL,
    game_id integer NOT NULL,
    quantity integer DEFAULT 0 NOT NULL,
    unavailable_quantity integer DEFAULT 0 NOT NULL,
    notes text,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_play_game_quantity CHECK ((quantity >= 0)),
    CONSTRAINT chk_play_game_unavailable CHECK (((unavailable_quantity >= 0) AND (unavailable_quantity <= quantity)))
);


--
-- TOC entry 233 (class 1259 OID 21005)
-- Name: play_games_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.play_games ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.play_games_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 238 (class 1259 OID 21051)
-- Name: sale_items; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sale_items (
    id integer NOT NULL,
    sale_id integer NOT NULL,
    game_id integer NOT NULL,
    quantity integer NOT NULL,
    unit_price numeric(10,2) NOT NULL,
    subtotal numeric(18,2) GENERATED ALWAYS AS (((quantity)::numeric * unit_price)) STORED,
    CONSTRAINT chk_sale_item_price CHECK ((unit_price >= (0)::numeric)),
    CONSTRAINT chk_sale_item_quantity CHECK ((quantity > 0))
);


--
-- TOC entry 237 (class 1259 OID 21050)
-- Name: sale_items_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.sale_items ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.sale_items_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 236 (class 1259 OID 21033)
-- Name: sales; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sales (
    id integer NOT NULL,
    customer_id integer,
    sold_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    payment_method character varying(20) NOT NULL,
    notes text,
    CONSTRAINT chk_sale_payment_method CHECK (((payment_method)::text = ANY ((ARRAY['cash'::character varying, 'card'::character varying, 'sbp'::character varying])::text[])))
);


--
-- TOC entry 235 (class 1259 OID 21032)
-- Name: sales_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.sales ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.sales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 232 (class 1259 OID 20966)
-- Name: sessions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sessions (
    id integer NOT NULL,
    booking_id integer,
    customer_id integer,
    table_id integer NOT NULL,
    guest_count integer NOT NULL,
    start_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_at timestamp with time zone,
    hourly_rate numeric(10,2) NOT NULL,
    total numeric(10,2),
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_session_completion CHECK (((((status)::text = 'active'::text) AND (end_at IS NULL) AND (total IS NULL)) OR (((status)::text = 'completed'::text) AND (end_at IS NOT NULL) AND (total IS NOT NULL)))),
    CONSTRAINT chk_session_guests CHECK ((guest_count > 0)),
    CONSTRAINT chk_session_rate CHECK ((hourly_rate > (0)::numeric)),
    CONSTRAINT chk_session_status CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'completed'::character varying])::text[]))),
    CONSTRAINT chk_session_time CHECK (((end_at IS NULL) OR (end_at > start_at))),
    CONSTRAINT chk_session_total CHECK (((total IS NULL) OR (total >= (0)::numeric)))
);


--
-- TOC entry 231 (class 1259 OID 20965)
-- Name: sessions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.sessions ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.sessions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 242 (class 1259 OID 21091)
-- Name: v_bookings; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_bookings AS
 SELECT b.id,
    b.customer_id,
    c.full_name AS customer_name,
    c.phone,
    b.table_id,
    t.table_number,
    b.start_at,
    b.end_at,
    b.guest_count,
    round((EXTRACT(epoch FROM (b.end_at - b.start_at)) / (3600)::numeric), 2) AS duration_hours,
    b.status,
    b.notes,
    b.created_at
   FROM ((public.bookings b
     JOIN public.customers c ON ((b.customer_id = c.id)))
     JOIN public.game_tables t ON ((b.table_id = t.id)));


--
-- TOC entry 244 (class 1259 OID 21101)
-- Name: v_sales; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_sales AS
 SELECT s.id,
    s.customer_id,
    COALESCE(c.full_name, 'Гость'::character varying) AS customer_name,
    s.sold_at,
    s.payment_method,
    count(si.id) AS items_count,
    COALESCE(sum(si.quantity), (0)::bigint) AS total_quantity,
    COALESCE(sum(si.subtotal), (0)::numeric) AS total_amount,
    s.notes
   FROM ((public.sales s
     LEFT JOIN public.customers c ON ((s.customer_id = c.id)))
     LEFT JOIN public.sale_items si ON ((s.id = si.sale_id)))
  GROUP BY s.id, s.customer_id, c.full_name, s.sold_at, s.payment_method, s.notes;


--
-- TOC entry 246 (class 1259 OID 21110)
-- Name: v_daily_revenue; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_daily_revenue AS
 SELECT revenue_date,
    sum(sales_revenue) AS sales_revenue,
    sum(sessions_revenue) AS sessions_revenue,
    sum((sales_revenue + sessions_revenue)) AS total_revenue
   FROM ( SELECT (v_sales.sold_at)::date AS revenue_date,
            sum(v_sales.total_amount) AS sales_revenue,
            (0)::numeric AS sessions_revenue
           FROM public.v_sales
          GROUP BY ((v_sales.sold_at)::date)
        UNION ALL
         SELECT (sessions.end_at)::date AS revenue_date,
            (0)::numeric AS sales_revenue,
            sum(sessions.total) AS sessions_revenue
           FROM public.sessions
          WHERE ((sessions.status)::text = 'completed'::text)
          GROUP BY ((sessions.end_at)::date)) revenue
  GROUP BY revenue_date;


--
-- TOC entry 241 (class 1259 OID 21086)
-- Name: v_table_status; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_table_status AS
 SELECT id,
    table_number,
    capacity,
    hourly_rate,
    description,
    is_active,
        CASE
            WHEN (NOT is_active) THEN 'unavailable'::text
            WHEN (EXISTS ( SELECT 1
               FROM public.sessions s
              WHERE ((s.table_id = t.id) AND ((s.status)::text = 'active'::text)))) THEN 'occupied'::text
            WHEN (EXISTS ( SELECT 1
               FROM public.bookings b
              WHERE ((b.table_id = t.id) AND ((b.status)::text = 'confirmed'::text) AND (CURRENT_TIMESTAMP >= b.start_at) AND (CURRENT_TIMESTAMP < b.end_at)))) THEN 'reserved'::text
            ELSE 'available'::text
        END AS status
   FROM public.game_tables t;


--
-- TOC entry 247 (class 1259 OID 21115)
-- Name: v_dashboard; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_dashboard AS
 SELECT ( SELECT count(*) AS count
           FROM public.games
          WHERE games.is_active) AS games_count,
    ( SELECT COALESCE(sum(games.stock), (0)::bigint) AS "coalesce"
           FROM public.games) AS stock_count,
    ( SELECT count(*) AS count
           FROM public.customers
          WHERE customers.is_active) AS customers_count,
    ( SELECT count(*) AS count
           FROM public.game_tables
          WHERE game_tables.is_active) AS tables_count,
    ( SELECT count(*) AS count
           FROM public.v_table_status
          WHERE (v_table_status.status = 'available'::text)) AS available_tables,
    ( SELECT count(*) AS count
           FROM public.sessions
          WHERE ((sessions.status)::text = 'active'::text)) AS active_sessions,
    ( SELECT count(*) AS count
           FROM public.bookings
          WHERE (((bookings.status)::text = 'confirmed'::text) AND (bookings.end_at > CURRENT_TIMESTAMP))) AS active_bookings,
    ( SELECT count(*) AS count
           FROM public.sales) AS sales_count,
    ( SELECT COALESCE(sum(v_sales.total_amount), (0)::numeric) AS "coalesce"
           FROM public.v_sales) AS sales_revenue,
    ( SELECT COALESCE(sum(sessions.total), (0)::numeric) AS "coalesce"
           FROM public.sessions
          WHERE ((sessions.status)::text = 'completed'::text)) AS sessions_revenue,
    ( SELECT COALESCE(sum(v_daily_revenue.total_revenue), (0)::numeric) AS "coalesce"
           FROM public.v_daily_revenue) AS total_revenue;


--
-- TOC entry 239 (class 1259 OID 21076)
-- Name: v_game_catalog; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_game_catalog AS
 SELECT g.id,
    g.title,
    c.name AS category,
    g.category_id,
    g.publisher,
    g.description,
    g.min_players,
    g.max_players,
    g.min_age,
    g.duration_minutes,
    g.price,
    g.stock,
    (g.price * (g.stock)::numeric) AS stock_value,
    g.is_active,
    g.created_at
   FROM (public.games g
     JOIN public.categories c ON ((g.category_id = c.id)));


--
-- TOC entry 240 (class 1259 OID 21081)
-- Name: v_play_library; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_play_library AS
 SELECT pg.id,
    pg.game_id,
    g.title,
    c.name AS category,
    g.min_players,
    g.max_players,
    g.min_age,
    g.duration_minutes,
    pg.quantity,
    pg.unavailable_quantity,
        CASE
            WHEN pg.is_active THEN (pg.quantity - pg.unavailable_quantity)
            ELSE 0
        END AS available_quantity,
    pg.notes,
    pg.is_active
   FROM ((public.play_games pg
     JOIN public.games g ON ((pg.game_id = g.id)))
     JOIN public.categories c ON ((g.category_id = c.id)));


--
-- TOC entry 245 (class 1259 OID 21106)
-- Name: v_sale_details; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_sale_details AS
 SELECT si.id,
    si.sale_id,
    si.game_id,
    g.title,
    si.quantity,
    si.unit_price,
    si.subtotal
   FROM (public.sale_items si
     JOIN public.games g ON ((si.game_id = g.id)));


--
-- TOC entry 243 (class 1259 OID 21096)
-- Name: v_sessions; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.v_sessions AS
 SELECT s.id,
    s.booking_id,
    s.customer_id,
    COALESCE(c.full_name, 'Гость'::character varying) AS customer_name,
    s.table_id,
    t.table_number,
    s.guest_count,
    s.start_at,
    s.end_at,
    round((EXTRACT(epoch FROM (COALESCE(s.end_at, CURRENT_TIMESTAMP) - s.start_at)) / (60)::numeric), 2) AS duration_minutes,
    s.hourly_rate,
    round(((EXTRACT(epoch FROM (COALESCE(s.end_at, CURRENT_TIMESTAMP) - s.start_at)) / (3600)::numeric) * s.hourly_rate), 2) AS calculated_total,
    s.total,
    s.status
   FROM ((public.sessions s
     LEFT JOIN public.customers c ON ((s.customer_id = c.id)))
     JOIN public.game_tables t ON ((s.table_id = t.id)));


--
-- TOC entry 5336 (class 2606 OID 20952)
-- Name: bookings bookings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);


--
-- TOC entry 5313 (class 2606 OID 20132)
-- Name: categories categories_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_name_key UNIQUE (name);


--
-- TOC entry 5315 (class 2606 OID 20130)
-- Name: categories categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_pkey PRIMARY KEY (id);


--
-- TOC entry 5324 (class 2606 OID 20184)
-- Name: customers customers_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_email_key UNIQUE (email);


--
-- TOC entry 5326 (class 2606 OID 20182)
-- Name: customers customers_phone_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_phone_key UNIQUE (phone);


--
-- TOC entry 5328 (class 2606 OID 20180)
-- Name: customers customers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_pkey PRIMARY KEY (id);


--
-- TOC entry 5338 (class 2606 OID 20954)
-- Name: bookings excl_booking_overlap; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT excl_booking_overlap EXCLUDE USING gist (table_id WITH =, tstzrange(start_at, end_at, '[)'::text) WITH &&) WHERE (((status)::text = 'confirmed'::text));


--
-- TOC entry 5332 (class 2606 OID 20203)
-- Name: game_tables game_tables_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.game_tables
    ADD CONSTRAINT game_tables_pkey PRIMARY KEY (id);


--
-- TOC entry 5334 (class 2606 OID 20205)
-- Name: game_tables game_tables_table_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.game_tables
    ADD CONSTRAINT game_tables_table_number_key UNIQUE (table_number);


--
-- TOC entry 5317 (class 2606 OID 20160)
-- Name: games games_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.games
    ADD CONSTRAINT games_pkey PRIMARY KEY (id);


--
-- TOC entry 5352 (class 2606 OID 21026)
-- Name: play_games play_games_game_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.play_games
    ADD CONSTRAINT play_games_game_id_key UNIQUE (game_id);


--
-- TOC entry 5354 (class 2606 OID 21024)
-- Name: play_games play_games_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.play_games
    ADD CONSTRAINT play_games_pkey PRIMARY KEY (id);


--
-- TOC entry 5361 (class 2606 OID 21063)
-- Name: sale_items sale_items_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT sale_items_pkey PRIMARY KEY (id);


--
-- TOC entry 5358 (class 2606 OID 21044)
-- Name: sales sales_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_pkey PRIMARY KEY (id);


--
-- TOC entry 5348 (class 2606 OID 20988)
-- Name: sessions sessions_booking_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT sessions_booking_id_key UNIQUE (booking_id);


--
-- TOC entry 5350 (class 2606 OID 20986)
-- Name: sessions sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT sessions_pkey PRIMARY KEY (id);


--
-- TOC entry 5363 (class 2606 OID 21065)
-- Name: sale_items uq_sale_item_game; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT uq_sale_item_game UNIQUE (sale_id, game_id);


--
-- TOC entry 5339 (class 1259 OID 21128)
-- Name: idx_bookings_confirmed_start; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bookings_confirmed_start ON public.bookings USING btree (start_at) WHERE ((status)::text = 'confirmed'::text);


--
-- TOC entry 5340 (class 1259 OID 21126)
-- Name: idx_bookings_customer_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bookings_customer_id ON public.bookings USING btree (customer_id);


--
-- TOC entry 5341 (class 1259 OID 21127)
-- Name: idx_bookings_table_start; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bookings_table_start ON public.bookings USING btree (table_id, start_at);


--
-- TOC entry 5329 (class 1259 OID 21125)
-- Name: idx_customers_full_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_customers_full_name ON public.customers USING btree (full_name);


--
-- TOC entry 5330 (class 1259 OID 21218)
-- Name: idx_customers_name_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_customers_name_trgm ON public.customers USING gin (full_name public.gin_trgm_ops);


--
-- TOC entry 5318 (class 1259 OID 21121)
-- Name: idx_games_category_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_games_category_id ON public.games USING btree (category_id);


--
-- TOC entry 5319 (class 1259 OID 21123)
-- Name: idx_games_price; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_games_price ON public.games USING btree (price);


--
-- TOC entry 5320 (class 1259 OID 21124)
-- Name: idx_games_stock; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_games_stock ON public.games USING btree (stock);


--
-- TOC entry 5321 (class 1259 OID 21122)
-- Name: idx_games_title; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_games_title ON public.games USING btree (title);


--
-- TOC entry 5322 (class 1259 OID 21217)
-- Name: idx_games_title_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_games_title_trgm ON public.games USING gin (title public.gin_trgm_ops);


--
-- TOC entry 5342 (class 1259 OID 21004)
-- Name: idx_one_active_session_per_table; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX idx_one_active_session_per_table ON public.sessions USING btree (table_id) WHERE ((status)::text = 'active'::text);


--
-- TOC entry 5359 (class 1259 OID 21135)
-- Name: idx_sale_items_game_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sale_items_game_id ON public.sale_items USING btree (game_id);


--
-- TOC entry 5355 (class 1259 OID 21133)
-- Name: idx_sales_customer_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sales_customer_id ON public.sales USING btree (customer_id);


--
-- TOC entry 5356 (class 1259 OID 21134)
-- Name: idx_sales_sold_at; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sales_sold_at ON public.sales USING btree (sold_at);


--
-- TOC entry 5343 (class 1259 OID 21132)
-- Name: idx_sessions_completed_end; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sessions_completed_end ON public.sessions USING btree (end_at) WHERE ((status)::text = 'completed'::text);


--
-- TOC entry 5344 (class 1259 OID 21129)
-- Name: idx_sessions_customer_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sessions_customer_id ON public.sessions USING btree (customer_id);


--
-- TOC entry 5345 (class 1259 OID 21131)
-- Name: idx_sessions_start_at; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sessions_start_at ON public.sessions USING btree (start_at);


--
-- TOC entry 5346 (class 1259 OID 21130)
-- Name: idx_sessions_table_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sessions_table_id ON public.sessions USING btree (table_id);


--
-- TOC entry 5365 (class 2606 OID 20955)
-- Name: bookings fk_booking_customer; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES public.customers(id) ON DELETE RESTRICT;


--
-- TOC entry 5366 (class 2606 OID 20960)
-- Name: bookings fk_booking_table; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT fk_booking_table FOREIGN KEY (table_id) REFERENCES public.game_tables(id) ON DELETE RESTRICT;


--
-- TOC entry 5364 (class 2606 OID 20161)
-- Name: games fk_games_category; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.games
    ADD CONSTRAINT fk_games_category FOREIGN KEY (category_id) REFERENCES public.categories(id) ON DELETE RESTRICT;


--
-- TOC entry 5370 (class 2606 OID 21027)
-- Name: play_games fk_play_game; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.play_games
    ADD CONSTRAINT fk_play_game FOREIGN KEY (game_id) REFERENCES public.games(id) ON DELETE RESTRICT;


--
-- TOC entry 5371 (class 2606 OID 21045)
-- Name: sales fk_sale_customer; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT fk_sale_customer FOREIGN KEY (customer_id) REFERENCES public.customers(id) ON DELETE RESTRICT;


--
-- TOC entry 5372 (class 2606 OID 21071)
-- Name: sale_items fk_sale_item_game; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT fk_sale_item_game FOREIGN KEY (game_id) REFERENCES public.games(id) ON DELETE RESTRICT;


--
-- TOC entry 5373 (class 2606 OID 21066)
-- Name: sale_items fk_sale_item_sale; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT fk_sale_item_sale FOREIGN KEY (sale_id) REFERENCES public.sales(id) ON DELETE RESTRICT;


--
-- TOC entry 5367 (class 2606 OID 20989)
-- Name: sessions fk_session_booking; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT fk_session_booking FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE RESTRICT;


--
-- TOC entry 5368 (class 2606 OID 20994)
-- Name: sessions fk_session_customer; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT fk_session_customer FOREIGN KEY (customer_id) REFERENCES public.customers(id) ON DELETE RESTRICT;


--
-- TOC entry 5369 (class 2606 OID 20999)
-- Name: sessions fk_session_table; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT fk_session_table FOREIGN KEY (table_id) REFERENCES public.game_tables(id) ON DELETE RESTRICT;


-- Completed on 2026-12-17 16:32:11

--
-- PostgreSQL database dump complete
--

\unrestrict 4HnKYblYQgfkgjatBDSvGxzmyLoD13ySdnZ0v2qzCDnWf4OvK2hGgB3nMMwtZN1

