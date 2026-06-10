package com.emnuelht.API.Delivery.Models.Payment;

import com.emnuelht.API.Delivery.Entity.CartEntity;
import com.emnuelht.API.Delivery.Entity.ClientEntity;
import com.emnuelht.API.Delivery.Entity.StoreEntity;
import org.springframework.http.ResponseEntity;

import java.util.List;

public record ValDatas(List<CartEntity> carts, StoreEntity store, ClientEntity client, ResponseEntity<?> responseEntity) {
}
