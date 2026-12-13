package com.babel.employee.controller;

import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.util.List;

import static com.babel.employee.constants.ApiConstants.EMPLOYEES_PATH;
import static com.babel.employee.constants.ApiConstants.ID_PATH;
import static com.babel.employee.constants.ApiConstants.NAME_PARAM;
import static com.babel.employee.constants.ApiConstants.SEARCH_PATH;
import static com.babel.employee.constants.ValidationConstants.EMPLOYEES_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.ID_MUST_BE_POSITIVE;
import static com.babel.employee.constants.ValidationConstants.MAX_EMPLOYEES_PER_REQUEST;
import static com.babel.employee.constants.ValidationConstants.SEARCH_NAME_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.TOO_MANY_EMPLOYEES;

@Validated
@RestController
@RequestMapping(EMPLOYEES_PATH)
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    @GetMapping(ID_PATH)
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable @Positive(message = ID_MUST_BE_POSITIVE) Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    @PostMapping
    public ResponseEntity<List<EmployeeResponse>> createEmployees(
            @RequestBody
            @NotEmpty(message = EMPLOYEES_REQUIRED)
            @Size(max = MAX_EMPLOYEES_PER_REQUEST, message = TOO_MANY_EMPLOYEES)
            List<@Valid EmployeeRequest> employees) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createAll(employees));
    }

    @PutMapping(ID_PATH)
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable @Positive(message = ID_MUST_BE_POSITIVE) Long id,
            @RequestBody @Valid EmployeeUpdateRequest employee) {
        return ResponseEntity.ok(employeeService.update(id, employee));
    }

    @DeleteMapping(ID_PATH)
    public ResponseEntity<Void> deleteEmployeeById(
            @PathVariable @Positive(message = ID_MUST_BE_POSITIVE) Long id) {
        employeeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(SEARCH_PATH)
    public ResponseEntity<List<EmployeeResponse>> searchEmployees(
            @RequestParam(NAME_PARAM) @NotBlank(message = SEARCH_NAME_REQUIRED) String name) {
        return ResponseEntity.ok(employeeService.searchByName(name));
    }
}
