package com.lqw.demo_2.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.entity.Department;
import com.lqw.demo_2.entity.Employee;
import com.lqw.demo_2.mapper.DepartmentMapper;
import com.lqw.demo_2.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class DepartmentService {
    
    @Resource
    private DepartmentMapper departmentMapper;
    
    @Resource
    private EmployeeMapper employeeMapper;

    public Page<Department> getDepartmentPage(int current, int size) {
        Page<Department> page = new Page<>(current, size);
        return departmentMapper.selectPage(page, null);
    }

    public List<Department> getAllDepartments() {
        return departmentMapper.selectList(null);
    }

    public boolean addDepartment(Department department) {
        QueryWrapper<Department> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", department.getName());
        Department existing = departmentMapper.selectOne(queryWrapper);
        
        if (existing != null) {
            return false;
        }
        
        return departmentMapper.insert(department) > 0;
    }

    public boolean updateDepartment(Department department) {
        if (department.getId() == null) {
            return false;
        }
        
        QueryWrapper<Department> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", department.getName())
                   .ne("id", department.getId());
        Department existing = departmentMapper.selectOne(queryWrapper);
        
        if (existing != null) {
            return false;
        }
        
        return departmentMapper.updateById(department) > 0;
    }

    public boolean deleteDepartment(Long id) {
        QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("department_id", id);
        Long employeeCount = employeeMapper.selectCount(queryWrapper);
        
        if (employeeCount > 0) {
            return false;
        }
        
        return departmentMapper.deleteById(id) > 0;
    }

    public Department getDepartmentById(Long id) {
        return departmentMapper.selectById(id);
    }

    public boolean isDepartmentNameExists(String name) {
        QueryWrapper<Department> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        return departmentMapper.selectCount(queryWrapper) > 0;
    }
}