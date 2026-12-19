
import logging

import psycopg

from fastapi import Request
from fastapi.responses import JSONResponse
from fastapi.exceptions import RequestValidationError
from starlette.exceptions import HTTPException


logger = logging.getLogger("boardspace.api")


async def value_error_handler(
    request: Request,
    exc: ValueError
):

    return JSONResponse(
        status_code=400,
        content={
            "success": False,
            "error": {
                "code": "BUSINESS_ERROR",
                "message": str(exc)
            }
        }
    )


async def validation_error_handler(
    request: Request,
    exc: RequestValidationError
):

    errors = []

    for error in exc.errors():

        errors.append({
            "field": ".".join(
                str(part)
                for part in error["loc"]
            ),
            "message": error["msg"]
        })

    return JSONResponse(
        status_code=422,
        content={
            "success": False,
            "error": {
                "code": "VALIDATION_ERROR",
                "message": "Некорректные входные данные",
                "details": errors
            }
        }
    )


async def database_error_handler(
    request: Request,
    exc: psycopg.Error
):

    logger.error(
        "Database error: %s",
        type(exc).__name__
    )

    unavailable = isinstance(
        exc,
        psycopg.OperationalError
    )

    return JSONResponse(
        status_code=503 if unavailable else 500,
        content={
            "success": False,
            "error": {
                "code": (
                    "DATABASE_UNAVAILABLE"
                    if unavailable
                    else "DATABASE_ERROR"
                ),
                "message": (
                    "База данных недоступна"
                    if unavailable
                    else "Ошибка выполнения операции"
                )
            }
        }
    )


async def internal_error_handler(
    request: Request,
    exc: Exception
):

    logger.error(
        "Internal error: %s",
        type(exc).__name__
    )

    return JSONResponse(
        status_code=500,
        content={
            "success": False,
            "error": {
                "code": "INTERNAL_ERROR",
                "message": "Внутренняя ошибка сервера"
            }
        }
    )


async def http_error_handler(
    request: Request,
    exc: HTTPException
):

    codes = {
        400: "BAD_REQUEST",
        404: "NOT_FOUND",
        405: "METHOD_NOT_ALLOWED",
        409: "CONFLICT"
    }

    return JSONResponse(
        status_code=exc.status_code,
        headers=exc.headers,
        content={
            "success": False,
            "error": {
                "code": codes.get(
                    exc.status_code,
                    "HTTP_ERROR"
                ),
                "message": str(exc.detail)
            }
        }
    )
