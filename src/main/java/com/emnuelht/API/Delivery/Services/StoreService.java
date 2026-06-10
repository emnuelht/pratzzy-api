package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.StoreMapper;
import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Enums.PaymentStatus;
import com.emnuelht.API.Delivery.Models.Client.Order.Order;
import com.emnuelht.API.Delivery.Models.Store.Categories.Categories;
import com.emnuelht.API.Delivery.Repository.*;
import com.emnuelht.API.Delivery.Request.Store.Order.UpdateStatusOrderRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.AddProductRequest;
import com.emnuelht.API.Delivery.Models.Store.Products.Product;
import com.emnuelht.API.Delivery.Request.Store.*;
import com.emnuelht.API.Delivery.Request.Store.Categories.AddCategoryRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.EditProductRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.UploadImageProductRequest;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import com.emnuelht.API.Delivery.Response.user.DashboardResponse;
import com.emnuelht.API.Delivery.Response.user.SalesDayResponse;
import com.emnuelht.API.Delivery.Response.user.TopProductResponse;
import com.emnuelht.API.Delivery.Response.user.PaymentMethodsResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class StoreService {

    private static final Logger logger = LoggerFactory.getLogger(StoreService.class);

    // Services
    private final ValidationService validationService;
    private final TokenService tokenService;
    private final FileStorageService fileStorageService;
    private final EventLogService eventLogService;
    private final AuditLogService auditLogService;
    // Repository
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final CategoriesRepository categoriesRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    // Mapper
    private final StoreMapper storeMapper;

    public StoreService(
            ValidationService validationService,
            TokenService tokenService,
            UserRepository userRepository,
            StoreMapper storeMapper,
            StoreRepository storeRepository,
            FileStorageService fileStorageService,
            CategoriesRepository categoriesRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            EventLogService eventLogService,
            AuditLogService auditLogService,
            PaymentRepository paymentRepository
    ) {
        this.validationService = validationService;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.storeMapper = storeMapper;
        this.storeRepository = storeRepository;
        this.fileStorageService = fileStorageService;
        this.categoriesRepository = categoriesRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.eventLogService = eventLogService;
        this.auditLogService = auditLogService;
        this.paymentRepository = paymentRepository;
    }

    public ResponseEntity<?> dashboard(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Loja não encontrada!"));
        }

        StoreEntity storeEntity = optionalStore.get();

        // Pedidos de hoje
        List<OrderEntity> orderEntityList = orderRepository.findOrdersTodayByStoreId(storeEntity.getId());

        // Todos os pedidos
        List<OrderEntity> allOrderEntityList = orderRepository.findOrdersAllByStoreId(storeEntity.getId());

        List<OrderEntity> listOrdersNotCancelled = allOrderEntityList.parallelStream().filter(f -> !"CANCELLED".equalsIgnoreCase(f.getStatus())).toList();

        BigDecimal totalRevenue = listOrdersNotCancelled.stream()
                .map(OrderEntity::getTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalOrders = listOrdersNotCancelled.size();
        BigDecimal averageTicket = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        long pendingPayment = orderEntityList.stream()
                .filter(o -> "PENDING".equalsIgnoreCase(o.getPaymentStatus()))
                .count();
        long delivered = orderEntityList.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getStatus()))
                .count();
        long preparing = orderEntityList.stream()
                .filter(o -> "PREPARING".equalsIgnoreCase(o.getStatus()))
                .count();
        long delivering = orderEntityList.stream()
                .filter(o -> "DELIVERING".equalsIgnoreCase(o.getStatus()))
                .count();
        long cancelled = orderEntityList.stream()
                .filter(o -> "CANCELLED".equalsIgnoreCase(o.getStatus()))
                .count();

        // Vendas dos últimos 7 dias
        List<SalesDayResponse> salesLast7Days = calculateSalesLast7Days(storeEntity.getId());

        // Top 5 produtos mais vendidos
        List<TopProductResponse> topProducts = calculateTopProducts(storeEntity.getId());

        // Métodos de pagamento
        PaymentMethodsResponse paymentMethods = calculatePaymentMethods(listOrdersNotCancelled);

        DashboardResponse dto = new DashboardResponse(
                totalRevenue,
                totalOrders,
                averageTicket,
                pendingPayment,
                delivered,
                preparing,
                delivering,
                cancelled,
                salesLast7Days,
                topProducts,
                paymentMethods,
                storeEntity.getDeliveryFee(),
                storeEntity.getFreeDeliveryThreshold(),
                storeEntity.getDeliveryTimeMin(),
                storeEntity.getDeliveryTimeMax());

        return ResponseEntity.ok(HttpResponse.success(dto));
    }

    private List<SalesDayResponse> calculateSalesLast7Days(String storeId) {
        LocalDateTime endDate = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime startDate = endDate.minusDays(7);

        List<OrderEntity> orders = orderRepository.findOrdersByStoreIdAndDateRange(storeId, startDate, endDate);

        // Agrupa pedidos por data
        Map<LocalDate, SalesDayResponse> salesByDate = new HashMap<>();

        for (OrderEntity order : orders) {
            LocalDate orderDate = order.getCreatedAt().toLocalDate();
            SalesDayResponse dayData = salesByDate.getOrDefault(orderDate, new SalesDayResponse(orderDate, BigDecimal.ZERO, 0));

            BigDecimal newRevenue = dayData.getRevenue().add(order.getTotal() != null ? order.getTotal() : BigDecimal.ZERO);
            dayData.setRevenue(newRevenue);
            dayData.setOrders(dayData.getOrders() + 1);

            salesByDate.put(orderDate, dayData);
        }

        // Preenche os 7 dias (mesmo se não houver pedidos)
        List<SalesDayResponse> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            SalesDayResponse dayData = salesByDate.getOrDefault(date, new SalesDayResponse(date, BigDecimal.ZERO, 0));
            result.add(dayData);
        }

        return result;
    }

    private List<TopProductResponse> calculateTopProducts(String storeId) {
        List<OrderItemEntity> orderItems = orderItemRepository.findAllByStoreId(storeId);

        // Agrupa itens por produto
        Map<String, TopProductResponse> productSales = new HashMap<>();

        for (OrderItemEntity item : orderItems) {
            String productId = item.getProduct().getId();
            String productName = item.getProduct().getName();

            TopProductResponse productData = productSales.getOrDefault(productId,
                    new TopProductResponse(productId, productName, 0, BigDecimal.ZERO));

            productData.setQuantity(productData.getQuantity() + item.getQuantity());
            BigDecimal itemRevenue = item.getPriceAtTime().multiply(BigDecimal.valueOf(item.getQuantity()));
            productData.setRevenue(productData.getRevenue().add(itemRevenue));

            productSales.put(productId, productData);
        }

        // Ordena por faturamento (revenue) e retorna top 5
        return productSales.values().stream()
                .sorted((p1, p2) -> p2.getRevenue().compareTo(p1.getRevenue()))
                .limit(5)
                .toList();
    }

    private PaymentMethodsResponse calculatePaymentMethods(List<OrderEntity> orders) {
        if (orders.isEmpty()) {
            return new PaymentMethodsResponse(0, 0, 0, 0);
        }

        int totalOrders = orders.size();

        long pixCount = orders.stream()
                .filter(o -> "pix".equalsIgnoreCase(o.getPaymentMethod()))
                .count();

        long creditCount = orders.stream()
                .filter(o -> "credit_card".equalsIgnoreCase(o.getPaymentMethod()))
                .count();

        long debitCount = orders.stream()
                .filter(o -> "debit_card".equalsIgnoreCase(o.getPaymentMethod()))
                .count();

        long cashCount = orders.stream()
                .filter(o -> "cash".equalsIgnoreCase(o.getPaymentMethod()))
                .count();

        // Calcula percentuais
        int pixPercent = Math.round((float) pixCount / totalOrders * 100);
        int creditPercent = Math.round((float) creditCount / totalOrders * 100);
        int debitPercent = Math.round((float) debitCount / totalOrders * 100);
        int cashPercent = Math.round((float) cashCount / totalOrders * 100);

        return new PaymentMethodsResponse(pixPercent, creditPercent, debitPercent, cashPercent);
    }

    public ResponseEntity<?> settings(String token, SettingsRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        // ✅ VALIDAÇÃO: Rejeita base64 grande no urlLogo
        if (request.getUrlLogo() != null && request.getUrlLogo().contains("data:image")) {
            logger.warn("Tentativa de enviar base64 grande no urlLogo");
            eventLogService.logEvent(
                    "WARN",
                    "StoreService.settings",
                    "Tentativa de enviar base64 grande no urlLogo",
                    "ID: " + tokenService.extractIdToken(token),
                    tokenService.extractIdToken(token)
            );
            auditLogService.createLog(
                    tokenService.extractIdToken(token),
                    "SETTINGS_UPDATE",
                    "STORE",
                    "Tentativa de envio de base64 grande no urlLogo",
                    "Dados: " + request,
                    "FAILED"
            );
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false,
                            "Você está enviando base64 no urlLogo"));
        }

        String id = tokenService.extractIdToken(token);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário Inválido"));
        StoreEntity entity = storeMapper.mapperEntityToSettings(
                storeRepository.findByUserId(id).orElse(new StoreEntity()),
                request,
                user);
        storeRepository.save(entity);
        eventLogService.logEvent(
                "INFO",
                "StoreService.settings",
                "Configurações da loja atualizadas",
                "ID: " + id + ", Dados: " + request,
                id
        );
        auditLogService.createLog(
                id,
                "SETTINGS_UPDATE",
                "STORE",
                "Configurações da loja atualizadas",
                "Dados: " + request,
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> store(String token) throws Exception {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String idUser = tokenService.extractIdToken(token);
        Optional<StoreEntity> optional = storeRepository.findByUserId(idUser);

        if (optional.isPresent()) {
            return ResponseEntity.ok(HttpResponse.success(optional.get()));
        }

        return ResponseEntity.ok(HttpResponse.error());
    }

    public ResponseEntity<?> uploadLogo(UploadImageRequest request, String token) {
        try {
            if (request.getBase64Image() == null || request.getBase64Image().isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.uploadLogo",
                        "Upload de logo falhou: imagem base64 obrigatória",
                        "ID: " + tokenService.extractIdToken(token),
                        tokenService.extractIdToken(token)
                );
                auditLogService.createLog(
                        tokenService.extractIdToken(token),
                        "LOGO_UPDATE",
                        "STORE",
                        "Upload de logo falhou: imagem base64 obrigatória",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Imagem base64 é obrigatória"));
            }

            String id = tokenService.extractIdToken(token);

            Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);
            if (optionalStore.isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.uploadLogo",
                        "Upload de logo falhou: loja não encontrada",
                        "ID: " + id,
                        id
                );
                auditLogService.createLog(
                        id,
                        "LOGO_UPDATE",
                        "STORE",
                        "Upload de logo falhou: loja não encontrada",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Loja não encontrada!"));
            }

            StoreEntity storeEntity = optionalStore.get();

            // 🗑️ Deleta logo antiga se existir
            String oldLogoUrl = storeEntity.getUrlLogo();
            if (oldLogoUrl != null && oldLogoUrl.startsWith("/uploads/")) {
                boolean deleted = fileStorageService.deleteFile(oldLogoUrl);
                if (deleted) {
                    logger.info("Logo antiga deletada: {}", oldLogoUrl);
                } else {
                    logger.warn("Não foi possível deletar logo antiga: {}", oldLogoUrl);
                }
            }

            // 💾 Salva nova imagem e obtém URL pública
            String imageUrl = fileStorageService.saveBase64Image(request.getBase64Image(), "logos");
            logger.info("Nova logo salva: {}", imageUrl);

            storeEntity.setUrlLogo(imageUrl);
            storeRepository.save(storeEntity);

            eventLogService.logEvent(
                    "INFO",
                    "StoreService.uploadLogo",
                    "Logo da loja atualizada",
                    "ID: " + id + ", URL: " + imageUrl,
                    id
            );
            auditLogService.createLog(
                    id,
                    "LOGO_UPDATE",
                    "STORE",
                    "Logo da loja atualizada",
                    "URL: " + imageUrl,
                    "SUCCESS"
            );
            return ResponseEntity.ok(HttpResponse.success());
        } catch (IllegalArgumentException e) {
            logger.warn("Erro de validação no upload: {}", e.getMessage());
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.uploadLogo",
                    "Upload de logo falhou: erro de validação",
                    e.getMessage(),
                    tokenService.extractIdToken(token)
            );
            auditLogService.createLog(
                    tokenService.extractIdToken(token),
                    "LOGO_UPDATE",
                    "STORE",
                    "Upload de logo falhou: erro de validação",
                    e.getMessage(),
                    "FAILED"
            );
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, e.getMessage()));

        } catch (Exception e) {
            logger.error("Erro ao fazer upload do logo", e);
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.uploadLogo",
                    "Upload de logo falhou: erro interno",
                    e.getMessage(),
                    tokenService.extractIdToken(token)
            );
            auditLogService.createLog(
                    tokenService.extractIdToken(token),
                    "LOGO_UPDATE",
                    "STORE",
                    "Upload de logo falhou: erro interno",
                    e.getMessage(),
                    "FAILED"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao salvar imagem. Tente novamente."));
        }
    }

    public ResponseEntity<?> uploadBanner(UploadImageRequest request, String token) {
        try {
            if (request.getBase64Image() == null || request.getBase64Image().isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.uploadBanner",
                        "Upload de banner falhou: imagem base64 obrigatória",
                        "ID: " + tokenService.extractIdToken(token),
                        tokenService.extractIdToken(token)
                );
                auditLogService.createLog(
                        tokenService.extractIdToken(token),
                        "BANNER_UPDATE",
                        "STORE",
                        "Upload de banner falhou: imagem base64 obrigatória",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Imagem base64 é obrigatória"));
            }

            String id = tokenService.extractIdToken(token);

            Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);
            if (optionalStore.isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.uploadBanner",
                        "Upload de banner falhou: loja não encontrada",
                        "ID: " + id,
                        id
                );
                auditLogService.createLog(
                        id,
                        "BANNER_UPDATE",
                        "STORE",
                        "Upload de banner falhou: loja não encontrada",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Loja não encontrada!"));
            }

            StoreEntity storeEntity = optionalStore.get();

            // 🗑️ Deleta banner antigo se existir
            String oldBannerUrl = storeEntity.getUrlBanner();
            if (oldBannerUrl != null && oldBannerUrl.startsWith("/uploads/")) {
                boolean deleted = fileStorageService.deleteFile(oldBannerUrl);
                if (deleted) {
                    logger.info("Banner antiga deletada: {}", oldBannerUrl);
                } else {
                    logger.warn("Não foi possível deletar banner antiga: {}", oldBannerUrl);
                }
            }

            // 💾 Salva nova imagem e obtém URL pública
            String imageUrl = fileStorageService.saveBase64Image(request.getBase64Image(), "banners");
            logger.info("Nova banner salva: {}", imageUrl);

            storeEntity.setUrlBanner(imageUrl);
            storeRepository.save(storeEntity);

            eventLogService.logEvent(
                    "INFO",
                    "StoreService.uploadBanner",
                    "Banner da loja atualizado",
                    "ID: " + id + ", URL: " + imageUrl,
                    id
            );
            auditLogService.createLog(
                    id,
                    "BANNER_UPDATE",
                    "STORE",
                    "Banner da loja atualizado",
                    "URL: " + imageUrl,
                    "SUCCESS"
            );
            return ResponseEntity.ok(HttpResponse.success());
        } catch (IllegalArgumentException e) {
            logger.warn("Erro de validação no upload: {}.", e.getMessage());
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.uploadBanner",
                    "Upload de banner falhou: erro de validação",
                    e.getMessage(),
                    tokenService.extractIdToken(token)
            );
            auditLogService.createLog(
                    tokenService.extractIdToken(token),
                    "BANNER_UPDATE",
                    "STORE",
                    "Upload de banner falhou: erro de validação",
                    e.getMessage(),
                    "FAILED"
            );
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, e.getMessage()));

        } catch (Exception e) {
            logger.error("Erro ao fazer upload do banner", e);
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.uploadBanner",
                    "Upload de banner falhou: erro interno",
                    e.getMessage(),
                    tokenService.extractIdToken(token)
            );
            auditLogService.createLog(
                    tokenService.extractIdToken(token),
                    "BANNER_UPDATE",
                    "STORE",
                    "Upload de banner falhou: erro interno",
                    e.getMessage(),
                    "FAILED"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao salvar imagem. Tente novamente."));
        }
    }

    public ResponseEntity<?> settingsDelivery(String token, SettingsDeliveryRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        StoreEntity entity = storeMapper.mapperEntityToSettingsDelivery(
                storeRepository.findByUserId(id).orElse(new StoreEntity()),
                request);
        storeRepository.save(entity);
        eventLogService.logEvent(
                "INFO",
                "StoreService.settingsDelivery",
                "Configurações de entrega atualizadas",
                "ID: " + id + ", Dados: " + request,
                id
        );
        auditLogService.createLog(
                id,
                "DELIVERY_SETTINGS_UPDATE",
                "STORE",
                "Configurações de entrega atualizadas",
                "Dados: " + request,
                "SUCCESS"
        );
        // Exemplo de erro: poderia adicionar validação e logar caso falhe
        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> category(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        Optional<CategoriesEntity> optionalCategories = categoriesRepository.findByStoreId(optionalStore.get().getId());

        if (optionalCategories.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Categoria inexistente!"));
        }

        Categories categories = storeMapper.mapperEntityCategories(optionalCategories.get());

        return ResponseEntity.ok(HttpResponse.success(categories));
    }

    public ResponseEntity<?> inUpCategory(String token, AddCategoryRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.inUpCategory",
                    "Atualização de categoria falhou: loja não encontrada",
                    "ID: " + id,
                    id
            );
            auditLogService.createLog(
                    id,
                    "CATEGORY_UPDATE",
                    "STORE",
                    "Atualização de categoria falhou: loja não encontrada",
                    "Categorias: " + request.getCategories(),
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        CategoriesEntity entity = categoriesRepository.findByStoreId(optionalStore.get().getId())
                .orElse(new CategoriesEntity());
        entity.setCategories(request.getCategories());
        entity.setStore(optionalStore.get());

        categoriesRepository.save(entity);
        eventLogService.logEvent(
                "INFO",
                "StoreService.inUpCategory",
                "Categorias atualizadas",
                "ID: " + id + ", Categorias: " + request.getCategories(),
                id
        );
        auditLogService.createLog(
                id,
                "CATEGORY_UPDATE",
                "STORE",
                "Categorias atualizadas",
                "Categorias: " + request.getCategories(),
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> products(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        List<ProductEntity> productEntityList = productRepository.findProductsByStoreId(optionalStore.get().getId());

        if (productEntityList.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Não existe produtos!"));
        }

        List<Product> products = new ArrayList<>();
        for (ProductEntity entity : productEntityList) {
            products.add(storeMapper.mapperEntityGetProduct(entity));
        }

        return ResponseEntity.ok(HttpResponse.success(products));
    }

    public ResponseEntity<?> productsAdd(String token, AddProductRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsAdd",
                    "Adição de produto falhou: loja não encontrada",
                    "ID: " + id,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_ADD",
                    "PRODUCT",
                    "Adição de produto falhou: loja não encontrada",
                    "Produto: " + request,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        ProductEntity productEntity = storeMapper.mapperEntityAddProduct(request, optionalStore.get());
        productRepository.save(productEntity);
        eventLogService.logEvent(
                "INFO",
                "StoreService.productsAdd",
                "Produto adicionado",
                "ID: " + id + ", Produto: " + request,
                id
        );
        auditLogService.createLog(
                id,
                "PRODUCT_ADD",
                "PRODUCT",
                "Produto adicionado",
                "Produto: " + request,
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success(productEntity.getId()));
    }

    public ResponseEntity<?> productsEdit(String token, EditProductRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsEdit",
                    "Edição de produto falhou: loja não encontrada",
                    "ID: " + id,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_EDIT",
                    "PRODUCT",
                    "Edição de produto falhou: loja não encontrada",
                    "Produto: " + request,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        Optional<ProductEntity> optionalProductEntity = productRepository.findByIdAndStoreId(request.getId(),
                optionalStore.get().getId());
        if (optionalProductEntity.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsEdit",
                    "Edição de produto falhou: produto não encontrada",
                    "ID: " + id + ", Produto: " + request.getId(),
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_EDIT",
                    "PRODUCT",
                    "Edição de produto falhou: produto não encontrada",
                    "Produto: " + request,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Produto não encontrada!"));
        }

        ProductEntity productEntity = storeMapper.mapperEntityEditProduct(request, optionalProductEntity.get());
        productRepository.save(productEntity);
        eventLogService.logEvent(
                "INFO",
                "StoreService.productsEdit",
                "Produto editado",
                "ID: " + id + ", Produto: " + request,
                id
        );
        auditLogService.createLog(
                id,
                "PRODUCT_EDIT",
                "PRODUCT",
                "Produto editado",
                "Produto: " + request,
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> productUploadImage(UploadImageProductRequest request, String token) {
        try {
            if (request.getBase64Image() == null || request.getBase64Image().isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.productUploadImage",
                        "Upload de imagem de produto falhou: imagem base64 obrigatória",
                        "ID: " + tokenService.extractIdToken(token),
                        tokenService.extractIdToken(token)
                );
                auditLogService.createLog(
                        tokenService.extractIdToken(token),
                        "PRODUCT_IMAGE_UPDATE",
                        "PRODUCT",
                        "Upload de imagem de produto falhou: imagem base64 obrigatória",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Imagem base64 é obrigatória"));
            }

            String id = tokenService.extractIdToken(token);

            Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);
            if (optionalStore.isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.productUploadImage",
                        "Upload de imagem de produto falhou: loja não encontrada",
                        "ID: " + id,
                        id
                );
                auditLogService.createLog(
                        id,
                        "PRODUCT_IMAGE_UPDATE",
                        "PRODUCT",
                        "Upload de imagem de produto falhou: loja não encontrada",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Loja não encontrada!"));
            }

            Optional<ProductEntity> optionalProductEntity = productRepository.findByIdAndStoreId(request.getId(),
                    optionalStore.get().getId());

            if (optionalProductEntity.isEmpty()) {
                eventLogService.logEvent(
                        "ERROR",
                        "StoreService.productUploadImage",
                        "Upload de imagem de produto falhou: produto não encontrada",
                        "ID: " + id + ", Produto: " + request.getId(),
                        id
                );
                auditLogService.createLog(
                        id,
                        "PRODUCT_IMAGE_UPDATE",
                        "PRODUCT",
                        "Upload de imagem de produto falhou: produto não encontrada",
                        "Dados: " + request,
                        "FAILED"
                );
                return ResponseEntity.badRequest()
                        .body(new HttpResponse<>(false, "Produto não encontrada!"));

            }

            ProductEntity productEntity = optionalProductEntity.get();

            // 🗑️ Deleta logo antiga se existir
            String oldImageProductUrl = productEntity.getUrlOrder();
            if (oldImageProductUrl != null && oldImageProductUrl.startsWith("/uploads/")) {
                boolean deleted = fileStorageService.deleteFile(oldImageProductUrl);
                if (deleted) {
                    logger.info("Imagem do produto antiga deletada: {}", oldImageProductUrl);
                } else {
                    logger.warn("Não foi possível deletar a imagem do produto antiga: {}", oldImageProductUrl);
                }
            }

            // 💾 Salva nova imagem e obtém URL pública
            String imageUrl = fileStorageService.saveBase64Image(request.getBase64Image(), "products");
            logger.info("Nova imagem salva: {}", imageUrl);

            productEntity.setUrlOrder(imageUrl);
            productRepository.save(productEntity);
            eventLogService.logEvent(
                    "INFO",
                    "StoreService.productUploadImage",
                    "Imagem do produto atualizada",
                    "ID: " + id + ", Produto: " + request.getId() + ", URL: " + imageUrl,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_IMAGE_UPDATE",
                    "PRODUCT",
                    "Imagem do produto atualizada",
                    "Produto: " + request.getId() + ", URL: " + imageUrl,
                    "SUCCESS"
            );
            return ResponseEntity.ok(HttpResponse.success());
        } catch (IllegalArgumentException e) {
            logger.warn("Erro de validação no upload:_{}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, e.getMessage()));

        } catch (Exception e) {
            logger.error("Erro ao fazer upload da imagem", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao salvar imagem. Tente novamente."));
        }
    }

    public ResponseEntity<?> productsDelete(String token, String idProduct) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsDelete",
                    "Remoção de produto falhou: loja não encontrada",
                    "ID: " + id,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_DELETE",
                    "PRODUCT",
                    "Remoção de produto falhou: loja não encontrada",
                    "Produto: " + idProduct,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        Optional<ProductEntity> optionalProductEntity = productRepository.findByIdAndStoreId(idProduct,
                optionalStore.get().getId());
        if (optionalProductEntity.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsDelete",
                    "Remoção de produto falhou: produto não encontrada",
                    "ID: " + id + ", Produto: " + idProduct,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_DELETE",
                    "PRODUCT",
                    "Remoção de produto falhou: produto não encontrada",
                    "Produto: " + idProduct,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Produto não encontrada!"));
        }

        if (!productDeleteImage(optionalProductEntity.get().getUrlOrder(), token)) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.productsDelete",
                    "Remoção de produto falhou: erro ao deletar imagem",
                    "ID: " + id + ", Produto: " + idProduct,
                    id
            );
            auditLogService.createLog(
                    id,
                    "PRODUCT_DELETE",
                    "PRODUCT",
                    "Remoção de produto falhou: erro ao deletar imagem",
                    "Produto: " + idProduct,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Error ao deletar imagem!"));
        }

        productRepository.delete(optionalProductEntity.get());
        eventLogService.logEvent(
                "INFO",
                "StoreService.productsDelete",
                "Produto removido",
                "ID: " + id + ", Produto: " + idProduct,
                id
        );
        auditLogService.createLog(
                id,
                "PRODUCT_DELETE",
                "PRODUCT",
                "Produto removido",
                "Produto: " + idProduct,
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success());
    }

    public boolean productDeleteImage(String urlImageProduct, String token) {
        try {
            String id = tokenService.extractIdToken(token);

            Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);
            if (optionalStore.isEmpty()) {
                return false;
            }

            // 🗑️ Deleta logo antiga se existir
            if (urlImageProduct != null && urlImageProduct.startsWith("/uploads/")) {
                boolean deleted = fileStorageService.deleteFile(urlImageProduct);
                if (deleted) {
                    logger.info("Imagem do produto deletada: {}", urlImageProduct);
                    eventLogService.logEvent(
                            "INFO",
                            "StoreService.productDeleteImage",
                            "Imagem do produto deletada",
                            "URL: " + urlImageProduct,
                            tokenService.extractIdToken(token)
                    );
                    auditLogService.createLog(
                            tokenService.extractIdToken(token),
                            "PRODUCT_IMAGE_DELETE",
                            "PRODUCT",
                            "Imagem do produto deletada",
                            "URL: " + urlImageProduct,
                            "SUCCESS"
                    );
                } else {
                    logger.warn("Não foi possível deletar a imagem do produto: {}", urlImageProduct);
                    eventLogService.logEvent(
                            "ERROR",
                            "StoreService.productDeleteImage",
                            "Falha ao deletar imagem do produto",
                            "URL: " + urlImageProduct,
                            tokenService.extractIdToken(token)
                    );
                    auditLogService.createLog(
                            tokenService.extractIdToken(token),
                            "PRODUCT_IMAGE_DELETE",
                            "PRODUCT",
                            "Falha ao deletar imagem do produto",
                            "URL: " + urlImageProduct,
                            "FAILED"
                    );
                }
            }
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        } catch (Exception e) {
            logger.error("Erro ao fazer upload da imagem", e);
            return false;
        }
    }

    public ResponseEntity<?> ordersToday(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        // Busca os pedidos
        List<OrderEntity> orderEntityList = orderRepository.findOrdersTodayByStoreId(optionalStore.get().getId());
        List<Order> orderList = orderEntityList.stream().map(storeMapper::entityOrderToOrder).toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    public ResponseEntity<?> ordersTodaySearch(String token, String search) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        byte[] bytes = Base64.getDecoder().decode(search);
        String searchString = new String(bytes);

        // Verifica se é busca por data (dd/mm/aaaa) ou número de pedido
        if (searchString.matches("\\d{1,2}/\\d{1,2}/\\d{4}.*")) {
            // É uma data - busca pedidos de uma data específica, não apenas hoje
            return searchTodayByDate(optionalStore.get().getId(), searchString);
        }

        // Busca por número de pedido (apenas hoje)
        List<OrderEntity> orderEntityList = orderRepository.findOrdersTodayByStoreIdAndSearch(
                optionalStore.get().getId(),
                searchString
        );
        List<Order> orderList = orderEntityList.stream()
                .map(storeMapper::entityOrderToOrder)
                .toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    private ResponseEntity<?> searchTodayByDate(String storeId, String dateString) {
        try {
            // Parse da data: dd/mm/aaaa
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate searchDate = LocalDate.parse(dateString.substring(0, 10), formatter);

            // Busca por data específica (não apenas hoje)
            List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByStoreIdAndDate(storeId, searchDate);
            List<Order> orderList = orderEntityList.stream()
                    .map(storeMapper::entityOrderToOrder)
                    .toList();

            return ResponseEntity.ok(HttpResponse.success(orderList));
        } catch (DateTimeParseException e) {
            logger.warn("Formato de data inválido:: {}", dateString);
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, "Formato de data inválido. Use dd/mm/aaaa"));
        } catch (Exception e) {
            logger.error("Erro ao buscar pedidos por data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao buscar pedidos"));
        }
    }

    public ResponseEntity<?> ordersAll(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        // Busca os pedidos
        List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByStoreId(optionalStore.get().getId());
        List<Order> orderList = orderEntityList.stream().map(storeMapper::entityOrderToOrder).toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    public ResponseEntity<?> ordersAllSearch(String token, String search) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        byte[] bytes = Base64.getDecoder().decode(search);
        String searchString = new String(bytes);

        // Verifica se é busca por data (dd/mm/aaaa) ou número de pedido
        if (searchString.matches("\\d{1,2}/\\d{1,2}/\\d{4}.*")) {
            // É uma data
            return searchByDate(optionalStore.get().getId(), searchString);
        }

        // Busca por número de pedido
        List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByStoreIdAndSearch(
                optionalStore.get().getId(),
                searchString);
        List<Order> orderList = orderEntityList.stream()
                .map(storeMapper::entityOrderToOrder)
                .toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    private ResponseEntity<?> searchByDate(String storeId, String dateString) {
        try {
            // Parse da data: dd/mm/aaaa
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate searchDate = LocalDate.parse(dateString.substring(0, 10), formatter);

            // Busca por data
            List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByStoreIdAndDate(storeId, searchDate);
            List<Order> orderList = orderEntityList.stream()
                    .map(storeMapper::entityOrderToOrder)
                    .toList();

            return ResponseEntity.ok(HttpResponse.success(orderList));
        } catch (DateTimeParseException e) {
            logger.warn("Formato de data inválido: {}", dateString);
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, "Formato de data inválido. Use dd/mm/aaaa"));
        } catch (Exception e) {
            logger.error("Erro ao buscar pedidos por data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao buscar pedidos"));
        }
    }

    public ResponseEntity<?> updateStatusOrder(String token, UpdateStatusOrderRequest request) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);

        Optional<StoreEntity> optionalStore = storeRepository.findByUserId(id);

        if (optionalStore.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.updateStatusOrder",
                    "Atualização de status de pedido falhou: loja não encontrada",
                    "ID: " + id,
                    id
            );
            auditLogService.createLog(
                    id,
                    "ORDER_STATUS_UPDATE",
                    "ORDER",
                    "Atualização de status de pedido falhou: loja não encontrada",
                    "Pedido: " + request.getId() + ", Novo status: " + request.getStatus(),
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Lojá não encontrada!"));
        }

        // Buscar pedido
        Optional<OrderEntity> optionalOrderEntity = orderRepository.findById(request.getId());
        if (optionalOrderEntity.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.updateStatusOrder",
                    "Atualização de status de pedido falhou: pedido não encontrado",
                    "ID: " + id + ", Pedido: " + request.getId(),
                    id
            );
            auditLogService.createLog(
                    id,
                    "ORDER_STATUS_UPDATE",
                    "ORDER",
                    "Atualização de status de pedido falhou: pedido não encontrado",
                    "Pedido: " + request.getId() + ", Novo status: " + request.getStatus(),
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Pedido não encontrado!"));
        }

        // Buscar pagamento
        Optional<PaymentEntity> optionalPaymentEntity = paymentRepository.findByOrderId(optionalOrderEntity.get().getId());
        if (optionalPaymentEntity.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "StoreService.updateStatusOrder",
                    "Atualização de status de pagamento falhou: pagamento não encontrado",
                    "ID: " + id + ", Pagamento: " + optionalOrderEntity.get().getId(),
                    id
            );
            auditLogService.createLog(
                    id,
                    "ORDER_STATUS_UPDATE",
                    "ORDER",
                    "Atualização de status de pagamento falhou: pagamento não encontrado",
                    "Pagamento: " + optionalOrderEntity.get().getId() + ", Novo status: " + PaymentStatus.PAID,
                    "FAILED"
            );
            return ResponseEntity.ok(HttpResponse.error("Pagamento não encontrado!"));
        }

        // Atualizar o pedido
        OrderEntity entity = optionalOrderEntity.get();
        entity.setStatus(request.getStatus());
        if (request.getStatus().equals("CANCELLED")) {
            entity.setPaymentStatus(PaymentStatus.CANCELLED.toString());
        } else if (request.getStatus().equals("DELIVERED")) {
            entity.setPaymentStatus(PaymentStatus.PAID.toString());
        }
        orderRepository.save(entity);

        // Atualizar o pagamento
        PaymentEntity paymentEntity = optionalPaymentEntity.get();
        if (request.getStatus().equals("CANCELLED")) {
            paymentEntity.setStatus(PaymentStatus.CANCELLED);
        } else if (request.getStatus().equals("DELIVERED")) {
            paymentEntity.setStatus(PaymentStatus.PAID);
        }
        paymentRepository.save(paymentEntity);

        eventLogService.logEvent(
                "INFO",
                "StoreService.updateStatusOrder",
                request.getMessage() != null ? request.getMessage() : "Status do pedido e pagamento atualizado",
                "ID: " + id + ", Pedido: " + request.getId() + ", Novo status: " + request.getStatus() + ", Pagamento: " + PaymentStatus.PAID,
                id
        );
        auditLogService.createLog(
                id,
                "ORDER_STATUS_UPDATE",
                "ORDER",
                request.getMessage() != null ? request.getMessage() : "Status do pedido e pagamento atualizado",
                "Pedido: " + request.getId() + ", Novo status: " + request.getStatus() + ", Pagamento: " + PaymentStatus.PAID,
                "SUCCESS"
        );
        return ResponseEntity.ok(HttpResponse.success());
    }
}
