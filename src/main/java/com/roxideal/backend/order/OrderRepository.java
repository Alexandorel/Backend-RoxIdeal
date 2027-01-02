package com.roxideal.backend.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    // admin list, one page; the customer in the same query, the items in one extra query (@BatchSize)
    @EntityGraph(attributePaths = "user")
    @Query(value = "select o from Order o where (:status is null or o.status = :status) order by o.createdAt desc, o.id desc",
           countQuery = "select count(o) from Order o where (:status is null or o.status = :status)")
    Page<Order> search(@Param("status") OrderStatus status, Pageable pageable);

    @Query("select new com.roxideal.backend.order.StatusCount(o.status, count(o)) from Order o group by o.status")
    List<StatusCount> countByStatus();

    // row lock: a double click can't cancel twice and return the stock twice
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findForUpdate(@Param("id") Long id);
}
