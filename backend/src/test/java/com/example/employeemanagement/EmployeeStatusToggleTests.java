package com.example.employeemanagement;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
 * Full-context integration tests for the employee enable/disable toggle endpoint (KAN-2). Runs
 * against an in-memory H2 database with MongoDB auto-configuration excluded, mirroring {@link
 * PasskeyApiIntegrationTest}.
 */
@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:employeestatustoggletest;DB_CLOSE_DELAY=-1;MODE=MySQL",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
      "jwt.secret=integration-test-secret-key-please-do-not-use-in-production-0002",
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
class EmployeeStatusToggleTests {

  /** MockMvc for issuing requests against the running context. */
  @Autowired private MockMvc mockMvc;

  /** The employee repository, used to seed an employee before each test. */
  @Autowired private EmployeeRepository employeeRepository;

  /** The department repository, used to seed a department for the employee to belong to. */
  @Autowired private DepartmentRepository departmentRepository;

  /** The seeded employee's ID. */
  private Long employeeId;

  /** Seeds a department and an enabled employee before each test. */
  @BeforeEach
  void setUp() {
    Department department = new Department();
    department.setName("Engineering");
    department = departmentRepository.save(department);

    Employee employee = new Employee();
    employee.setFirstName("Ada");
    employee.setLastName("Lovelace");
    employee.setEmail("ada.lovelace@example.com");
    employee.setDepartment(department);
    employee.setAge(30);
    employee = employeeRepository.save(employee);

    employeeId = employee.getId();
  }

  /** New employees should default to enabled=true. */
  @Test
  void newEmployeesDefaultToEnabled() throws Exception {
    mockMvc
        .perform(get("/api/employees/{id}", employeeId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled", is(true)));
  }

  /** PATCH .../status flips an enabled employee to disabled. */
  @Test
  void togglingAnEnabledEmployeeDisablesThem() throws Exception {
    mockMvc
        .perform(patch("/api/employees/{id}/status", employeeId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled", is(false)));

    assertEnabledInDatabase(false);
  }

  /** Toggling twice flips an employee back from disabled to enabled. */
  @Test
  void togglingADisabledEmployeeReEnablesThem() throws Exception {
    mockMvc.perform(patch("/api/employees/{id}/status", employeeId)).andExpect(status().isOk());

    mockMvc
        .perform(patch("/api/employees/{id}/status", employeeId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled", is(true)));

    assertEnabledInDatabase(true);
  }

  /** Toggling a non-existent employee returns 404. */
  @Test
  void togglingAnUnknownEmployeeReturnsNotFound() throws Exception {
    mockMvc
        .perform(patch("/api/employees/{id}/status", employeeId + 999_999))
        .andExpect(status().isNotFound());
  }

  private void assertEnabledInDatabase(boolean expected) {
    Employee reloaded = employeeRepository.findById(employeeId).orElseThrow();
    org.assertj.core.api.Assertions.assertThat(reloaded.isEnabled()).isEqualTo(expected);
  }
}
