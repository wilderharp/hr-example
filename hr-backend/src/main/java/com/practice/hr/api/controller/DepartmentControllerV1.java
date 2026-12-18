package com.practice.hr.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController(value="/api/v1/departments")
public class DepartmentControllerV1 {
    @GetMapping()
    public void getDepartments(){

    }
}
