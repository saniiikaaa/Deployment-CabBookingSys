import { useEffect, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';

const RideHistory = () => {
  const { user } = useAuth();
  const [rides, setRides] = useState([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    total: 0,
    completed: 0,
    cancelled: 0,
    totalEarnings: 0
  });

  useEffect(() => {
    fetchRideHistory();
  }, []);

  const fetchRideHistory = async () => {
    try {
      const allRides = await ridesAPI.getAllRides();
      const driverRides = allRides.filter(r => String(r.driverId) === String(user.id));
      
      // Sort by date (newest first)
      driverRides.sort((a, b) => new Date(b.startTime) - new Date(a.startTime));
      
      setRides(driverRides);

      // Calculate stats
      const completed = driverRides.filter(r => r.status === 'COMPLETED');
      const cancelled = driverRides.filter(r => r.status === 'CANCELLED');
      const totalEarnings = completed.reduce((sum, r) => sum + (r.fare || 0), 0);

      setStats({
        total: driverRides.length,
        completed: completed.length,
        cancelled: cancelled.length,
        totalEarnings
      });
    } catch (error) {
      console.error('Failed to fetch ride history:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  return (
    <div className="page-container">
      <h1 className="page-title">Ride History</h1>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">🚗</div>
          <div className="stat-content">
            <h3>{stats.total}</h3>
            <p>Total Rides</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">✅</div>
          <div className="stat-content">
            <h3>{stats.completed}</h3>
            <p>Completed</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">❌</div>
          <div className="stat-content">
            <h3>{stats.cancelled}</h3>
            <p>Cancelled</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">💰</div>
          <div className="stat-content">
            <h3>{formatCurrency(stats.totalEarnings)}</h3>
            <p>Total Earnings</p>
          </div>
        </div>
      </div>

      {rides.length === 0 ? (
        <div className="empty-state">
          <p>No ride history yet. Start accepting rides to build your history!</p>
        </div>
      ) : (
        <div className="rides-grid">
          {rides.map(ride => (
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
                <div className="info-item">
                  <span className="info-label">Ride ID:</span>
                  <span className="info-value">#{ride.id}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default RideHistory;
