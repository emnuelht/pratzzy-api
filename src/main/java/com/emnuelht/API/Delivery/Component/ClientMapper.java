package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Models.Client.*;
import com.emnuelht.API.Delivery.Models.Client.Addresses.Addresses;
import com.emnuelht.API.Delivery.Models.Client.Cart.CartItem;
import com.emnuelht.API.Delivery.Models.Client.Order.Order;
import com.emnuelht.API.Delivery.Models.Client.Order.OrderItem;
import com.emnuelht.API.Delivery.Repository.AuditLogRepository;
import com.emnuelht.API.Delivery.Repository.OrderItemRepository;
import com.emnuelht.API.Delivery.Request.Client.EditClientRequest;
import com.emnuelht.API.Delivery.Request.Client.InUpAddressRequest;
import com.emnuelht.API.Delivery.Request.Client.RegisterValidateRequest;
import com.emnuelht.API.Delivery.Services.DecryptionService;
import com.emnuelht.API.Delivery.Services.EncryptionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class ClientMapper {
    // Service
    private final EncryptionService encryptionService;
    private final DecryptionService decryptionService;
    // Encoder
    private final PasswordEncoder passwordEncoder;
    // Util
    private final SHA256Util sha256Util;
    // Repository
    private final OrderItemRepository orderItemRepository;
    private final AuditLogRepository auditLogRepository;

    public ClientMapper(
            EncryptionService encryptionService,
            PasswordEncoder passwordEncoder,
            SHA256Util sha256Util,
            DecryptionService decryptionService,
            OrderItemRepository orderItemRepository,
            AuditLogRepository auditLogRepository
    ) {
        this.encryptionService = encryptionService;
        this.passwordEncoder = passwordEncoder;
        this.sha256Util = sha256Util;
        this.decryptionService = decryptionService;
        this.orderItemRepository = orderItemRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public ClientEntity toEntity(RegisterValidateRequest request) throws Exception {
        ClientEntity client = new ClientEntity();
        client.setName(request.getName());
        client.setEmail(encryptionService.encryptEmail(request.getEmail()));
        client.setEmailHash(sha256Util.generateHash(request.getEmail()));
        client.setPassword(passwordEncoder.encode(request.getPassword()));
        client.setPhone(encryptionService.encryptPhone(request.getPhone()));
        client.setCpf(encryptionService.encryptCPF(request.getCpf()));
        client.setCpfHash(sha256Util.generateHash(request.getCpf()));
        return client;
    }

    public Client toDTO(ClientEntity client) throws Exception {
        Client dto = new Client();
        dto.setId(encryptionService.encryptId(client.getId()));
        dto.setName(client.getName());
        dto.setEmail(decryptionService.decryptEmail(client.getEmail()));
        dto.setPhone(decryptionService.decryptPhone(client.getPhone()));
        dto.setCpf(decryptionService.decryptCPF(client.getCpf()));
        dto.setBlocked(client.getBlocked());
        dto.setEmailVerified(client.isEmailVerified());
        return dto;
    }

    public ClientEntity redefinitionPassword(String newPassword, ClientEntity client) {
        client.setPassword(passwordEncoder.encode(newPassword));
        return client;
    }

    public ClientEntity editRequestToEntity(EditClientRequest request, ClientEntity entity) throws Exception {
        entity.setName(request.getName());
        entity.setEmail(encryptionService.encryptEmail(request.getEmail()));
        entity.setEmailHash(sha256Util.generateHash(request.getEmail()));
        entity.setPhone(encryptionService.encryptPhone(request.getPhone()));
        entity.setCpf(encryptionService.encryptCPF(request.getCpf()));
        entity.setCpfHash(sha256Util.generateHash(request.getCpf()));
        return entity;
    }

    public AddressesEntity inUpAddress(InUpAddressRequest request, AddressesEntity entity, String id) {
        entity.setOwnerId(id);
        entity.setStreet(request.getStreet());
        entity.setNumber(request.getNumber());
        entity.setComplement(request.getComplement());
        entity.setNeighborhood(request.getNeighborhood());
        entity.setCity(request.getCity());
        entity.setState(request.getState());
        entity.setZipCode(request.getZipCode());
        entity.setLabel(request.getLabel());
        entity.setIsDefault(request.getIsDefault());
        return entity;
    }

    public Addresses entityToAddress(AddressesEntity entity) throws Exception {
        Addresses addresses = new Addresses();
        addresses.setId(encryptionService.encryptId(entity.getId()));
        addresses.setStreet(entity.getStreet());
        addresses.setNumber(entity.getNumber());
        addresses.setComplement(entity.getComplement());
        addresses.setNeighborhood(entity.getNeighborhood());
        addresses.setCity(entity.getCity());
        addresses.setState(entity.getState());
        addresses.setZipCode(entity.getZipCode());
        addresses.setLabel(entity.getLabel());
        addresses.setDefault(entity.getIsDefault());
        return addresses;
    }

    public CartEntity addProductCart(ProductEntity product, ClientEntity client) {
        BigDecimal priceAtTime = product.getAmount();

        if (
                product.getAmountDiscount() != null
                        && product.getAmountDiscount().compareTo(product.getAmount()) < 0
                        && product.getAmountDiscount().compareTo(BigDecimal.ZERO) > 0
        ) {
            priceAtTime = product.getAmountDiscount();
        }

        CartEntity cart = new CartEntity();
        cart.setName(product.getName());
        cart.setQuantity(1);
        cart.setDescription(product.getDescription());
        cart.setPriceAtTime(priceAtTime);
        cart.setTimePrepare(product.getTimePrepare());
        cart.setClient(client);
        cart.setProduct(product);
        return cart;
    }

    public CartItem entityCartToCartItem(CartEntity cart) {
        CartItem item = new CartItem();
        item.setId(cart.getId());
        item.setClientId(cart.getClient().getId());
        item.setProductId(cart.getProduct().getId());
        item.setUrlOrder(cart.getProduct().getUrlOrder());
        item.setName(cart.getName());
        item.setQuantity(cart.getQuantity());
        item.setSubTotal(cart.getSubtotal());
        item.setDescription(cart.getDescription());
        item.setPriceAtTime(cart.getPriceAtTime());
        item.setTimePrepare(cart.getTimePrepare());
        return item;
    }

    public Order entityOrderToOrder(OrderEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
        order.setTransactionId(entity.getTransactionId());
        order.setCreatedAt(entity.getCreatedAt());
        order.setStatus(entity.getStatus());
        order.setPaymentMethod(entity.getPaymentMethod());
        order.setPaymentStatus(entity.getPaymentStatus());
        order.setFreeDeliveryThreshold(entity.getFreeDeliveryThreshold());
        order.setChangeAmount(entity.getChangeAmount());
        order.setSubtotal(entity.getSubtotal());
        order.setDeliveryFee(entity.getDeliveryFee());
        order.setTotal(entity.getTotal());
        order.setDeliveryAddress(entity.getDeliveryAddress());

        Optional<AuditLogEntity> auditLogEntity = auditLogRepository.findIdOrderInDetails(order.getId());
        if (auditLogEntity.isPresent()) {
            AuditLogEntity auditLog = auditLogEntity.get();
            order.setMessage(auditLog.getDescription());
            order.setFrom(auditLog.getDetails().contains("CANCELLED") ? "STORE" : "CLIENT");
        }

        List<OrderItemEntity> orderItemEntityList = this.orderItemRepository.findOrdersByOrderId(entity.getId());
        List<OrderItem> orderItems = orderItemEntityList.stream().map(this::entityOrderItemToOrderItem).toList();
        order.setItems(orderItems);

        return order;
    }

    public OrderItem entityOrderItemToOrderItem(OrderItemEntity orderItemEntity) {
        OrderItem orderItem = new OrderItem();
        orderItem.setName(orderItemEntity.getName());
        orderItem.setQuantity(orderItemEntity.getQuantity());
        orderItem.setPriceAtTime(orderItemEntity.getPriceAtTime());
        orderItem.setTimePrepare(orderItemEntity.getTimePrepare());
        orderItem.setDescription(orderItemEntity.getDescription());
        return orderItem;
    }
}
