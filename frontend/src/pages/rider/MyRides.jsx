import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';

const MyRides = () => {
  const { user } = useAuth();
  const [rides, setRides] = useState([]);
  const [filteredRides, setFilteredRides] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');

  useEffect(() => {
    fetchRides();
  }, []);

  useEffect(() => {
    filterRides();
  }, [filter, rides]);

  const fetchRides = async () => {
    try {
      const data = await ridesAPI.getUserRides(user.id);
      setRides(data);
      setFilteredRides(data);
    } catch (error) {
      console.error('Failed to fetch rides:', error);
    } finally {
      setLoading(false);
    }
  };

  const filterRides = () => {
    if (filter === 'ALL') {
      setFilteredRides(rides);
    } else {
      setFilteredRides(rides.filter(ride => ride.status === filter));
    }
  };

  const handleCancelRide = async (rideId) => {
    if (!window.confirm('Are you sure you want to cancel this ride?')) {
      return;
    }

    try {
      await ridesAPI.cancelRide(rideId);
      fetchRides(); // Refresh the list
    } catch (error) {
      alert('Failed to cancel ride. Please try again.');
      console.error(error);
    }
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  return (
    <div className="page-container">
      <div className="page-header">
        <h1 className="page-title">My Rides</h1>
        <Link to="/rider/book-ride" className="btn-primary">Book New Ride</Link>
      </div>

      <div className="filter-tabs">
        <button
          className={`filter-tab ${filter === 'ALL' ? 'active' : ''}`}
          onClick={() => setFilter('ALL')}
        >
          All
        </button>
        <button
          className={`filter-tab ${filter === 'REQUESTED' ? 'active' : ''}`}
          onClick={() => setFilter('REQUESTED')}
        >
          Requested
        </button>
        <button
          className={`filter-tab ${filter === 'ACCEPTED' ? 'active' : ''}`}
          onClick={() => setFilter('ACCEPTED')}
        >
          Accepted
        </button>
        <button
          className={`filter-tab ${filter === 'IN_PROGRESS' ? 'active' : ''}`}
          onClick={() => setFilter('IN_PROGRESS')}
        >
          In Progress
        </button>
        <button
          className={`filter-tab ${filter === 'COMPLETED' ? 'active' : ''}`}
          onClick={() => setFilter('COMPLETED')}
        >
          Completed
        </button>
        <button
          className={`filter-tab ${filter === 'CANCELLED' ? 'active' : ''}`}
          onClick={() => setFilter('CANCELLED')}
        >
          Cancelled
        </button>
      </div>

      {filteredRides.length === 0 ? (
        <div className="empty-state">
          <p>No rides found.</p>
          <Link to="/rider/book-ride" className="btn-primary">Book Your First Ride</Link>
        </div>
      ) : (
        <div className="rides-grid">
          {filteredRides.map(ride => (
            <div key={ride.id} className="ride-card-full">
              <div className="ride-header">
                <span className={`status-badge status-${getStatusColor(ride.status)}`}>
                  {ride.status}
                </span>
                <span className="ride-date">{formatDate(ride.startTime)}</span>
              </div>

              <div className="ride-locations">
                <div className="location">
                  <span className="location-icon green">📍</span>
                  <div>
                    <p className="location-label">Pickup</p>
                    <p className="location-address">{ride.pickupLocation}</p>
                  </div>
                </div>
                <div className="location-divider"></div>
                <div className="location">
                  <span className="location-icon red">📍</span>
                  <div>
                    <p className="location-label">Drop</p>
                    <p className="location-address">{ride.dropLocation}</p>
                  </div>
                </div>
              </div>

              <div className="ride-info">
                <div className="info-item">
                  <span className="info-label">Ride Type:</span>
                  <span className="info-value">{ride.rideType}</span>
                </div>
                <div className="info-item">
                  <span className="info-label">Fare:</span>
                  <span className="info-value">{formatCurrency(ride.fare || 0)}</span>
                </div>
              </div>

              <div className="ride-actions">
                <Link to={`/rider/rides/${ride.id}`} className="btn-secondary">
                  View Details
                </Link>
                {ride.status === 'REQUESTED' && (
                  <button
                    onClick={() => handleCancelRide(ride.id)}
                    className="btn-danger"
                  >
                    Cancel Ride
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyRides;
