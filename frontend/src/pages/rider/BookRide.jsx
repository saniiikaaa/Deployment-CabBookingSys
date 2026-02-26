import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import { routesAPI } from '../../api/routes';
import { fareAPI } from '../../api/fare';
import Map from '../../components/common/Map';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDuration, formatDistance } from '../../utils/formatters';
import { RIDE_TYPE } from '../../utils/constants';

// Geocoding function using OpenStreetMap Nominatim
const geocodeAddress = async (address) => {
  try {
    const response = await fetch(
      `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(address)}&limit=1`
    );
    const data = await response.json();
    
    if (data && data.length > 0) {
      return {
        lat: parseFloat(data[0].lat),
        lng: parseFloat(data[0].lon),
        displayName: data[0].display_name
      };
    }
    throw new Error('Location not found');
  } catch (error) {
    throw new Error('Failed to geocode address');
  }
};

const BookRide = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState({
    pickupLocation: '',
    dropLocation: '',
    pickupLat: '',
    pickupLng: '',
    dropLat: '',
    dropLng: '',
    rideType: RIDE_TYPE.ECONOMY
  });
  
  const [routeData, setRouteData] = useState(null);
  const [fareData, setFareData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [calculating, setCalculating] = useState(false);
  const [geocoding, setGeocoding] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleGeocodePickup = async () => {
    if (!formData.pickupLocation.trim()) {
      setError('Please enter a pickup location');
      return;
    }

    setGeocoding(true);
    setError('');

    try {
      const result = await geocodeAddress(formData.pickupLocation);
      setFormData({
        ...formData,
        pickupLat: result.lat,
        pickupLng: result.lng,
        pickupLocation: result.displayName
      });
    } catch (err) {
      setError('Failed to find pickup location. Please try a different address.');
    } finally {
      setGeocoding(false);
    }
  };

  const handleGeocodeDrop = async () => {
    if (!formData.dropLocation.trim()) {
      setError('Please enter a drop location');
      return;
    }

    setGeocoding(true);
    setError('');

    try {
      const result = await geocodeAddress(formData.dropLocation);
      setFormData({
        ...formData,
        dropLat: result.lat,
        dropLng: result.lng,
        dropLocation: result.displayName
      });
    } catch (err) {
      setError('Failed to find drop location. Please try a different address.');
    } finally {
      setGeocoding(false);
    }
  };

  const handleCalculate = async () => {
    if (!formData.pickupLat || !formData.dropLat) {
      setError('Please search for both pickup and drop locations first');
      return;
    }

    setCalculating(true);
    setError('');

    try {
      // Calculate route
      const routeResponse = await routesAPI.calculateRoute(
        parseFloat(formData.pickupLat),
        parseFloat(formData.pickupLng),
        parseFloat(formData.dropLat),
        parseFloat(formData.dropLng)
      );
      console.log('Route response:', routeResponse);
      setRouteData(routeResponse);

      // Calculate fare using distance and duration from route response
      // Backend returns: totalDistance (in km), estimatedDuration (in seconds)
      const fareRequest = {
        distanceKm: routeResponse.totalDistance || 0,
        durationMinutes: routeResponse.estimatedDuration ? routeResponse.estimatedDuration / 60 : 0,
        peakHour: false
      };
      console.log('Fare request:', fareRequest);
      
      const fareResponse = await fareAPI.calculateFare(fareRequest);
      console.log('Fare response:', fareResponse);
      console.log('Total fare from response:', fareResponse.totalFare);
      setFareData(fareResponse);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to calculate route and fare. Please try again.');
      console.error('Calculate error:', err);
    } finally {
      setCalculating(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!fareData) {
      setError('Please calculate fare before booking');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const rideData = {
        userId: user.id,
        pickup: formData.pickupLocation,
        dropoff: formData.dropLocation,
        pickupLatitude: parseFloat(formData.pickupLat),
        pickupLongitude: parseFloat(formData.pickupLng),
        dropoffLatitude: parseFloat(formData.dropLat),
        dropoffLongitude: parseFloat(formData.dropLng),
        rideType: formData.rideType,
        fare: fareData?.totalFare || 0
      };

      console.log('Creating ride with data:', rideData);
      console.log('Fare data object:', fareData);
      console.log('Extracted fare:', fareData?.totalFare);
      const ride = await ridesAPI.createRide(rideData);
      console.log('Ride created:', ride);
      navigate(`/rider/rides/${ride.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to book ride. Please try again.');
      console.error('Booking error:', err);
    } finally {
      setLoading(false);
    }
  };

  const pickupCoords = formData.pickupLat && formData.pickupLng 
    ? [parseFloat(formData.pickupLat), parseFloat(formData.pickupLng)]
    : null;
  
  const dropCoords = formData.dropLat && formData.dropLng
    ? [parseFloat(formData.dropLat), parseFloat(formData.dropLng)]
    : null;

  const routeCoords = routeData?.coordinates || [];

  return (
    <div className="page-container">
      <h1 className="page-title">Book a Ride</h1>

      {error && <div className="error-message">{error}</div>}

      <div className="book-ride-layout">
        <div className="book-ride-form">
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Pickup Location</label>
              <div className="location-input-group">
                <input
                  type="text"
                  name="pickupLocation"
                  value={formData.pickupLocation}
                  onChange={handleChange}
                  placeholder="Enter pickup address (e.g., Connaught Place, Delhi)"
                  required
                />
                <button
                  type="button"
                  onClick={handleGeocodePickup}
                  className="btn-secondary"
                  disabled={geocoding}
                  style={{ marginTop: '8px' }}
                >
                  {geocoding ? <LoadingSpinner size="small" /> : 'Search'}
                </button>
              </div>
              {formData.pickupLat && (
                <small className="coordinates-display">
                  📍 {formData.pickupLat.toFixed(4)}, {formData.pickupLng.toFixed(4)}
                </small>
              )}
            </div>

            <div className="form-group">
              <label>Drop Location</label>
              <div className="location-input-group">
                <input
                  type="text"
                  name="dropLocation"
                  value={formData.dropLocation}
                  onChange={handleChange}
                  placeholder="Enter drop address (e.g., India Gate, Delhi)"
                  required
                />
                <button
                  type="button"
                  onClick={handleGeocodeDrop}
                  className="btn-secondary"
                  disabled={geocoding}
                  style={{ marginTop: '8px' }}
                >
                  {geocoding ? <LoadingSpinner size="small" /> : 'Search'}
                </button>
              </div>
              {formData.dropLat && (
                <small className="coordinates-display">
                  📍 {formData.dropLat.toFixed(4)}, {formData.dropLng.toFixed(4)}
                </small>
              )}
            </div>

            <div className="form-group">
              <label>Ride Type</label>
              <select
                name="rideType"
                value={formData.rideType}
                onChange={handleChange}
                required
              >
                <option value={RIDE_TYPE.ECONOMY}>Economy</option>
                <option value={RIDE_TYPE.PREMIUM}>Premium</option>
                <option value={RIDE_TYPE.SHARED}>Shared</option>
              </select>
            </div>

            <button
              type="button"
              onClick={handleCalculate}
              className="btn-secondary btn-full"
              disabled={calculating || !formData.pickupLat || !formData.dropLat}
            >
              {calculating ? <LoadingSpinner size="small" /> : 'Calculate Fare'}
            </button>

            {routeData && fareData && (
              <div className="fare-summary">
                <h3>Fare Summary</h3>
                <div className="fare-details">
                  <div className="fare-item">
                    <span>Distance:</span>
                    <span>{routeData.totalDistance ? `${routeData.totalDistance} km` : 'N/A'}</span>
                  </div>
                  <div className="fare-item">
                    <span>Duration:</span>
                    <span>{formatDuration(routeData.estimatedDuration || 0)}</span>
                  </div>
                  <div className="fare-item">
                    <span>Base Fare:</span>
                    <span>{formatCurrency(fareData.baseFare || fareData.fare || 0)}</span>
                  </div>
                  <div className="fare-item total">
                    <span>Total Fare:</span>
                    <span>{formatCurrency(fareData.totalFare || fareData.fare || 0)}</span>
                  </div>
                </div>
              </div>
            )}

            <button
              type="submit"
              className="btn-primary btn-full"
              disabled={loading || !fareData}
            >
              {loading ? <LoadingSpinner size="small" /> : 'Confirm Booking'}
            </button>
          </form>
        </div>

        <div className="book-ride-map">
          <Map
            pickupLocation={pickupCoords}
            dropLocation={dropCoords}
            route={routeCoords}
            height="600px"
            zoom={pickupCoords && dropCoords ? 12 : 13}
          />
        </div>
      </div>
    </div>
  );
};

export default BookRide;
