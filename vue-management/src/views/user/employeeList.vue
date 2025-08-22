<template>
  <div style="padding: 20px;">
    <h2 style="margin-bottom: 20px;">员工信息管理</h2>
    
    <!-- 搜索和新增按钮 -->
    <div style="margin-bottom: 20px; display: flex; justify-content: space-between;">
      <div>
        <el-input
          v-model="searchForm.name"
          placeholder="请输入员工姓名"
          style="width: 200px; margin-right: 10px;"
          clearable
        />
        <el-button type="primary" @click="searchEmployees">搜索</el-button>
      </div>
      <el-button type="success" @click="showAddDialog">新增员工</el-button>
    </div>

    <!-- 员工列表表格 -->
    <el-table :data="employeeList" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="姓名" width="100"></el-table-column>
      <el-table-column prop="gender" label="性别" width="80">
        <template #default="scope">
          {{ scope.row.gender === '男' ? '男' : '女' }}
        </template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="80"></el-table-column>
      <el-table-column prop="phone" label="联系方式" width="120"></el-table-column>
      <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
      <el-table-column prop="departmentName" label="部门" width="120"></el-table-column>
      <el-table-column prop="position" label="职位" width="120"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === '在职' ? 'success' : 'info'">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="hireDate" label="入职日期" width="120"></el-table-column>
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteEmployee(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.currentPage"
      v-model:page-size="pagination.pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      style="margin-top: 20px; justify-content: center;"
    />

    <!-- 新增/编辑员工对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form :model="employeeForm" :rules="formRules" ref="employeeFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="employeeForm.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="employeeForm.gender" placeholder="请选择性别">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="employeeForm.age" :min="1" :max="120" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="employeeForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="employeeForm.email" />
        </el-form-item>
        <el-form-item label="部门" prop="departmentId">
          <el-select v-model="employeeForm.departmentId" placeholder="请选择部门">
            <el-option
              v-for="dept in departmentList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="employeeForm.position" />
        </el-form-item>
        <el-form-item label="入职日期" prop="hireDate">
          <el-date-picker
            v-model="employeeForm.hireDate"
            type="date"
            placeholder="请选择入职日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEmployee">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put, del } from '../../api/api.js'
import { ElNotification, ElMessageBox } from 'element-plus'

// 数据相关
const loading = ref(false)
const employeeList = ref([])
const departmentList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

// 表单相关
const employeeFormRef = ref()
const employeeForm = reactive({
  id: undefined,
  name: '',
  gender: '男',
  age: 18,
  phone: '',
  email: '',
  departmentId: undefined,
  position: '',
  hireDate: '',
  status: '在职'
})

// 搜索表单
const searchForm = reactive({
  name: ''
})

// 分页相关
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

// 获取员工列表
const getEmployeeList = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.currentPage,
      size: pagination.pageSize,
      name: searchForm.name
    }
    
    const data = await get('/employee/list', params)
    if (data.code === 200) {
      employeeList.value = data.data.records
      pagination.total = data.data.total
    } else {
      ElNotification({
        title: 'Error',
        message: data.message || '获取员工列表失败',
        type: 'error'
      })
    }
  } catch (error) {
    ElNotification({
      title: 'Error',
      message: '获取员工列表失败: ' + error.message,
      type: 'error'
    })
  } finally {
    loading.value = false
  }
}

// 获取部门列表
const getDepartmentList = async () => {
  try {
    const data = await get('/department/all')
    if (data.code === 200) {
      departmentList.value = data.data
    } else {
      ElNotification({
        title: 'Error',
        message: data.message || '获取部门列表失败',
        type: 'error'
      })
    }
  } catch (error) {
    ElNotification({
      title: 'Error',
      message: '获取部门列表失败: ' + error.message,
      type: 'error'
    })
  }
}

// 搜索员工
const searchEmployees = () => {
  pagination.currentPage = 1
  getEmployeeList()
}

// 显示新增对话框
const showAddDialog = () => {
  dialogTitle.value = '新增员工'
  isEdit.value = false
  dialogVisible.value = true
  // 重置表单
  Object.assign(employeeForm, {
    id: undefined,
    name: '',
    gender: '男',
    age: 18,
    phone: '',
    email: '',
    departmentId: undefined,
    position: '',
    hireDate: '',
    status: '在职'
  })
}

// 显示编辑对话框
const showEditDialog = (employee) => {
  dialogTitle.value = '编辑员工'
  isEdit.value = true
  dialogVisible.value = true
  // 填充表单数据
  Object.assign(employeeForm, employee)
}

// 提交员工信息
const submitEmployee = () => {
  employeeFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      let data
      if (isEdit.value) {
        // 编辑员工
        data = await put('/employee/update', employeeForm)
      } else {
        // 新增员工
        data = await post('/employee/add', employeeForm)
      }
      
      if (data.code === 200) {
        ElNotification({
          title: 'Success',
          message: data.message || (isEdit.value ? '编辑成功' : '新增成功'),
          type: 'success'
        })
        dialogVisible.value = false
        getEmployeeList()
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || (isEdit.value ? '编辑失败' : '新增失败'),
          type: 'error'
        })
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: (isEdit.value ? '编辑失败' : '新增失败') + ': ' + error.message,
        type: 'error'
      })
    }
  })
}

// 删除员工
const deleteEmployee = (employee) => {
  ElMessageBox.confirm(
    `确定要删除员工 ${employee.name} 吗？`,
    '确认删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const data = await del(`/employee/delete/${employee.id}`)
      if (data.code === 200) {
        ElNotification({
          title: 'Success',
          message: data.message || '删除成功',
          type: 'success'
        })
        getEmployeeList()
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || '删除失败',
          type: 'error'
        })
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: '删除失败: ' + error.message,
        type: 'error'
      })
    }
  }).catch(() => {
    // 取消删除
  })
}

// 批量删除员工
const batchDeleteEmployees = () => {
  ElMessageBox.confirm(
    '确定要批量删除选中的员工吗？',
    '确认删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    // 实现批量删除逻辑
  }).catch(() => {
    // 取消删除
  })
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  getEmployeeList()
}

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.currentPage = val
  getEmployeeList()
}

// 关闭对话框时的处理
const handleDialogClose = () => {
  employeeFormRef.value.resetFields()
}

// 初始化数据
onMounted(() => {
  getEmployeeList()
  getDepartmentList()
})
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
</style>