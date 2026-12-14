package com.programacion.distribuida.customers.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "lineitem")
@Getter
@Setter
@ToString
public class LineItem {

    @EmbeddedId
    private LineItemId id;

    @ManyToOne
    @MapsId("orderId")
    @JoinColumn(name = "order_id")
    @ToString.Exclude
    private PurchaseOrder order;

    @Column(name = "book_isbn")
    private String bookIsbn;

    private Integer quantity;
}
