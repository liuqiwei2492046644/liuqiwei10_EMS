#!/bin/bash

# 员工管理系统API测试脚本
# 使用curl命令测试各个接口

echo "========== 员工管理系统API测试 =========="

# 服务器地址
BASE_URL="http://localhost:8080"

# 1. 用户登录测试
echo
echo "1. 测试用户登录接口"
echo "请求: POST /user/login"
curl -X POST "${BASE_URL}/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  | jq '.'

# 2. 用户注册测试
echo
echo "2. 测试用户注册接口"
echo "请求: POST /user/register"
curl -X POST "${BASE_URL}/user/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456","confirmPassword":"123456","email":"test@example.com"}' \
  | jq '.'

# 3. 获取员工列表
echo
echo "3. 测试获取员工列表接口"
echo "请求: GET /employee/list"
curl -X GET "${BASE_URL}/employee/list?current=1&size=10" \
  -H "Content-Type: application/json" \
  | jq '.'

# 4. 添加员工
echo
echo "4. 测试添加员工接口"
echo "请求: POST /employee/add"
curl -X POST "${BASE_URL}/employee/add" \
  -H "Content-Type: application/json" \
  -d '{"name":"张三","gender":"男","age":28,"phone":"13800138000","email":"zhangsan@example.com","departmentId":1,"position":"工程师","hireDate":"2023-01-15"}' \
  | jq '.'

# 5. 更新员工信息
echo
echo "5. 测试更新员工信息接口"
echo "请求: PUT /employee/update"
# 注意：需要先确保数据库中存在ID为1的员工记录
curl -X PUT "${BASE_URL}/employee/update" \
  -H "Content-Type: application/json" \
  -d '{"id":1,"name":"张三丰","gender":"男","age":29,"phone":"13800138001","email":"zhangsanfeng@example.com","departmentId":1,"position":"高级工程师","hireDate":"2023-01-15"}' \
  | jq '.'

# 6. 获取部门列表
echo
echo "6. 测试获取部门列表接口"
echo "请求: GET /department/list"
curl -X GET "${BASE_URL}/department/list?current=1&size=10" \
  -H "Content-Type: application/json" \
  | jq '.'

# 7. 获取所有部门
echo
echo "7. 测试获取所有部门接口"
echo "请求: GET /department/all"
curl -X GET "${BASE_URL}/department/all" \
  -H "Content-Type: application/json" \
  | jq '.'

# 8. 添加部门
echo
echo "8. 测试添加部门接口"
echo "请求: POST /department/add"
curl -X POST "${BASE_URL}/department/add" \
  -H "Content-Type: application/json" \
  -d '{"name":"技术部","description":"负责技术研发工作"}' \
  | jq '.'

# 9. 更新部门信息
echo
echo "9. 测试更新部门信息接口"
echo "请求: PUT /department/update"
# 注意：需要先确保数据库中存在ID为1的部门记录
curl -X PUT "${BASE_URL}/department/update" \
  -H "Content-Type: application/json" \
  -d '{"id":1,"name":"技术部","description":"负责核心技术研发工作"}' \
  | jq '.'

echo
echo "========== API测试完成 =========="