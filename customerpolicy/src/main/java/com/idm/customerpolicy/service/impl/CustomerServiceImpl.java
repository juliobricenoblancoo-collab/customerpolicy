package com.idm.customerpolicy.service.impl;

import com.idm.customerpolicy.entity.CustomerEntity;
import com.idm.customerpolicy.exception.NotFoundException;
import com.idm.customerpolicy.repository.CustomerRepository;
import com.idm.customerpolicy.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.openapitools.model.CustomerRequest;
import org.openapitools.model.CustomerResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;

    public CustomerServiceImpl(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<CustomerResponse> create(CustomerRequest request) {
        CustomerEntity entity = new CustomerEntity(
                null,
                request.getName(),
                request.getDocument(),
                request.getEmail()
        );

        return repository.save(entity)
                .map(this::toResponse);
    }

    @Override
    public Mono<CustomerResponse> getById(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Customer not found")))
                .map(this::toResponse);
    }

    private CustomerResponse toResponse(CustomerEntity entity) {
        return new CustomerResponse()
                .id(entity.id())
                .name(entity.name())
                .document(entity.document())
                .email(entity.email());
    }
}