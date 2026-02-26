import { Link } from 'react-router-dom';
import { Car, Zap, DollarSign, Shield, MapPin, Users, Star } from 'lucide-react';

const Welcome = () => {
  return (
    <div className="welcome-page">
      <div className="welcome-container">
        {/* Left Side - Welcome Content */}
        <div className="welcome-left">
          <div className="welcome-content">
            <div className="brand-logo">
              <div className="logo-icon">
                <Car size={35} strokeWidth={2.5} />
              </div>
              <h1 className="brand-name">CitySprint</h1>
            </div>
            
            <h2 className="welcome-title">Your Ride, Your Way</h2>
            <p className="welcome-subtitle">
              Experience fast, reliable, and affordable cab services at your fingertips. 
              Book a ride in seconds and reach your destination safely.
            </p>

            <div className="welcome-features">
              <div className="feature-item">
                <div className="feature-icon">
                  <Zap size={32} color="#FCD34D" />
                </div>
                <div className="feature-text">
                  <h3>Quick Booking</h3>
                  <p>Book your ride in under 30 seconds</p>
                </div>
              </div>
              <div className="feature-item">
                <div className="feature-icon">
                  <DollarSign size={32} color="#FCD34D" />
                </div>
                <div className="feature-text">
                  <h3>Best Prices</h3>
                  <p>Transparent pricing with no hidden charges</p>
                </div>
              </div>
              <div className="feature-item">
                <div className="feature-icon">
                  <Shield size={32} color="#FCD34D" />
                </div>
                <div className="feature-text">
                  <h3>Safe & Secure</h3>
                  <p>Verified drivers and 24/7 support</p>
                </div>
              </div>
              <div className="feature-item">
                <div className="feature-icon">
                  <MapPin size={32} color="#FCD34D" />
                </div>
                <div className="feature-text">
                  <h3>Real-time Tracking</h3>
                  <p>Track your ride from pickup to drop-off</p>
                </div>
              </div>
            </div>

            <div className="welcome-cta">
              <Link to="/register" className="btn-welcome-primary">
                Get Started
              </Link>
              <Link to="/login" className="btn-welcome-secondary">
                Sign In
              </Link>
            </div>
          </div>
        </div>

        {/* Right Side - Illustration */}
        <div className="welcome-right">
          <div className="welcome-image">
            <div className="floating-card card-1">
              <div className="card-icon">
                <Car size={32} color="#1F2937" />
              </div>
              <div className="card-text">
                <strong>1000+</strong>
                <span>Active Drivers</span>
              </div>
            </div>
            <div className="floating-card card-2">
              <div className="card-icon">
                <Star size={32} color="#F59E0B" fill="#F59E0B" />
              </div>
              <div className="card-text">
                <strong>4.8/5</strong>
                <span>Average Rating</span>
              </div>
            </div>
            <div className="floating-card card-3">
              <div className="card-icon">
                <Users size={32} color="#10B981" />
              </div>
              <div className="card-text">
                <strong>50K+</strong>
                <span>Happy Customers</span>
              </div>
            </div>
            <div className="taxi-illustration">
              <Car size={200} color="#FCD34D" strokeWidth={1.5} />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Welcome;
