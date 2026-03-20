package com.idm.customerpolicy.service;

import com.idm.customerpolicy.entity.CustomerEntity;
import com.idm.customerpolicy.exception.NotFoundException;
import com.idm.customerpolicy.repository.CustomerRepository;
import com.idm.customerpolicy.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.CustomerRequest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repository;

    @InjectMocks
    private CustomerServiceImpl service;

    @Test
    void shouldCreateCustomerSuccessfully() {
        CustomerRequest request = new CustomerRequest()
                .name("Julio")
                .document("123")
                .email("julio@mail.com");

        CustomerEntity saved = new CustomerEntity(1L, "Julio", "123", "julio@mail.com");

        when(repository.save(org.mockito.ArgumentMatchers.any()))
                .thenReturn(Mono.just(saved));

        StepVerifier.create(service.create(request))
                .expectNextMatches(response ->
                        response.getId().equals(1L) &&
                                response.getName().equals("Julio")
                )
                .verifyComplete();
    }

    @Test
    void shouldReturnCustomerById() {
        CustomerEntity entity = new CustomerEntity(1L, "Julio", "123", "julio@mail.com");

        when(repository.findById(1L))
                .thenReturn(Mono.just(entity));

        StepVerifier.create(service.getById(1L))
                .expectNextMatches(response ->
                        response.getId().equals(1L)
                )
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenCustomerDoesNotExist() {
        when(repository.findById(1L))
                .thenReturn(Mono.empty());

        StepVerifier.create(service.getById(1L))
                .expectErrorMatches(error ->
                        error instanceof NotFoundException &&
                                error.getMessage().equals("Customer not found")
                )
                .verify();
    }
}