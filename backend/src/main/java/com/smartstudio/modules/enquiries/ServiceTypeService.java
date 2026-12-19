package com.smartstudio.modules.enquiries;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.modules.enquiries.dto.ServiceTypeDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceTypeService {

    private final ServiceTypeRepository repository;

    public ServiceTypeService(ServiceTypeRepository repository) {
        this.repository = repository;
    }

    public List<ServiceTypeDto> listActive() {
        return repository.findByActiveFlagTrue().stream().map(ServiceTypeDto::from).toList();
    }

    @Transactional
    public ServiceTypeDto create(ServiceTypeDto dto) {
        ServiceType st = new ServiceType();
        st.setTitle(dto.title().trim());
        st.setDescription(dto.description());
        st.setDefaultDuration(dto.defaultDuration());
        st.setActiveFlag(true);
        return ServiceTypeDto.from(repository.save(st));
    }

    @Transactional
    public ServiceTypeDto update(Long id, ServiceTypeDto dto) {
        ServiceType st = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service type not found"));
        st.setTitle(dto.title().trim());
        st.setDescription(dto.description());
        st.setDefaultDuration(dto.defaultDuration());
        st.setActiveFlag(dto.activeFlag());
        return ServiceTypeDto.from(repository.save(st));
    }
}
