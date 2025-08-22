package com.lqw.demo_2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.common.Result;
import com.lqw.demo_2.entity.Department;
import com.lqw.demo_2.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {
    
    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")
    public Result<Page<Department>> getDepartmentList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Department> page = departmentService.getDepartmentPage(current, size);
        return Result.success(page);
    }

    @GetMapping("/all")
    public Result<List<Department>> getAllDepartments() {
        List<Department> departments = departmentService.getAllDepartments();
        return Result.success(departments);
    }

    @PostMapping("/add")
    public Result<String> addDepartment(@RequestBody Department department) {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            return Result.error("部门名称不能为空");
        }
        
        boolean success = departmentService.addDepartment(department);
        
        if (success) {
            return Result.success("添加部门成功");
        } else {
            return Result.error("部门名称已存在");
        }
    }

    @PutMapping("/update")
    public Result<String> updateDepartment(@RequestBody Department department) {
        if (department.getId() == null) {
            return Result.error("部门ID不能为空");
        }
        
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            return Result.error("部门名称不能为空");
        }
        
        boolean success = departmentService.updateDepartment(department);
        
        if (success) {
            return Result.success("更新部门信息成功");
        } else {
            return Result.error("部门名称已存在或更新失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteDepartment(@PathVariable Long id) {
        boolean success = departmentService.deleteDepartment(id);
        
        if (success) {
            return Result.success("删除部门成功");
        } else {
            return Result.error("该部门下还有员工，不能删除");
        }
    }

    @GetMapping("/{id}")
    public Result<Department> getDepartment(@PathVariable Long id) {
        Department department = departmentService.getDepartmentById(id);
        
        if (department != null) {
            return Result.success(department);
        } else {
            return Result.error("部门不存在");
        }
    }
}