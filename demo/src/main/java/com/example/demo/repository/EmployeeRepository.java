package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findBySupervisor(Integer supervisor);

    List<Employee> findByFirstnameContainingIgnoreCase(String firstname);

    List<Employee> findByLastnameContainingIgnoreCase(String lastname);

    List<Employee> findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(
            String firstname, String lastname);
}
