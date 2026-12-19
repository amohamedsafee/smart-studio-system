package com.smartstudio.modules.enquiries;

import com.smartstudio.core.exception.BadRequestException;
import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.core.util.ReferenceCodeGenerator;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.clients.Client;
import com.smartstudio.modules.clients.ClientRepository;
import com.smartstudio.modules.enquiries.dto.CreateEnquiryRequest;
import com.smartstudio.modules.enquiries.dto.EnquiryResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final ClientRepository clientRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            ClientRepository clientRepository,
            ServiceTypeRepository serviceTypeRepository) {
        this.enquiryRepository = enquiryRepository;
        this.clientRepository = clientRepository;
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @Transactional
    public EnquiryResponse create(CreateEnquiryRequest req, AccountPrincipal principal) {
        Client client;
        if (principal.getRole() == Role.CLIENT) {
            client = clientRepository.findByAccountAccountId(principal.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));
        } else {
            if (req.clientId() == null) {
                throw new BadRequestException("clientId is required when staff submits an enquiry");
            }
            client = clientRepository.findById(req.clientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        }

        ServiceType serviceType = serviceTypeRepository.findById(req.serviceTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Service type not found"));

        String refCode;
        do {
            refCode = ReferenceCodeGenerator.generate("ENQ");
        } while (enquiryRepository.existsByReferenceCode(refCode));

        Enquiry enquiry = new Enquiry();
        enquiry.setReferenceCode(refCode);
        enquiry.setClient(client);
        enquiry.setServiceType(serviceType);
        enquiry.setEventDate(req.eventDate());
        enquiry.setVenue(req.venue().trim());
        enquiry.setDetails(req.details());
        enquiry.setSource(req.source() != null ? req.source() : "Portal");
        enquiry.setStatus(EnquiryStatus.NEW);

        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }

    @Transactional(readOnly = true)
    public List<EnquiryResponse> list(AccountPrincipal principal, EnquiryStatus status) {
        if (principal.getRole() == Role.CLIENT) {
            Client client = clientRepository.findByAccountAccountId(principal.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));
            return enquiryRepository.findByClientIdWithDetails(client.getClientId()).stream()
                    .map(EnquiryResponse::from)
                    .toList();
        }
        return enquiryRepository.findAllWithDetails(status).stream()
                .map(EnquiryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnquiryResponse getById(Long id, AccountPrincipal principal) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found"));
        if (principal.getRole() == Role.CLIENT
                && !enquiry.getClient().getAccount().getAccountId().equals(principal.getAccountId())) {
            throw new AccessDeniedException("Cannot view another client's enquiry");
        }
        return EnquiryResponse.from(enquiry);
    }

    @Transactional
    public EnquiryResponse updateStatus(Long id, EnquiryStatus status) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found"));
        enquiry.setStatus(status);
        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }
}
