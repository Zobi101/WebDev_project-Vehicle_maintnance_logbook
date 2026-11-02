package hu.unideb.inf.logbook.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@With
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ServiceRecord {

    @EqualsAndHashCode.Include
    private Long id;

    private String vehicleLicensePlate;
    private String description;
    private BigDecimal cost;
    private ServiceStatus status;
    private LocalDate serviceDate;
}
