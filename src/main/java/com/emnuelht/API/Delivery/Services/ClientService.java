package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.ClientMapper;
import com.emnuelht.API.Delivery.Component.HttpOnly;
import com.emnuelht.API.Delivery.Entity.*;
import com.emnuelht.API.Delivery.Enums.PaymentStatus;
import com.emnuelht.API.Delivery.Models.Client.Addresses.Addresses;
import com.emnuelht.API.Delivery.Models.Client.Cart.CartItem;
import com.emnuelht.API.Delivery.Models.Client.Client;
import com.emnuelht.API.Delivery.Models.Client.Order.Order;
import com.emnuelht.API.Delivery.Repository.*;
import com.emnuelht.API.Delivery.Request.Client.EditClientRequest;
import com.emnuelht.API.Delivery.Request.Client.InUpAddressRequest;
import com.emnuelht.API.Delivery.Request.Client.OrderCancelRequest;
import com.emnuelht.API.Delivery.Request.IdRequest;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    // Service
    private final ValidationService validationService;
    private final TokenService tokenService;
    private final DecryptionService decryptionService;
    private final EventLogService eventLogService;
    private final AuditLogService auditLogService;
    // Repository
    private final ClientRepository clientRepository;
    private final AddressesRepository addressesRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    // Mapper
    private final ClientMapper clientMapper;
    //  HttpOnly
    private final HttpOnly httpOnly;

    public ClientService(
            ValidationService validationService,
            TokenService tokenService,
            ClientRepository clientRepository,
            ClientMapper clientMapper,
            DecryptionService decryptionService,
            AddressesRepository addressesRepository,
            HttpOnly httpOnly,
            ProductRepository productRepository,
            CartRepository cartRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            EventLogService eventLogService,
            AuditLogService auditLogService
    ) {
        this.validationService = validationService;
        this.tokenService = tokenService;
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.decryptionService = decryptionService;
        this.addressesRepository = addressesRepository;
        this.httpOnly = httpOnly;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.eventLogService = eventLogService;
        this.auditLogService = auditLogService;
    }

    public ResponseEntity<?> getDetails(String token) throws Exception {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error());
        }

        ClientEntity client = optional.get();
        Client clientDTO = clientMapper.toDTO(client);

        List<AddressesEntity> addressesEntityList = addressesRepository.addressesByOwnerId(id);
        List<Addresses> addressesList = addressesEntityList.stream().map(entity -> {
            try {
                return clientMapper.entityToAddress(entity);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).toList();
        clientDTO.setAddresses(addressesList);

        return ResponseEntity.ok(HttpResponse.success(clientDTO));
    }

    public ResponseEntity<?> deletePermanent(String token, HttpServletResponse response) {
        Optional<ResponseEntity<?>> result = validationService.validationToken(token);
        if (result.isPresent()) {
            return result.get();
        }
        
        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error());
        }

        ClientEntity client = optional.get();

        // Soft delete: bloquear login e invalidar credenciais, preservando o registro para histórico
        client.setBlocked(true);
        client.setCode(null);
        client.setEmailVerified(false);
        client.setEmailHash(null);
        client.setCpfHash(null);
        client.setPassword("DELETED-" + java.util.UUID.randomUUID());

        clientRepository.save(client);

        eventLogService.logEvent(
            "WARN",
            "ClientService.deletePermanent",
            "Exclusão permanente de cliente",
            "Cliente ID: " + id,
            id
        );
        auditLogService.createLog(
            id,
            "DELETE_PERMANENT",
            "CLIENT",
            "Exclusão permanente de cliente",
            "Cliente ID: " + id,
            "SUCCESS"
        );

        httpOnly.removeRefreshTokenCookie(response, "client");

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> edit(String token, EditClientRequest request) throws Exception {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error());
        }

        ClientEntity dataClient = optional.get();
        String emailDecrypted = decryptionService.decryptEmail(dataClient.getEmail());

        ClientEntity entity = clientMapper.editRequestToEntity(request, dataClient);

        if (!emailDecrypted.equals(request.getEmail())) {
            entity.setEmailVerified(false);
        }

        clientRepository.save(entity);

        eventLogService.logEvent(
            "INFO",
            "ClientService.edit",
            "Edição de dados do cliente",
            "Cliente ID: " + id + ", Dados: " + request,
            id
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> addressInUp(String token, InUpAddressRequest request) throws Exception {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error());
        }

        AddressesEntity entity = new AddressesEntity();
        if (request.getId() != null) {
            Optional<AddressesEntity> optionalAddressesEntity = addressesRepository.findById(decryptionService.decryptId(request.getId()));
            if (optionalAddressesEntity.isPresent()) {
                entity = optionalAddressesEntity.get();
            }
        }

        AddressesEntity addressesEntity = clientMapper.inUpAddress(request, entity, id);
        addressesRepository.save(addressesEntity);

        eventLogService.logEvent(
            "INFO",
            "ClientService.addressInUp",
            "Inserção/Atualização de endereço do cliente",
            "Cliente ID: " + id + ", Endereço: " + request,
            id
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> addressDelete(String token, IdRequest request) throws Exception {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return response.get();
        }

        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error());
        }

        Optional<AddressesEntity> optionalAddressesEntity = addressesRepository.findById(decryptionService.decryptId(request.getId()));
        if (optionalAddressesEntity.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Endereço inexistente!"));
        }

        addressesRepository.delete(optionalAddressesEntity.get());

        eventLogService.logEvent(
            "INFO",
            "ClientService.addressDelete",
            "Remoção de endereço do cliente",
            "Cliente ID: " + id + ", Endereço ID: " + request.getId(),
            id
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> addProductCart(String token, IdRequest request) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Verifica se produto existe
        Optional<ProductEntity> optionalProduct = productRepository.findById(request.getId());
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Produto inexistente!"));
        }

        ProductEntity product = optionalProduct.get();

        // Verifica se produto já está no carrinho
        Optional<CartEntity> existingCart = cartRepository.findByProductIdAndClientId(request.getId(), client.getId());

        CartEntity cart;
        if (existingCart.isPresent()) {
            // Se já existe, incrementa quantidade
            cart = existingCart.get();
            cart.setQuantity(cart.getQuantity() + 1);
        } else {
            // Se não existe, cria novo item
            cart = clientMapper.addProductCart(product, client);
        }

        cartRepository.save(cart);

        eventLogService.logEvent(
            "INFO",
            "ClientService.addProductCart",
            "Adição de produto ao carrinho",
            "Cliente ID: " + client.getId() + ", Produto ID: " + request.getId(),
            client.getId()
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> plusProductCart(String token, IdRequest request) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca item no carrinho
        Optional<CartEntity> optionalCart = cartRepository.findByProductIdAndClientId(request.getId(), client.getId());
        if (optionalCart.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Item não encontrado no carrinho!"));
        }

        CartEntity cart = optionalCart.get();
        cart.setQuantity(cart.getQuantity() + 1);

        cartRepository.save(cart);

        eventLogService.logEvent(
            "INFO",
            "ClientService.plusProductCart",
            "Incremento de quantidade de produto no carrinho",
            "Cliente ID: " + client.getId() + ", Produto ID: " + request.getId(),
            client.getId()
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> lessProductCart(String token, IdRequest request) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca item no carrinho
        Optional<CartEntity> optionalCart = cartRepository.findByProductIdAndClientId(request.getId(), client.getId());
        if (optionalCart.isEmpty()) {
            System.out.println("ERROR");
            return ResponseEntity.ok(HttpResponse.error("Item não encontrado no carrinho!"));
        }

        CartEntity cart = optionalCart.get();

        // Se quantidade = 1, remove do carrinho ao invés de decrementar
        if (cart.getQuantity() <= 1) {
            cartRepository.delete(cart);
            return ResponseEntity.ok(HttpResponse.success("Item removido do carrinho!"));
        }

        cart.setQuantity(cart.getQuantity() - 1);
        cartRepository.save(cart);

        eventLogService.logEvent(
            "INFO",
            "ClientService.lessProductCart",
            "Decremento de quantidade de produto no carrinho",
            "Cliente ID: " + client.getId() + ", Produto ID: " + request.getId(),
            client.getId()
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> deleteProductCart(String token, IdRequest request) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca item no carrinho
        Optional<CartEntity> optionalCart = cartRepository.findByProductIdAndClientId(request.getId(), client.getId());
        if (optionalCart.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Item não encontrado no carrinho!"));
        }

        cartRepository.delete(optionalCart.get());

        eventLogService.logEvent(
            "INFO",
            "ClientService.deleteProductCart",
            "Remoção de produto do carrinho",
            "Cliente ID: " + client.getId() + ", Produto ID: " + request.getId(),
            client.getId()
        );

        return ResponseEntity.ok(HttpResponse.success("Item removido do carrinho!"));
    }

    public ResponseEntity<?> myOrders(String token) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca os pedidos
        List<OrderEntity> orderEntityList = orderRepository.findMyOrdersByClientId(client.getId());
        List<Order> orderList = orderEntityList.stream().map(clientMapper::entityOrderToOrder).toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    public ResponseEntity<?> myOrdersSearch(String token, String search) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        byte[] bytes = Base64.getDecoder().decode(search);
        String searchString = new String(bytes);

        // Verifica se é busca por data (dd/mm/aaaa) ou número de pedido
        if (searchString.matches("\\d{1,2}/\\d{1,2}/\\d{4}.*")) {
            // É uma data - busca pedidos de uma data específica, não apenas hoje
            return searchTodayByDate(client.getId(), searchString);
        }

        // Busca os pedidos
        List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByClientIdAndSearch(
                client.getId(),
                searchString
        );
        List<Order> orderList = orderEntityList.stream().map(clientMapper::entityOrderToOrder).toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    private ResponseEntity<?> searchTodayByDate(String clientId, String dateString) {
        try {
            // Parse da data: dd/mm/aaaa
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate searchDate = LocalDate.parse(dateString.substring(0, 10), formatter);

            // Busca por data específica (não apenas hoje)
            List<OrderEntity> orderEntityList = orderRepository.findOrdersAllByClientIdAndDate(clientId, searchDate);
            List<Order> orderList = orderEntityList.stream()
                    .map(clientMapper::entityOrderToOrder)
                    .toList();

            return ResponseEntity.ok(HttpResponse.success(orderList));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(new HttpResponse<>(false, "Formato de data inválido. Use dd/mm/aaaa"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new HttpResponse<>(false, "Erro ao buscar pedidos"));
        }
    }

    public ResponseEntity<?> orders(String token) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca os pedidos
        List<OrderEntity> orderEntityList = orderRepository.findOrdersByClientId(client.getId());
        List<Order> orderList = orderEntityList.stream().map(clientMapper::entityOrderToOrder).toList();

        return ResponseEntity.ok(HttpResponse.success(orderList));
    }

    public ResponseEntity<?> order(String token, String orderId) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca o pedido específico
        Optional<OrderEntity> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Pedido não encontrado!"));
        }

        OrderEntity orderEntity = optionalOrder.get();

        // Verifica se o pedido pertence ao cliente autenticado
        if (!orderEntity.getClientId().equals(client.getId())) {
            return ResponseEntity.ok(HttpResponse.error("Acesso negado!"));
        }

        Order order = clientMapper.entityOrderToOrder(orderEntity);
        return ResponseEntity.ok(HttpResponse.success(order));
    }

    public ResponseEntity<?> orderCancel(String token, String orderId, OrderCancelRequest request) {
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca o pedido
        Optional<OrderEntity> optionalOrderEntity = orderRepository.findById(orderId);
        if (optionalOrderEntity.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("Pedido não encontrado!"));
        }

        // Busca o pagamento
        Optional<PaymentEntity> optionalPaymentEntity = paymentRepository.findByOrderId(optionalOrderEntity.get().getId());
        if (optionalPaymentEntity.isEmpty()) {
            return ResponseEntity.ok(HttpResponse.error("O pagamento não foi encontrado!"));
        }

        OrderEntity orderEntity = optionalOrderEntity.get();
        PaymentEntity paymentEntity = optionalPaymentEntity.get();

        orderEntity.setPaymentStatus(PaymentStatus.CANCELLED.toString());
        orderEntity.setStatus(PaymentStatus.CANCELLED.toString());
        orderRepository.save(orderEntity);

        eventLogService.logEvent(
            "INFO",
            "ClientService.orderCancel",
            request.getMessage(),
            "Cliente ID: " + client.getId() + ", Pedido ID: " + orderId,
            client.getId()
        );
        auditLogService.createLog(
            client.getId(),
            "ORDER_CANCEL",
            "ORDER",
            request.getMessage(),
            "Pedido ID: " + orderId,
            "SUCCESS"
        );

        paymentEntity.setStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(paymentEntity);

        eventLogService.logEvent(
            "INFO",
            "ClientService.orderCancel",
            "Atualização de status de pagamento para CANCELLED",
            "Pedido ID: " + orderId + ", Pagamento ID: " + paymentEntity.getId(),
            client.getId()
        );
        auditLogService.createLog(
            client.getId(),
            "PAYMENT_STATUS_UPDATE",
            "PAYMENT",
            "Atualização de status de pagamento para CANCELLED",
            "Pagamento ID: " + paymentEntity.getId(),
            "SUCCESS"
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    /**
     * Lista todos os itens do carrinho do cliente
     *
     * @param token Access token
     * @return Lista de itens do carrinho
     */
    public ResponseEntity<?> getAllCartItems(String token) {
        // Validação comum
        ClientEntity client = validateClientFromToken(token);
        if (client == null) {
            return ResponseEntity.ok(HttpResponse.error("Cliente não autenticado!"));
        }

        // Busca todos os itens do carrinho do cliente
        List<CartEntity> listCartEntity = cartRepository.findAllByClientId(client.getId());

        // Converte para DTO
        List<CartItem> listCartItem = listCartEntity.stream().map(clientMapper::entityCartToCartItem).toList();

        return ResponseEntity.ok(HttpResponse.success(listCartItem));
    }

    /**
     * Método auxiliar para validar token e retornar cliente
     *
     * @param token Access token
     * @return ClientEntity ou null se inválido
     */
    private ClientEntity validateClientFromToken(String token) {
        Optional<ResponseEntity<?>> response = validationService.validationToken(token);
        if (response.isPresent()) {
            return null;
        }

        String id = tokenService.extractIdToken(token);
        Optional<ClientEntity> optional = clientRepository.findById(id);

        return optional.orElse(null);
    }
}
