import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ridesAPI } from '../../api/rides';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';
import { Car, CheckCircle, Clock, MapPin, FileText, Navigation } from 'lucide-react';

const RiderDashboard = () => {
  const { user } = useAuth();
  const [rides, setRides] = useState([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    total: 0,
    completed: 0,
    pending: 0
  });

  useEffect(() => {
    fetchRides();
  }, []);

  const fetchRides = async () => {
    try {
      const data = await ridesAPI.getUserRides(user.id);
      setRides(data.slice(0, 5)); // Show only last 5 rides
      
      // Calculate stats
      setStats({
        total: data.length,
        completed: data.filter(r => r.status === 'COMPLETED').length,
        pending: data.filter(r => ['REQUESTED', 'ACCEPTED', 'IN_PROGRESS'].includes(r.status)).length
      });
    } catch (error) {
      console.error('Failed to fetch rides:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  return (
    <div className="dashboard-container">
      <div className="dashboard-header">
        <h1>Welcome, {user?.name}!</h1>
        <p>Manage your rides and bookings</p>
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
            <Clock size={52} color="#F59E0B" />
          </div>
          <div className="stat-content">
            <h3>{stats.pending}</h3>
            <p>Pending</p>
          </div>
        </div>
      </div>

      <div className="quick-actions">
        <Link to="/rider/book-ride" className="action-card">
          <div className="action-icon">
            <Navigation size={56} color="#F59E0B" />
          </div>
          <h3>Book a Ride</h3>
          <p>Book a new ride to your destination</p>
        </Link>
        <Link to="/rider/my-rides" className="action-card">
          <div className="action-icon">
            <FileText size={56} color="#F59E0B" />
          </div>
          <h3>My Rides</h3>
          <p>View all your ride history</p>
        </Link>
      </div>

      <div className="recent-rides">
        <div className="section-header">
          <h2>Recent Rides</h2>
          <Link to="/rider/my-rides" className="view-all-link">View All</Link>
        </div>

        {rides.length === 0 ? (
          <div className="empty-state">
            <p>No rides yet. Book your first ride!</p>
            <Link to="/rider/book-ride" className="btn-primary">Book Now</Link>
          </div>
        ) : (
          <div className="rides-list">
            {rides.map(ride => (
              <div key={ride.id} className="ride-card">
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
                    <span>{ride.pickupLocation}</span>
                  </div>
                  <div className="location">
                    <span className="location-icon red">
                      <MapPin size={20} color="#EF4444" />
                    </span>
                    <span>{ride.dropLocation}</span>
                  </div>
                </div>
                <div className="ride-footer">
                  <span className="ride-fare">{formatCurrency(ride.fare || 0)}</span>
                  <Link to={`/rider/rides/${ride.id}`} className="btn-link">View Details</Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default RiderDashboard;
