import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import Map from '../../components/common/Map';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';

const ActiveRide = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [ride, setRide] = useState(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);

  useEffect(() => {
    fetchActiveRide();
    const interval = setInterval(fetchActiveRide, 5000); // Poll every 5 seconds
    return () => clearInterval(interval);
  }, []);

  const fetchActiveRide = async () => {
    try {
      const allRides = await ridesAPI.getAllRides();
      const activeRide = allRides.find(
        r => String(r.driverId) === String(user.id) && ['ACCEPTED', 'IN_PROGRESS'].includes(r.status)
      );
      
      if (activeRide) {
        setRide(activeRide);
      } else {
        // No active ride, redirect to dashboard
        if (!loading) {
          navigate('/driver/dashboard');
        }
      }
    } catch (error) {
      console.error('Failed to fetch active ride:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleStartRide = async () => {
    setActionLoading(true);
    try {
      await ridesAPI.updateRide(ride.id, {
        status: 'IN_PROGRESS'
      });
      fetchActiveRide();
    } catch (error) {
      alert('Failed to start ride. Please try again.');
      console.error(error);
    } finally {
      setActionLoading(false);
    }
  };

  const handleEndRide = async () => {
    if (!window.confirm('Are you sure you want to end this ride?')) {
      return;
    }

    setActionLoading(true);
    try {
      // Update ride status to completed
      await ridesAPI.updateRide(ride.id, {
        status: 'COMPLETED'
      });

      alert('Ride completed successfully!');
      navigate('/driver/dashboard');
    } catch (error) {
      alert('Failed to end ride. Please try again.');
      console.error(error);
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  if (!ride) {
    return (
      <div className="page-container">
        <div className="empty-state">
          <p>No active ride at the moment.</p>
          <button onClick={() => navigate('/driver/dashboard')} className="btn-primary">
            Go to Dashboard
          </button>
        </div>
      </div>
    );
  }

  const pickupCoords = ride.pickupLatitude && ride.pickupLongitude
    ? [ride.pickupLatitude, ride.pickupLongitude]
    : null;
  const dropCoords = ride.dropoffLatitude && ride.dropoffLongitude
    ? [ride.dropoffLatitude, ride.dropoffLongitude]
    : null;

  return (
    <div className="page-container">
      <div className="active-ride-layout">
        <div className="active-ride-content">
          <div className="details-header">
            <h1>Active Ride</h1>
            <span className={`status-badge status-${getStatusColor(ride.status)}`}>
              {ride.status}
            </span>
          </div>

          <div className="details-card">
            <h3>Ride Information</h3>
            <div className="details-grid">
              <div className="detail-item">
                <span className="detail-label">Ride ID:</span>
                <span className="detail-value">{ride.id}</span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Booked On:</span>
                <span className="detail-value">{formatDate(ride.startTime)}</span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Ride Type:</span>
                <span className="detail-value">{ride.rideType}</span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Fare:</span>
                <span className="detail-value">{formatCurrency(ride.fare)}</span>
              </div>
            </div>
          </div>

          <div className="details-card">
            <h3>Locations</h3>
            <div className="location-details">
              <div className="location">
                <span className="location-icon green">📍</span>
                <div>
                  <p className="location-label">Pickup Location</p>
                  <p className="location-address">{ride.pickupLocation}</p>
                  {ride.pickupLatitude && ride.pickupLongitude && (
                    <p className="location-coords">
                      {ride.pickupLatitude}, {ride.pickupLongitude}
                    </p>
                  )}
                </div>
              </div>
              <div className="location-divider"></div>
              <div className="location">
                <span className="location-icon red">📍</span>
                <div>
                  <p className="location-label">Drop Location</p>
                  <p className="location-address">{ride.dropLocation}</p>
                  {ride.dropoffLatitude && ride.dropoffLongitude && (
                    <p className="location-coords">
                      {ride.dropoffLatitude}, {ride.dropoffLongitude}
                    </p>
                  )}
                </div>
              </div>
            </div>
          </div>

          <div className="ride-actions-section">
            {ride.status === 'ACCEPTED' && (
              <button
                onClick={handleStartRide}
                className="btn-primary btn-full"
                disabled={actionLoading}
              >
                {actionLoading ? <LoadingSpinner size="small" /> : 'Start Ride'}
              </button>
            )}

            {ride.status === 'IN_PROGRESS' && (
              <button
                onClick={handleEndRide}
                className="btn-success btn-full"
                disabled={actionLoading}
              >
                {actionLoading ? <LoadingSpinner size="small" /> : 'End Ride'}
              </button>
            )}
          </div>

          <div className="ride-instructions">
            {ride.status === 'ACCEPTED' && (
              <p>📍 Navigate to the pickup location and start the ride when the rider is onboard.</p>
            )}
            {ride.status === 'IN_PROGRESS' && (
              <p>🚗 Drive safely to the drop location and end the ride when you arrive.</p>
            )}
          </div>
        </div>

        <div className="active-ride-map">
          <Map
            pickupLocation={pickupCoords}
            dropLocation={dropCoords}
            center={pickupCoords}
            height="100%"
          />
        </div>
      </div>
    </div>
  );
};

export default ActiveRide;
