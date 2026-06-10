package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Request.IdRequest;
import com.emnuelht.API.Delivery.Request.Store.Order.UpdateStatusOrderRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.AddProductRequest;
import com.emnuelht.API.Delivery.Request.Store.*;
import com.emnuelht.API.Delivery.Request.Store.Categories.AddCategoryRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.EditProductRequest;
import com.emnuelht.API.Delivery.Request.Store.Products.UploadImageProductRequest;
import com.emnuelht.API.Delivery.Services.ErrorsRequestService;
import com.emnuelht.API.Delivery.Services.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user/store")
public class UserStoreController {
    private final ErrorsRequestService errorsRequestService;
    private final StoreService storeService;

    public UserStoreController(
            ErrorsRequestService errorsRequestService,
            StoreService storeService
    ) {
        this.errorsRequestService = errorsRequestService;
        this.storeService = storeService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return storeService.dashboard(token);
    }

    /**
     * Endpoint para atualizar/inserir as informações da loja
     * */
    @PutMapping("/settings")
    public ResponseEntity<?> settings(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody SettingsRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);

        return storeService.settings(token, request);
    }

    /**
     * Endpoint para obter os dados da loja
     * */
    @GetMapping
    public ResponseEntity<?> store(@RequestHeader("Authorization") String authorizationHeader) throws Exception {
        String token = authorizationHeader.substring(7);
        return storeService.store(token);
    }

    /**
     * Endpoint para upload de logo em base64
     * Recebe imagem base64, salva no disco e retorna URL pública
     */
    @PostMapping("/upload-logo")
    public ResponseEntity<?> uploadLogo(@RequestHeader("Authorization") String authorizationHeader, @RequestBody UploadImageRequest request) {
        String token = authorizationHeader.substring(7);
        return storeService.uploadLogo(request, token);
    }

    /**
     * Endpoint para upload do banner em base64
     * Recebe imagem base64, salva no disco e retorna URL pública
     */
    @PostMapping("/upload-banner")
    public ResponseEntity<?> uploadBanner(@RequestHeader("Authorization") String authorizationHeader, @RequestBody UploadImageRequest request) {
        String token = authorizationHeader.substring(7);
        return storeService.uploadBanner(request, token);
    }

    @PutMapping("/settings/delivery")
    public ResponseEntity<?> settingsDelivery(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody SettingsDeliveryRequest request
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.settingsDelivery(token, request);
    }

    @GetMapping("/category")
    public ResponseEntity<?> category(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.category(token);
    }

    @PutMapping("/category/in-up")
    public ResponseEntity<?> addCategory(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody AddCategoryRequest request
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.inUpCategory(token, request);
    }

    @GetMapping("/products")
    public ResponseEntity<?> products(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.products(token);
    }

    @PutMapping("/products/add")
    public ResponseEntity<?> productsAdd(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody AddProductRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return storeService.productsAdd(token, request);
    }

    @PutMapping("/products/edit")
    public ResponseEntity<?> productsEdit(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody EditProductRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return storeService.productsEdit(token, request);
    }

    @PostMapping("/products/upload-image")
    public ResponseEntity<?> productsUploadImage(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody UploadImageProductRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return storeService.productUploadImage(request, token);
    }

    @DeleteMapping("/products/delete")
    public ResponseEntity<?> productsDelete(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody IdRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return storeService.productsDelete(token, request.getId());
    }

    @GetMapping("/orders/today")
    public ResponseEntity<?> ordersToday(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return storeService.ordersToday(token);
    }

    @GetMapping("/orders/today/{search}")
    public ResponseEntity<?> ordersTodaySearch(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String search
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.ordersTodaySearch(token, search);
    }

    @GetMapping("/orders/all")
    public ResponseEntity<?> ordersAll(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return storeService.ordersAll(token);
    }

    @GetMapping("/orders/all/{search}")
    public ResponseEntity<?> ordersAllSearch(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String search
    ) {
        String token = authorizationHeader.substring(7);
        return storeService.ordersAllSearch(token, search);
    }

    @PutMapping("/orders/update-status")
    public ResponseEntity<?> updateStatusOrder(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody UpdateStatusOrderRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return storeService.updateStatusOrder(token, request);
    }
}
