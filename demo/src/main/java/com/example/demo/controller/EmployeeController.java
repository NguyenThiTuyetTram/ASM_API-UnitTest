package com.example.demo.controller;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
@RestController
@Controller
@RequestMapping("/api/employees")
public class EmployeeController {
//    @Autowired
//    private EmployeeRepository employeeRepository;
//
//    @GetMapping
//    public ResponseEntity<List<Employee>> list() {
//        return new ResponseEntity<>(employeeRepository.findAll(), HttpStatus.OK);
//    }
//
//    @PostMapping
//    public ResponseEntity<Employee> create(@RequestBody Employee employee) {
//        return new ResponseEntity<>(employeeRepository.save(employee), HttpStatus.CREATED);
//    }
//
//    @GetMapping("supervisor/{supervisorId}")
//    public ResponseEntity<List<Employee>> getBySupervisorId(@PathVariable Integer supervisorId) {
//       // List<Employee> employees = employeeRepository.findBySupervisor(supervisorId);
//        return new ResponseEntity<>(employeeRepository.findBySupervisor(supervisorId), HttpStatus.OK);
//    }

//    @GetMapping("/search")
//    public ResponseEntity<List<Employee>> searchByName(@RequestParam String keyword) {
//        List<Employee> employees = EmployeeRepository.searchByName(keyword);
//        return ResponseEntity.ok(employees);
//    }



        private final EmployeeService employeeService;

        @Autowired
        public EmployeeController(EmployeeService employeeService) {
            this.employeeService = employeeService;
        }

        @GetMapping("")
        public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
            return ResponseEntity.ok(employeeService.getAllEmployees());
        }

        @GetMapping("/{id}")
        public ResponseEntity<EmployeeDTO> getById(@PathVariable int id) {
            return ResponseEntity.ok(employeeService.getEmployeeById(id));
        }

        @PostMapping
        public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody EmployeeDTO employeeDTO) {
            EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
        }

        @PutMapping("/{id}")
        public ResponseEntity<EmployeeDTO> updateEmployee(@PathVariable(value = "id") int id,
                                                          @Valid @RequestBody EmployeeDTO employeeDTO) {
            return ResponseEntity.ok(employeeService.updateEmployee(id, employeeDTO));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteEmployee(@PathVariable(value = "id") int id) {
            employeeService.deleteEmployee(id);
            return ResponseEntity.noContent().build();
        }
    }


