import axios from './axios';

export const authAPI = {
  login: async (email, password) => {
    const response = await axios.post('/users/login', { email, password });
    return response.data;
  },

  register: async (userData) => {
    const response = await axios.post('/users/register', userData);
    return response.data;
  },

  getProfile: async (userId) => {
    const response = await axios.get(`/users/${userId}`);
    return response.data;
  },

  updateProfile: async (userId, userData) => {
    const response = await axios.put(`/users/${userId}`, userData);
    return response.data;
  },

  addRole: async (userId, role) => {
    const response = await axios.post(`/users/${userId}/roles/add`, { role });
    return response.data;
  }
};
