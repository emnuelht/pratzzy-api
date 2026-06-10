package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, String> {
    /**
     * Busca um item do carrinho pelo ID do produto
     * @deprecated Use findByProductIdAndClientId para evitar conflitos entre clientes
     */
    @Deprecated
    Optional<CartEntity> findByProductId(String productId);

    /**
     * Busca um item do carrinho específico de um cliente e produto
     * @param productId ID do produto
     * @param clientId ID do cliente
     * @return Item do carrinho se existir
     */
    Optional<CartEntity> findByProductIdAndClientId(String productId, String clientId);

    /**
     * Busca todos os itens do carrinho de um cliente
     * @param clientId ID do cliente
     * @return Lista de itens do carrinho
     */
    List<CartEntity> findAllByClientId(String clientId);
}
