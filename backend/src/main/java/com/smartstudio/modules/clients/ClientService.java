package com.smartstudio.modules.clients;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.clients.dto.ClientProfileResponse;
import com.smartstudio.modules.clients.dto.UpdateClientProfileRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public ClientProfileResponse getByAccountId(Long accountId) {
        Client client = clientRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));
        return ClientProfileResponse.from(client);
    }

    @Transactional
    public ClientProfileResponse updateByAccountId(Long accountId, UpdateClientProfileRequest req) {
        Client client = clientRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));
        applyUpdates(client, req, false);
        return ClientProfileResponse.from(clientRepository.save(client));
    }

    @Transactional(readOnly = true)
    public List<ClientProfileResponse> search(String query) {
        return clientRepository.searchClients(query).stream()
                .map(ClientProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientProfileResponse getById(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        return ClientProfileResponse.from(client);
    }

    @Transactional
    public ClientProfileResponse updateById(Long clientId, UpdateClientProfileRequest req) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        applyUpdates(client, req, true);
        return ClientProfileResponse.from(clientRepository.save(client));
    }

    private void applyUpdates(Client client, UpdateClientProfileRequest req, boolean allowNotes) {
        if (req.fullName() != null && !req.fullName().isBlank()) {
            client.getAccount().setFullName(req.fullName().trim());
        }
        if (req.phone() != null) {
            client.getAccount().setPhone(req.phone().trim());
        }
        if (req.address() != null) {
            client.setAddress(req.address().trim());
        }
        if (req.preferredContact() != null) {
            client.setPreferredContact(req.preferredContact().trim());
        }
        if (allowNotes && req.notes() != null) {
            client.setNotes(req.notes());
        }
    }
}
