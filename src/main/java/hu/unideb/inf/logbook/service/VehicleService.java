package hu.unideb.inf.logbook.service;

import hu.unideb.inf.logbook.dao.ServiceRecordDao;
import hu.unideb.inf.logbook.dao.VehicleDao;
import hu.unideb.inf.logbook.dto.VehicleRequest;
import hu.unideb.inf.logbook.exception.BusinessRuleException;
import hu.unideb.inf.logbook.exception.DuplicateResourceException;
import hu.unideb.inf.logbook.exception.ResourceNotFoundException;
import hu.unideb.inf.logbook.model.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Locale;

// Business logic for vehicles. Methods are read-only transactions by default;
// methods that write override this with a plain @Transactional.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleDao vehicleDao;
    private final ServiceRecordDao serviceRecordDao;

    public List<Vehicle> findAll() {
        return vehicleDao.findAll();
    }

    public Vehicle getByLicensePlate(String licensePlate) {
        String plate = normalizeLicensePlate(licensePlate);
        return vehicleDao.findByLicensePlate(plate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + plate));
    }

    public boolean exists(String licensePlate) {
        return vehicleDao.existsByLicensePlate(normalizeLicensePlate(licensePlate));
    }

    @Transactional
    public Vehicle create(VehicleRequest request) {
        Vehicle vehicle = toVehicle(request);
        validateYear(vehicle.getYearOfManufacture());

        if (vehicleDao.existsByLicensePlate(vehicle.getLicensePlate())) {
            throw new DuplicateResourceException("Vehicle already exists: " + vehicle.getLicensePlate());
        }

        vehicleDao.insert(vehicle);
        return vehicle;
    }

    // Updates a vehicle. If the request contains a different license plate, the vehicle is renamed;
    // its service records follow automatically thanks to ON UPDATE CASCADE in the schema.
    @Transactional
    public Vehicle update(String licensePlate, VehicleRequest request) {
        String currentPlate = normalizeLicensePlate(licensePlate);
        Vehicle updated = toVehicle(request);
        validateYear(updated.getYearOfManufacture());

        if (!vehicleDao.existsByLicensePlate(currentPlate)) {
            throw new ResourceNotFoundException("Vehicle not found: " + currentPlate);
        }

        if (!currentPlate.equals(updated.getLicensePlate())) {
            if (vehicleDao.existsByLicensePlate(updated.getLicensePlate())) {
                throw new DuplicateResourceException("Vehicle already exists: " + updated.getLicensePlate());
            }
            vehicleDao.updateLicensePlate(currentPlate, updated.getLicensePlate());
        }

        vehicleDao.update(updated);
        return updated;
    }

    // Deletes a vehicle together with its whole service history.
    // Both deletes run in one transaction, so either both happen or neither does.
    @Transactional
    public void delete(String licensePlate) {
        String plate = normalizeLicensePlate(licensePlate);

        if (!vehicleDao.existsByLicensePlate(plate)) {
            throw new ResourceNotFoundException("Vehicle not found: " + plate);
        }

        serviceRecordDao.deleteByVehicleLicensePlate(plate);
        vehicleDao.deleteByLicensePlate(plate);
    }

    // Stores plates in one canonical form, so "abc-123 " and "ABC-123" are the same vehicle.
    // Locale.ROOT keeps upper-casing independent of the server's language settings.
    public static String normalizeLicensePlate(String licensePlate) {
        return licensePlate == null ? null : licensePlate.trim().toUpperCase(Locale.ROOT);
    }

    private static void validateYear(int yearOfManufacture) {
        int currentYear = Year.now().getValue();
        if (yearOfManufacture > currentYear) {
            throw new BusinessRuleException(
                    "Year of manufacture cannot be in the future: " + yearOfManufacture);
        }
    }

    private static Vehicle toVehicle(VehicleRequest request) {
        return Vehicle.builder()
                .licensePlate(normalizeLicensePlate(request.licensePlate()))
                .brand(request.brand().trim())
                .model(request.model().trim())
                .yearOfManufacture(request.yearOfManufacture())
                .build();
    }
}
