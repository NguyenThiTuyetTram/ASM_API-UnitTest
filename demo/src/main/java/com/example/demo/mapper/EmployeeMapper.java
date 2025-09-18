package com.example.demo.mapper;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public static EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();

        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstname());
        dto.setLastName(employee.getLastname());
        dto.setBirthDate(employee.getBrithday());
        dto.setSupervisorId(employee.getSupervisor());

        return dto;
    }

    public static Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();

        employee.setId(dto.getId());
        employee.setFirstname(dto.getFirstName());
        employee.setLastname(dto.getLastName());
        employee.setBrithday(dto.getBirthDate());
        employee.setSupervisor(dto.getSupervisorId());

        return employee;
    }
}
