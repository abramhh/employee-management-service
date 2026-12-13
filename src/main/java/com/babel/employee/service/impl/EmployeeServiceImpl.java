package com.babel.employee.service.impl;

import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.entity.Employee;
import com.babel.employee.exception.EmployeeNotFoundException;
import com.babel.employee.exception.EmployeeVersionConflictException;

import com.babel.employee.mapper.EmployeeMapper;
import com.babel.employee.repository.EmployeeRepository;
import com.babel.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    public List<EmployeeResponse> findAll() {
        return employeeMapper.toEmployeeResponses(employeeRepository.findAll());
    }

    @Override
    public EmployeeResponse findById(Long id) {
        return employeeRepository.findById(id)
                .map(employeeMapper::toEmployeeResponse)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Override
    @Transactional
    public List<EmployeeResponse> createAll(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream()
                .map(employeeMapper::toEmployee)
                .collect(Collectors.toList());

        List<Employee> saved = employeeRepository.saveAll(employees);
        log.info("Created {} employee(s) with ids {}", saved.size(),
                saved.stream().map(Employee::getId).collect(Collectors.toList()));

        return employeeMapper.toEmployeeResponses(saved);
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (!employee.getVersion().equals(request.version())) {
            throw new EmployeeVersionConflictException(employee.getId(), request.version(), employee.getVersion());
        }
        employeeMapper.updateEmployee(request, employee);

        // Flush now so @PreUpdate runs (age recalculation) before the response is built.
        Employee updated = employeeRepository.saveAndFlush(employee);
        log.info("Updated employee with id {}", id);

        return employeeMapper.toEmployeeResponse(updated);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        try {
            employeeRepository.deleteById(id);
        } catch (EmptyResultDataAccessException ex) {
            log.error("There was an error deleting employee");
            // Deleted concurrently between the existence check and the delete.
            throw new EmployeeNotFoundException(id);
        }
        log.info("Deleted employee with id {}", id);
    }

    @Override
    public List<EmployeeResponse> searchByName(String name) {
        return employeeMapper.toEmployeeResponses(
                employeeRepository.findByFirstNameContainingIgnoreCase(name.trim()));
    }
}
