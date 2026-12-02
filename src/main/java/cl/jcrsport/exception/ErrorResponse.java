package cl.jcrsport.exception;

/** Formato de error del contrato: { "status": 400, "message": "..." }. */
public record ErrorResponse(int status, String message) {
}
