package hu.unideb.inf.logbook.dao;

import hu.unideb.inf.logbook.model.ServiceRecord;
import hu.unideb.inf.logbook.model.ServiceStatus;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;

// Data access for the service_records table
@RegisterBeanMapper(ServiceRecord.class)
public interface ServiceRecordDao {

    String COLUMNS = "id, vehicle_license_plate, description, cost, status, service_date";

    String ORDER = " ORDER BY service_date DESC, id DESC";

    @SqlQuery("SELECT " + COLUMNS + " FROM service_records" + ORDER)
    List<ServiceRecord> findAll();

    @SqlQuery("SELECT " + COLUMNS + " FROM service_records WHERE id = :id")
    Optional<ServiceRecord> findById(@Bind("id") long id);

    @SqlQuery("SELECT " + COLUMNS + " FROM service_records "
            + "WHERE vehicle_license_plate = :licensePlate" + ORDER)
    List<ServiceRecord> findByVehicleLicensePlate(@Bind("licensePlate") String licensePlate);

    @SqlQuery("SELECT " + COLUMNS + " FROM service_records WHERE status = :status" + ORDER)
    List<ServiceRecord> findByStatus(@Bind("status") ServiceStatus status);

    @SqlUpdate("INSERT INTO service_records "
            + "(vehicle_license_plate, description, cost, status, service_date) "
            + "VALUES (:vehicleLicensePlate, :description, :cost, :status, :serviceDate)")
    @GetGeneratedKeys("id")
    long insert(@BindBean ServiceRecord serviceRecord);

    @SqlUpdate("UPDATE service_records SET "
            + "vehicle_license_plate = :vehicleLicensePlate, description = :description, "
            + "cost = :cost, status = :status, service_date = :serviceDate "
            + "WHERE id = :id")
    int update(@BindBean ServiceRecord serviceRecord);

    @SqlUpdate("UPDATE service_records SET status = :status WHERE id = :id")
    int updateStatus(@Bind("id") long id, @Bind("status") ServiceStatus status);

    @SqlUpdate("DELETE FROM service_records WHERE id = :id")
    int deleteById(@Bind("id") long id);

    @SqlUpdate("DELETE FROM service_records WHERE vehicle_license_plate = :licensePlate")
    int deleteByVehicleLicensePlate(@Bind("licensePlate") String licensePlate);
}
