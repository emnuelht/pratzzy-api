package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Request.Client.EditClientRequest;
import com.emnuelht.API.Delivery.Request.Client.InUpAddressRequest;
import com.emnuelht.API.Delivery.Request.Client.OrderCancelRequest;
import com.emnuelht.API.Delivery.Request.IdRequest;
import com.emnuelht.API.Delivery.Services.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
public class ClientController {
    // Service
    private final ClientService clientService;
    private final ErrorsRequestService errorsRequestService;

    public ClientController(ClientService clientService, ErrorsRequestService errorsRequestService) {
        this.clientService = clientService;
        this.errorsRequestService = errorsRequestService;
    }

    @GetMapping
    public ResponseEntity<?> getClient(@RequestHeader("Authorization") String authorizationHeader) throws Exception {
        String token = authorizationHeader.substring(7);
        return clientService.getDetails(token);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteClient(@RequestHeader("Authorization") String authorizationHeader, HttpServletResponse response) {
        String token = authorizationHeader.substring(7);
        return clientService.deletePermanent(token, response);
    }

    @PutMapping("/edit")
    public ResponseEntity<?> editClient(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody EditClientRequest request,
            BindingResult bindingResult
    ) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.edit(token, request);
    }

    @PutMapping("/address/in-up")
    public ResponseEntity<?> addressInUp(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody InUpAddressRequest request,
            BindingResult bindingResult
    ) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.addressInUp(token, request);
    }

    @DeleteMapping("/address/delete")
    public ResponseEntity<?> addressDelete(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.addressDelete(token, request);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<?> myOrders(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return clientService.myOrders(token);
    }

    @GetMapping("/my-orders/{search}")
    public ResponseEntity<?> myOrders(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String search
    ) {
        String token = authorizationHeader.substring(7);
        return clientService.myOrdersSearch(token, search);
    }

    @GetMapping("/orders")
    public ResponseEntity<?> orders(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return clientService.orders(token);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> order(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String orderId
    ) {
        String token = authorizationHeader.substring(7);
        return clientService.order(token, orderId);
    }

    @PutMapping("/order/{orderId}/cancel")
    public ResponseEntity<?> orderCancel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String orderId,
            @Valid @RequestBody OrderCancelRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.orderCancel(token, orderId, request);
    }

    /**
     * Adiciona um produto ao carrinho
     * Se o produto já existe, incrementa a quantidade
     */
    @PutMapping("/cart/add")
    public ResponseEntity<?> cartAdd(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.addProductCart(token, request);
    }

    /**
     * Incrementa a quantidade de um produto no carrinho
     */
    @PutMapping("/cart/plus")
    public ResponseEntity<?> cartPlus(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.plusProductCart(token, request);
    }

    /**
     * Decrementa a quantidade de um produto no carrinho
     * Se quantidade = 1, remove o item
     */
    @PutMapping("/cart/less")
    public ResponseEntity<?> cartLess(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.lessProductCart(token, request);
    }

    /**
     * Remove um produto do carrinho completamente
     */
    @DeleteMapping("/cart/delete")
    public ResponseEntity<?> cartDelete(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }
        String token = authorizationHeader.substring(7);
        return clientService.deleteProductCart(token, request);
    }

    /**
     * Lista todos os itens do carrinho do cliente
     */
    @GetMapping("/cart/all")
    public ResponseEntity<?> cartAll(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return clientService.getAllCartItems(token);
    }
}
