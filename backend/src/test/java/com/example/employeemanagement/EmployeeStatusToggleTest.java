package com.example.employeemanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Full-context integration tests for the enable/disable toggle endpoint, run against an in-memory
 * H2 database (Mongo autoconfiguration excluded) so they don't require a live MySQL server.
 */
@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:statustoggletest;DB_CLOSE_DELAY=-1;MODE=MySQL",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
      "jwt.secret=integration-test-secret-key-please-do-not-use-in-production-0001",
      "webauthn.rp-id=localhost",
      "webauthn.rp-name=Employee Management System",
      "webauthn.allowed-origins=http://localhost:3000",
      "spring.autoconfigure.exclude="
          + "org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,"
          + "org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration,"
          + "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,"
          + "org.springframework.boot.autoconfigure.data.mongo.MongoReactiveDataAutoConfiguration,"
          + "org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration,"
          + "org.springframework.boot.autoconfigure.data.mongo.MongoReactiveRepositoriesAutoConfiguration"
    })
@AutoConfigureMockMvc
class EmployeeStatusToggleTest {

  /** MockMvc for issuing requests against the running context. */
  @Autowired private MockMvc mockMvc;

  /** The employee repository, used to seed data and assert persisted state. */
  @Autowired private EmployeeRepository employeeRepository;

  /** The department repository, used to seed the employee's department. */
  @Autowired private DepartmentRepository departmentRepository;

  /** The employee under test. */
  private Employee employee;

  /** Seeds a department and an enabled employee before each test. */
  @BeforeEach
  void setUp() {
    Department department = new Department();
    department.setName("Engineering");
    department = departmentRepository.save(department);

    employee = new Employee();
    employee.setFirstName("Ada");
    employee.setLastName("Lovelace");
    employee.setEmail("ada.lovelace@example.com");
    employee.setDepartment(department);
    employee.setAge(30);
    employee = employeeRepository.save(employee);
  }

  /** New employees default to enabled. */
  @Test
  void newEmployeeDefaultsToEnabled() {
    assertThat(employeeRepository.findById(employee.getId()).get().isEnabled()).isTrue();
  }

  /** Toggling twice disables then re-enables the employee, persisting each change. */
  @Test
  void togglingStatusDisablesThenReEnablesEmployee() throws Exception {
    mockMvc
        .perform(patch("/api/employees/{id}/status", employee.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled").value(false));

    assertThat(employeeRepository.findById(employee.getId()).get().isEnabled()).isFalse();

    mockMvc
        .perform(patch("/api/employees/{id}/status", employee.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled").value(true));

    assertThat(employeeRepository.findById(employee.getId()).get().isEnabled()).isTrue();
  }

  /** Toggling a non-existent employee returns 404. */
  @Test
  void togglingUnknownEmployeeReturnsNotFound() throws Exception {
    mockMvc.perform(patch("/api/employees/{id}/status", 999_999L)).andExpect(status().isNotFound());
  }
}
