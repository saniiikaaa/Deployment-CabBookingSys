import axios from './axios';

export const fareAPI = {
  calculateFare: async (fareData) => {
    const response = await axios.post('/fare/calculate', fareData);
    return response.data;
  },

  generateBill: async (billData) => {
    const response = await axios.post('/fare/bill', billData);
    return response.data;
  }
};
