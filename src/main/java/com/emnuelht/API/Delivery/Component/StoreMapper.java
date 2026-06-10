package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Models.Client.Order.Order;
import com.emnuelht.API.Delivery.Models.Client.Order.OrderItem;
import com.emnuelht.API.Delivery.Models.Store.Categories.Categories;
import com.emnuelht.API.Delivery.Models.Store.Store;
import com.emnuelht.API.Delivery.Repository.AuditLogRepository;
import com.emnuelht.API.Delivery.Repository.OrderItemRepository;
import com.emnuelht.API.Delivery.Request.Store.Products.AddProductRequest;
import com.emnuelht.API.Delivery.Models.Store.Products.Product;
import com.emnuelht.API.Delivery.Request.Store.Products.EditProductRequest;
import com.emnuelht.API.Delivery.Request.Store.SettingsDeliveryRequest;
import com.emnuelht.API.Delivery.Request.Store.SettingsRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class StoreMapper {
    // Mapper
    private final ObjectMapper objectMapper;
    // Repository
    private final OrderItemRepository orderItemRepository;
    private final AuditLogRepository auditLogRepository;

    public StoreMapper(
            ObjectMapper objectMapper,
            OrderItemRepository orderItemRepository,
            AuditLogRepository auditLogRepository
    ) {
        this.objectMapper = objectMapper;
        this.orderItemRepository = orderItemRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public StoreEntity mapperEntityToSettings(StoreEntity entity, SettingsRequest request, UserEntity user) {
        entity.setDomain(request.getDomain());
        entity.setName(request.getName());
        try {
            String messageJson = request.getMessage() != null
                    ? objectMapper.writeValueAsString(request.getMessage())
                    : "{}";
            entity.setMessage(messageJson);
        } catch (Exception e) {
            entity.setMessage("{}");
        }
        entity.setEmail(request.getEmail());
        entity.setWhatsapp(request.getWhatsapp());
        entity.setInstagram(request.getInstagram());
        entity.setAddress(request.getAddress());
        entity.setComplement(request.getComplement());
        entity.setHoursOperation(request.getHoursOperation());
        if (request.getUrlLogo() != null) entity.setUrlLogo(request.getUrlLogo());
        if (request.getUrlBanner() != null) entity.setUrlBanner(request.getUrlBanner());
        entity.setColorPrimary(request.getColorPrimary());
        entity.setColorSecondary(request.getColorSecondary());
        entity.setActive(request.getActive());
        entity.setUser(user);
        return entity;
    }

    public StoreEntity mapperEntityToSettingsDelivery(StoreEntity entity, SettingsDeliveryRequest request) {
        entity.setDeliveryFee(request.getDeliveryFee());
        entity.setFreeDeliveryThreshold(request.getFreeDeliveryThreshold());
        entity.setDeliveryTimeMin(request.getDeliveryTimeMin());
        entity.setDeliveryTimeMax(request.getDeliveryTimeMax());
        return entity;
    }

    public Categories mapperEntityCategories(CategoriesEntity entity) {
        Categories categories = new Categories();
        categories.setId(entity.getId());
        categories.setCategories(entity.getCategories());
        return categories;
    }

    public ProductEntity mapperEntityAddProduct(AddProductRequest request, StoreEntity storeEntity) {
        ProductEntity entity = new ProductEntity();
        if (request.getUrlOrder() != null) entity.setUrlOrder(request.getUrlOrder());
        entity.setName(request.getName());
        entity.setCategory(request.getCategory());
        entity.setDescription(request.getDescription());
        entity.setAmount(request.getAmount());
        entity.setTimePrepare(request.getTimePrepare());
        entity.setActive(request.getActive());
        entity.setStore(storeEntity);
        return entity;
    }

    public Product mapperEntityGetProduct(ProductEntity entity) {
        Product product = new Product();
        product.setId(entity.getId());
        product.setUrlOrder(entity.getUrlOrder());
        product.setName(entity.getName());
        product.setCategory(entity.getCategory());
        product.setDescription(entity.getDescription());
        product.setAmount(entity.getAmount());
        product.setAmountDiscount(entity.getAmountDiscount());
        product.setTimePrepare(entity.getTimePrepare());
        product.setActive(entity.getActive());
        return product;
    }

    public ProductEntity mapperEntityEditProduct(EditProductRequest request, ProductEntity entity) {
        if (request.getUrlOrder() != null) entity.setUrlOrder(request.getUrlOrder());
        entity.setName(request.getName());
        entity.setCategory(request.getCategory());
        entity.setDescription(request.getDescription());
        entity.setAmount(request.getAmount());
        if (request.getAmountDiscount() != null) entity.setAmountDiscount(request.getAmountDiscount());
        entity.setTimePrepare(request.getTimePrepare());
        entity.setActive(request.getActive());
        return entity;
    }

    public Store mapperEntityToStore(StoreEntity entity) {
        Store store = new Store();
        store.setId(entity.getId());
        store.setDomain(entity.getDomain());
        store.setName(entity.getName());
        store.setMessage(entity.getMessage());
        store.setEmail(entity.getEmail());
        store.setWhatsapp(entity.getWhatsapp());
        store.setInstagram(entity.getInstagram());
        store.setAddress(entity.getAddress());
        store.setComplement(entity.getComplement());
        store.setHoursOperation(entity.getHoursOperation());
        store.setUrlLogo(entity.getUrlLogo());
        store.setUrlBanner(entity.getUrlBanner());
        store.setColorPrimary(entity.getColorPrimary());
        store.setColorSecondary(entity.getColorSecondary());
        store.setActive(entity.getActive());
        store.setDeliveryFee(entity.getDeliveryFee());
        store.setFreeDeliveryThreshold(entity.getFreeDeliveryThreshold());
        store.setDeliveryTimeMin(entity.getDeliveryTimeMin());
        store.setDeliveryTimeMax(entity.getDeliveryTimeMax());
        return store;
    }

    public Order entityOrderToOrder(OrderEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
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
        order.setTransactionId(entity.getTransactionId());

        Optional<AuditLogEntity> auditLogEntity = auditLogRepository.findIdOrderInDetails(order.getId());

        if (auditLogEntity.isPresent()) {
            AuditLogEntity auditLog = auditLogEntity.get();
            order.setMessage(auditLog.getDescription());
            order.setFrom(auditLog.getDetails().contains("CANCELLED") ? "STORE" : "CLIENT");
        }

        List<OrderItemEntity> orderItemEntityList = orderItemRepository.findOrdersByOrderId(entity.getId());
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
