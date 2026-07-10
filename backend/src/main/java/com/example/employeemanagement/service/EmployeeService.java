package com.example.employeemanagement.service;

import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.EmployeeRepository;
import java.util.List;
import java.util.Optional;
import javax.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** This class represents the service for employees. */
@Service
public class EmployeeService {

  /** The employee repository. */
  @Autowired private EmployeeRepository employeeRepository;

  /** The JPA entity manager, used to flush and clear the persistence context after save. */
  @Autowired private EntityManager entityManager;

  /**
   * Get all employees.
   *
   * @return List of all employees
   */
  public List<Employee> getAllEmployees() {
    return employeeRepository.findAllWithDepartments();
  }

  /**
   * Get employee by ID.
   *
   * @param id ID of the employee to be retrieved
   * @return Employee with the specified ID
   */
  public Optional<Employee> getEmployeeById(Long id) {
    return employeeRepository.findByIdWithDepartment(id);
  }

  /**
   * Save an employee.
   *
   * @param employee Employee to be saved
   * @return Saved employee
   */
  @Transactional
  public Employee saveEmployee(Employee employee) {
    Employee saved = employeeRepository.save(employee);
    entityManager.flush();
    entityManager.clear();
    return employeeRepository.findByIdWithDepartment(saved.getId()).orElse(saved);
  }

  /**
   * Deletes an employee by their ID.
   *
   * @param id the ID of the employee to delete
   */
  public void deleteEmployee(Long id) {
    employeeRepository.deleteById(id);
  }

  /**
   * Flips an employee's enabled/active status (enabled becomes disabled, and vice versa).
   *
   * @param id the ID of the employee whose status should be toggled
   * @return the updated employee
   * @throws ResourceNotFoundException if no employee exists with the given ID
   */
  @Transactional
  public Employee toggleEmployeeStatus(Long id) {
    Employee employee =
        employeeRepository
            .findByIdWithDepartment(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    employee.setEnabled(!employee.isEnabled());
    return saveEmployee(employee);
  }
}
