package hu.unideb.inf.logbook.controller;

import hu.unideb.inf.logbook.dto.ServiceRecordRequest;
import hu.unideb.inf.logbook.dto.StatusUpdateRequest;
import hu.unideb.inf.logbook.model.ServiceRecord;
import hu.unideb.inf.logbook.model.ServiceStatus;
import hu.unideb.inf.logbook.service.ServiceRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// REST endpoints for service records. Rules live in ServiceRecordService.
@RestController
@RequestMapping("/api/service-records")
@RequiredArgsConstructor
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    // GET /api/service-records or /api/service-records?status=PENDING
    @GetMapping
    public List<ServiceRecord> getAll(@RequestParam(name = "status", required = false) ServiceStatus status) {
        return serviceRecordService.findAll(status);
    }

    @GetMapping("/{id}")
    public ServiceRecord getById(@PathVariable("id") long id) {
        return serviceRecordService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ServiceRecord> create(@Valid @RequestBody ServiceRecordRequest request) {
        ServiceRecord created = serviceRecordService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ServiceRecord update(@PathVariable("id") long id,
                                @Valid @RequestBody ServiceRecordRequest request) {
        return serviceRecordService.update(id, request);
    }

    // PATCH: changes only the status, PENDING -> IN_PROGRESS -> COMPLETED
    @PatchMapping("/{id}/status")
    public ServiceRecord updateStatus(@PathVariable("id") long id,
                                      @Valid @RequestBody StatusUpdateRequest request) {
        return serviceRecordService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        serviceRecordService.delete(id);
    }
}
