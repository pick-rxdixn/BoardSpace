
import uvicorn

from config import (
    APP_NAME,
    APP_VERSION,
    API_HOST,
    API_PORT
)

from api.app import app


def main():

    print("=" * 60)
    print(f"{APP_NAME} v{APP_VERSION}")
    print("Python Backend")
    print("=" * 60)

    print(
        f"API: http://{API_HOST}:{API_PORT}"
    )

    print(
        f"Документация: "
        f"http://{API_HOST}:{API_PORT}/docs"
    )

    uvicorn.run(
        app,
        host=API_HOST,
        port=API_PORT,
        log_level="info"
    )


if __name__ == "__main__":
    main()
