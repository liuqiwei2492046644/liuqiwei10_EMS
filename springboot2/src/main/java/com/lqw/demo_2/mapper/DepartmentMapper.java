package com.lqw.demo_2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lqw.demo_2.entity.Department;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}