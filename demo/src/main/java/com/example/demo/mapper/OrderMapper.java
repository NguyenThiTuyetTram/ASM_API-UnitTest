package com.example.demo.mapper;

import com.example.demo.dto.OrderDTO;
import com.example.demo.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "employeeId", source = "employee.id") // map employee.getId() -> employeeId
    OrderDTO toDTO(Order order);

    @Mapping(target = "employee.id", source = "employeeId") // map employeeId -> employee.setId()
    Order toEntity(OrderDTO orderDTO);
}
