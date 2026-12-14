package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.clients.BookRestClient;
import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.db.LineItem;
import com.programacion.distribuida.customers.db.LineItemId;
import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.BookDto;
import com.programacion.distribuida.customers.dtos.LineItemDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final CustomerRepository customerRepository;
    private final BookRestClient bookRestClient;

    @Inject
    public PurchaseOrderServiceImpl(
            PurchaseOrderRepository purchaseOrderRepository,
            CustomerRepository customerRepository,
            @RestClient BookRestClient bookRestClient
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.customerRepository = customerRepository;
        this.bookRestClient = bookRestClient;
    }

    @Override
    public List<PurchaseOrderDto> findAll() {
        return purchaseOrderRepository.streamAll()
                .map(this::toDto)
                .toList();
    }

    @Override
    public Optional<PurchaseOrderDto> findById(Long id) {
        return purchaseOrderRepository.findByIdOptional(id)
                .map(this::toDto);
    }

    @Override
    public List<PurchaseOrderDto> findByCustomer(Long customerId) {
        return purchaseOrderRepository.findByCustomer(customerId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public PurchaseOrderDto create(PurchaseOrderDto dto) {
        Customer customer = customerRepository.findByIdOptional(dto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found: " + dto.getCustomerId()));

        PurchaseOrder order = new PurchaseOrder();
        order.setCustomer(customer);
        order.setPlacedOn(dto.getPlacedOn() != null ? dto.getPlacedOn() : LocalDateTime.now());
        order.setDeliveredOn(dto.getDeliveredOn());
        order.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        order.setTotal(dto.getTotal() != null ? dto.getTotal() : 0);
        order.setLineItems(new ArrayList<>());

        purchaseOrderRepository.persist(order);

        if (dto.getLineItems() != null) {
            int idx = 0;
            for (LineItemDto itemDto : dto.getLineItems()) {
                LineItem item = new LineItem();
                LineItemId itemId = new LineItemId();
                itemId.setOrderId(order.getId());
                itemId.setIdx(itemDto.getIdx() != null ? itemDto.getIdx() : idx);
                item.setId(itemId);
                item.setOrder(order);
                item.setBookIsbn(itemDto.getBookIsbn());
                item.setQuantity(itemDto.getQuantity());
                order.getLineItems().add(item);
                idx++;
            }
        }

        return toDto(order);
    }

    private PurchaseOrderDto toDto(PurchaseOrder order) {
        List<LineItemDto> items = order.getLineItems() == null
                ? List.of()
                : order.getLineItems().stream().map(this::toLineItemDto).toList();

        return PurchaseOrderDto.builder()
                .id(order.getId())
                .placedOn(order.getPlacedOn())
                .deliveredOn(order.getDeliveredOn())
                .status(order.getStatus())
                .total(order.getTotal())
                .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
                .lineItems(items)
                .build();
    }

    private LineItemDto toLineItemDto(LineItem item) {
        BookDto book = null;
        if (item.getBookIsbn() != null) {
            book = bookRestClient.findByIsbn(item.getBookIsbn());
        }
        return LineItemDto.builder()
                .idx(item.getId() != null ? item.getId().getIdx() : null)
                .bookIsbn(item.getBookIsbn())
                .quantity(item.getQuantity())
                .book(book)
                .build();
    }
}
