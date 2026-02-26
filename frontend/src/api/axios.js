import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8056';

const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add JWT token
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
      alert('Session expired. Please login again.');
    } else if (error.response?.status === 403) {
      alert('You do not have permission to perform this action.');
    } else if (error.response?.status === 404) {
      alert('Resource not found.');
    } else if (error.response?.status >= 500) {
      alert('Server error. Please try again later.');
    } else if (error.response?.data?.error) {
      alert(error.response.data.error);
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
