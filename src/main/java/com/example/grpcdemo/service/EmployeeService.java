package com.example.grpcdemo.service;

import com.example.grpcdemo.model.EntityDepartment;
import com.example.grpcdemo.model.EntityEmployee;
import com.example.grpcdemo.repository.DepartmentRepository;
import com.example.grpcdemo.repository.EmployeeRepository;
import com.google.protobuf.ByteString;
import com.model.CreateEmployeeRequest;
import com.model.Department;
import com.model.Employee;
import com.model.EmployeeList;
import com.model.Empty;
import com.model.GetByIdRequest;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
public class EmployeeService extends com.model.EmployeeServiceGrpc.EmployeeServiceImplBase {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    @Override
    public void getEmployeeById(com.model.GetByIdRequest request, StreamObserver<Employee> responseObserver) {
        EntityEmployee entityEmployee = employeeRepository.findById(request.getId())
                .orElseThrow(EntityNotFoundException::new);
        Employee employee = Employee.newBuilder()
                .setId(entityEmployee.getId())
                .setActive(entityEmployee.isActive())
                .setAddressMap(entityEmployee.getAddress())
                .setName(entityEmployee.getName())
                .setSalary(entityEmployee.getSalary())
                .setProfilePic(ByteString.copyFrom(entityEmployee.getProfilePic()))
                .setDepartment(Department.newBuilder()
                        .setId(entityEmployee.getDepartment().getId())
                        .setName(entityEmployee.getDepartment().getName()).build())
                .build();
        responseObserver.onNext(employee);
        responseObserver.onCompleted();
    }

    @Transactional
    @Override
    public void getDepartmentById(GetByIdRequest request, StreamObserver<Department> responseObserver) {
        EntityDepartment entityDepartment = departmentRepository.findById(request.getId())
                .orElseThrow(EntityNotFoundException::new);
        Department department = Department.newBuilder()
                .setId(entityDepartment.getId())
                .setName(entityDepartment.getName())
                .build();
        responseObserver.onNext(department);
        responseObserver.onCompleted();
    }

    @Transactional
    @Override
    public void getAllEmployees(Empty request, StreamObserver<EmployeeList> responseObserver) {
        List<EntityEmployee> allEmployees = employeeRepository.findAll();

        List<Employee> employees = allEmployees.stream().map(entityEmployee ->
                Employee.newBuilder()
                        .setId(entityEmployee.getId())
                        .setName(entityEmployee.getName())
                        .setSalary(entityEmployee.getSalary())
                        .setAddressMap(entityEmployee.getAddress())
                        .setActive(entityEmployee.isActive())
                        .setProfilePic(ByteString.copyFrom(entityEmployee.getProfilePic() != null ? entityEmployee.getProfilePic() : new byte[0]))
                        .setDepartment(Department.newBuilder()
                                .setId(entityEmployee.getDepartment().getId())
                                .setName(entityEmployee.getDepartment().getName())
                                .build())
                        .build()
        ).toList();

        EmployeeList employeeList = EmployeeList.newBuilder()
                .addAllEmployees(employees)
                .build();

        responseObserver.onNext(employeeList);
        responseObserver.onCompleted();
    }

    @Transactional
    @Override
    public void addDepartment(com.model.CreateDepartmentRequest request, StreamObserver<Department> responseObserver) {
        EntityDepartment newDepartment = new EntityDepartment();
        newDepartment.setName(request.getName());

        EntityDepartment saved = departmentRepository.save(newDepartment);

        Department departmentResponse = Department.newBuilder()
                .setId(saved.getId())
                .setName(saved.getName())
                .build();

        responseObserver.onNext(departmentResponse);
        responseObserver.onCompleted();
    }

    @Transactional
    @Override
    public void addEmployee(CreateEmployeeRequest request, StreamObserver<Employee> responseObserver) {
        EntityDepartment department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new EntityNotFoundException("Department not found"));

        EntityEmployee newEmployee = new EntityEmployee();
        newEmployee.setName(request.getName());
        newEmployee.setSalary(request.getSalary());
        newEmployee.setDepartment(department);
        newEmployee.setAddress(request.getAddressMap());
        newEmployee.setActive(request.getActive());
        newEmployee.setProfilePic(request.getProfilePic().toByteArray());

        department.addEmployee(newEmployee);
        EntityEmployee saved = employeeRepository.save(newEmployee);

        Employee response = Employee.newBuilder()
                .setId(saved.getId())
                .setName(saved.getName())
                .setSalary(saved.getSalary())
                .setAddressMap(saved.getAddress())
                .setActive(saved.isActive())
                .setProfilePic(ByteString.copyFrom(saved.getProfilePic()))
                .setDepartment(Department.newBuilder()
                        .setId(saved.getDepartment().getId())
                        .setName(saved.getDepartment().getName())
                        .build())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
