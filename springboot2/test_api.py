#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
员工管理系统API测试脚本
使用Python requests库测试后端接口
"""

import requests
import json

# 配置
BASE_URL = "http://localhost:8080"
HEADERS = {"Content-Type": "application/json"}

def print_result(title, response):
    """打印测试结果"""
    print(f"\n{'='*20} {title} {'='*20}")
    print(f"状态码: {response.status_code}")
    try:
        result = response.json()
        print(f"响应: {json.dumps(result, indent=2, ensure_ascii=False)}")
        return result
    except:
        print(f"响应内容: {response.text}")
        return None

def test_user_login():
    """测试用户登录"""
    url = f"{BASE_URL}/user/login"
    data = {
        "username": "admin",
        "password": "123456"
    }
    
    response = requests.post(url, headers=HEADERS, json=data)
    return print_result("用户登录", response)

def test_user_register():
    """测试用户注册"""
    url = f"{BASE_URL}/user/register"
    data = {
        "username": "testuser",
        "password": "123456",
        "confirmPassword": "123456",
        "email": "test@example.com"
    }
    
    response = requests.post(url, headers=HEADERS, json=data)
    return print_result("用户注册", response)

def test_get_user_list():
    """测试获取用户列表"""
    url = f"{BASE_URL}/user/list"
    params = {
        "page": 1,
        "size": 10
    }
    
    response = requests.get(url, params=params)
    return print_result("获取用户列表", response)

def test_get_employee_list():
    """测试获取员工列表"""
    url = f"{BASE_URL}/employee/list"
    params = {
        "current": 1,
        "size": 10
    }
    
    response = requests.get(url, params=params)
    return print_result("获取员工列表", response)

def test_add_employee():
    """测试添加员工"""
    url = f"{BASE_URL}/employee/add"
    data = {
        "name": "张三",
        "gender": "男",
        "age": 28,
        "phone": "13800138000",
        "email": "zhangsan@example.com",
        "departmentId": 1,
        "position": "工程师",
        "hireDate": "2023-01-15"
    }
    
    response = requests.post(url, headers=HEADERS, json=data)
    return print_result("添加员工", response)

def test_update_employee():
    """测试更新员工信息"""
    url = f"{BASE_URL}/employee/update"
    data = {
        "id": 1,
        "name": "张三丰",
        "gender": "男",
        "age": 29,
        "phone": "13800138001",
        "email": "zhangsanfeng@example.com",
        "departmentId": 1,
        "position": "高级工程师",
        "hireDate": "2023-01-15"
    }
    
    response = requests.put(url, headers=HEADERS, json=data)
    return print_result("更新员工", response)

def test_get_department_list():
    """测试获取部门列表"""
    url = f"{BASE_URL}/department/list"
    params = {
        "current": 1,
        "size": 10
    }
    
    response = requests.get(url, params=params)
    return print_result("获取部门列表", response)

def test_get_all_departments():
    """测试获取所有部门"""
    url = f"{BASE_URL}/department/all"
    
    response = requests.get(url)
    return print_result("获取所有部门", response)

def test_add_department():
    """测试添加部门"""
    url = f"{BASE_URL}/department/add"
    data = {
        "name": "技术部",
        "description": "负责技术研发工作"
    }
    
    response = requests.post(url, headers=HEADERS, json=data)
    return print_result("添加部门", response)

def test_update_department():
    """测试更新部门信息"""
    url = f"{BASE_URL}/department/update"
    data = {
        "id": 1,
        "name": "技术部",
        "description": "负责核心技术研发工作"
    }
    
    response = requests.put(url, headers=HEADERS, json=data)
    return print_result("更新部门", response)

def main():
    """主函数"""
    print("开始测试员工管理系统API...")
    
    # 测试用户相关接口
    test_user_login()
    test_user_register()
    test_get_user_list()
    
    # 测试员工相关接口
    test_get_employee_list()
    test_add_employee()
    test_update_employee()
    
    # 测试部门相关接口
    test_get_department_list()
    test_get_all_departments()
    test_add_department()
    test_update_department()
    
    print("\n" + "="*50)
    print("API测试完成")

if __name__ == "__main__":
    main()