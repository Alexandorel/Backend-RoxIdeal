package com.roxideal.backend.order;

import com.roxideal.backend.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminOrderService {

    private final OrderRepository repository;
    private final ProductRepository productRepository;

    public AdminOrderService(OrderRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminOrderDto> findAll(OrderStatus status) {
        return repository.search(status).stream().map(AdminOrderDto::from).toList();
    }

    @Transactional(readOnly = true)
    public AdminOrderDto findById(Long id) {
        return repository.findById(id)
                .map(AdminOrderDto::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public AdminOrderDto changeStatus(Long id, OrderStatus next) {
        Order order = repository.findForUpdate(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        order.changeStatus(next);
        if (next == OrderStatus.CANCELLED) {
            // stock was taken when the order was placed; deleted products are skipped
            order.getItems().stream()
                    .filter(item -> item.getProduct() != null)
                    .forEach(item -> productRepository.increaseStock(item.getProduct().getId(), item.getQuantity()));
        }
        return AdminOrderDto.from(order);
    }
}
