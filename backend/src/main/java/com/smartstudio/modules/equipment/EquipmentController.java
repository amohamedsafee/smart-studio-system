package com.smartstudio.modules.equipment;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentAllocationRepository allocationRepository;
    private final BookingRepository bookingRepository;

    EquipmentService(
            EquipmentRepository equipmentRepository,
            EquipmentAllocationRepository allocationRepository,
            BookingRepository bookingRepository) {
        this.equipmentRepository = equipmentRepository;
        this.allocationRepository = allocationRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<EquipmentDto> listAll() {
        return equipmentRepository.findAll().stream().map(EquipmentDto::from).toList();
    }

    @Transactional
    public EquipmentDto register(RegisterEquipmentRequest req) {
        if (equipmentRepository.existsByAssetCodeIgnoreCase(req.assetCode())) {
            throw new ConflictException("Asset code already exists");
        }
        Equipment eq = new Equipment();
        eq.setAssetCode(req.assetCode().trim().toUpperCase());
        eq.setItemName(req.itemName().trim());
        eq.setCategory(req.category().trim().toLowerCase());
        eq.setConditionStatus(EquipmentCondition.GOOD);
        eq.setPurchaseDate(req.purchaseDate());
        return EquipmentDto.from(equipmentRepository.save(eq));
    }

    @Transactional
    public EquipmentDto updateCondition(Long id, EquipmentCondition condition) {
        Equipment eq = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));
        eq.setConditionStatus(condition);
        return EquipmentDto.from(equipmentRepository.save(eq));
    }

    @Transactional(readOnly = true)
    public List<AllocationDto> listForBooking(Long bookingId) {
        return allocationRepository.findByBookingIdWithDetails(bookingId).stream()
                .map(AllocationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isAvailable(Long equipmentId, LocalDateTime startAt, LocalDateTime endAt) {
        return !allocationRepository.existsOverlappingAllocation(equipmentId, startAt, endAt);
    }

    @Transactional
    public AllocationDto allocate(Long bookingId, AllocateRequest req) {
        if (!req.endAt().isAfter(req.issuedAt())) {
            throw new BadRequestException("endAt must be after issuedAt");
        }
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        Equipment eq = equipmentRepository.findByIdForUpdate(req.equipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));

        if (allocationRepository.existsOverlappingAllocation(req.equipmentId(), req.issuedAt(), req.endAt())) {
            throw new ConflictException("Equipment " + eq.getAssetCode() + " is already allocated for an overlapping period");
        }

        EquipmentAllocation alloc = new EquipmentAllocation();
        alloc.setEquipment(eq);
        alloc.setBooking(booking);
        alloc.setIssuedAt(req.issuedAt());
        alloc.setReturnedAt(req.endAt());
        return AllocationDto.from(allocationRepository.save(alloc));
    }

    @Transactional
    public AllocationDto returnItem(Long allocationId, String conditionOnReturn) {
        EquipmentAllocation alloc = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));
        alloc.setReturnedAt(LocalDateTime.now());
        alloc.setConditionOnReturn(conditionOnReturn);
        return AllocationDto.from(allocationRepository.save(alloc));
    }

    record RegisterEquipmentRequest(@NotBlank String assetCode, @NotBlank String itemName, @NotBlank String category, LocalDate purchaseDate) {}
    record AllocateRequest(@NotNull Long equipmentId, @NotNull LocalDateTime issuedAt, @NotNull LocalDateTime endAt) {}
    record ReturnRequest(String conditionOnReturn) {}
    record UpdateConditionRequest(@NotNull EquipmentCondition conditionStatus) {}

    record EquipmentDto(Long equipmentId, String assetCode, String itemName, String category, EquipmentCondition conditionStatus, LocalDate purchaseDate) {
        static EquipmentDto from(Equipment e) {
            return new EquipmentDto(e.getEquipmentId(), e.getAssetCode(), e.getItemName(), e.getCategory(), e.getConditionStatus(), e.getPurchaseDate());
        }
    }

    record AllocationDto(Long allocationId, Long equipmentId, String assetCode, String itemName, Long bookingId, LocalDateTime issuedAt, LocalDateTime returnedAt, String conditionOnReturn) {
        static AllocationDto from(EquipmentAllocation a) {
            return new AllocationDto(a.getAllocationId(), a.getEquipment().getEquipmentId(), a.getEquipment().getAssetCode(), a.getEquipment().getItemName(), a.getBooking().getBookingId(), a.getIssuedAt(), a.getReturnedAt(), a.getConditionOnReturn());
        }
    }
}

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping("/equipment")
    public ResponseEntity<List<EquipmentService.EquipmentDto>> list() {
        return ResponseEntity.ok(equipmentService.listAll());
    }

    @PostMapping("/equipment")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<EquipmentService.EquipmentDto> register(@Valid @RequestBody EquipmentService.RegisterEquipmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.register(req));
    }

    @PutMapping("/equipment/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER')")
    public ResponseEntity<EquipmentService.EquipmentDto> updateCondition(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentService.UpdateConditionRequest req) {
        return ResponseEntity.ok(equipmentService.updateCondition(id, req.conditionStatus()));
    }

    @GetMapping("/equipment/{id}/availability")
    public ResponseEntity<Map<String, Boolean>> availability(
            @PathVariable Long id,
            @RequestParam LocalDateTime startAt,
            @RequestParam LocalDateTime endAt) {
        return ResponseEntity.ok(Map.of("available", equipmentService.isAvailable(id, startAt, endAt)));
    }

    @GetMapping("/bookings/{bookingId}/equipment")
    public ResponseEntity<List<EquipmentService.AllocationDto>> listForBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(equipmentService.listForBooking(bookingId));
    }

    @PostMapping("/bookings/{bookingId}/equipment")
    public ResponseEntity<EquipmentService.AllocationDto> allocate(
            @PathVariable Long bookingId,
            @Valid @RequestBody EquipmentService.AllocateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.allocate(bookingId, req));
    }

    @PostMapping("/allocations/{id}/return")
    public ResponseEntity<EquipmentService.AllocationDto> returnItem(
            @PathVariable Long id,
            @RequestBody(required = false) EquipmentService.ReturnRequest req) {
        return ResponseEntity.ok(equipmentService.returnItem(id, req != null ? req.conditionOnReturn() : "GOOD"));
    }
}
