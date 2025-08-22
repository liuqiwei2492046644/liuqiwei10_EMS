package com.lqw.demo_2.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.entity.Employee;
import com.lqw.demo_2.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class EmployeeService {
    
    @Resource
    private EmployeeMapper employeeMapper;

    public Page<Employee> getEmployeePage(int current, int size) {
        Page<Employee> page = new Page<>(current, size);
        return employeeMapper.selectPage(page, null);
    }

    public boolean addEmployee(Employee employee) {
        if (employee.getStatus() == null || employee.getStatus().isEmpty()) {
            employee.setStatus("在职");
        }
        return employeeMapper.insert(employee) > 0;
    }

    public boolean updateEmployee(Employee employee) {
        return employeeMapper.updateById(employee) > 0;
    }

    public boolean deleteEmployee(Long id) {
        return employeeMapper.deleteById(id) > 0;
    }

    public boolean deleteEmployeesBatch(List<Long> ids) {
        return employeeMapper.deleteBatchIds(ids) > 0;
    }

    public Employee getEmployeeById(Long id) {
        return employeeMapper.selectById(id);
    }
}