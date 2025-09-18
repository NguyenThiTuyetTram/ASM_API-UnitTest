package com.example.demo.repository;

import com.example.demo.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * To retrieve all orders associated with a given employee ID.
     * @param employeeId Employee ID
     * @return List of Orders
     */
    List<Order> findByEmployee_Id(int employeeId);
}
