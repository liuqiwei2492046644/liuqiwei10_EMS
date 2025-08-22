import axios from 'axios';
import router from '../router'; // Import router to handle navigation

// 创建一个Axios实例
const apiClient = axios.create({
    baseURL: 'http://localhost:8080', // 修改为基础URL为localhost
    headers: {
        'Content-Type': 'application/json', // 默认的请求头
    },
});

// 请求拦截器
apiClient.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器
apiClient.interceptors.response.use(
    response => {
        return response;
    },
    error => {
        if (error.response && error.response.status === 401) {
            // Token is invalid or expired
            localStorage.removeItem('token'); // Remove the token
            // Redirect to login page
            router.push('/login');
        }
        return Promise.reject(error);
    }
);

// 封装GET请求，参数通过查询字符串传递
export const get = async (url, params = {}) => {
    try {
        const response = await apiClient.get(url, { params }); // 传递参数
        return response.data; // 返回响应的数据
    } catch (error) {
        // The response interceptor will handle 401 errors, but we can still log other errors
        if (error.response?.status !== 401) {
            console.error('GET请求失败:', error.message);
        }
        throw error;
    }
};

// 封装POST请求
export const post = async (url, data = {}) => {
    try {
        const response = await apiClient.post(url, data);
        return response.data;
    } catch (error) {
        if (error.response?.status !== 401) {
            console.error('POST请求失败:', error.message);
        }
        throw error;
    }
};

// 封装POST请求（用于文件上传）
export const postWithFile = async (url, data = {}) => {
    try {
        const response = await apiClient.post(url, data, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        });
        return response.data;
    } catch (error) {
        if (error.response?.status !== 401) {
            console.error('POST请求失败:', error.message);
        }
        throw error;
    }
};

// 封装PUT请求
export const put = async (url, data = {}) => {
    try {
        const response = await apiClient.put(url, data);
        return response.data;
    } catch (error) {
        if (error.response?.status !== 401) {
            console.error('PUT请求失败:', error.message);
        }
        throw error;
    }
};

// 封装PUT请求（用于文件上传）
export const putWithFile = async (url, data = {}) => {
    try {
        const response = await apiClient.put(url, data, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        });
        return response.data;
    } catch (error) {
        if (error.response?.status !== 401) {
            console.error('PUT请求失败:', error.message);
        }
        throw error;
    }
};

// 封装DELETE请求
export const del = async (url, params = {}) => {
    try {
        const response = await apiClient.delete(url, { params });
        return response.data;
    } catch (error) {
        if (error.response?.status !== 401) {
            console.error('DELETE请求失败:', error.message);
        }
        throw error;
    }
};

export default apiClient; // 导出Axios实例