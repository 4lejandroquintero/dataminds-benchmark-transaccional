package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank(message = "La referencia externa es obligatoria")
        @Size(max = 64, message = "La referencia externa no debe superar 64 caracteres")
        String externalReference,

        @NotBlank(message = "La cuenta origen es obligatoria")
        @Size(max = 32, message = "La cuenta origen no debe superar 32 caracteres")
        String sourceAccount,

        @NotBlank(message = "La cuenta destino es obligatoria")
        @Size(max = 32, message = "La cuenta destino no debe superar 32 caracteres")
        String targetAccount,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero")
        BigDecimal amount,

        @NotBlank(message = "La moneda es obligatoria")
        @Size(min = 3, max = 3, message = "La moneda debe tener exactamente 3 caracteres")
        String currency
) {
}
