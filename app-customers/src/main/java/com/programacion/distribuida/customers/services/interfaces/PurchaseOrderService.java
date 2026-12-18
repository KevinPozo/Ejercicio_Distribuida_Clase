package com.programacion.distribuida.customers.services.interfaces;

import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderService {
    List<PurchaseOrderDto> findAll();

    Optional<PurchaseOrderDto> findById(Long id);

    List<PurchaseOrderDto> findByCustomer(Long customerId);

    PurchaseOrderDto create(PurchaseOrderDto dto);
}
