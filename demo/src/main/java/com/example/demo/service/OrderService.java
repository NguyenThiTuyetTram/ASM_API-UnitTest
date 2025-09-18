package com.example.demo.service;

import com.example.demo.dto.OrderDTO;
import com.example.demo.entity.Employee;
import com.example.demo.entity.Order;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        OrderMapper orderMapper,
                        EmployeeRepository employeeRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.employeeRepository = employeeRepository;
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderById(int id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return orderMapper.toDTO(order);
    }

    public OrderDTO createOrder(OrderDTO orderDTO) {
        Order order = orderMapper.toEntity(orderDTO);

        Employee employee = employeeRepository.findById(orderDTO.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", orderDTO.getEmployeeId()));

        order.setEmployee(employee);

        return orderMapper.toDTO(orderRepository.save(order));
    }

    public OrderDTO updateOrder(int id, OrderDTO orderDTO) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        Employee employee = employeeRepository.findById(orderDTO.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", orderDTO.getEmployeeId()));

        order.setOrderDate(orderDTO.getOrderDate());
        order.setEmployee(employee);

        return orderMapper.toDTO(orderRepository.save(order));
    }

    public void deleteOrder(int id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", id);
        }
        orderRepository.deleteById(id);
    }

    public List<OrderDTO> getOrdersByEmployeeId(Integer employeeId) {
        return orderRepository.findByEmployee_Id(employeeId)
                .stream()
                .map(orderMapper::toDTO)
                .collect(Collectors.toList());
    }
}
