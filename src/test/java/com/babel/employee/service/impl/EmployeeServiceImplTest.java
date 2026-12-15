package com.babel.employee.service.impl;

import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.entity.Employee;
import com.babel.employee.entity.enums.Gender;
import com.babel.employee.exception.EmployeeNotFoundException;
import com.babel.employee.exception.EmployeeVersionConflictException;
import com.babel.employee.mapper.EmployeeMapper;
import com.babel.employee.repository.EmployeeRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    private static final Long EMPLOYEE_ID = 1L;
    private static final Long EMPLOYEE_VERSION = 0L;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;


    private SimpleMeterRegistry meterRegistry;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        employeeService = new EmployeeServiceImpl(employeeRepository, employeeMapper, meterRegistry);
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("should return all employees mapped to responses")
        void shouldReturnMappedEmployees() {
            List<Employee> employees = List.of(buildEmployee());
            List<EmployeeResponse> responses = List.of(buildResponse());
            when(employeeRepository.findAll()).thenReturn(employees);
            when(employeeMapper.toEmployeeResponses(employees)).thenReturn(responses);

            assertThat(employeeService.findAll()).isEqualTo(responses);
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return the mapped employee when it exists")
        void shouldReturnEmployeeWhenFound() {
            Employee employee = buildEmployee();
            EmployeeResponse response = buildResponse();
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
            when(employeeMapper.toEmployeeResponse(employee)).thenReturn(response);

            assertThat(employeeService.findById(EMPLOYEE_ID)).isEqualTo(response);
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException when it does not exist")
        void shouldThrowWhenNotFound() {
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.findById(EMPLOYEE_ID))
                    .isInstanceOf(EmployeeNotFoundException.class)
                    .hasMessageContaining(String.valueOf(EMPLOYEE_ID));
            verify(employeeMapper, never()).toEmployeeResponse(any());
        }
    }

    @Nested
    @DisplayName("createAll")
    class CreateAll {

        @Test
        @DisplayName("should map every request, save them together and return the responses")
        void shouldMapSaveAndReturnResponses() {
            EmployeeRequest firstRequest = buildRequest("John");
            EmployeeRequest secondRequest = buildRequest("Jane");
            Employee firstEmployee = buildEmployee();
            Employee secondEmployee = buildEmployee();
            List<Employee> employees = List.of(firstEmployee, secondEmployee);
            List<EmployeeResponse> responses = List.of(buildResponse(), buildResponse());

            when(employeeMapper.toEmployee(firstRequest)).thenReturn(firstEmployee);
            when(employeeMapper.toEmployee(secondRequest)).thenReturn(secondEmployee);
            when(employeeRepository.saveAll(employees)).thenReturn(employees);
            when(employeeMapper.toEmployeeResponses(employees)).thenReturn(responses);

            List<EmployeeResponse> result = employeeService.createAll(List.of(firstRequest, secondRequest));

            assertThat(result).isEqualTo(responses);
            verify(employeeRepository).saveAll(employees);
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("should apply the partial update, flush and return the mapped employee")
        void shouldApplyUpdateAndFlush() {
            Employee employee = buildEmployee();
            EmployeeUpdateRequest request = buildUpdateRequest();
            EmployeeResponse response = buildResponse();
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
            when(employeeRepository.saveAndFlush(employee)).thenReturn(employee);
            when(employeeMapper.toEmployeeResponse(employee)).thenReturn(response);

            EmployeeResponse result = employeeService.update(EMPLOYEE_ID, request);

            assertThat(result).isEqualTo(response);
            InOrder inOrder = inOrder(employeeMapper, employeeRepository);
            inOrder.verify(employeeMapper).updateEmployee(request, employee);
            inOrder.verify(employeeRepository).saveAndFlush(employee);
            inOrder.verify(employeeMapper).toEmployeeResponse(employee);
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException and not save when it does not exist")
        void shouldThrowWhenNotFound() {
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.empty());
            EmployeeUpdateRequest request = buildUpdateRequest();

            assertThatThrownBy(() -> employeeService.update(EMPLOYEE_ID, request))
                    .isInstanceOf(EmployeeNotFoundException.class);
            verify(employeeMapper, never()).updateEmployee(any(), any());
            verify(employeeRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("should throw EmployeeVersionConflictException and not save when the version is stale")
        void shouldThrowWhenVersionIsStale() {
            Employee employee = buildEmployee();
            employee.setVersion(EMPLOYEE_VERSION + 1);
            EmployeeUpdateRequest staleRequest = buildUpdateRequest();
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

            assertThatThrownBy(() -> employeeService.update(EMPLOYEE_ID, staleRequest))
                    .isInstanceOf(EmployeeVersionConflictException.class)
                    .hasMessageContaining("sent version " + EMPLOYEE_VERSION)
                    .hasMessageContaining("current version " + (EMPLOYEE_VERSION + 1));
            verify(employeeMapper, never()).updateEmployee(any(), any());
            verify(employeeRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("should propagate the optimistic locking failure when a concurrent update wins the race")
        void shouldPropagateOptimisticLockingFailure() {
            Employee employee = buildEmployee();
            EmployeeUpdateRequest request = buildUpdateRequest();
            when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
            when(employeeRepository.saveAndFlush(employee))
                    .thenThrow(new ObjectOptimisticLockingFailureException(Employee.class, EMPLOYEE_ID));

            assertThatThrownBy(() -> employeeService.update(EMPLOYEE_ID, request))
                    .isInstanceOf(ObjectOptimisticLockingFailureException.class);
            verify(employeeMapper, never()).toEmployeeResponse(any());
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("should delete the employee when it exists")
        void shouldDeleteWhenFound() {
            when(employeeRepository.existsById(EMPLOYEE_ID)).thenReturn(true);

            employeeService.deleteById(EMPLOYEE_ID);

            verify(employeeRepository).deleteById(EMPLOYEE_ID);
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException and not delete when it does not exist")
        void shouldThrowWhenNotFound() {
            when(employeeRepository.existsById(EMPLOYEE_ID)).thenReturn(false);

            assertThatThrownBy(() -> employeeService.deleteById(EMPLOYEE_ID))
                    .isInstanceOf(EmployeeNotFoundException.class);
            verify(employeeRepository, never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException when deleted concurrently")
        void shouldThrowWhenDeletedConcurrently() {
            when(employeeRepository.existsById(EMPLOYEE_ID)).thenReturn(true);
            doThrow(new EmptyResultDataAccessException(1)).when(employeeRepository).deleteById(EMPLOYEE_ID);

            assertThatThrownBy(() -> employeeService.deleteById(EMPLOYEE_ID))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("searchByName")
    class SearchByName {

        @Test
        @DisplayName("should trim the search term before querying")
        void shouldTrimSearchTerm() {
            List<Employee> employees = List.of(buildEmployee());
            List<EmployeeResponse> responses = List.of(buildResponse());
            when(employeeRepository.findByFirstNameContainingIgnoreCase("jo")).thenReturn(employees);
            when(employeeMapper.toEmployeeResponses(employees)).thenReturn(responses);

            assertThat(employeeService.searchByName("  jo  ")).isEqualTo(responses);
        }

        @Test
        @DisplayName("should return an empty list when nothing matches")
        void shouldReturnEmptyListWhenNothingMatches() {
            when(employeeRepository.findByFirstNameContainingIgnoreCase("xyz")).thenReturn(List.of());
            when(employeeMapper.toEmployeeResponses(List.of())).thenReturn(List.of());

            assertThat(employeeService.searchByName("xyz")).isEmpty();
        }
    }

    private static Employee buildEmployee() {
        Employee employee = new Employee();
        employee.setId(EMPLOYEE_ID);
        employee.setFirstName("John");
        employee.setPaternalLastName("Doe");
        employee.setGender(Gender.MALE);
        employee.setBirthDate(LocalDate.of(1990, 5, 20));
        employee.setJobTitle("Backend Developer");
        employee.setActive(true);
        employee.setVersion(EMPLOYEE_VERSION);
        return employee;
    }

    private static EmployeeRequest buildRequest(String firstName) {
        return new EmployeeRequest(firstName, null, "Doe", null, Gender.MALE,
                LocalDate.of(1990, 5, 20), "Backend Developer", null);
    }

    private static EmployeeUpdateRequest buildUpdateRequest() {
        return new EmployeeUpdateRequest(null, null, null, null, null, null, "Tech Lead", null, EMPLOYEE_VERSION);
    }

    private static EmployeeResponse buildResponse() {
        return new EmployeeResponse(EMPLOYEE_ID, "John", null, "Doe", null, 36, Gender.MALE,
                LocalDate.of(1990, 5, 20), "Backend Developer", LocalDateTime.of(2026, 1, 1, 10, 0), true,
                EMPLOYEE_VERSION);
    }
}
