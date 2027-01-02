package com.roxideal.backend.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // loads items in the same query (avoids N+1)
    @EntityGraph(attributePaths = "items")
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    // filtering by owner
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    // admin list: items and customer in the same query (avoids N+1)
    // ponytail: no paging; add Pageable once there are hundreds of orders
    @EntityGraph(attributePaths = {"items", "user"})
    @Query("select o from Order o where (:status is null or o.status = :status) order by o.createdAt desc")
    List<Order> search(@Param("status") OrderStatus status);

    // row lock: a double click can't cancel twice and return the stock twice
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findForUpdate(@Param("id") Long id);
}
