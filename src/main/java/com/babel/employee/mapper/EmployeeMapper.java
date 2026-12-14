package com.babel.employee.mapper;

import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.entity.Employee;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps between the {@link Employee} entity and its API DTOs.
 * Server-managed fields (id, age, registrationDate, version) are never taken from client input.
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "age", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    Employee toEmployee(EmployeeRequest request);

    EmployeeResponse toEmployeeResponse(Employee employee);

    List<EmployeeResponse> toEmployeeResponses(List<Employee> employees);

    /**
     * Applies a partial update: null fields in the request leave the entity's current value untouched.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "age", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEmployee(EmployeeUpdateRequest request, @MappingTarget Employee employee);
}
