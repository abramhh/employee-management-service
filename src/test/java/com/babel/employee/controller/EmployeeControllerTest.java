package com.babel.employee.controller;

import com.babel.employee.config.RestAccessDeniedHandler;
import com.babel.employee.config.RestAuthenticationEntryPoint;
import com.babel.employee.config.SecurityConfig;
import com.babel.employee.dto.request.EmployeeRequest;
import com.babel.employee.dto.request.EmployeeUpdateRequest;
import com.babel.employee.dto.response.EmployeeResponse;
import com.babel.employee.entity.Employee;
import com.babel.employee.entity.enums.Gender;
import com.babel.employee.exception.EmployeeNotFoundException;
import com.babel.employee.exception.EmployeeVersionConflictException;
import com.babel.employee.service.EmployeeService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static com.babel.employee.constants.ApiConstants.EMPLOYEES_PATH;
import static com.babel.employee.constants.ErrorMessages.CONCURRENT_MODIFICATION;
import static com.babel.employee.constants.ErrorMessages.EMPLOYEE_NOT_FOUND;
import static com.babel.employee.constants.ErrorMessages.EMPLOYEE_VERSION_CONFLICT;
import static com.babel.employee.constants.ErrorMessages.INVALID_DATE_FORMAT;
import static com.babel.employee.constants.ErrorMessages.INVALID_ENUM_VALUE;
import static com.babel.employee.constants.ErrorMessages.INVALID_PARAMETER_TYPE;
import static com.babel.employee.constants.ErrorMessages.MALFORMED_REQUEST_BODY;
import static com.babel.employee.constants.ErrorMessages.MISSING_PARAMETER;
import static com.babel.employee.constants.ErrorMessages.UNEXPECTED_ERROR;
import static com.babel.employee.constants.ErrorMessages.VALIDATION_FAILED;
import static com.babel.employee.constants.ValidationConstants.EMPLOYEES_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.ID_MUST_BE_POSITIVE;
import static com.babel.employee.constants.ValidationConstants.MAX_EMPLOYEES_PER_REQUEST;
import static com.babel.employee.constants.ValidationConstants.MUST_NOT_BE_BLANK;
import static com.babel.employee.constants.ValidationConstants.SEARCH_NAME_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.TOO_MANY_EMPLOYEES;
import static com.babel.employee.constants.ValidationConstants.VERSION_REQUIRED;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_EMPTY_LIST;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_INVALID_BIRTH_DATE;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_INVALID_GENDER;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_MALFORMED;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_MISSING_FIRST_NAME;
import static com.babel.employee.testutil.EmployeeFixtures.CREATE_VALID;
import static com.babel.employee.testutil.EmployeeFixtures.EMPLOYEE_LIST_RESPONSE;
import static com.babel.employee.testutil.EmployeeFixtures.EMPLOYEE_RESPONSE;
import static com.babel.employee.testutil.EmployeeFixtures.ERROR_CREATE_MISSING_FIRST_NAME;
import static com.babel.employee.testutil.EmployeeFixtures.UPDATE_BLANK_FIRST_NAME;
import static com.babel.employee.testutil.EmployeeFixtures.UPDATE_MISSING_VERSION;
import static com.babel.employee.testutil.EmployeeFixtures.UPDATE_VALID;
import static com.babel.employee.testutil.JsonTestUtils.readObject;
import static com.babel.employee.testutil.JsonTestUtils.readString;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests: only the controller, validation and {@code GlobalExceptionHandler} are loaded
 * ({@code @WebMvcTest}); the service is mocked, so no database is involved.
 */
