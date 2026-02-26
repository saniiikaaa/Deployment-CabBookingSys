import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';
import { Car, CheckCircle, IndianRupee, MapPin } from 'lucide-react';

const DriverDashboard = () => {
  const { user } = useAuth();
  const [rideRequests, setRideRequests] = useState([]);
  const [activeRide, setActiveRide] = useState(null);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    total: 0,
    completed: 0,
    earnings: 0
  });

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 10000); // Poll every 10 seconds
    return () => clearInterval(interval);
  }, []);

  const fetchData = async () => {
    try {
      // Fetch all rides
      const allRides = await ridesAPI.getAllRides();
      console.log('All rides fetched:', allRides);
      
      // Filter ride requests (not assigned to any driver)
      const requests = allRides.filter(r => r.status === 'REQUESTED');
      console.log('Filtered REQUESTED rides:', requests);
      setRideRequests(requests);

      // Find active ride for this driver
      const active = allRides.find(
        r => String(r.driverId) === String(user.id) && ['ACCEPTED', 'IN_PROGRESS'].includes(r.status)
      );
      console.log('Active ride for driver:', active);
      setActiveRide(active);

      // Calculate stats for this driver
      const driverRides = allRides.filter(r => String(r.driverId) === String(user.id));
      const completed = driverRides.filter(r => r.status === 'COMPLETED');
      const earnings = completed.reduce((sum, r) => sum + (r.fare || 0), 0);

      setStats({
        total: driverRides.length,
        completed: completed.length,
        earnings
      });
    } catch (error) {
      console.error('Failed to fetch data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAcceptRide = async (rideId) => {
    try {
      await ridesAPI.updateRide(rideId, {
        status: 'ACCEPTED',
        driverId: user.id
      });
      fetchData(); // Refresh data
    } catch (error) {
      alert('Failed to accept ride. Please try again.');
      console.error(error);
    }
  };

  const handleRejectRide = async (rideId) => {
    if (!window.confirm('Are you sure you want to reject this ride?')) {
      return;
    }
    // In a real app, you might want to track rejected rides
    // For now, just remove it from the list
    setRideRequests(rideRequests.filter(r => r.id !== rideId));
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  return (
    <div className="dashboard-container">
      <div className="dashboard-header">
        <h1>Driver Dashboard</h1>
        <p>Welcome, {user?.name}!</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">
            <Car size={52} color="#F59E0B" />
          </div>
          <div className="stat-content">
            <h3>{stats.total}</h3>
            <p>Total Rides</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">
            <CheckCircle size={52} color="#10B981" />
          </div>
          <div className="stat-content">
            <h3>{stats.completed}</h3>
            <p>Completed</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">
            <IndianRupee size={52} color="#10B981" />
          </div>
          <div className="stat-content">
            <h3>{formatCurrency(stats.earnings)}</h3>
            <p>Total Earnings</p>
          </div>
        </div>
      </div>

      {activeRide && (
        <div className="active-ride-alert">
          <h3>You have an active ride!</h3>
          <Link to="/driver/active-ride" className="btn-primary">View Active Ride</Link>
        </div>
      )}

      <div className="ride-requests-section">
        <h2>Ride Requests</h2>
        {rideRequests.length === 0 ? (
          <div className="empty-state">
            <p>No ride requests at the moment. Check back soon!</p>
          </div>
        ) : (
          <div className="rides-grid">
            {rideRequests.map(ride => (
              <div key={ride.id} className="ride-request-card">
                <div className="ride-header">
                  <span className={`status-badge status-${getStatusColor(ride.status)}`}>
                    {ride.status}
                  </span>
                  <span className="ride-date">{formatDate(ride.startTime)}</span>
                </div>

                <div className="ride-locations">
                  <div className="location">
                    <span className="location-icon green">
                      <MapPin size={20} color="#10B981" />
                    </span>
                    <div>
                      <p className="location-label">Pickup</p>
                      <p className="location-address">{ride.pickupLocation}</p>
                    </div>
                  </div>
                  <div className="location-divider"></div>
                  <div className="location">
                    <span className="location-icon red">
                      <MapPin size={20} color="#EF4444" />
                    </span>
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
                    <span className="info-value">{formatCurrency(ride.fare)}</span>
                  </div>
                </div>

                <div className="ride-actions">
                  <button
                    onClick={() => handleAcceptRide(ride.id)}
                    className="btn-primary"
                    disabled={!!activeRide}
                  >
                    Accept
                  </button>
                  <button
                    onClick={() => handleRejectRide(ride.id)}
                    className="btn-danger"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default DriverDashboard;
