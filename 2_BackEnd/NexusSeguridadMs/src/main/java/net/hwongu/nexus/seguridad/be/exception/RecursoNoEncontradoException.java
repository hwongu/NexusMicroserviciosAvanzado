package net.hwongu.nexus.seguridad.be.exception;

/**
 * Representa errores por recurso no encontrado.
 *
 * @author Henry Wong
 * GitHub @hwongu
 * https://github.com/hwongu
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
