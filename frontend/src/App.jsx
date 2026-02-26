import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/common/Navbar';
import ProtectedRoute from './components/common/ProtectedRoute';

// Pages
import Welcome from './pages/Welcome';

// Auth pages
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';

// Rider pages
import RiderDashboard from './pages/rider/RiderDashboard';
import BookRide from './pages/rider/BookRide';
import MyRides from './pages/rider/MyRides';
import RideDetails from './pages/rider/RideDetails';

// Driver pages
import DriverDashboard from './pages/driver/DriverDashboard';
import ActiveRide from './pages/driver/ActiveRide';
import RideHistory from './pages/driver/RideHistory';

const HomePage = () => {
  const { isAuthenticated, isRider, isDriver } = useAuth();

  if (!isAuthenticated) {
    return <Welcome />;
  }

  if (isRider) {
    return <Navigate to="/rider/dashboard" replace />;
  }

  if (isDriver) {
    return <Navigate to="/driver/dashboard" replace />;
  }

  return <Welcome />;
};

function App() {
  return (
    <Router>
      <AuthProvider>
        <div className="app">
          <Routes>
            {/* Home - No Navbar */}
            <Route path="/" element={<HomePage />} />

            {/* Auth routes - No Navbar */}
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            {/* Protected routes with Navbar */}
            <Route path="/*" element={
              <>
                <Navbar />
                <main className="main-content">
                  <Routes>
                    {/* Rider routes */}
                    <Route
                      path="/rider/dashboard"
                      element={
                        <ProtectedRoute requiredRole="USER">
                          <RiderDashboard />
                        </ProtectedRoute>
                      }
                    />
                    <Route
                      path="/rider/book-ride"
                      element={
                        <ProtectedRoute requiredRole="USER">
                          <BookRide />
                        </ProtectedRoute>
                      }
                    />
                    <Route
                      path="/rider/my-rides"
                      element={
                        <ProtectedRoute requiredRole="USER">
                          <MyRides />
                        </ProtectedRoute>
                      }
                    />
                    <Route
                      path="/rider/rides/:id"
                      element={
                        <ProtectedRoute requiredRole="USER">
                          <RideDetails />
                        </ProtectedRoute>
                      }
                    />

                    {/* Driver routes */}
                    <Route
                      path="/driver/dashboard"
                      element={
                        <ProtectedRoute requiredRole="DRIVER">
                          <DriverDashboard />
                        </ProtectedRoute>
                      }
                    />
                    <Route
                      path="/driver/active-ride"
                      element={
                        <ProtectedRoute requiredRole="DRIVER">
                          <ActiveRide />
                        </ProtectedRoute>
                      }
                    />
                    <Route
                      path="/driver/history"
                      element={
                        <ProtectedRoute requiredRole="DRIVER">
                          <RideHistory />
                        </ProtectedRoute>
                      }
                    />
                  </Routes>
                </main>
              </>
            } />
          </Routes>
        </div>
      </AuthProvider>
    </Router>
  );
}

export default App;
