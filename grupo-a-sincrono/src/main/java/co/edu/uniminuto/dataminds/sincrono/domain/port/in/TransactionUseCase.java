package co.edu.uniminuto.dataminds.sincrono.domain.port.in;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaction;
import java.math.BigDecimal;
import java.util.UUID;

public interface TransactionUseCase {
    Transaction registerTransaction(String externalReference,
                                    String sourceAccount,
                                    String targetAccount,
                                    BigDecimal amount,
                                    String currency);

    Transaction getById(UUID id);
}
