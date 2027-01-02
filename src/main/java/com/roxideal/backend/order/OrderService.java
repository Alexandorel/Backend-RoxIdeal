package com.roxideal.backend.order;

import com.roxideal.backend.cart.CartItem;
import com.roxideal.backend.cart.CartItemRepository;
import com.roxideal.backend.cart.ProductUnavailableException;
import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.ProductRepository;
import com.roxideal.backend.user.User;
import com.roxideal.backend.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository repository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository repository, CartItemRepository cartItemRepository,
                        ProductRepository productRepository, UserRepository userRepository) {
        this.repository = repository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public OrderDto placeFromCart(String email, DeliveryDetails delivery, PaymentMethod paymentMethod) {
        User user = user(email);
        List<CartItem> cart = cartItemRepository.findByUserIdOrderById(user.getId());
        if (cart.isEmpty()) {
            throw new EmptyCartException();
        }

        Order order = new Order(user, delivery, paymentMethod);
        for (CartItem item : cart) {
            Product product = item.getProduct();
            if (product.getPrice() == null) {
                throw ProductUnavailableException.noPrice();
            }
            if (productRepository.decreaseStock(product.getId(), item.getQuantity()) == 0) {
                throw ProductUnavailableException.insufficientStock(product.getName(), product.getStock());
            }
            order.addItem(product, item.getQuantity());
        }

        repository.save(order);
        cartItemRepository.deleteByUserId(user.getId());
        return OrderDto.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findMine(String email) {
        return repository.findByUserIdOrderByCreatedAtDesc(user(email).getId()).stream()
                .map(OrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDto findMine(String email, Long id) {
        return repository.findByIdAndUserId(id, user(email).getId())
                .map(OrderDto::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
    }
}
