import axios from './axios';

export const ridesAPI = {
  createRide: async (rideData) => {
    const response = await axios.post('/rides', rideData);
    return response.data;
  },

  getAllRides: async () => {
    const response = await axios.get('/rides');
    return response.data;
  },

  getRideById: async (rideId) => {
    const response = await axios.get(`/rides/${rideId}`);
    return response.data;
  },

  getUserRides: async (userId) => {
    const response = await axios.get(`/rides/user/${userId}`);
    return response.data;
  },

  updateRide: async (rideId, rideData) => {
    const response = await axios.put(`/rides/${rideId}`, rideData);
    return response.data;
  },

  updateRidePricing: async (rideId, distanceKm, fare) => {
    const response = await axios.patch(`/rides/${rideId}/pricing`, { distanceKm, fare });
    return response.data;
  },

  updateRideRoute: async (rideId, routeId, estimatedDurationSeconds, distanceKm) => {
    const response = await axios.patch(`/rides/${rideId}/route`, {
      routeId,
      estimatedDurationSeconds,
      distanceKm
    });
    return response.data;
  },

  deleteRide: async (rideId) => {
    const response = await axios.delete(`/rides/${rideId}`);
    return response.data;
  },

  cancelRide: async (rideId) => {
    // Use the existing PUT endpoint to update the ride status
    // First get the current ride data
    const currentRide = await axios.get(`/rides/${rideId}`);
    
    // Update only the status field
    const updatedRide = {
      ...currentRide.data,
      status: 'CANCELLED'
    };
    
    const response = await axios.put(`/rides/${rideId}`, updatedRide);
    return response.data;
  }
};
