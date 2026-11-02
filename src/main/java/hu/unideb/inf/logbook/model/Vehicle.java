package hu.unideb.inf.logbook.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@With
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Vehicle {

    @EqualsAndHashCode.Include
    private String licensePlate;

    private String brand;
    private String model;
    private int yearOfManufacture;
}
