package com.axeldev.ecommerce.controller;

import com.axeldev.ecommerce.dto.order.OrderRequest;
import com.axeldev.ecommerce.dto.order.OrderResponse;
import com.axeldev.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Gestión de órdenes de compra")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Crear orden", description = "Crea una orden con los productos indicados. Descuenta stock automáticamente.")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request));
    }

    @GetMapping("/my")
    @Operation(summary = "Mis órdenes", description = "Retorna las órdenes del usuario autenticado, paginadas")
    public ResponseEntity<Page<OrderResponse>> findMyOrders(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(orderService.findMyOrders(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener orden por ID", description = "Los usuarios solo pueden ver sus propias órdenes. ADMIN puede ver cualquiera.")
    public ResponseEntity<OrderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }
}
