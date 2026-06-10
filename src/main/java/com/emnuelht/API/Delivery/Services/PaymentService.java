package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Enums.OrderStatus;
import com.emnuelht.API.Delivery.Enums.PaymentMethod;
import com.emnuelht.API.Delivery.Enums.PaymentStatus;
import com.emnuelht.API.Delivery.Exception.BusinessException;
import com.emnuelht.API.Delivery.Models.Payment.CalcAmount;
import com.emnuelht.API.Delivery.Models.Payment.ValDatas;
import com.emnuelht.API.Delivery.Repository.*;
import com.emnuelht.API.Delivery.Request.Payment.MoneyRequest;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    // Atomic
    private static final AtomicLong counter = new AtomicLong(0);
    // Service
    private final ValidationService validationService;
    private final TokenService tokenService;
    private final EventLogService eventLogService;
    private final AuditLogService auditLogService;
    // Repository
    private final ClientRepository clientRepository;
    private final CartRepository cartRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    // Template
    private final StringRedisTemplate redisTemplate;

    public PaymentService(
            ValidationService validationService,
            TokenService tokenService,
            ClientRepository clientRepository,
            AuditLogService auditLogService,
            EventLogService eventLogService,
            StringRedisTemplate stringRedisTemplate,
            CartRepository cartRepository,
            StoreRepository storeRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PaymentRepository paymentRepository
    ) {
        this.validationService = validationService;
        this.tokenService = tokenService;
        this.clientRepository = clientRepository;
        this.eventLogService = eventLogService;
        this.auditLogService = auditLogService;
        this.redisTemplate = stringRedisTemplate;
        this.cartRepository = cartRepository;
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    public ResponseEntity<?> cash(String token, MoneyRequest request, HttpServletRequest httpServletRequest) {
        // Validação e busca de dados no banco
        ValDatas data = validateDatas(token);

        if (data.responseEntity() != null) {
            return data.responseEntity();
        }

        ClientEntity client = data.client();
        List<CartEntity> carts = data.carts();
        StoreEntity store = data.store();

        // Calculando o valor dos pedidos
        CalcAmount mapCalc = calcAmount(carts, store);
        BigDecimal total = mapCalc.total().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subTotal = mapCalc.subTotal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal deliveryFee = mapCalc.deliveryFee().setScale(2, RoundingMode.HALF_UP);
        Boolean qualifiesForFreeDelivery = mapCalc.qualifiesForFreeDelivery();
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeException("Ocorreu um erro ao processar o valor");
        }

//        List<OrderRequest.Item> orderItems = new ArrayList<>();
//        for (CartEntity cart : carts) {
//            OrderRequest.Item item = new OrderRequest.Item();
//            item.setName(cart.getProduct().getName());
//            item.setQuantity(cart.getQuantity());
//            int unitAmount = cart.getPriceAtTime()
//                    .multiply(BigDecimal.valueOf(100))
//                    .setScale(0, RoundingMode.HALF_UP)
//                    .intValue();
//            item.setUnitAmount(unitAmount);
//            orderItems.add(item);
//        }

//        OrderRequest orderRequest = new OrderRequest();
//        orderRequest.setReferenceId(idTransaction);
//        orderRequest.setCustomer(customer);
//        orderRequest.setItems(orderItems);

        String transactionId = System.currentTimeMillis() + "" + counter.incrementAndGet();

        // Salvar pedido e pagamento no banco de dados
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setClient(client);
        orderEntity.setTransactionId(transactionId);
        orderEntity.setStore(store);
        orderEntity.setStatus(OrderStatus.PREPARING.toString());
        orderEntity.setPaymentMethod(PaymentMethod.CASH.toString());
        orderEntity.setPaymentStatus(PaymentStatus.PENDING.toString());
        orderEntity.setFreeDeliveryThreshold(store.getFreeDeliveryThreshold());
        orderEntity.setChangeAmount(request.getChangeAmount());
        orderEntity.setSubtotal(subTotal);
        orderEntity.setDeliveryFee(deliveryFee);
        orderEntity.setTotal(total);
        orderEntity.setDeliveryAddress(request.getAddress());
        orderRepository.save(orderEntity);

        // Salvar itens do pedido
        for (CartEntity cart : carts) {
            OrderItemEntity orderItemEntity = new OrderItemEntity();
            orderItemEntity.setOrder(orderEntity);
            orderItemEntity.setProduct(cart.getProduct());
            orderItemEntity.setName(cart.getProduct().getName());
            orderItemEntity.setQuantity(cart.getQuantity());
            orderItemEntity.setPriceAtTime(cart.getPriceAtTime());
            orderItemEntity.setTimePrepare(cart.getTimePrepare());
            orderItemEntity.setDescription(cart.getDescription());
            orderItemRepository.save(orderItemEntity);
        }

        // Descrição resumida dos pedidos com nome e quantidade
        String itemsDesc = carts.stream()
                .map(cart -> cart.getQuantity() + "x " + cart.getProduct().getName() + " - valor: " + cart.getPriceAtTime().multiply(BigDecimal.valueOf(cart.getQuantity())))
                .collect(Collectors.joining(", "));
        String description = "Pedido: " + itemsDesc + " — Taxa: " + (qualifiesForFreeDelivery ? "Gratis" : deliveryFee) + ", Total: R$ " + total;

        String remoteAdr = httpServletRequest.getRemoteAddr();

        // Salvar pagamento
        PaymentEntity paymentEntity = new PaymentEntity();
        paymentEntity.setClient(client);
        paymentEntity.setTransactionId(transactionId);
        paymentEntity.setOrder(orderEntity);
        paymentEntity.setPaymentMethod(PaymentMethod.CASH);
        paymentEntity.setStatus(PaymentStatus.PENDING);
        paymentEntity.setAmount(total);
        paymentEntity.setChangeAmount(request.getChangeAmount());
        paymentEntity.setDescription(description);
        // formatado
        paymentEntity.setCurrency("BRL"); // BRL
        paymentEntity.setErrorMessage(null);
        paymentEntity.setIpAddress(remoteAdr);

        // Salvar no repositório
        paymentRepository.save(paymentEntity);

        // Limpar carrinho
        for (CartEntity cart : carts) {
            cartRepository.delete(cart);
        }

        // Log de evento e auditoria
        eventLogService.logEvent(
            "INFO",
            "PaymentService.cash",
            "Pagamento em dinheiro realizado com sucesso",
            "Cliente: " + client.getId() + ", TransactionID: " + transactionId + ", Total: R$ " + total,
            client.getId()
        );
        auditLogService.createLog(
            client.getId(),
            "PAYMENT_CASH",
            "ORDER",
            "Pedido criado com pagamento em dinheiro",
            "OrderID: " + orderEntity.getId() + ", TransactionID: " + transactionId + ", Total: R$ " + total + ", Endereço: " + request.getAddress(),
            "SUCCESS"
        );

        return ResponseEntity.ok(HttpResponse.success(Map.of("id", orderEntity.getId())));
    }

    private ValDatas validateDatas(String token) {
        Optional<ResponseEntity<?>> result = validationService.validationToken(token);
        if (result.isPresent()) {
            return new ValDatas(null, null, null, result.get());
        }

        String clientId = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(clientId);

        if (optional.isEmpty()) {
            return new ValDatas(null, null, null, ResponseEntity.ok(HttpResponse.error()));
        }

        ClientEntity client = optional.get();

//        checkPaymentRateLimit(client.getId());

        List<CartEntity> carts = cartRepository.findAllByClientId(clientId);
        if (carts.isEmpty()) {
            throw new RuntimeException("Carrinho vazio");
        }

        // Extrair id da loja para obter o id do usuario
        String extractIdStore = carts.get(0).getProduct().getStore().getId();

        StoreEntity resultStore = storeRepository.findById(extractIdStore)
                .orElseThrow(() -> new RuntimeException("Loja não encontrada!"));

        // Extrair id do usuário dono do produto e calcular valor total
        String extractIdUser = resultStore.getUser().getId();

        userRepository.findById(extractIdUser)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        return new ValDatas(carts, resultStore, client, null);
    }

    private CalcAmount calcAmount(List<CartEntity> carts, StoreEntity resultStore) {
        BigDecimal subTotal = carts.stream()
                .map(cart -> cart.getPriceAtTime().multiply(BigDecimal.valueOf(cart.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryFee = resultStore.getDeliveryFee() != null ? resultStore.getDeliveryFee()
                : BigDecimal.ZERO;

        BigDecimal threshold = resultStore.getFreeDeliveryThreshold() != null
                ? resultStore.getFreeDeliveryThreshold()
                : BigDecimal.ZERO;

        boolean qualifiesForFreeDelivery = subTotal.compareTo(BigDecimal.ZERO) > 0
                && threshold.compareTo(BigDecimal.ZERO) > 0 && subTotal.compareTo(threshold) > 0;

        BigDecimal total = qualifiesForFreeDelivery ? subTotal : subTotal.add(deliveryFee);

        return new CalcAmount(total, subTotal, deliveryFee, qualifiesForFreeDelivery);
    }

    private void checkPaymentRateLimit(String userId) {
        String key = "payment_attempts:" + userId;
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts == 1) {
            redisTemplate.expire(key, Duration.ofMinutes(10));
        }
        if (attempts > 5) {
            throw new BusinessException("Muitas tentativas de pagamento. Tente novamente mais tarde.");
        }
    }
}
