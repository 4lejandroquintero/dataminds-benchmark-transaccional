package co.edu.uniminuto.dataminds.sincrono.domain.exception;

import java.util.UUID;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(UUID id) {
        super("No existe una transaccion registrada con el identificador: " + id);
    }
}
