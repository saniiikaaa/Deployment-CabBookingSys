import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import NotificationBell from '../notifications/NotificationBell';
import { Car } from 'lucide-react';

const Navbar = () => {
  const { user, logout, isAuthenticated, isRider, isDriver } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          <Car size={28} strokeWidth={2.5} /> CitySprint
        </Link>

        <div className="navbar-menu">
          {!isAuthenticated ? (
            <>
              <Link to="/login" className="nav-link">Login</Link>
              <Link to="/register" className="nav-link btn-primary">Register</Link>
            </>
          ) : (
            <>
              {isRider && (
                <>
                  <Link to="/rider/dashboard" className="nav-link">Dashboard</Link>
                  <Link to="/rider/book-ride" className="nav-link">Book Ride</Link>
                  <Link to="/rider/my-rides" className="nav-link">My Rides</Link>
                </>
              )}
              {isDriver && (
                <>
                  <Link to="/driver/dashboard" className="nav-link">Dashboard</Link>
                  <Link to="/driver/active-ride" className="nav-link">Active Ride</Link>
                  <Link to="/driver/history" className="nav-link">History</Link>
                </>
              )}
              <NotificationBell />
              <div className="user-menu">
                <span className="user-name">{user?.name}</span>
                <button onClick={handleLogout} className="btn-logout">Logout</button>
              </div>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
