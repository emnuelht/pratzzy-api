package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Component.StoreMapper;
import com.emnuelht.API.Delivery.Entity.CategoriesEntity;
import com.emnuelht.API.Delivery.Entity.ProductEntity;
import com.emnuelht.API.Delivery.Entity.StoreEntity;
import com.emnuelht.API.Delivery.Models.Store.Products.Product;
import com.emnuelht.API.Delivery.Models.Store.Store;
import com.emnuelht.API.Delivery.Repository.*;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/public/store")
public class ClientStoreController {

    private static final Logger logger = LoggerFactory.getLogger(ClientStoreController.class);

    // Repository
    private final StoreRepository storeRepository;
    private final CategoriesRepository categoriesRepository;
    private final ProductRepository productRepository;
    // Mapper
    private final StoreMapper storeMapper;
    private final ObjectMapper objectMapper;

    public ClientStoreController(
            StoreRepository storeRepository,
            CategoriesRepository categoriesRepository,
            ProductRepository productRepository,
            StoreMapper storeMapper,
            ObjectMapper objectMapper
    ) {
        this.storeRepository = storeRepository;
        this.categoriesRepository = categoriesRepository;
        this.productRepository = productRepository;
        this.storeMapper = storeMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * Endpoint público para obter dados da loja pelo domínio
     * Retorna informações da loja, produtos e categorias
     */
    @GetMapping("/{domain}")
    public ResponseEntity<?> getStoreByDomain(@PathVariable @NotBlank String domain) {
        try {
            logger.info("Buscando loja com domínio: {}", domain);

            Optional<StoreEntity> optionalStore = storeRepository.findByDomain(domain);

            if (optionalStore.isEmpty()) {
                logger.warn("Loja não encontrada para o domínio: {}", domain);
                return ResponseEntity.ok(HttpResponse.error(Map.of("message", "Loja não encontrada")));
            }

            StoreEntity storeEntity = optionalStore.get();

            // Buscar produtos da loja
            List<ProductEntity> productEntities = productRepository.findProductsByStoreId(storeEntity.getId());
            List<Product> products = new ArrayList<>();
            for (ProductEntity productEntity : productEntities) {
                if (productEntity.getActive()) {
                    products.add(storeMapper.mapperEntityGetProduct(productEntity));
                }
            }

            // Buscar categorias da loja
            List<String> categories = new ArrayList<>();
            Optional<CategoriesEntity> optionalCategories = categoriesRepository.findByStoreId(storeEntity.getId());
            if (optionalCategories.isPresent()) {
                CategoriesEntity categoriesEntity = optionalCategories.get();
                String categoriesJson = categoriesEntity.getCategories();
                if (categoriesJson != null && !categoriesJson.isEmpty()) {
                    try {
                        categories = objectMapper.readValue(categoriesJson, 
                            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                    } catch (Exception e) {
                        logger.warn("Erro ao parsear categorias JSON: {}", e.getMessage());
                    }
                }
            }

            Store store = storeMapper.mapperEntityToStore(storeEntity);

            // Montar resposta
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("store", store);
            responseData.put("products", products);
            responseData.put("categories", categories);

            logger.info("Loja encontrada: {} com {} produtos e {} categorias", 
                storeEntity.getName(), products.size(), categories.size());

            return ResponseEntity.ok(HttpResponse.success(responseData));
        } catch (Exception e) {
            logger.error("Erro ao buscar loja: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                .body(HttpResponse.error(Map.of("message", "Erro ao buscar dados da loja")));
        }
    }

    /**
     * Endpoint público para obter detalhes de um produto específico
     * Retorna informações completas do produto
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getProductDetails(@PathVariable @NotBlank String productId) {
        try {
            logger.info("Buscando produto com ID: {}", productId);

            Optional<ProductEntity> optionalProduct = productRepository.findById(productId);

            if (optionalProduct.isEmpty()) {
                logger.warn("Produto não encontrado com ID: {}", productId);
                return ResponseEntity.ok(HttpResponse.error(Map.of("message", "Produto não encontrado")));
            }

            ProductEntity productEntity = optionalProduct.get();
            Product product = storeMapper.mapperEntityGetProduct(productEntity);

            logger.info("Produto encontrado: {} - {}", product.getId(), product.getName());

            return ResponseEntity.ok(HttpResponse.success(product));
        } catch (Exception e) {
            logger.error("Erro ao buscar produto: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                .body(HttpResponse.error(Map.of("message", "Erro ao buscar dados do produto")));
        }
    }
}
