package hu.unideb.inf.logbook.dao;

import hu.unideb.inf.logbook.model.Vehicle;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;

// Data access for the vehicles table.
@RegisterBeanMapper(Vehicle.class)
public interface VehicleDao {

    String COLUMNS = "license_plate, brand, model, year_of_manufacture";

    @SqlQuery("SELECT " + COLUMNS + " FROM vehicles ORDER BY license_plate")
    List<Vehicle> findAll();

    @SqlQuery("SELECT " + COLUMNS + " FROM vehicles WHERE license_plate = :licensePlate")
    Optional<Vehicle> findByLicensePlate(@Bind("licensePlate") String licensePlate);

    @SqlQuery("SELECT COUNT(*) > 0 FROM vehicles WHERE license_plate = :licensePlate")
    boolean existsByLicensePlate(@Bind("licensePlate") String licensePlate);

    @SqlUpdate("INSERT INTO vehicles (" + COLUMNS + ") "
            + "VALUES (:licensePlate, :brand, :model, :yearOfManufacture)")
    int insert(@BindBean Vehicle vehicle);

    @SqlUpdate("UPDATE vehicles SET brand = :brand, model = :model, "
            + "year_of_manufacture = :yearOfManufacture "
            + "WHERE license_plate = :licensePlate")
    int update(@BindBean Vehicle vehicle);

    @SqlUpdate("UPDATE vehicles SET license_plate = :newLicensePlate "
            + "WHERE license_plate = :oldLicensePlate")
    int updateLicensePlate(@Bind("oldLicensePlate") String oldLicensePlate,
                           @Bind("newLicensePlate") String newLicensePlate);

    @SqlUpdate("DELETE FROM vehicles WHERE license_plate = :licensePlate")
    int deleteByLicensePlate(@Bind("licensePlate") String licensePlate);
}
