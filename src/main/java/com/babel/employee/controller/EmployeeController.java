package com.babel.employee.controller;

import com.babel.employee.config.RestAccessDeniedHandler;
import com.babel.employee.config.RestAuthenticationEntryPoint;
import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.babel.employee.constants.ApiConstants.EMPLOYEES_PATH;

/**
 * Implements {@link EmployeeApi}: routes, parameter bindings, validation and documentation are inherited
 * from the interface, so this class only delegates to the service and chooses the response status.
 */
@Validated
@RestController
@RequestMapping(EMPLOYEES_PATH)
@RequiredArgsConstructor
public class EmployeeController implements EmployeeApi {

    private final EmployeeService employeeService;

    @Override
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    @Override
    public ResponseEntity<EmployeeResponse> getEmployeeById(Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    @Override
    public ResponseEntity<List<EmployeeResponse>> createEmployees(List<EmployeeRequest> employees) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createAll(employees));
    }

    @Override
    public ResponseEntity<EmployeeResponse> updateEmployee(Long id, EmployeeUpdateRequest employee) {
        return ResponseEntity.ok(employeeService.update(id, employee));
    }

    @Override
    public ResponseEntity<Void> deleteEmployeeById(Long id) {
        employeeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<EmployeeResponse>> searchEmployees(String name) {
        return ResponseEntity.ok(employeeService.searchByName(name));
    }
}
