package com.babel.employee.repository;

import com.babel.employee.entity.Employee;
import com.babel.employee.entity.enums.Gender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.babel.employee.constants.PersistenceConstants.NAME_MAX_LENGTH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("save should generate id, registration date, age and default active flag")
    void saveShouldPopulateGeneratedFields() {
        Employee employee = buildEmployee("John", "Doe");

        Employee saved = employeeRepository.saveAndFlush(employee);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getRegistrationDate()).isNotNull();
        assertThat(saved.getActive()).isTrue();
        assertThat(saved.getAge()).isPositive();
    }

    @Test
    @DisplayName("findById should return the persisted employee")
    void findByIdShouldReturnPersistedEmployee() {
        Employee persisted = entityManager.persistFlushFind(buildEmployee("John", "Doe"));
        entityManager.clear();

        assertThat(employeeRepository.findById(persisted.getId()))
                .isPresent()
                .get()
                .extracting(Employee::getFirstName, Employee::getPaternalLastName)
                .containsExactly("John", "Doe");
    }

    @Test
    @DisplayName("findById should return empty when the employee does not exist")
    void findByIdShouldReturnEmptyWhenNotFound() {
        assertThat(employeeRepository.findById(Long.MAX_VALUE)).isEmpty();
    }

    @Test
    @DisplayName("findAll should return all persisted employees")
    void findAllShouldReturnAllPersistedEmployees() {
        persistDefaultEmployees();

        List<Employee> employees = employeeRepository.findAll();

        assertThat(employees)
                .hasSize(3)
                .extracting(Employee::getPaternalLastName)
                .containsExactlyInAnyOrder("Doe", "Smith", "Sloan");
    }

    @ParameterizedTest(name = "search term \"{0}\" should match both Janes")
    @ValueSource(strings = {"Jane", "ja", "JA", "aN", "ane"})
    @DisplayName("findByFirstNameContainingIgnoreCase should match partially ignoring case")
    void findByFirstNameShouldMatchPartiallyIgnoringCase(String searchTerm) {
        persistDefaultEmployees();

        List<Employee> employees = employeeRepository.findByFirstNameContainingIgnoreCase(searchTerm);

        assertThat(employees)
                .hasSize(2)
                .extracting(Employee::getPaternalLastName)
                .containsExactlyInAnyOrder("Smith", "Sloan");
    }

    @Test
    @DisplayName("findByFirstNameContainingIgnoreCase should return empty list when nothing matches")
    void findByFirstNameShouldReturnEmptyListWhenNothingMatches() {
        persistDefaultEmployees();

        List<Employee> employees = employeeRepository.findByFirstNameContainingIgnoreCase("xyz");

        assertThat(employees).isEmpty();
    }

    @Test
    @DisplayName("findByFirstNameContainingIgnoreCase should not search in last names")
    void findByFirstNameShouldNotMatchLastNames() {
        persistDefaultEmployees();

        List<Employee> employees = employeeRepository.findByFirstNameContainingIgnoreCase("Smith");

        assertThat(employees).isEmpty();
    }

    @Test
    @DisplayName("update should recalculate age when birth date changes")
    void updateShouldRecalculateAgeWhenBirthDateChanges() {
        Employee persisted = entityManager.persistFlushFind(buildEmployee("John", "Doe"));

        persisted.setBirthDate(LocalDate.now(ZoneOffset.UTC).minusYears(20));
        entityManager.flush();
        entityManager.clear();

        Employee updated = entityManager.find(Employee.class, persisted.getId());
        assertThat(updated.getAge()).isEqualTo(20);
    }

    @Test
    @DisplayName("update should not modify the registration date")
    void updateShouldNotModifyRegistrationDate() {
        Long id = entityManager.persistAndGetId(buildEmployee("John", "Doe"), Long.class);
        entityManager.flush();
        entityManager.clear();
        LocalDateTime originalRegistrationDate = entityManager.find(Employee.class, id).getRegistrationDate();
        entityManager.clear();

        Employee employee = entityManager.find(Employee.class, id);
        employee.setRegistrationDate(LocalDateTime.of(2000, 1, 1, 0, 0));
        employee.setJobTitle("Tech Lead");
        entityManager.flush();
        entityManager.clear();

        Employee updated = entityManager.find(Employee.class, id);
        assertThat(updated.getJobTitle()).isEqualTo("Tech Lead");
        assertThat(updated.getRegistrationDate()).isEqualTo(originalRegistrationDate);
    }

    @Test
    @DisplayName("update should change version")
    void updateShouldChangeVersion() {
        Employee employee = entityManager.persistFlushFind(buildEmployee("John", "Doe"));
        assertThat(employee.getVersion()).isEqualTo(0L);
        employee.setJobTitle("Architect");
        entityManager.flush();
        entityManager.clear();
        Employee updatedEmployee = employeeRepository.findById(employee.getId()).get();

        assertThat(updatedEmployee.getVersion()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deleteById should remove the employee")
    void deleteByIdShouldRemoveEmployee() {
        Long id = entityManager.persistAndGetId(buildEmployee("John", "Doe"), Long.class);
        entityManager.flush();
        entityManager.clear();

        employeeRepository.deleteById(id);
        entityManager.flush();
        entityManager.clear();

        assertThat(employeeRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("save should fail when a required column is null")
    void saveShouldFailWhenRequiredColumnIsNull() {
        Employee employee = buildEmployee(null, "Doe");

        assertThatThrownBy(() -> employeeRepository.saveAndFlush(employee))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("save should fail when a value exceeds the column length")
    void saveShouldFailWhenValueExceedsColumnLength() {
        Employee employee = buildEmployee("J".repeat(NAME_MAX_LENGTH + 1), "Doe");

        assertThatThrownBy(() -> employeeRepository.saveAndFlush(employee))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void persistDefaultEmployees() {
        entityManager.persist(buildEmployee("John", "Doe"));
        entityManager.persist(buildEmployee("Jane", "Smith"));
        entityManager.persist(buildEmployee("Jane", "Sloan"));
        entityManager.flush();
        entityManager.clear();
    }

    private Employee buildEmployee(String firstName, String paternalLastName) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setPaternalLastName(paternalLastName);
        employee.setGender(Gender.MALE);
        employee.setBirthDate(LocalDate.of(1990, 5, 20));
        employee.setJobTitle("Backend Developer");
        return employee;
    }
}
