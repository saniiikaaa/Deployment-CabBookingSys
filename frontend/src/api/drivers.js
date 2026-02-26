import axios from './axios';

export const driversAPI = {
  updateLocation: async (driverId, latitude, longitude) => {
    const response = await axios.post(`/cab/driver/update?driverId=${driverId}`, {
      latitude,
      longitude
    });
    return response.data;
  },

  updateStatus: async (driverId, status) => {
    const response = await axios.post(`/cab/driver/status?driverId=${driverId}&status=${status}`);
    return response.data;
  },

  getNearbyDrivers: async (lat, lng, radius = 5000) => {
    const response = await axios.get(`/cab/availability/nearby`, {
      params: { lat, lng, radius }
    });
    return response.data;
  },

  getDriverProfile: async (driverId) => {
    const response = await axios.get(`/cab/drivers/${driverId}`);
    return response.data;
  }
};
