package com.practice.hr.api.controller;

import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;

@RestController(value = "/api/v1/employees")
public class EmployeeControllerV1 {
    @GetMapping()
    public void getEmployees() {

    }

    @GetMapping("/{id}")
    public void getEmployeeById(@PathVariable("id") BigInteger id) {

    }

    @PostMapping()
    public void createEmployee() {
        // if succeed return 201
    }

    @PutMapping("/{id}")
    public void updateEmployee(@PathVariable("id") BigInteger id) {

    }

    @DeleteMapping("/{id}")
    public void deleteEmployee(@PathVariable("id") BigInteger id) {
        // if succeed 204
    }
}
