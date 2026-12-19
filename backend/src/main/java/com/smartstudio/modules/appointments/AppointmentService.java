package com.smartstudio.modules.appointments;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.appointments.dto.AppointmentResponse;
import com.smartstudio.modules.appointments.dto.CreateAppointmentRequest;
import com.smartstudio.modules.appointments.dto.SuggestAppointmentRequest;
import com.smartstudio.modules.enquiries.Enquiry;
import com.smartstudio.modules.enquiries.EnquiryRepository;
import com.smartstudio.modules.enquiries.EnquiryStatus;
import com.smartstudio.modules.staff.StaffProfileRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final EnquiryRepository enquiryRepository;
    private final StaffProfileRepository staffProfileRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            EnquiryRepository enquiryRepository,
            StaffProfileRepository staffProfileRepository) {
        this.appointmentRepository = appointmentRepository;
        this.enquiryRepository = enquiryRepository;
        this.staffProfileRepository = staffProfileRepository;
    }

    @Transactional
    public AppointmentResponse request(CreateAppointmentRequest req, AccountPrincipal principal) {
        if (!req.endAt().isAfter(req.startAt())) {
            throw new BadRequestException("endAt must be after startAt");
        }
        Enquiry enquiry = enquiryRepository.findById(req.enquiryId())
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found"));
        if (!enquiry.getClient().getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Cannot request appointment for another client's enquiry");
        }

        enquiry.setStatus(EnquiryStatus.CONSULTATION);
        enquiryRepository.save(enquiry);

        Appointment appt = new Appointment();
        appt.setEnquiry(enquiry);
        appt.setStartAt(req.startAt());
        appt.setEndAt(req.endAt());
        appt.setStatus(AppointmentStatus.REQUESTED);

        return AppointmentResponse.from(appointmentRepository.save(appt));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> list(AccountPrincipal principal) {
        if (principal.getRole() == Role.CLIENT) {
            return appointmentRepository.findByClientAccountId(principal.getAccountId()).stream()
                    .map(AppointmentResponse::from)
                    .toList();
        }
        return appointmentRepository.findAllWithEnquiry().stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional
    public AppointmentResponse approve(Long id, AccountPrincipal staffPrincipal) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        staffProfileRepository.findByAccountAccountId(staffPrincipal.getAccountId())
                .ifPresent(appt::setStaff);
        appt.setStatus(AppointmentStatus.APPROVED);
        return AppointmentResponse.from(appointmentRepository.save(appt));
    }

    @Transactional
    public AppointmentResponse reject(Long id, AccountPrincipal staffPrincipal) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        staffProfileRepository.findByAccountAccountId(staffPrincipal.getAccountId())
                .ifPresent(appt::setStaff);
        appt.setStatus(AppointmentStatus.REJECTED);
        return AppointmentResponse.from(appointmentRepository.save(appt));
    }

    @Transactional
    public AppointmentResponse suggest(Long id, SuggestAppointmentRequest req, AccountPrincipal staffPrincipal) {
        if (!req.endAt().isAfter(req.startAt())) {
            throw new BadRequestException("endAt must be after startAt");
        }
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        staffProfileRepository.findByAccountAccountId(staffPrincipal.getAccountId())
                .ifPresent(appt::setStaff);
        appt.setStartAt(req.startAt());
        appt.setEndAt(req.endAt());
        appt.setStatus(AppointmentStatus.RESCHEDULE_SUGGESTED);
        return AppointmentResponse.from(appointmentRepository.save(appt));
    }
}
