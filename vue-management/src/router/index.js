import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/login' // 默认重定向到登录页面
        },
        {
            path: '/home',
            name: 'index',
            component: () => import('../views/index.vue'),
            children: [
                {
                    path: '',
                    name: 'dashboard',
                    component: () => import('../views/Dashboard.vue')
                },
                {
                    path: '/userList',
                    name: 'userList',
                    component: () => import('../views/user/userList.vue')
                },
                {
                    path: '/employeeList',
                    name: 'employeeList',
                    component: () => import('../views/user/employeeList.vue')
                },
                {
                    path: '/departmentList',
                    name: 'departmentList',
                    component: () => import('../views/user/departmentList.vue')
                },
                {
                    path: '/productList',
                    name: 'productList',
                    component: () => import('../views/product/ProductList.vue')
                }
            ]
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../views/login.vue')
        },
        {
            path: '/register',
            name: 'register',
            component: () => import('../views/register.vue')
        },
        {
            path: '/forget',
            name: 'forget',
            component: () => import('../views/forget.vue')
        },
    ],
})

// 添加全局路由守卫
router.beforeEach((to, from, next) => {
    // 白名单路由，不需要登录即可访问
    const whiteList = ['/login', '/register', '/forget'];
    
    // 获取token
    const token = localStorage.getItem('token');
    
    // 如果访问的是白名单路由，直接通过
    if (whiteList.includes(to.path)) {
        // 如果已登录且访问登录页，重定向到主页
        if (to.path === '/login' && token) {
            next({ path: '/home' });
        } else {
            next();
        }
    } 
    // 如果访问的是需要登录的页面但未登录，重定向到登录页
    else if (!token) {
        next({ path: '/login' });
    } 
    // 其他情况正常通过
    else {
        next();
    }
})

export default router