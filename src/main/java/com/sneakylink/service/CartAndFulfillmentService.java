package com.sneakylink.service;

import com.sneakylink.dto.*;
import com.sneakylink.model.*;
import com.sneakylink.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CartAndFulfillmentService {

    private final CartItemRepository cartItemRepository;
    private final ShoeRepository shoeRepository;
    private final OrderRecordRepository orderRecordRepository;

    public CartAndFulfillmentService(CartItemRepository cartItemRepository,
                                     ShoeRepository shoeRepository,
                                     OrderRecordRepository orderRecordRepository) {
        this.cartItemRepository = cartItemRepository;
        this.shoeRepository = shoeRepository;
        this.orderRecordRepository = orderRecordRepository;
    }

    public List<CartItem> getCart(String sessionId) {
        return cartItemRepository.findBySessionIdOrderByIdAsc(sessionId);
    }

    @Transactional
    public List<CartItem> addOrIncrementItem(String sessionId, CartItemRequest req) {
        Shoe shoe = shoeRepository.findById(req.shoeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shoe not found"));
        if (shoe.getStockQuantity() < req.quantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds available stock (" + shoe.getStockQuantity() + ")");
        }

        Optional<CartItem> existing = cartItemRepository.findBySessionIdAndShoeIdAndSelectedSize(
                sessionId, shoe.getId(), req.selectedSize().trim());

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int nextQty = item.getQuantity() + req.quantity();
            if (nextQty > shoe.getStockQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Total cart quantity exceeds available stock (" + shoe.getStockQuantity() + ")");
            }
            item.setQuantity(nextQty);
            item.setUnitPrice(shoe.getPrice());
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setSessionId(sessionId);
            item.setShoe(shoe);
            item.setSelectedSize(req.selectedSize().trim());
            item.setQuantity(req.quantity());
            item.setUnitPrice(shoe.getPrice());
            cartItemRepository.save(item);
        }
        return getCart(sessionId);
    }

    @Transactional
    public List<CartItem> updateQuantity(String sessionId, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        if (!item.getSessionId().equals(sessionId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cart item does not belong to current session");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            if (quantity > item.getShoe().getStockQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity exceeds stock");
            }
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        return getCart(sessionId);
    }

    @Transactional
    public List<CartItem> removeItem(String sessionId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        if (!item.getSessionId().equals(sessionId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cart item does not belong to current session");
        }
        cartItemRepository.delete(item);
        return getCart(sessionId);
    }

    public List<FulfillmentOptionDto> generateDynamicFulfillmentOptions() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, MMM d");

        LocalDate expressStart = nextBusinessDay(today, 1);
        LocalDate expressEnd = nextBusinessDay(today, 2);
        LocalDate stdStart = nextBusinessDay(today, 3);
        LocalDate stdEnd = nextBusinessDay(today, 5);
        LocalDate pickupSameOrNext = today.plusDays(1);
        LocalDate pickupWindowEnd = today.plusDays(3);

        List<FulfillmentOptionDto> options = new ArrayList<>();
        options.add(new FulfillmentOptionDto(
                FulfillmentMethod.SHIPPING,
                "SHIP-EXPRESS",
                "Express Courier Delivery",
                "Est. " + fmt.format(expressStart) + " - " + fmt.format(expressEnd),
                "Tracked insured doorstep delivery",
                new BigDecimal("14.00")
        ));
        options.add(new FulfillmentOptionDto(
                FulfillmentMethod.SHIPPING,
                "SHIP-STANDARD",
                "Standard Ground Shipping",
                "Est. " + fmt.format(stdStart) + " - " + fmt.format(stdEnd),
                "Tracked ground parcel delivery",
                new BigDecimal("6.00")
        ));
        options.add(new FulfillmentOptionDto(
                FulfillmentMethod.IN_STORE_PICKUP,
                "PICKUP-FLAGSHIP-AM",
                "Flagship Vault Pickup (Morning Window)",
                fmt.format(pickupSameOrNext) + " | 09:30 - 12:30",
                "SneakyLink Flagship Vault - 402 Cobalt Ave",
                BigDecimal.ZERO
        ));
        options.add(new FulfillmentOptionDto(
                FulfillmentMethod.IN_STORE_PICKUP,
                "PICKUP-FLAGSHIP-PM",
                "Flagship Vault Pickup (Afternoon Window)",
                fmt.format(pickupWindowEnd) + " | 14:00 - 18:30",
                "SneakyLink Flagship Vault - 402 Cobalt Ave",
                BigDecimal.ZERO
        ));
        options.add(new FulfillmentOptionDto(
                FulfillmentMethod.IN_STORE_PICKUP,
                "PICKUP-NORTH-HUB",
                "Northside Drop-Zone Locker & Counter",
                fmt.format(pickupSameOrNext) + " | 11:00 - 19:00",
                "SneakyLink Northside Hub - 88 Midnight Blvd",
                BigDecimal.ZERO
        ));
        return options;
    }

    private LocalDate nextBusinessDay(LocalDate start, int businessDaysToAdd) {
        LocalDate d = start;
        int added = 0;
        while (added < businessDaysToAdd) {
            d = d.plusDays(1);
            switch (d.getDayOfWeek()) {
                case SATURDAY, SUNDAY -> { }
                default -> added++;
            }
        }
        return d;
    }

    @Transactional
    public OrderRecord checkout(String sessionId, CheckoutRequest req) {
        List<CartItem> cartItems = getCart(sessionId);
        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot complete checkout with an empty cart");
        }

        if (req.fulfillmentMethod() == FulfillmentMethod.SHIPPING) {
            if (req.shippingAddress() == null || req.shippingAddress().isBlank()
                    || req.city() == null || req.city().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Shipping address and city are required for shipping orders");
            }
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderLineItem> orderLines = new ArrayList<>();

        for (CartItem item : cartItems) {
            Shoe shoe = shoeRepository.findById(item.getShoe().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shoe unavailable"));
            if (shoe.getStockQuantity() < item.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + shoe.getName() + " (available: " + shoe.getStockQuantity() + ")");
            }
            shoe.setStockQuantity(shoe.getStockQuantity() - item.getQuantity());
            shoeRepository.save(shoe);

            BigDecimal lineTotal = shoe.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            OrderLineItem line = new OrderLineItem();
            line.setShoeId(shoe.getId());
            line.setShoeName(shoe.getName());
            line.setShoeSku(shoe.getSku());
            line.setSelectedSize(item.getSelectedSize());
            line.setQuantity(item.getQuantity());
            line.setUnitPrice(shoe.getPrice());
            orderLines.add(line);
        }

        BigDecimal fee = switch (req.fulfillmentMethod()) {
            case IN_STORE_PICKUP -> BigDecimal.ZERO;
            case SHIPPING -> req.fulfillmentSchedule().toLowerCase().contains("express") || req.fulfillmentSchedule().contains("1 -")
                    ? new BigDecimal("14.00")
                    : new BigDecimal("6.00");
        };

        String digitsOnly = req.paymentReference().replaceAll("[^0-9]", "");
        String last4 = digitsOnly.length() >= 4 ? digitsOnly.substring(digitsOnly.length() - 4) : "8842";

        OrderRecord order = new OrderRecord();
        order.setOrderNumber("SL-ORD-" + (100000 + new Random().nextInt(899999)));
        order.setSessionId(sessionId);
        order.setCustomerName(req.customerName().trim());
        order.setCustomerEmail(req.customerEmail().trim());
        order.setShippingAddress(req.shippingAddress() != null ? req.shippingAddress().trim() : "");
        order.setCity(req.city() != null ? req.city().trim() : "");
        order.setPostalCode(req.postalCode() != null ? req.postalCode().trim() : "");
        order.setFulfillmentMethod(req.fulfillmentMethod());
        order.setPickupStore(req.pickupStore() != null ? req.pickupStore().trim() : "");
        order.setFulfillmentSchedule(req.fulfillmentSchedule().trim());
        order.setPaymentMethod(req.paymentMethod().trim());
        order.setPaymentMasked(req.paymentMethod().trim() + " **** " + last4);
        order.setSubtotal(subtotal);
        order.setFulfillmentFee(fee);
        order.setTotal(subtotal.add(fee));
        order.setStatus("CONFIRMED");

        for (OrderLineItem line : orderLines) {
            line.setOrder(order);
            order.getItems().add(line);
        }

        OrderRecord saved = orderRecordRepository.save(order);
        cartItemRepository.deleteBySessionId(sessionId);
        return saved;
    }

    public List<OrderRecord> getOrdersForSession(String sessionId) {
        return orderRecordRepository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<OrderRecord> getAllOrders() {
        return orderRecordRepository.findAllByOrderByCreatedAtDesc();
    }
}
