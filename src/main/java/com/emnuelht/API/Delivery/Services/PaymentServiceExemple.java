//package com.emnuelht.API.Delivery.Services;
//
//import com.emnuelht.API.Delivery.Component.JwtUtil;
//import com.emnuelht.API.Delivery.Entity.*;
//import com.emnuelht.API.Delivery.Enums.PaymentMethod;
//import com.emnuelht.API.Delivery.Enums.PaymentStatus;
//import com.emnuelht.API.Delivery.Exception.BusinessException;
//import com.emnuelht.API.Delivery.Models.PagBank.Customer;
//import com.emnuelht.API.Delivery.Request.PagBank.CreatePixRequest;
//import com.emnuelht.API.Delivery.Request.PagBank.OrderRequest;
//import com.emnuelht.API.Delivery.Request.PixPaymentRequest;
//import com.emnuelht.API.Delivery.Repository.*;
//
//import com.google.gson.JsonArray;
//import com.google.gson.JsonObject;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.Random;
//import java.util.stream.Collectors;
//
//@Service
//public class PaymentService {
//    // Repository
//    private final ClientRepository clientRepository;
//    private final CartRepository cartRepository;
//    private final StoreRepository storeRepository;
//    private final UserRepository userRepository;
//    private final PaymentRepository paymentRepository;
//    private final OrderRepository orderRepository;
//    private final OrderItemRepository orderItemRepository;
//    // Template
//    private final StringRedisTemplate redisTemplate;
//    // Service
////    private final MercadoPagoService mercadoPagoService;
//    private final DecryptionService decryptionService;
//    private final ValidationService validationService;
//    // Util
//    private final JwtUtil jwtUtil;
//
//    public PaymentService(
//            ClientRepository clientRepository,
//            CartRepository cartRepository,
//            StoreRepository storeRepository,
//            StringRedisTemplate redisTemplate,
//            UserRepository userRepository,
//            PaymentRepository paymentRepository,
//            DecryptionService decryptionService,
//            ValidationService validationService,
//            JwtUtil jwtUtil,
//            OrderRepository orderRepository,
//            OrderItemRepository orderItemRepository) {
//        this.clientRepository = clientRepository;
//        this.cartRepository = cartRepository;
//        this.storeRepository = storeRepository;
//        this.redisTemplate = redisTemplate;
//        this.userRepository = userRepository;
//        this.paymentRepository = paymentRepository;
//        this.decryptionService = decryptionService;
//        this.validationService = validationService;
//        this.jwtUtil = jwtUtil;
//        this.orderRepository = orderRepository;
//        this.orderItemRepository = orderItemRepository;
//    }
//
//    public ResponseEntity<?> createPixPayment(String token, PixPaymentRequest request,
//            HttpServletRequest httpServletRequest) {
//        try {
//            Optional<ResponseEntity<?>> response = validationService.validationToken(token);
//            if (response.isPresent()) {
//                return response.get();
//            }
//
//            String clientId = jwtUtil.extractId(token);
//
//            // Buscar cliente
//            ClientEntity client = clientRepository.findById(clientId)
//                    .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
//
//            // checkPaymentRateLimit(client.getId());
//
//            // Buscar carrinhos do cliente
//            List<CartEntity> carts = cartRepository.findAllByClientId(clientId);
//
//            if (carts.isEmpty()) {
//                throw new RuntimeException("Carrinho vazio");
//            }
//
//            // Extrair id da loja para obter o id do usuario
//            String extractIdStore = carts.get(0).getProduct().getStore().getId();
//
//            StoreEntity resultStore = storeRepository.findById(extractIdStore)
//                    .orElseThrow(() -> new RuntimeException("Loja não encontrada!"));
//
//            // Extrair id do usuário dono do produto e calcular valor total
//            String extractIdUser = resultStore.getUser().getId();
//
//            userRepository.findById(extractIdUser)
//                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
//
//            Random random = new Random();
//            long randomNumber = 10000000000L + random.nextLong(90000000000L);
//            String idTransaction = String.valueOf(randomNumber); // vai vir do mp futuramente
//
//            BigDecimal subTotal = carts.stream()
//                    .map(cart -> cart.getPriceAtTime().multiply(BigDecimal.valueOf(cart.getQuantity())))
//                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//            BigDecimal deliveryFee = resultStore.getDeliveryFee() != null ? resultStore.getDeliveryFee()
//                    : BigDecimal.ZERO;
//
//            BigDecimal threshold = resultStore.getFreeDeliveryThreshold() != null
//                    ? resultStore.getFreeDeliveryThreshold()
//                    : BigDecimal.ZERO;
//
//            boolean qualifiesForFreeDelivery = subTotal.compareTo(BigDecimal.ZERO) > 0
//                    && threshold.compareTo(BigDecimal.ZERO) > 0 && subTotal.compareTo(threshold) > 0;
//
//            BigDecimal total = qualifiesForFreeDelivery ? subTotal : subTotal.add(deliveryFee);
//
//            // Montar detalhes dos itens para descrição e payload
//            JsonArray jsonElements = new JsonArray();
//            for (CartEntity cart : carts) {
//                JsonObject jsonObject = new JsonObject();
//                jsonObject.addProperty("product_name", cart.getProduct().getName());
//                jsonObject.addProperty("quantity", cart.getQuantity());
//                jsonObject.addProperty("price_at_time",
//                        cart.getPriceAtTime().setScale(2, RoundingMode.HALF_UP).toString());
//                jsonElements.add(jsonObject);
//            }
//
//            BigDecimal totalAmount = total.setScale(2, RoundingMode.HALF_UP);
//            String itemsDesc = carts.stream()
//                    .map(cart -> cart.getProduct().getName() + " x" + cart.getQuantity())
//                    .collect(Collectors.joining(", "));
//            String description = "Pedido: " + itemsDesc + " — Total: R$ " + totalAmount.toString();
//            String remoteAdr = httpServletRequest.getRemoteAddr();
//
//            if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
//                throw new RuntimeException("Ocorreu um erro ao processar o valor");
//            }
//
//            // Criar pedido no PagBank
//            Customer customer = new Customer();
//            customer.setName(client.getName());
//            customer.setEmail(client.getEmail());
//            customer.setTaxId(client.getCpf());
//
//            List<OrderRequest.Item> orderItems = new ArrayList<>();
//            for (CartEntity cart : carts) {
//                OrderRequest.Item item = new OrderRequest.Item();
//                item.setName(cart.getProduct().getName());
//                item.setQuantity(cart.getQuantity());
//                int unitAmount = cart.getPriceAtTime()
//                        .multiply(BigDecimal.valueOf(100))
//                        .setScale(0, RoundingMode.HALF_UP)
//                        .intValue();
//                item.setUnitAmount(unitAmount);
//                orderItems.add(item);
//            }
//
//            OrderRequest orderRequest = new OrderRequest();
//            orderRequest.setReferenceId(idTransaction);
//            orderRequest.setCustomer(customer);
//            orderRequest.setItems(orderItems);
//            orderRequest.setNotificationUrls(List.of("https://seusite.com/webhooks/pagbank"));
//
//            CreatePixRequest pixRequest = new CreatePixRequest();
//            CreatePixRequest.Charge charge = new CreatePixRequest.Charge();
//            charge.setReferenceId("pix_" + idTransaction);
//
//            CreatePixRequest.Amount amount = new CreatePixRequest.Amount();
//            amount.setValue(totalAmount.multiply(BigDecimal.valueOf(100))
//                    .setScale(0, RoundingMode.HALF_UP)
//                    .intValue());
//            amount.setCurrency("BRL");
//
//            CreatePixRequest.PaymentMethod paymentMethod = new CreatePixRequest.PaymentMethod();
//            paymentMethod.setType("PIX");
//
//            charge.setAmount(amount);
//            charge.setPaymentMethod(paymentMethod);
//            pixRequest.setCharges(List.of(charge));
//
//            // Salvar pedido e pagamento no banco de dados
//            OrderEntity orderEntity = new OrderEntity();
//            orderEntity.setOrderNumber(idTransaction);
//            orderEntity.setClient(client);
//            orderEntity.setStore(resultStore);
//            orderEntity.setStatus(PaymentStatus.PENDING.toString());
//            orderEntity.setPaymentMethod(PaymentMethod.PIX.toString());
//            orderEntity.setPaymentStatus(PaymentStatus.PENDING.toString());
//            orderEntity.setSubtotal(subTotal);
//            orderEntity.setDeliveryFee(deliveryFee);
//            orderEntity.setTotal(total);
//            orderEntity.setDeliveryAddress("Um endereço aleatorio"); // Vai vir do request futuramente
//            orderRepository.save(orderEntity);
//
//            // Salvar itens do pedido
//            for (CartEntity cart : carts) {
//                OrderItemEntity orderItemEntity = new OrderItemEntity();
//                orderItemEntity.setOrder(orderEntity);
//                orderItemEntity.setProduct(cart.getProduct());
//                orderItemEntity.setName(cart.getProduct().getName());
//                orderItemEntity.setQuantity(cart.getQuantity());
//                orderItemEntity.setPriceAtTime(cart.getPriceAtTime());
//                orderItemEntity.setDescription(cart.getDescription());
//                orderItemRepository.save(orderItemEntity);
//            }
//
//            // Salvar pagamento
//            PaymentEntity paymentEntity = new PaymentEntity();
//            paymentEntity.setClient(client);
//            paymentEntity.setOrder(orderEntity);
//            paymentEntity.setPaymentMethod(PaymentMethod.PIX);
//            paymentEntity.setStatus(PaymentStatus.PENDING);
//            paymentEntity.setAmount(total);
//            paymentEntity.setTransactionId(orderId);
//            paymentEntity.setInstallments(1);
//            paymentEntity.setDescription(description);
//            paymentEntity.setToken(""); // Vai ser gerado pelo mp futuramente
//            paymentEntity.setStatementDescriptor(
//                    resultStore.getName() != null ? formatStoreName(resultStore.getName()) : ""); // Nome da loja
//                                                                                                  // formatado
//            paymentEntity.setPaymentGateway("PagBank"); // PagBank
//            paymentEntity.setCurrency("BRL"); // BRL
//            paymentEntity.setErrorMessage(null);
//            paymentEntity.setIpAddress(remoteAdr);
//            paymentEntity.setRawResponse(pixResponse != null ? pixResponse.toString() : null);
//
//            // Salvar no repositório
//            paymentRepository.save(paymentEntity);
//
//            // Limpar carrinho
//            for (CartEntity cart : carts) {
//                cartRepository.delete(cart);
//            }
//
//            System.out.println(pixResponse);
//            // Teste de criação de pagamento via Mercado Pago
//            return ResponseEntity.ok(pixResponse);
//            // jsonElements = new JsonArray();
//            // BigDecimal amount = BigDecimal.ZERO;
//            // List<PaymentItemRequest> items = new ArrayList<>();
//            // for (CartEntity cart : carts) {
//            // items.add(PaymentItemRequest.builder()
//            // .id(cart.getProduct().getId())
//            // .title(cart.getProduct().getName())
//            // .description(cart.getProduct().getDescription())
//            // .categoryId(cart.getProduct().getCategory()) // <-- aqui!
//            // .quantity(cart.getQuantity())
//            // .unitPrice(cart.getPriceAtTime())
//            // .build());
//
//            // JsonObject jsonObject = new JsonObject();
//            // jsonObject.addProperty("product_name", cart.getProduct().getName());
//            // jsonObject.addProperty("product_description",
//            // cart.getProduct().getDescription());
//            // jsonObject.addProperty("product_category", cart.getProduct().getCategory());
//            // jsonObject.addProperty("product_amount", cart.getProduct().getAmount());
//            // jsonObject.addProperty("product_user_id", extractIdUser);
//            // jsonObject.addProperty("quantity", cart.getQuantity());
//            // jsonObject.addProperty("price_at_time", cart.getPriceAtTime());
//            // jsonElements.add(jsonObject);
//
//            // System.out.println("PRECO:" + cart.getPriceAtTime());
//            // System.out.println("Quantidade: " + cart.getQuantity());
//            // BigDecimal subtotal =
//            // cart.getPriceAtTime().multiply(BigDecimal.valueOf(cart.getQuantity()));
//            // amount = amount.add(subtotal);
//            // }
//            // List<String> names = carts.stream()
//            // .map(cart -> cart.getProduct().getName())
//            // .collect(Collectors.toList());
//            // description = "Pedido: " + String.join(", ", names);
//
//            // BigDecimal juros = BigDecimal.valueOf(0.0099);
//            // totalAmount = amount.add(amount.multiply(juros));
//
//            // // Buscar loja do usuário
//            // store = storeRepository.findByUserId(extractIdUser)
//            // .orElseThrow(() -> new RuntimeException("Loja não encontrada"));
//
//            // // Obter access token via OAuth
//            // String[] configMP = oAuthService.getUserAccessToken(extractIdUser);
//            // String accessToken = configMP[0];
//            // MercadoPagoConfig.setAccessToken(accessToken);
//
//            // // Log para debug
//            // System.out.println("AccessToken: " + accessToken);
//            // System.out.println("Amount: " + totalAmount);
//            // System.out.println("First Name: " + req.getFirstName());
//            // System.out.println("Last Name: " + req.getLastName());
//            // System.out.println("Email: " + req.getEmail());
//            // System.out.println("Description: " + description);
//            // System.out.println("Number: " + req.getCpf());
//            // System.out.println("Store Name: " + store.getName());
//
//            // if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
//            // throw new RuntimeException("Ocorreu um erro ao processar o valor");
//            // }
//
//            // PaymentClient paymentClient = new PaymentClient();
//
//            // PaymentPayerRequest payer = PaymentPayerRequest.builder()
//            // .email(req.getEmail())
//            // .firstName(req.getFirstName())
//            // .lastName(req.getLastName())
//            // .identification(
//            // IdentificationRequest.builder()
//            // .type("CPF")
//            // .number(req.getCpf())
//            // .build()
//            // )
//            // .build();
//
//            // BigDecimal valor = totalAmount.setScale(2, RoundingMode.HALF_UP);
//
//            // PaymentEntity paymentEntity = new PaymentEntity();
//            // paymentEntity.setClient(client);
//            // paymentEntity.setPaymentMethod(PaymentMethod.PIX);
//            // paymentEntity.setOrder();
//            // paymentEntity.setAmount(totalAmount);
//            // paymentEntity.setInstallments(1);
//            // paymentEntity.setDescription(description);
//            // paymentEntity.setToken("");
//            // paymentEntity.setStatementDescriptor(store.getName() != null ?
//            // formatStoreName(store.getName()) : "");
//            // paymentEntity.setPaymentGateway("MercadoPago");
//            // paymentEntity.setCurrency("BRL");
//            // paymentEntity.setIpAddress(remoteAdr);
//            // paymentEntity.setErrorMessage(null);
//            // paymentEntity.setStatus(CartStatus.PENDING.name());
//            // paymentRepository.save(paymentEntity);
//
//            // PaymentAdditionalInfoRequest additionalInfo =
//            // PaymentAdditionalInfoRequest.builder()
//            // .items(items)
//            // .build();
//
//            // PaymentCreateRequest paymentCreateRequest = PaymentCreateRequest.builder()
//            // .transactionAmount(valor)
//            // .description(description)
//            // .paymentMethodId("pix")
//            // .externalReference(paymentEntity.getId())
//            // .statementDescriptor(store.getName() != null ?
//            // formatStoreName(store.getName()) : "")
//            // .payer(payer)
//            // .additionalInfo(additionalInfo)
//            // .build();
//
//            // Payment payment = paymentClient.create(paymentCreateRequest);
//
//            // paymentEntity.setTransactionId(payment.getId().toString());
//            // paymentEntity.setStatus(payment.getStatus());
//            // paymentRepository.save(paymentEntity);
//
//            // System.out.println("STATUS DO PAYMENT: " + payment.getStatus());
//
//            // auditLogService.createLog(idClient, "TRANSACTION", "Pagamento pix",
//            // description, "SUCCESS");
//
//            // for (CartEntity cart : carts) {
//            // cartRepository.delete(cart);
//            // auditLogService.createLog(
//            // cart.getId(),
//            // "DELETANDO ITEM CART",
//            // "Status do item do carrinho atualizado para '" + CartStatus.PENDING.name() +
//            // "'",
//            // String.format("Produto: %s, Quantidade: %d, Cliente: %s",
//            // cart.getProduct().getName(), cart.getQuantity(), cart.getClient().getName()),
//            // "SUCCESS"
//            // );
//            // }
//
//            // return new PixPaymentResponse(
//            // payment.getId(),
//            // payment.getStatus(),
//            // payment.getPointOfInteraction().getTransactionData().getQrCode(),
//            // payment.getPointOfInteraction().getTransactionData().getQrCodeBase64()
//            // );
//            // } catch (MPApiException e) {
//            // paymentPixSave(client, req, user, jsonElements, totalAmount, null,
//            // description, store, remoteAdr,
//            // e.getMessage(), "FAILED");
//            // auditLogService.createLog(idClient, "TRANSACTION", e.getMessage(),
//            // e.getApiResponse().getContent(),
//            // "FAILED");
//            // throw new BusinessException("Não foi possível processar o pagamento. Tente
//            // novamente");
//        } catch (RuntimeException e) {
//            // paymentPixSave(client, req, user, jsonElements, totalAmount, null,
//            // description, store, remoteAdr,
//            // e.getMessage(), "FAILED");
//            // auditLogService.createLog(idClient, "TRANSACTION", "Erro de negócio",
//            // e.getMessage(), "FAILED");
//            throw new BusinessException(e.getMessage());
//        }
//    }
//
//    // public CardPaymentResponse createCardPayment(CardPaymentRequest req, String
//    // idClient, String remoteAdr) {
//    // ClientEntity client = null;
//    // UserEntity user = null;
//    // JsonArray jsonElements = new JsonArray();
//    // BigDecimal totalAmountParcel = BigDecimal.ZERO;
//    // StoreEntity store = null;
//    //
//    // try {
//    // // Buscar cliente
//    // client = clientRepository.findById(idClient)
//    // .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
//    //
//    // checkPaymentRateLimit(client.getId());
//    //
//    // // Buscar carrinhos do cliente
//    // List<CartEntity> carts = cartRepository.findByClientId(idClient).stream()
//    // .filter(Optional::isPresent)
//    // .map(Optional::get)
//    // .toList();
//    //
//    // if (carts.isEmpty()) {
//    // throw new RuntimeException("Carrinho vazio");
//    // }
//    //
//    // // Extrair id do usuário dono do produto e calcular valor total
//    // String extractIdUser = carts.get(0).getProduct().getUser().getId();
//    //
//    // user = userRepository.findById(extractIdUser)
//    // .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
//    //
//    // List<PaymentItemRequest> items = new ArrayList<>();
//    // jsonElements = new JsonArray();
//    // BigDecimal amount = BigDecimal.ZERO;
//    // for (CartEntity cart : carts) {
//    // items.add(PaymentItemRequest.builder()
//    // .id(cart.getProduct().getId())
//    // .title(cart.getProduct().getName())
//    // .description(cart.getProduct().getDescription())
//    // .categoryId(cart.getProduct().getCategory()) // <-- aqui!
//    // .quantity(cart.getQuantity())
//    // .unitPrice(cart.getPriceAtTime())
//    // .build());
//    //
//    // JsonObject jsonObject = new JsonObject();
//    // jsonObject.addProperty("product_name", cart.getProduct().getName());
//    // jsonObject.addProperty("product_description",
//    // cart.getProduct().getDescription());
//    // jsonObject.addProperty("product_category", cart.getProduct().getCategory());
//    // jsonObject.addProperty("product_amount", cart.getProduct().getAmount());
//    // jsonObject.addProperty("product_user_id",
//    // cart.getProduct().getUser().getId());
//    // jsonObject.addProperty("quantity", cart.getQuantity());
//    // jsonObject.addProperty("price_at_time", cart.getPriceAtTime());
//    // jsonElements.add(jsonObject);
//    //
//    // System.out.println("PRECO:" + cart.getPriceAtTime());
//    // System.out.println("Quantidade: " + cart.getQuantity());
//    // BigDecimal subtotal =
//    // cart.getPriceAtTime().multiply(BigDecimal.valueOf(cart.getQuantity()));
//    // amount = amount.add(subtotal);
//    // }
//    // BigDecimal juros = BigDecimal.valueOf(0.2);
//    // BigDecimal totalAmount = amount.add(amount.multiply(juros));
//    //
//    // // Buscar loja do usuário
//    // store = storeRepository.findByUserId(extractIdUser)
//    // .orElseThrow(() -> new RuntimeException("Loja não encontrada"));
//    //
//    // // Obter access token via OAuth
//    // String[] configMP = oAuthService.getUserAccessToken(extractIdUser);
//    // String accessToken = configMP[0];
//    // System.out.println("ACCESS: " + accessToken);
//    // MercadoPagoConfig.setAccessToken(accessToken);
//    //
//    // String amountStr = String.format(Locale.US, "%.2f", totalAmount);
//    // String getURL = "amount=" + amountStr + "&payment_method_id=" +
//    // req.getPaymentMethodId();
//    // HttpRequest request = HttpRequest.newBuilder()
//    // .uri(URI.create("https://api.mercadopago.com/v1/payment_methods/installments?"
//    // + getURL))
//    // .header("Authorization", "Bearer " + iAccessToken)
//    // .GET()
//    // .build();
//    //
//    // HttpClient httpClient = HttpClient.newHttpClient();
//    // HttpResponse<String> response = httpClient.send(request,
//    // HttpResponse.BodyHandlers.ofString());
//    //
//    // ObjectMapper mapper = new ObjectMapper();
//    // JsonNode json = mapper.readTree(response.body());
//    //
//    // int installments = req.getInstallments();
//    // JsonNode jsonNode = json.get(0).get("payer_costs");
//    // for (JsonNode item : jsonNode) {
//    // int installmentsPayer = item.get("installments").asInt();
//    // if (req.getInstallments() == installmentsPayer) {
//    // totalAmountParcel = new BigDecimal(item.get("total_amount").asText());
//    // BigDecimal minAllowed = new
//    // BigDecimal(item.get("min_allowed_amount").asText());
//    // BigDecimal maxAllowed = new
//    // BigDecimal(item.get("max_allowed_amount").asText());
//    // if (totalAmountParcel.compareTo(minAllowed) < 0 ||
//    // totalAmountParcel.compareTo(maxAllowed) > 0) {
//    // throw new BusinessException("O valor do carrinho não está dentro dos limites
//    // permitidos para parcelamento.");
//    // }
//    // } else {
//    // installments = installmentsPayer;
//    // }
//    // }
//    //
//    // String firstName = req.getFirstName();
//    // String lastName = req.getLastName();
//    // String email = req.getEmail();
//    // String description = req.getDescription();
//    // String paymentMethodId = req.getPaymentMethodId();
//    // String type = req.getType();
//    // String number = req.getNumber();
//    // String token = req.getToken();
//    //
//    // // Log para debug
//    // System.out.println("AccessToken: " + accessToken);
//    // System.out.println("Amount: " + totalAmount);
//    // System.out.println("Amount Parcel: " + totalAmountParcel);
//    // System.out.println("Installments: " + installments);
//    // System.out.println("First Name: " + req.getFirstName());
//    // System.out.println("Last Name: " + req.getLastName());
//    // System.out.println("Email: " + req.getEmail());
//    // System.out.println("Description: " + req.getDescription());
//    // System.out.println("PaymentMethodId: " + req.getPaymentMethodId());
//    // System.out.println("Type: " + req.getType());
//    // System.out.println("Number: " + req.getNumber());
//    // System.out.println("Transaction Amount: " + req.getTransactionAmount());
//    // System.out.println("Token: " + req.getToken());
//    // System.out.println("Installments: " + req.getInstallments());
//    // System.out.println("Store Name: " + store.getName());
//    //
//    // if (totalAmountParcel.compareTo(BigDecimal.ZERO) == 0) {
//    // throw new RuntimeException("Ocorreu um erro ao processar o valor");
//    // }
//    //
//    // PaymentClient paymentClient = new PaymentClient();
//    //
//    // PaymentPayerRequest payer = PaymentPayerRequest.builder()
//    // .email(email)
//    // .firstName(firstName)
//    // .lastName(lastName)
//    // .identification(
//    // IdentificationRequest.builder()
//    // .type(type)
//    // .number(number)
//    // .build()
//    // )
//    // .build();
//    //
//    // PaymentEntity paymentEntity = new PaymentEntity();
//    // paymentEntity.setClient(client);
//    // paymentEntity.setUser(user);
//    // paymentEntity.setPaymentMethod("card");
//    // paymentEntity.setOrderDetails(jsonElements.toString());
//    // paymentEntity.setAmount(totalAmountParcel);
//    // paymentEntity.setInstallments(req.getInstallments());
//    // paymentEntity.setDescription(req.getDescription());
//    // paymentEntity.setToken(req.getToken());
//    // paymentEntity.setStatementDescriptor(store.getName() != null ?
//    // formatStoreName(store.getName()) : "");
//    // paymentEntity.setPaymentGateway("MercadoPago");
//    // paymentEntity.setCurrency("BRL");
//    // paymentEntity.setIpAddress(remoteAdr);
//    // paymentEntity.setErrorMessage(null);
//    // paymentEntity.setStatus(CartStatus.PENDING.name());
//    // paymentRepository.save(paymentEntity);
//    //
//    // PaymentAdditionalInfoRequest additionalInfo =
//    // PaymentAdditionalInfoRequest.builder()
//    // .items(items)
//    // .build();
//    //
//    // PaymentCreateRequest paymentCreateRequest = PaymentCreateRequest.builder()
//    // .transactionAmount(totalAmountParcel)
//    // .token(token)
//    // .description(description)
//    // .installments(installments)
//    // .paymentMethodId(paymentMethodId)
//    // .payer(payer)
//    // .externalReference(paymentEntity.getId())
//    // .statementDescriptor(store.getName())
//    // .additionalInfo(additionalInfo)
//    // .build();
//    //
//    // Payment payment = paymentClient.create(paymentCreateRequest);
//    //
//    // paymentEntity.setTransactionId(payment.getId().toString());
//    // paymentEntity.setStatus(payment.getStatus());
//    // paymentRepository.save(paymentEntity);
//    //
//    // String details = String.format(
//    // "paymentId=%s, valor=%.2f, formaPagamento=%s, comprador=%s, status=%s,
//    // data=%s",
//    // payment.getId(), totalAmountParcel, req.getPaymentMethodId(), firstName,
//    // payment.getStatus(), LocalDateTime.now()
//    // );
//    //
//    // auditLogService.createLog(idClient, "TRANSACTION_CARD", "Pagamento criado",
//    // details, "SUCCESS");
//    //
//    //
//    // System.out.println("Status: " + payment.getStatus());
//    // System.out.println("Status Detail: " + payment.getStatusDetail());
//    // System.out.println("payment: " + payment);
//    // System.out.println("Additional Info: " + payment.getAdditionalInfo()); // se
//    // existir
//    //
//    // return new CardPaymentResponse(
//    // payment.getId(),
//    // payment.getStatus(),
//    // payment.getStatusDetail()
//    // );
//    // } catch (MPApiException e) {
//    // paymentCardSave(client, req, user, jsonElements, totalAmountParcel, null,
//    // store, remoteAdr, e.getMessage(), "FAILED");
//    // auditLogService.createLog(idClient, "TRANSACTION_CARD", e.getMessage(),
//    // e.getApiResponse().getContent(), "FAILED");
//    // throw new BusinessException("Não foi possível processar o pagamento. Tente
//    // novamente ou use outro cartão.");
//    // } catch (RuntimeException e) {
//    // paymentCardSave(client, req, user, jsonElements, totalAmountParcel, null,
//    // store, remoteAdr, e.getMessage(), "FAILED");
//    // auditLogService.createLog(idClient, "TRANSACTION_CARD", "Erro de negócio",
//    // e.getMessage(), "FAILED");
//    // throw new BusinessException(e.getMessage());
//    // } catch (Exception e) {
//    // paymentCardSave(client, req, user, jsonElements, totalAmountParcel, null,
//    // store, remoteAdr, e.getMessage(), "FAILED");
//    // auditLogService.createLog(idClient, "TRANSACTION_CARD", "Erro interno",
//    // e.getMessage(), "FAILED");
//    // throw new BusinessException("Ocorreu um erro inesperado. Tente novamente mais
//    // tarde.");
//    // }
//    // }
//
//    public String formatStoreName(String storeName) {
//        if (storeName.isEmpty())
//            return "";
//        return storeName.length() > 22 ? storeName.substring(0, 22) : storeName;
//    }
//
//    public void checkPaymentRateLimit(String userId) {
//        String key = "payment_attempts:" + userId;
//        Long attempts = redisTemplate.opsForValue().increment(key);
//
//        if (attempts == 1) {
//            redisTemplate.expire(key, Duration.ofMinutes(10));
//        }
//
//        if (attempts > 5) {
//            throw new BusinessException("Muitas tentativas de pagamento. Tente novamente mais tarde.");
//        }
//    }
//
//    // public String cartPayments(String clientId) throws Exception {
//    // List<PaymentEntity> paymentEntityList =
//    // paymentRepository.findPendingClintId(clientId);
//    // JsonArray jsonElements = new JsonArray();
//    // for (PaymentEntity payment : paymentEntityList) {
//    // JsonObject jsonObject = new JsonObject();
//    // String idEncrypted = encryptionService.encryptId(payment.getTransactionId());
//    // jsonObject.addProperty("id", idEncrypted);
//    // jsonObject.addProperty("details", payment.getOrderDetails());
//    // jsonElements.add(jsonObject);
//    // }
//    // return jsonElements.toString();
//    // }
//
////    public Object paidItemPending(String transactionId) throws Exception {
////        String id = decryptionService.decryptId(transactionId);
////        JsonObject response = mercadoPagoService.calcStatusPayment(Long.parseLong(id), iAccessToken);
////        if (response != null) {
////            JsonObject data = response.get("point_of_interaction").getAsJsonObject().get("transaction_data")
////                    .getAsJsonObject();
////            return new PixPaymentResponse(
////                    true,
////                    Long.parseLong(id),
////                    null,
////                    data.get("qr_code").getAsString(),
////                    data.get("qr_code_base64").getAsString());
////        } else {
////            return null;
////        }
////    }
//
//    // public boolean cancelItemPending(String transactionId) throws Exception {
//    // String id = decryptionService.decryptId(transactionId);
//    // Optional<PaymentEntity> optionalPayment =
//    // paymentRepository.findByTransactionId(id);
//    // if (optionalPayment.isPresent()) {
//    // PaymentEntity payment = optionalPayment.get();
//    // payment.setStatus(CartStatus.CANCELED.name());
//    // payment.setUpdatedAt(LocalDateTime.now());
//    // mercadoPagoService.updatePaymentStatusMP(id, iAccessToken, "cancelled");
//    // paymentRepository.save(payment);
//    // return true;
//    // }
//    // return false;
//    // }
//
//    // public void paymentPixSave(
//    // ClientEntity client,
//    // PixPaymentRequest req,
//    // UserEntity user,
//    // JsonArray jsonElements,
//    // BigDecimal totalAmount,
//    // String transactionId,
//    // String description,
//    // StoreEntity store,
//    // String remoteAdr,
//    // String error,
//    // String status // "SUCCESS" ou "FAILED"
//    // ) {
//    // PaymentEntity paymentEntity = new PaymentEntity();
//    // paymentEntity.setClient(client);
//    // paymentEntity.setUser(user);
//    // paymentEntity.setPaymentMethod("pix");
//    // paymentEntity.setStatus(status);
//    // paymentEntity.setOrderDetails(jsonElements != null ? jsonElements.toString()
//    // : null);
//    // paymentEntity.setAmount(totalAmount != null ? totalAmount : BigDecimal.ZERO);
//    // paymentEntity.setTransactionId(transactionId);
//    // paymentEntity.setInstallments(1);
//    // paymentEntity.setDescription(description);
//    // paymentEntity.setToken("");
//    // paymentEntity.setStatementDescriptor(
//    // store != null && store.getName() != null ? formatStoreName(store.getName()) :
//    // "");
//    // paymentEntity.setPaymentGateway("MercadoPago");
//    // paymentEntity.setCurrency("BRL");
//    // paymentEntity.setIpAddress(remoteAdr);
//    // paymentEntity.setErrorMessage(error);
//    //
//    // paymentRepository.save(paymentEntity);
//    // }
//    //
//    // public void paymentCardSave(
//    // ClientEntity client,
//    // CardPaymentRequest req,
//    // UserEntity user,
//    // JsonArray jsonElements,
//    // BigDecimal totalAmountParcel,
//    // String transactionId,
//    // StoreEntity store,
//    // String remoteAdr,
//    // String error,
//    // String status // "SUCCESS" ou "FAILED"
//    // ) {
//    // PaymentEntity paymentEntity = new PaymentEntity();
//    // paymentEntity.setClient(client);
//    // paymentEntity.setUser(user);
//    // paymentEntity.setPaymentMethod("card");
//    // paymentEntity.setStatus(status);
//    // paymentEntity.setOrderDetails(jsonElements != null ? jsonElements.toString()
//    // : null);
//    // paymentEntity.setAmount(totalAmountParcel != null ? totalAmountParcel :
//    // BigDecimal.ZERO);
//    // paymentEntity.setTransactionId(transactionId);
//    // paymentEntity.setInstallments(req != null ? req.getInstallments() : 0);
//    // paymentEntity.setDescription(req != null ? req.getDescription() : null);
//    // paymentEntity.setToken(req != null ? req.getToken() : null);
//    // paymentEntity.setStatementDescriptor(
//    // store != null && store.getName() != null ? formatStoreName(store.getName()) :
//    // "");
//    // paymentEntity.setPaymentGateway("MercadoPago");
//    // paymentEntity.setCurrency("BRL");
//    // paymentEntity.setIpAddress(remoteAdr);
//    // paymentEntity.setErrorMessage(error);
//    // paymentRepository.save(paymentEntity);
//    // }
//}
