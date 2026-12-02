package com.sneakylink.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "orders")
public class OrderRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 32)
    private String orderNumber;

    @Column(name = "session_id", nullable = false, length = 120)
    private String sessionId;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 160)
    private String customerEmail;

    @Column(name = "shipping_address", length = 240)
    private String shippingAddress;

    @Column(length = 100)
    private String city;

    @Column(name = "postal_code", length = 30)
    private String postalCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_method", nullable = false, length = 32)
    private FulfillmentMethod fulfillmentMethod;

    @Column(name = "pickup_store", length = 120)
    private String pickupStore;

    @Column(name = "fulfillment_schedule", nullable = false, length = 160)
    private String fulfillmentSchedule;

    @Column(name = "payment_method", nullable = false, length = 60)
    private String paymentMethod;

    @Column(name = "payment_masked", nullable = false, length = 40)
    private String paymentMasked;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "fulfillment_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal fulfillmentFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, length = 40)
    private String status = "CONFIRMED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLineItem> items = new ArrayList<>();

    public OrderRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public FulfillmentMethod getFulfillmentMethod() { return fulfillmentMethod; }
    public void setFulfillmentMethod(FulfillmentMethod fulfillmentMethod) { this.fulfillmentMethod = fulfillmentMethod; }

    public String getPickupStore() { return pickupStore; }
    public void setPickupStore(String pickupStore) { this.pickupStore = pickupStore; }

    public String getFulfillmentSchedule() { return fulfillmentSchedule; }
    public void setFulfillmentSchedule(String fulfillmentSchedule) { this.fulfillmentSchedule = fulfillmentSchedule; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentMasked() { return paymentMasked; }
    public void setPaymentMasked(String paymentMasked) { this.paymentMasked = paymentMasked; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getFulfillmentFee() { return fulfillmentFee; }
    public void setFulfillmentFee(BigDecimal fulfillmentFee) { this.fulfillmentFee = fulfillmentFee; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<OrderLineItem> getItems() { return items; }
    public void setItems(List<OrderLineItem> items) { this.items = items; }
}
