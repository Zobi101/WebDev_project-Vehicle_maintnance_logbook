package hu.unideb.inf.logbook.dto;

import hu.unideb.inf.logbook.model.ServiceStatus;
import jakarta.validation.constraints.NotNull;

// Request body for changing only the status of a service record (PATCH)
public record StatusUpdateRequest(@NotNull ServiceStatus status) {
}
