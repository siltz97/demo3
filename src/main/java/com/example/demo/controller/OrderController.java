package com.example.demo.controller;

import com.example.demo.CacheInspector;
import com.example.demo.entity.OrderEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.orderService.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CacheInspector cacheInspector;

    @PostMapping("/received")
    public ResponseEntity<?> received() {
        Instant start = Instant.now();
        UserEntity user = orderService.createUser();
        OrderEntity order = orderService.createOrder();

        CompletableFuture<Void> all = CompletableFuture.allOf(
                CompletableFuture.runAsync(() -> {
                    orderService.sendEmail(order);
                }),
                CompletableFuture.runAsync(() -> {
                    orderService.createPdf(order);
                })
        );
        all.join();
        orderService.sendMailOrder(user, order);
        Instant end = Instant.now();
        Duration duration = Duration.between(start, end);
        System.out.println(duration.toMillis());
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/status")
    public void cacheStatus() {
        cacheInspector.debugCache();
    }

}