@WithMockUser(roles = "ADMIN")
@WebMvcTest(EmployeeController.class)
@Import({SecurityConfig.class, RestAccessDeniedHandler.class, RestAuthenticationEntryPoint.class})
@TestPropertySource(properties = {
        "app.security.user.username=test-user",
        "app.security.user.password=test-user-password",
        "app.security.admin.username=test-admin",
        "app.security.admin.password=test-admin-password"
})class EmployeeControllerTest {

    private static final Long EMPLOYEE_ID = 1L;
    private static final Long EMPLOYEE_VERSION = 0L;
    private static final String EMPLOYEE_BY_ID_PATH = EMPLOYEES_PATH + "/{id}";
    private static final String EMPLOYEE_ONE_URI = EMPLOYEES_PATH + "/" + EMPLOYEE_ID;
    private static final String SEARCH_PATH = EMPLOYEES_PATH + "/search";
    private static final String NAME_PARAM = "name";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    // ---------------------------------------------------------------------
    // GET /employees
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("GET /employees: should return 200 with all employees and dates formatted as dd-MM-yyyy")
    void getAllShouldReturnAllEmployees() throws Exception {
        when(employeeService.findAll()).thenReturn(employeeList());

        mockMvc.perform(get(EMPLOYEES_PATH))
                .andExpect(status().isOk())
                .andExpect(content().json(readString(EMPLOYEE_LIST_RESPONSE), true));
    }

    @Test
    @DisplayName("GET /employees: should return 200 with an empty list when there are no employees")
    void getAllShouldReturnEmptyList() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get(EMPLOYEES_PATH))
                .andExpect(status().isOk())
                .andExpect(content().json("[]", true));
    }

    // ---------------------------------------------------------------------
    // GET /employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("GET /employees/{id}: should return 200 with the employee")
    void getByIdShouldReturnEmployee() throws Exception {
        when(employeeService.findById(EMPLOYEE_ID)).thenReturn(employee());

        mockMvc.perform(get(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(readString(EMPLOYEE_RESPONSE), true));
    }

    @Test
    @DisplayName("GET /employees/{id}: should return 404 with an error body when the employee does not exist")
    void getByIdShouldReturn404WhenNotFound() throws Exception {
        when(employeeService.findById(EMPLOYEE_ID)).thenThrow(new EmployeeNotFoundException(EMPLOYEE_ID));

        mockMvc.perform(get(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(String.format(EMPLOYEE_NOT_FOUND, EMPLOYEE_ID)))
                .andExpect(jsonPath("$.path").value(EMPLOYEE_ONE_URI))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    @DisplayName("GET /employees/{id}: should return 400 when the id is not positive")
    void getByIdShouldReturn400WhenIdIsNotPositive() throws Exception {
        mockMvc.perform(get(EMPLOYEE_BY_ID_PATH, -1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(VALIDATION_FAILED))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("id"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(ID_MUST_BE_POSITIVE));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("GET /employees/{id}: should return 400 when the id is not a number")
    void getByIdShouldReturn400WhenIdIsNotNumeric() throws Exception {
        mockMvc.perform(get(EMPLOYEE_BY_ID_PATH, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(String.format(INVALID_PARAMETER_TYPE, "id", "Long")));

        verifyNoInteractions(employeeService);
    }

    // ---------------------------------------------------------------------
    // POST /employees
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("POST /employees: should return 201 with the created employees")
    void createShouldCreateEmployees() throws Exception {
        List<EmployeeRequest> expectedRequests =
                readObject(objectMapper, CREATE_VALID, new TypeReference<List<EmployeeRequest>>() {});
        when(employeeService.createAll(expectedRequests)).thenReturn(employeeList());

        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_VALID)))
                .andExpect(status().isCreated())
                .andExpect(content().json(readString(EMPLOYEE_LIST_RESPONSE), true));

        verify(employeeService).createAll(expectedRequests);
    }

    @Test
    @DisplayName("POST /employees: should return 400 when the list is empty")
    void createShouldReturn400WhenListIsEmpty() throws Exception {
        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_EMPTY_LIST)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("employees"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(EMPLOYEES_REQUIRED));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("POST /employees: should return 400 when the list exceeds the maximum size")
    void createShouldReturn400WhenListIsTooLarge() throws Exception {
        String body = objectMapper.writeValueAsString(
                Collections.nCopies(MAX_EMPLOYEES_PER_REQUEST + 1, buildRequest()));

        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("employees"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(TOO_MANY_EMPLOYEES));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("POST /employees: should return 400 with the invalid field when an element is missing a required field")
    void createShouldReturn400WhenElementIsInvalid() throws Exception {
        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_MISSING_FIRST_NAME)))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(readString(ERROR_CREATE_MISSING_FIRST_NAME)))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("POST /employees: should return 400 when the birth date does not match dd-MM-yyyy")
    void createShouldReturn400WhenBirthDateHasWrongFormat() throws Exception {
        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_INVALID_BIRTH_DATE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(MALFORMED_REQUEST_BODY))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("[0].birthDate"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(INVALID_DATE_FORMAT));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("POST /employees: should return 400 when the gender is not a valid value")
    void createShouldReturn400WhenGenderIsInvalid() throws Exception {
        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_INVALID_GENDER)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(MALFORMED_REQUEST_BODY))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("[0].gender"))
                .andExpect(jsonPath("$.fieldErrors[0].message")
                        .value(String.format(INVALID_ENUM_VALUE, "MALE, FEMALE")));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("POST /employees: should return 400 when the body is malformed JSON")
    void createShouldReturn400WhenBodyIsMalformed() throws Exception {
        mockMvc.perform(post(EMPLOYEES_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(CREATE_MALFORMED)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(MALFORMED_REQUEST_BODY))
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());

        verifyNoInteractions(employeeService);
    }

    // ---------------------------------------------------------------------
    // PUT /employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("PUT /employees/{id}: should return 200 with the updated employee")
    void updateShouldUpdateEmployee() throws Exception {
        EmployeeUpdateRequest expectedRequest =
                readObject(objectMapper, UPDATE_VALID, EmployeeUpdateRequest.class);
        when(employeeService.update(EMPLOYEE_ID, expectedRequest)).thenReturn(employee());

        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_VALID)))
                .andExpect(status().isOk())
                .andExpect(content().json(readString(EMPLOYEE_RESPONSE), true));

        verify(employeeService).update(EMPLOYEE_ID, expectedRequest);
    }

    @Test
    @DisplayName("PUT /employees/{id}: should return 400 when the version is missing")
    void updateShouldReturn400WhenVersionIsMissing() throws Exception {
        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_MISSING_VERSION)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(VALIDATION_FAILED))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("version"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(VERSION_REQUIRED));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("PUT /employees/{id}: should return 400 when a sent field is blank")
    void updateShouldReturn400WhenFieldIsBlank() throws Exception {
        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_BLANK_FIRST_NAME)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("firstName"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(MUST_NOT_BE_BLANK));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("PUT /employees/{id}: should return 404 when the employee does not exist")
    void updateShouldReturn404WhenNotFound() throws Exception {
        when(employeeService.update(eq(EMPLOYEE_ID), any())).thenThrow(new EmployeeNotFoundException(EMPLOYEE_ID));

        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_VALID)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(String.format(EMPLOYEE_NOT_FOUND, EMPLOYEE_ID)));
    }

    @Test
    @DisplayName("PUT /employees/{id}: should return 409 when the sent version is stale")
    void updateShouldReturn409WhenVersionIsStale() throws Exception {
        long currentVersion = EMPLOYEE_VERSION + 1;
        when(employeeService.update(eq(EMPLOYEE_ID), any()))
                .thenThrow(new EmployeeVersionConflictException(EMPLOYEE_ID, EMPLOYEE_VERSION, currentVersion));

        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_VALID)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        String.format(EMPLOYEE_VERSION_CONFLICT, EMPLOYEE_ID, EMPLOYEE_VERSION, currentVersion)));
    }

    @Test
    @DisplayName("PUT /employees/{id}: should return 409 when a concurrent update wins the race")
    void updateShouldReturn409OnOptimisticLockingFailure() throws Exception {
        when(employeeService.update(eq(EMPLOYEE_ID), any()))
                .thenThrow(new ObjectOptimisticLockingFailureException(Employee.class, EMPLOYEE_ID));

        mockMvc.perform(put(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(readString(UPDATE_VALID)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(CONCURRENT_MODIFICATION));
    }

    // ---------------------------------------------------------------------
    // DELETE /employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /employees/{id}: should return 204 when the employee is deleted")
    void deleteShouldDeleteEmployee() throws Exception {
        mockMvc.perform(delete(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(employeeService).deleteById(EMPLOYEE_ID);
    }

    @Test
    @DisplayName("DELETE /employees/{id}: should return 404 when the employee does not exist")
    void deleteShouldReturn404WhenNotFound() throws Exception {
        doThrow(new EmployeeNotFoundException(EMPLOYEE_ID)).when(employeeService).deleteById(EMPLOYEE_ID);

        mockMvc.perform(delete(EMPLOYEE_BY_ID_PATH, EMPLOYEE_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(String.format(EMPLOYEE_NOT_FOUND, EMPLOYEE_ID)));
    }

    // ---------------------------------------------------------------------
    // GET /employees/search?name=
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("GET /employees/search: should return 200 with the matching employees")
    void searchShouldReturnMatchingEmployees() throws Exception {
        when(employeeService.searchByName("j")).thenReturn(employeeList());

        mockMvc.perform(get(SEARCH_PATH).param(NAME_PARAM, "j"))
                .andExpect(status().isOk())
                .andExpect(content().json(readString(EMPLOYEE_LIST_RESPONSE), true));
    }

    @Test
    @DisplayName("GET /employees/search: should return 400 when the name parameter is missing")
    void searchShouldReturn400WhenNameIsMissing() throws Exception {
        mockMvc.perform(get(SEARCH_PATH))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(String.format(MISSING_PARAMETER, NAME_PARAM)));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("GET /employees/search: should return 400 when the name parameter is blank")
    void searchShouldReturn400WhenNameIsBlank() throws Exception {
        mockMvc.perform(get(SEARCH_PATH).param(NAME_PARAM, "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value(NAME_PARAM))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(SEARCH_NAME_REQUIRED));

        verifyNoInteractions(employeeService);
    }

    // ---------------------------------------------------------------------
    // Unexpected errors
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Unexpected errors: should return 500 with a generic message and no internal details")
    void unexpectedErrorShouldReturn500WithoutInternalDetails() throws Exception {
        String internalDetail = "SQL secret detail";
        when(employeeService.findAll()).thenThrow(new IllegalStateException(internalDetail));

        mockMvc.perform(get(EMPLOYEES_PATH))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value(UNEXPECTED_ERROR))
                .andExpect(content().string(not(containsString(internalDetail))));
    }

    // ---------------------------------------------------------------------
    // Test data
    // ---------------------------------------------------------------------

    private EmployeeResponse employee() {
        return readObject(objectMapper, EMPLOYEE_RESPONSE, EmployeeResponse.class);
    }

    private List<EmployeeResponse> employeeList() {
        return readObject(objectMapper, EMPLOYEE_LIST_RESPONSE, new TypeReference<List<EmployeeResponse>>() {});
    }

    private static EmployeeRequest buildRequest() {
        return new EmployeeRequest("John", null, "Doe", null, Gender.MALE,
                LocalDate.of(1990, 5, 20), "Backend Developer", null);
    }
}
