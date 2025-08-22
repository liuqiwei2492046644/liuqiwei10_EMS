package com.lqw.demo_2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.common.Result;
import com.lqw.demo_2.entity.Employee;
import com.lqw.demo_2.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/list")
    public Result<Page<Employee>> getEmployeeList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Employee> page = employeeService.getEmployeePage(current, size);
        return Result.success(page);
    }

    @PostMapping("/add")
    public Result<String> addEmployee(@RequestBody Employee employee) {
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            return Result.error("员工姓名不能为空");
        }
        
        if (employee.getGender() == null || employee.getGender().trim().isEmpty()) {
            return Result.error("性别不能为空");
        }
        
        if (employee.getAge() == null || employee.getAge() <= 0) {
            return Result.error("年龄必须大于0");
        }
        
        if (employee.getHireDate() == null) {
            return Result.error("入职日期不能为空");
        }
        
        boolean success = employeeService.addEmployee(employee);
        
        if (success) {
            return Result.success("添加员工成功");
        } else {
            return Result.error("添加员工失败");
        }
    }

    @PutMapping("/update")
    public Result<String> updateEmployee(@RequestBody Employee employee) {
        if (employee.getId() == null) {
            return Result.error("员工ID不能为空");
        }
        
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            return Result.error("员工姓名不能为空");
        }
        
        boolean success = employeeService.updateEmployee(employee);
        
        if (success) {
            return Result.success("更新员工信息成功");
        } else {
            return Result.error("更新员工信息失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteEmployee(@PathVariable Long id) {
        boolean success = employeeService.deleteEmployee(id);
        
        if (success) {
            return Result.success("删除员工成功");
        } else {
            return Result.error("删除员工失败");
        }
    }

    @DeleteMapping("/delete/batch")
    public Result<String> deleteEmployeesBatch(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的员工");
        }
        
        boolean success = employeeService.deleteEmployeesBatch(ids);
        
        if (success) {
            return Result.success("批量删除员工成功");
        } else {
            return Result.error("批量删除员工失败");
        }
    }

    @GetMapping("/{id}")
    public Result<Employee> getEmployee(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        
        if (employee != null) {
            return Result.success(employee);
        } else {
            return Result.error("员工不存在");
        }
    }
}