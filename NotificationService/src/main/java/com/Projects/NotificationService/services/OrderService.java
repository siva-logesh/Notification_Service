package com.Projects.NotificationService.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.entites.Order;
import com.Projects.NotificationService.entites.Order.OrderStatus;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.repositories.OrderRepository;
import jakarta.persistence.EntityManager;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final EntityManager entityManager;
    @Transactional
    public Order createOrder(long userId, Double amount) {
    	
    	Users user = entityManager.getReference(Users.class, userId);
	
        Order order = new Order();
        order.setUser(user);
        order.setAmount(amount);
        order.setStatus(OrderStatus.CREATED);

        return orderRepository.save(order);
    }
}
