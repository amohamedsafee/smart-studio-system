package com.smartstudio.modules.enquiries;

import com.smartstudio.modules.enquiries.dto.ServiceTypeDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-types")
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    public ServiceTypeController(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceTypeDto>> listActive() {
        return ResponseEntity.ok(serviceTypeService.listActive());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTypeDto> create(@Valid @RequestBody ServiceTypeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceTypeService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTypeDto> update(@PathVariable Long id, @Valid @RequestBody ServiceTypeDto dto) {
        return ResponseEntity.ok(serviceTypeService.update(id, dto));
    }
}
