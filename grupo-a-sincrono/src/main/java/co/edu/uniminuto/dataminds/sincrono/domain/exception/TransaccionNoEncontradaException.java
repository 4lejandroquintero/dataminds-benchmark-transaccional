package co.edu.uniminuto.dataminds.sincrono.domain.exception;

import java.util.UUID;

public class TransaccionNoEncontradaException extends RuntimeException {
    public TransaccionNoEncontradaException(UUID id) {
        super("No existe una transaccion registrada con el identificador: " + id);
    }
}
