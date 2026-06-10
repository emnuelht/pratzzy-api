package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Models.Cart;
import com.emnuelht.API.Delivery.Request.CartRequest;
import com.emnuelht.API.Delivery.Services.EncryptionService;
import org.springframework.stereotype.Component;

@Component
public class CartMapper {
    private final EncryptionService encryptionService;

    public CartMapper(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
    }

    public CartEntity toEntity(CartEntity entity, CartRequest request, ClientEntity client, ProductEntity product) {
        entity.setClient(client);
        entity.setProduct(product);
        entity.setQuantity(request.getQuantity());
        entity.setPriceAtTime(request.getPriceAtTime());
        return entity;
    }

    public CartEntity toEntityUpdateQuantity(CartEntity entity, Integer value) {
        entity.setQuantity(value);
        return entity;
    }

    public Cart toDTO(CartEntity cart) throws Exception {
        Cart cartDTO = new Cart();
        String id = encryptionService.encryptId(cart.getId());
        cartDTO.setId(id);
        cartDTO.setName(cart.getProduct().getName());
        cartDTO.setDescription(cart.getProduct().getDescription());
        cartDTO.setQuantity(cart.getQuantity());
        cartDTO.setPriceAtTime(cart.getPriceAtTime());
        cartDTO.setCreatedAt(cart.getCreatedAt());
        cartDTO.setUpdatedAt(cart.getUpdatedAt());
        return cartDTO;
    }
}
