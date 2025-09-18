package com.example.demo.mapper;

import com.example.demo.dto.OrderDTO;
import com.example.demo.entity.Employee;
import com.example.demo.entity.Order;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-18T18:33:16+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Microsoft)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderDTO toDTO(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderDTO orderDTO = new OrderDTO();

        orderDTO.setEmployeeId( orderEmployeeId( order ) );
        if ( order.getId() != null ) {
            orderDTO.setId( order.getId() );
        }
        orderDTO.setOrderDate( order.getOrderDate() );

        return orderDTO;
    }

    @Override
    public Order toEntity(OrderDTO orderDTO) {
        if ( orderDTO == null ) {
            return null;
        }

        Order order = new Order();

        order.setEmployee( orderDTOToEmployee( orderDTO ) );
        order.setId( orderDTO.getId() );
        order.setOrderDate( orderDTO.getOrderDate() );

        return order;
    }

    private int orderEmployeeId(Order order) {
        if ( order == null ) {
            return 0;
        }
        Employee employee = order.getEmployee();
        if ( employee == null ) {
            return 0;
        }
        int id = employee.getId();
        return id;
    }

    protected Employee orderDTOToEmployee(OrderDTO orderDTO) {
        if ( orderDTO == null ) {
            return null;
        }

        Employee employee = new Employee();

        employee.setId( orderDTO.getEmployeeId() );

        return employee;
    }
}
