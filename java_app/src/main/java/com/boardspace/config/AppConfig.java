package com.boardspace.config;

public final class AppConfig {

    public static final String APP_NAME = "BoardSpace";
    public static final String APP_VERSION = "1.0.0";

    public static final String API_BASE_URL =
            "http://127.0.0.1:8000/api/v1";

    public static final int CONNECT_TIMEOUT = 5;
    public static final int REQUEST_TIMEOUT = 15;

    public static final int WINDOW_WIDTH = 1100;
    public static final int WINDOW_HEIGHT = 700;

    public static final int MIN_WINDOW_WIDTH = 900;
    public static final int MIN_WINDOW_HEIGHT = 600;

    private AppConfig() {
    }
}
