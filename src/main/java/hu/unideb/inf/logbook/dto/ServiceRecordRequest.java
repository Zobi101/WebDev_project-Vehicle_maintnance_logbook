package hu.unideb.inf.logbook.dto;

import hu.unideb.inf.logbook.model.ServiceStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

// Request body for creating (POST) and updating (PUT) a service record.
// There is no id field: the id comes from the database or the URL, never from the client.
public record ServiceRecordRequest(

        @NotBlank
        @Size(max = 20)
        String vehicleLicensePlate,

        @NotBlank
        @Size(max = 255)
        String description,

        // DECIMAL(10, 2) in the schema -> at most 8 digits before and 2 after the decimal point
        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal cost,

        // Optional: defaults to PENDING when omitted
        ServiceStatus status,

        @NotNull
        LocalDate serviceDate
) {
}
