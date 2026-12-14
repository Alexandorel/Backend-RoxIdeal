package com.roxideal.backend.cart;

import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.ProductNotFoundException;
import com.roxideal.backend.product.ProductRepository;
import com.roxideal.backend.user.User;
import com.roxideal.backend.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartItemRepository repository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository repository, UserRepository userRepository,
                       ProductRepository productRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public CartDto get(String email) {
        return cartOf(user(email));
    }

    public CartDto setQuantity(String email, Long productId, int quantity) {
        User user = user(email);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        if (product.getPrice() == null) {
            throw ProductUnavailableException.noPrice();
        }
        if (quantity > product.getStock()) {
            throw ProductUnavailableException.insufficientStock(product.getStock());
        }
        repository.findByUserIdAndProductId(user.getId(), productId)
                .ifPresentOrElse(
                        item -> item.changeQuantity(quantity),
                        () -> repository.save(new CartItem(user, product, quantity)));
        return cartOf(user);
    }

    public CartDto remove(String email, Long productId) {
        User user = user(email);
        repository.findByUserIdAndProductId(user.getId(), productId).ifPresent(repository::delete);
        return cartOf(user);
    }

    public void clear(String email) {
        repository.deleteByUserId(user(email).getId());
    }

    private CartDto cartOf(User user) {
        return CartDto.from(repository.findByUserIdOrderById(user.getId()));
    }

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
    }
}
