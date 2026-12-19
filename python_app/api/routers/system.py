
from fastapi import APIRouter

from config import APP_NAME, APP_VERSION
from db import test_connection


router = APIRouter(
    prefix="/system",
    tags=["System"]
)


@router.get("/info")
def get_system_info():

    return {
        "name": APP_NAME,
        "version": APP_VERSION,
        "api_version": "v1",
        "backend": "Python / FastAPI",
        "frontend": "Java / JavaFX",
        "database": "PostgreSQL"
    }


@router.get("/health")
def get_health():

    database = test_connection()

    return {
        "status": "ok",
        "api": "online",
        "database": {
            "status": "connected",
            "name": database["database_name"]
        }
    }
