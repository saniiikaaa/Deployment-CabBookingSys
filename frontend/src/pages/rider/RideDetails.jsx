import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Elements } from '@stripe/react-stripe-js';
import { ridesAPI } from '../../api/rides';
import { paymentsAPI } from '../../api/payments';
import { stripePromise } from '../../config/stripe';
import Map from '../../components/common/Map';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import StripePaymentForm from '../../components/payment/StripePaymentForm';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';

const RideDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [ride, setRide] = useState(null);
  const [payment, setPayment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [paymentLoading, setPaymentLoading] = useState(false);
  const [showPaymentForm, setShowPaymentForm] = useState(false);
  const [pendingPayment, setPendingPayment] = useState(null);

  useEffect(() => {
    fetchRideDetails();
  }, [id]);

  const fetchRideDetails = async () => {
    try {
      const rideData = await ridesAPI.getRideById(id);
      setRide(rideData);

      // Fetch payment if ride is completed
      if (rideData.status === 'COMPLETED') {
        try {
          const paymentData = await paymentsAPI.getRidePayments(id);
          // Backend returns a single payment object, not an array
          setPayment(paymentData);
        } catch (err) {
          console.log('No payment found for this ride');
          // This is expected if payment hasn't been created yet
        }
      }
    } catch (error) {
      console.error('Failed to fetch ride details:', error);
      alert('Failed to load ride details');
      navigate('/rider/my-rides');
    } finally {
      setLoading(false);
    }
  };

  const handlePayNow = async () => {
    setPaymentLoading(true);
    try {
      const userId = parseInt(ride.customerId);
      
      const paymentData = {
        rideId: String(ride.id), // Convert to string for backend
        userId: userId,
        amount: ride.fare || 0,
        paymentMethod: 'CARD'
      };

      console.log('Creating payment intent with data:', paymentData);
      
      if (!paymentData.amount || paymentData.amount === 0) {
        alert('Cannot process payment: Fare is not set for this ride.');
        setPaymentLoading(false);
        return;
      }

      // Create payment intent
      const newPayment = await paymentsAPI.createPaymentIntent(paymentData);
      setPendingPayment(newPayment);
      setShowPaymentForm(true);
      
    } catch (error) {
      console.error('Payment initialization failed:', error);
      alert(error.response?.data?.message || 'Failed to initialize payment. Please try again.');
    } finally {
      setPaymentLoading(false);
    }
  };

  const handlePaymentSuccess = async (paymentMethodId) => {
    setPaymentLoading(true);
    try {
      console.log('Confirming payment with method:', paymentMethodId);
      
      // Confirm the payment with Stripe payment method
      await paymentsAPI.confirmPaymentWithMethod(pendingPayment.id, paymentMethodId);
      
      alert('Payment successful!');
      setShowPaymentForm(false);
      setPendingPayment(null);
      fetchRideDetails(); // Refresh to show payment
    } catch (error) {
      console.error('Payment confirmation failed:', error);
      throw error; // Let the form handle the error display
    } finally {
      setPaymentLoading(false);
    }
  };

  const handlePaymentCancel = () => {
    setShowPaymentForm(false);
    setPendingPayment(null);
  };

  if (loading) {
    return <LoadingSpinner size="large" />;
  }

  if (!ride) {
    return <div className="error-message">Ride not found</div>;
  }

  const pickupCoords = ride.pickupLat && ride.pickupLng ? [ride.pickupLat, ride.pickupLng] : null;
  const dropCoords = ride.dropLat && ride.dropLng ? [ride.dropLat, ride.dropLng] : null;

  return (
    <div className="page-container">
      <button onClick={() => navigate('/rider/my-rides')} className="btn-back">
        ← Back to My Rides
      </button>

      <div className="ride-details-layout">
        <div className="ride-details-content">
          <div className="details-header">
            <h1>Ride Details</h1>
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
                  {pickupCoords && (
                    <p className="location-coords">
                      {ride.pickupLat}, {ride.pickupLng}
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
                  {dropCoords && (
                    <p className="location-coords">
                      {ride.dropLat}, {ride.dropLng}
                    </p>
                  )}
                </div>
              </div>
            </div>
          </div>

          {payment && (
            <div className="details-card">
              <h3>Payment Information</h3>
              <div className="details-grid">
                <div className="detail-item">
                  <span className="detail-label">Payment ID:</span>
                  <span className="detail-value">{payment.id}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Amount:</span>
                  <span className="detail-value">{formatCurrency(payment.amount)}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Method:</span>
                  <span className="detail-value">{payment.paymentMethod}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Status:</span>
                  <span className={`status-badge status-${getStatusColor(payment.status)}`}>
                    {payment.status}
                  </span>
                </div>
              </div>
            </div>
          )}

          {ride.status === 'COMPLETED' && !payment && !showPaymentForm && (
            <div className="payment-section">
              <h3>Payment Required</h3>
              <p>Please complete the payment for this ride.</p>
              <button
                onClick={handlePayNow}
                className="btn-primary btn-full"
                disabled={paymentLoading}
              >
                {paymentLoading ? <LoadingSpinner size="small" /> : `Pay ${formatCurrency(ride.fare)}`}
              </button>
            </div>
          )}

          {ride.status === 'COMPLETED' && payment && (payment.status === 'PENDING' || payment.status === 'PROCESSING') && !showPaymentForm && (
            <div className="payment-section">
              <h3>Complete Your Payment</h3>
              <p>Your payment is {payment.status.toLowerCase()}. Please complete the payment to finish your ride.</p>
              <button
                onClick={handlePayNow}
                className="btn-primary btn-full"
                disabled={paymentLoading}
              >
                {paymentLoading ? <LoadingSpinner size="small" /> : `Pay ${formatCurrency(ride.fare)}`}
              </button>
            </div>
          )}

          {showPaymentForm && pendingPayment && (
            <div className="payment-section">
              <Elements stripe={stripePromise}>
                <StripePaymentForm
                  amount={pendingPayment.amount}
                  onSuccess={handlePaymentSuccess}
                  onCancel={handlePaymentCancel}
                  loading={paymentLoading}
                />
              </Elements>
            </div>
          )}
        </div>

        {pickupCoords && dropCoords && (
          <div className="ride-details-map">
            <Map
              pickupLocation={pickupCoords}
              dropLocation={dropCoords}
              height="100%"
            />
          </div>
        )}
      </div>
    </div>
  );
};

export default RideDetails;
