import { useState } from 'react';
import { CardElement, useStripe, useElements } from '@stripe/react-stripe-js';
import './StripePaymentForm.css';

const StripePaymentForm = ({ amount, onSuccess, onCancel, loading: parentLoading }) => {
  const stripe = useStripe();
  const elements = useElements();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!stripe || !elements) {
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const cardElement = elements.getElement(CardElement);
      
      // Create payment method with Stripe
      const { error: stripeError, paymentMethod } = await stripe.createPaymentMethod({
        type: 'card',
        card: cardElement,
      });

      if (stripeError) {
        setError(stripeError.message);
        setLoading(false);
        return;
      }

      // Pass the payment method ID to parent component
      await onSuccess(paymentMethod.id);
      
    } catch (err) {
      setError(err.message || 'Payment failed. Please try again.');
      setLoading(false);
    }
  };

  const cardElementOptions = {
    style: {
      base: {
        fontSize: '16px',
        color: '#424770',
        '::placeholder': {
          color: '#aab7c4',
        },
        fontFamily: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
      },
      invalid: {
        color: '#9e2146',
      },
    },
    hidePostalCode: false,
  };

  return (
    <div className="stripe-payment-form">
      <div className="payment-header">
        <h3>Payment Details</h3>
        <p className="amount-display">Amount: ₹{amount?.toFixed(2)}</p>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="card-element-container">
          <label>Card Information</label>
          <CardElement options={cardElementOptions} />
        </div>

        {error && (
          <div className="error-message">
            {error}
          </div>
        )}

        <div className="payment-actions">
          <button
            type="button"
            onClick={onCancel}
            className="btn-cancel"
            disabled={loading || parentLoading}
          >
            Cancel
          </button>
          <button
            type="submit"
            className="btn-pay"
            disabled={!stripe || loading || parentLoading}
          >
            {loading || parentLoading ? 'Processing...' : `Pay ₹${amount?.toFixed(2)}`}
          </button>
        </div>
      </form>

      <div className="payment-info">
        <p>🔒 Your payment is secure and encrypted</p>
        <p className="test-card-info">
          Test Card: 4242 4242 4242 4242 | Any future date | Any 3 digits
        </p>
      </div>
    </div>
  );
};

export default StripePaymentForm;
