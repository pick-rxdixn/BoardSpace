
import psycopg

from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError
from starlette.exceptions import HTTPException
from api.errors import http_error_handler

from config import (
    APP_VERSION,
    API_TITLE,
    API_DESCRIPTION,
    API_PREFIX
)

from api.routers import (
    system,
    dashboard,
    catalog,
    customers,
    tables,
    bookings,
    sessions,
    play_library,
    sales,
    reports
)

from api.errors import (
    value_error_handler,
    validation_error_handler,
    database_error_handler,
    internal_error_handler
)


app = FastAPI(
    title=API_TITLE,
    description=API_DESCRIPTION,
    version=APP_VERSION,
    docs_url="/docs",
    redoc_url="/redoc"
)



app.add_exception_handler(
    ValueError,
    value_error_handler
)

app.add_exception_handler(
    RequestValidationError,
    validation_error_handler
)

app.add_exception_handler(
    psycopg.Error,
    database_error_handler
)

app.add_exception_handler(
    Exception,
    internal_error_handler
)

app.add_exception_handler(
    HTTPException,
    http_error_handler
)


app.include_router(
    system.router,
    prefix=API_PREFIX
)

app.include_router(
    dashboard.router,
    prefix=API_PREFIX
)

app.include_router(
    catalog.router,
    prefix=API_PREFIX
)

app.include_router(
    customers.router,
    prefix=API_PREFIX
)

app.include_router(
    tables.router,
    prefix=API_PREFIX
)

app.include_router(
    bookings.router,
    prefix=API_PREFIX
)

app.include_router(
    sessions.router,
    prefix=API_PREFIX
)

app.include_router(
    play_library.router,
    prefix=API_PREFIX
)

app.include_router(
    sales.router,
    prefix=API_PREFIX
)

app.include_router(
    reports.router,
    prefix=API_PREFIX
)

@app.get("/", tags=["System"])
def root():

    return {
        "application": "BoardSpace",
        "version": APP_VERSION,
        "status": "running",
        "documentation": "/docs",
        "api": API_PREFIX
    }
