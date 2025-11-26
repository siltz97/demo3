package com.example.demo.orderService;

import com.example.demo.CacheInspector;
import com.example.demo.EnumStatus;
import com.example.demo.entity.OrderEntity;
import com.example.demo.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "cacheStatus")
public class OrderService {

    @Autowired
    private CacheInspector cacheInspector;

    public OrderEntity createOrder() {
        OrderEntity order = new OrderEntity();
        order.setId(1L);
        order.setType("PC");
        order.setEmailSent(false);
        order.setPdfCreated(false);
        return order;
    }

    public UserEntity createUser() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setEmail("user@example.com");
        return user;
    }

    // @Async
    @CachePut(key = "#order.id + ' email '")
    public String sendEmail(OrderEntity order) {
        String mail;
        try {
            mail = EnumStatus.MAIL_SENDING.name();
            cacheInspector.addCacheContent(order.getId() + " email ", mail, "cacheStatus");
            Thread.sleep(10000);
            order.setEmailSent(true);
            mail = EnumStatus.MAIL_SENT.name();
        } catch (InterruptedException e) {
            e.printStackTrace();
            mail = EnumStatus.MAIL_FAILED.name();
        }
        return mail;
    }

    // @Async
    @CachePut(key = "#order.id + ' pdf '")
    public String createPdf(OrderEntity order) {
        String pdf;
        try {
            pdf = EnumStatus.PDF_CREATING.name();
            cacheInspector.addCacheContent(order.getId() + " pdf ",pdf, "cacheStatus");
            Thread.sleep(10000);
            order.setPdfCreated(true);
            pdf = EnumStatus.PDF_CREATED.name();
        } catch (InterruptedException e) {
            e.printStackTrace();
            pdf = EnumStatus.PDF_FAILED.name();
        }
        return pdf;
    }

    public void sendMailOrder(UserEntity user, OrderEntity order) {
        if (order.isEmailSent() && order.isPdfCreated()) {
            user.setReceivedPackage(true);
        }
    }
}
