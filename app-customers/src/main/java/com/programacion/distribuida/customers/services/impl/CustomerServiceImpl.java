package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PurchaseOrderService purchaseOrderService;

    @Inject
    public CustomerServiceImpl(CustomerRepository customerRepository, PurchaseOrderService purchaseOrderService) {
        this.customerRepository = customerRepository;
        this.purchaseOrderService = purchaseOrderService;
    }

    @Override
    public List<CustomerDto> findAll() {
        return customerRepository.streamAll()
                .map(this::toDtoWithoutOrders)
                .toList();
    }

    @Override
    public Optional<CustomerDto> findById(Long id) {
        return customerRepository.findByIdOptional(id)
                .map(customer -> CustomerDto.builder()
                        .id(customer.getId())
                        .name(customer.getName())
                        .email(customer.getEmail())
                        .orders(purchaseOrderService.findByCustomer(customer.getId()))
                        .build());
    }

    @Override
    public CustomerDto create(CustomerDto dto) {
        Customer customer = new Customer();
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customerRepository.persist(customer);
        return toDtoWithoutOrders(customer);
    }

    @Override
    public Optional<CustomerDto> update(Long id, CustomerDto dto) {
        return customerRepository.findByIdOptional(id)
                .map(customer -> {
                    customer.setName(dto.getName());
                    customer.setEmail(dto.getEmail());
                    return toDtoWithoutOrders(customer);
                });
    }

    @Override
    public boolean delete(Long id) {
        return customerRepository.deleteById(id);
    }

    private CustomerDto toDtoWithoutOrders(Customer customer) {
        return CustomerDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .build();
    }
}
