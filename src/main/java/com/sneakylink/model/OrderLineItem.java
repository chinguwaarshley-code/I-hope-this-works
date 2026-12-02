package com.sneakylink.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_line_items")
public class OrderLineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderRecord order;

    @Column(name = "shoe_id", nullable = false)
    private Long shoeId;

    @Column(name = "shoe_name", nullable = false, length = 140)
    private String shoeName;

    @Column(name = "shoe_sku", nullable = false, length = 32)
    private String shoeSku;

    @Column(name = "selected_size", nullable = false, length = 16)
    private String selectedSize;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    public OrderLineItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public OrderRecord getOrder() { return order; }
    public void setOrder(OrderRecord order) { this.order = order; }

    public Long getShoeId() { return shoeId; }
    public void setShoeId(Long shoeId) { this.shoeId = shoeId; }

    public String getShoeName() { return shoeName; }
    public void setShoeName(String shoeName) { this.shoeName = shoeName; }

    public String getShoeSku() { return shoeSku; }
    public void setShoeSku(String shoeSku) { this.shoeSku = shoeSku; }

    public String getSelectedSize() { return selectedSize; }
    public void setSelectedSize(String selectedSize) { this.selectedSize = selectedSize; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
