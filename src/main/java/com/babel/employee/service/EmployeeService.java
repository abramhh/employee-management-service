package com.babel.employee.service;

import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(Long id);

    /**
     * Creates one or more employees atomically: if any of them fails to persist, none is saved.
     */
    List<EmployeeResponse> createAll(List<EmployeeRequest> requests);

    /**
     * Applies a partial update: only non-null fields of the request are changed.
     */
    EmployeeResponse update(Long id, EmployeeUpdateRequest request);

    void deleteById(Long id);

    /**
     * Partial, case-insensitive search by first name.
     */
    List<EmployeeResponse> searchByName(String name);
}
