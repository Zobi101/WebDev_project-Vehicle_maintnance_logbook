package hu.unideb.inf.logbook.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Request body for creating (POST) and updating (PUT) a vehicle.
// Size limits the same as in schema.sql.
public record VehicleRequest(

        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "\\s*[A-Za-z0-9-]+\\s*", message = "may only contain letters, digits and hyphens")
        String licensePlate,

        @NotBlank
        @Size(max = 50)
        String brand,

        @NotBlank
        @Size(max = 50)
        String model,

        @NotNull
        @Min(1886)
        Integer yearOfManufacture
) {
}
