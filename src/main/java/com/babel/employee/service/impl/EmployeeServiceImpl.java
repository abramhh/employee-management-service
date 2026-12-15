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
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.babel.employee.constants.MetricConstants.EMPLOYEES_CREATED;
import static com.babel.employee.constants.MetricConstants.EMPLOYEES_DELETED;

@Slf4j
@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    private final Counter employeesCreatedCounter;
    private final Counter employeesDeletedCounter;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               EmployeeMapper employeeMapper,
                               MeterRegistry meterRegistry) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.employeesCreatedCounter = Counter.builder(EMPLOYEES_CREATED)
                .description("Total number of employees created")
                .register(meterRegistry);
        this.employeesDeletedCounter = Counter.builder(EMPLOYEES_DELETED)
                .description("Total number of employees deleted")
                .register(meterRegistry);
    }

    @Override
    public List<EmployeeResponse> findAll() {
        List<Employee> employees = employeeRepository.findAll();
        log.debug("Found {} employee(s)", employees.size());
        return employeeMapper.toEmployeeResponses(employees);
    }

    @Override
    public EmployeeResponse findById(Long id) {
        log.debug("Looking up employee with id {}", id);
        return employeeRepository.findById(id)
                .map(employeeMapper::toEmployeeResponse)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Override
    @Transactional
    public List<EmployeeResponse> createAll(List<EmployeeRequest> requests) {
        log.debug("Creating {} employee(s)", requests.size());
        List<Employee> employees = requests.stream()
                .map(employeeMapper::toEmployee)
                .collect(Collectors.toList());

        List<Employee> saved = employeeRepository.saveAll(employees);
        employeesCreatedCounter.increment(saved.size());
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
            log.debug("Version conflict on employee {}: sent version {}, current version {}",
                    id, request.version(), employee.getVersion());
            throw new EmployeeVersionConflictException(employee.getId(), request.version(), employee.getVersion());
        }
        employeeMapper.updateEmployee(request, employee);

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
            employeesDeletedCounter.increment();
        } catch (EmptyResultDataAccessException ex) {
            log.debug("Employee with id {} was deleted concurrently by another request", id);
            throw new EmployeeNotFoundException(id);
        }
        log.info("Deleted employee with id {}", id);
    }

    @Override
    public List<EmployeeResponse> searchByName(String name) {
        String searchTerm = name.trim();
        List<Employee> employees = employeeRepository.findByFirstNameContainingIgnoreCase(searchTerm);
        log.debug("Search by first name '{}' matched {} employee(s)", searchTerm, employees.size());
        return employeeMapper.toEmployeeResponses(employees);
    }
}
