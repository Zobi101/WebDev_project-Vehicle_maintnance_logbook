package hu.unideb.inf.logbook.service;

import hu.unideb.inf.logbook.dao.ServiceRecordDao;
import hu.unideb.inf.logbook.dto.ServiceRecordRequest;
import hu.unideb.inf.logbook.exception.BusinessRuleException;
import hu.unideb.inf.logbook.exception.ResourceNotFoundException;
import hu.unideb.inf.logbook.model.ServiceRecord;
import hu.unideb.inf.logbook.model.ServiceStatus;
import hu.unideb.inf.logbook.model.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Business logic for service records
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceRecordService {

    private final ServiceRecordDao serviceRecordDao;
    private final VehicleService vehicleService;

    // Status filter: null returns every record
    public List<ServiceRecord> findAll(ServiceStatus status) {
        return status == null
                ? serviceRecordDao.findAll()
                : serviceRecordDao.findByStatus(status);
    }

    public ServiceRecord getById(long id) {
        return serviceRecordDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service record not found: " + id));
    }

    // Throws 404 for an unknown vehicle
    public List<ServiceRecord> findByVehicle(String licensePlate) {
        Vehicle vehicle = vehicleService.getByLicensePlate(licensePlate);
        return serviceRecordDao.findByVehicleLicensePlate(vehicle.getLicensePlate());
    }

    @Transactional
    public ServiceRecord create(ServiceRecordRequest request) {
        ServiceStatus status = request.status() != null ? request.status() : ServiceStatus.PENDING;
        ServiceRecord serviceRecord = toServiceRecord(request, status);
        validate(serviceRecord);

        long id = serviceRecordDao.insert(serviceRecord);
        return serviceRecord.withId(id);
    }

    // Full update. If the request has no status, the current status is kept.
    @Transactional
    public ServiceRecord update(long id, ServiceRecordRequest request) {
        ServiceRecord existing = getById(id);
        ServiceStatus status = request.status() != null ? request.status() : existing.getStatus();
        ServiceRecord serviceRecord = toServiceRecord(request, status).withId(id);
        validate(serviceRecord);

        serviceRecordDao.update(serviceRecord);
        return serviceRecord;
    }

    @Transactional
    public ServiceRecord updateStatus(long id, ServiceStatus status) {
        ServiceRecord serviceRecord = getById(id).withStatus(status);
        validateCompletionDate(serviceRecord);

        serviceRecordDao.updateStatus(id, status);
        return serviceRecord;
    }

    @Transactional
    public void delete(long id) {
        if (serviceRecordDao.deleteById(id) == 0) {
            throw new ResourceNotFoundException("Service record not found: " + id);
        }
    }

    private void validate(ServiceRecord serviceRecord) {
        if (!vehicleService.exists(serviceRecord.getVehicleLicensePlate())) {
            throw new BusinessRuleException("Unknown vehicle: " + serviceRecord.getVehicleLicensePlate());
        }
        validateCompletionDate(serviceRecord);
    }

    // A service can't be marked completed on a date that hasn't happened yet
    private static void validateCompletionDate(ServiceRecord serviceRecord) {
        if (serviceRecord.getStatus() == ServiceStatus.COMPLETED
                && serviceRecord.getServiceDate().isAfter(LocalDate.now())) {
            throw new BusinessRuleException(
                    "A service dated in the future cannot be COMPLETED: " + serviceRecord.getServiceDate());
        }
    }

    private static ServiceRecord toServiceRecord(ServiceRecordRequest request, ServiceStatus status) {
        return ServiceRecord.builder()
                .vehicleLicensePlate(VehicleService.normalizeLicensePlate(request.vehicleLicensePlate()))
                .description(request.description().trim())
                .cost(request.cost().setScale(2))
                .status(status)
                .serviceDate(request.serviceDate())
                .build();
    }
}
