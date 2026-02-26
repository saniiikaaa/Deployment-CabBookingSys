import axios from './axios';

export const routesAPI = {
  calculateRoute: async (pickupLat, pickupLng, dropoffLat, dropoffLng) => {
    const response = await axios.post('/routes/calculate', {
      pickupLatitude: pickupLat,
      pickupLongitude: pickupLng,
      dropoffLatitude: dropoffLat,
      dropoffLongitude: dropoffLng
    });
    return response.data;
  },

  calculateRouteByRideId: async (rideId) => {
    const response = await axios.post('/routes/calculate/byRideId', { rideId: String(rideId) });
    return response.data;
  }
};
