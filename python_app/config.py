
import os
from pathlib import Path
from dotenv import load_dotenv


BASE_DIR = Path(__file__).resolve().parent.parent

load_dotenv(BASE_DIR / ".env")

APP_NAME = "BoardSpace"
APP_VERSION = "1.0.0"

DB_CONFIG = {
    "host": os.getenv("DB_HOST", "localhost"),
    "port": int(os.getenv("DB_PORT", "5432")),
    "dbname": os.getenv("DB_NAME", "boardspace"),
    "user": os.getenv("DB_USER", "boardspace_user"),
    "password": os.getenv("DB_PASSWORD"),
    "connect_timeout": 5
}


API_HOST = "127.0.0.1"
API_PORT = 8000

API_PREFIX = "/api/v1"

API_TITLE = "BoardSpace API"

API_DESCRIPTION = (
    "REST API системы управления магазином "
    "настольных игр с игровой зоной."
)
