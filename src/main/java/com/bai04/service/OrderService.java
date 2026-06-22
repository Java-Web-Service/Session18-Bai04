package com.bai04.service;

import com.bai04.dto.CartItemRequest;
import com.bai04.dto.OrderRequest;
import com.bai04.entity.Order;
import com.bai04.entity.OrderItem;
import com.bai04.entity.Product;
import com.bai04.entity.User;
import com.bai04.repository.OrderRepository;
import com.bai04.repository.ProductRepository;
import com.bai04.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order createOrder(String email, OrderRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin người dùng!"));

        Order order = new Order();
        order.setUser(user);
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus("PENDING");

        BigDecimal totalMoney = BigDecimal.ZERO;

        for (CartItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Sản phẩm có ID " + itemReq.getProductId() + " không tồn tại!"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPriceBuy(product.getPrice());

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalMoney = totalMoney.add(itemTotal);

            order.getItems().add(orderItem);
        }

        order.setTotalMoney(totalMoney);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getMyOrderHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại!"));
        return orderRepository.findByUserOrderByCreatedDateDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Đơn hàng không tồn tại với ID: " + orderId));

        String formattedStatus = status.toUpperCase().trim();
        if (!List.of("PENDING", "PROCESSING", "COMPLETED", "CANCELLED").contains(formattedStatus)) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ!");
        }

        order.setStatus(formattedStatus);
        return orderRepository.save(order);
    }
}