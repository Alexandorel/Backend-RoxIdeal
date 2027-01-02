package com.roxideal.backend.order;

import com.roxideal.backend.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

@Service
public class AdminOrderService {

    private final OrderRepository repository;
    private final ProductRepository productRepository;

    public AdminOrderService(OrderRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<AdminOrderDto> findPage(OrderStatus status, int page, int size) {
        return repository.search(status, PageRequest.of(page, size)).map(AdminOrderDto::from);
    }

    // every status, with 0 for the ones without orders
    @Transactional(readOnly = true)
    public Map<OrderStatus, Long> countByStatus() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, 0L);
        }
        repository.countByStatus().forEach(row -> counts.put(row.status(), row.count()));
        return counts;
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
