import axios from './axios';

export const paymentsAPI = {
  createPayment: async (paymentData) => {
    const response = await axios.post('/payments/create', paymentData);
    return response.data;
  },

  createPaymentIntent: async (paymentData) => {
    const response = await axios.post('/payments/create-intent', paymentData);
    return response.data;
  },

  confirmPayment: async (paymentId, tokenId) => {
    const response = await axios.post(`/payments/${paymentId}/confirm`, null, {
      params: { tokenId }
    });
    return response.data;
  },

  confirmPaymentWithMethod: async (paymentId, paymentMethodId) => {
    const response = await axios.post(`/payments/${paymentId}/confirm-with-method`, null, {
      params: { paymentMethodId }
    });
    return response.data;
  },

  getPayment: async (paymentId) => {
    const response = await axios.get(`/payments/${paymentId}`);
    return response.data;
  },

  getRidePayments: async (rideId) => {
    const response = await axios.get(`/payments/ride/${rideId}`);
    return response.data;
  },

  getUserPayments: async (userId) => {
    const response = await axios.get(`/payments/user/${userId}`);
    return response.data;
  }
};
