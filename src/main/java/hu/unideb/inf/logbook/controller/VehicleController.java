package hu.unideb.inf.logbook.controller;

import hu.unideb.inf.logbook.dto.VehicleRequest;
import hu.unideb.inf.logbook.model.ServiceRecord;
import hu.unideb.inf.logbook.model.Vehicle;
import hu.unideb.inf.logbook.service.ServiceRecordService;
import hu.unideb.inf.logbook.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// REST endpoints for vehicles. Only translates HTTP <-> service calls; rules live in VehicleService.
@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final ServiceRecordService serviceRecordService;

    @GetMapping
    public List<Vehicle> getAll() {
        return vehicleService.findAll();
    }

    @GetMapping("/{licensePlate}")
    public Vehicle getByLicensePlate(@PathVariable("licensePlate") String licensePlate) {
        return vehicleService.getByLicensePlate(licensePlate);
    }

    // The maintenance history of one vehicle, newest first
    @GetMapping("/{licensePlate}/service-records")
    public List<ServiceRecord> getServiceRecords(@PathVariable("licensePlate") String licensePlate) {
        return serviceRecordService.findByVehicle(licensePlate);
    }

    // 201 Created with a Location header pointing to the new vehicle
    @PostMapping
    public ResponseEntity<Vehicle> create(@Valid @RequestBody VehicleRequest request) {
        Vehicle created = vehicleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{licensePlate}")
                .buildAndExpand(created.getLicensePlate())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{licensePlate}")
    public Vehicle update(@PathVariable("licensePlate") String licensePlate,
                          @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(licensePlate, request);
    }

    @DeleteMapping("/{licensePlate}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("licensePlate") String licensePlate) {
        vehicleService.delete(licensePlate);
    }
}
