package com.smartstudio.modules.staff;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ConflictException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.staff.dto.AssignCrewRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CrewService {

    private final BookingCrewRepository crewRepository;
    private final BookingRepository bookingRepository;
    private final StaffProfileRepository staffRepository;

    public CrewService(
            BookingCrewRepository crewRepository,
            BookingRepository bookingRepository,
            StaffProfileRepository staffRepository) {
        this.crewRepository = crewRepository;
        this.bookingRepository = bookingRepository;
        this.staffRepository = staffRepository;
    }

    @Transactional(readOnly = true)
    public List<AssignCrewRequest.CrewResponse> listForBooking(Long bookingId) {
        return crewRepository.findByBookingIdWithStaff(bookingId).stream()
                .map(AssignCrewRequest.CrewResponse::from)
                .toList();
    }

    @Transactional
    public AssignCrewRequest.CrewResponse assign(Long bookingId, AssignCrewRequest req) {
        if (!req.endAt().isAfter(req.startAt())) {
            throw new BadRequestException("endAt must be after startAt");
        }
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        StaffProfile staff = staffRepository.findById(req.staffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));

        if (crewRepository.existsOverlappingAssignment(req.staffId(), req.startAt(), req.endAt())) {
            throw new ConflictException("Staff member already has an overlapping booking assignment");
        }

        BookingCrew crew = new BookingCrew();
        crew.setBooking(booking);
        crew.setStaff(staff);
        crew.setCrewRole(req.crewRole().trim());
        crew.setStartAt(req.startAt());
        crew.setEndAt(req.endAt());
        crew.setDeadlineAt(req.deadlineAt());

        return AssignCrewRequest.CrewResponse.from(crewRepository.save(crew));
    }

    @Transactional
    public void remove(Long crewId) {
        if (!crewRepository.existsById(crewId)) {
            throw new ResourceNotFoundException("Crew assignment not found");
        }
        crewRepository.deleteById(crewId);
    }
}
