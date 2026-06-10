package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Request.Payment.MoneyRequest;
import com.emnuelht.API.Delivery.Services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ErrorsRequestService errorsRequestService;

    @PostMapping("/money")
    public ResponseEntity<?> cash(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody MoneyRequest request,
            HttpServletRequest httpServletRequest,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(bindingResult.getAllErrors()));
        }

        String token = authorizationHeader.substring(7);
        return paymentService.cash(token, request, httpServletRequest);
    }
}
