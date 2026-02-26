# Payment Service Integration Guide

This guide explains how to integrate the Payment Service with your frontend and other microservices.

## 🎯 Overview

The Payment Service provides a complete Stripe integration for processing payments in your cab booking system. It handles:

- Creating payment intents
- Confirming payments with payment methods
- Tracking payment status
- Cancelling payments
- Querying payment history

## 🔄 Payment Flow

### Complete Payment Flow

```
1. User books a ride
   ↓
2. Ride Service → Fare Service (calculate fare)
   ↓
3. Fare Service → Payment Service (create payment)
   ↓
4. Payment Service → Stripe (create PaymentIntent)
   ↓
5. Payment Service → Frontend (return client secret)
   ↓
6. Frontend → Stripe (collect payment method)
   ↓
7. Frontend → Payment Service (confirm payment)
   ↓
8. Payment Service → Stripe (confirm PaymentIntent)
   ↓
9. Payment Service → Frontend (payment result)
```

## 🔌 Backend Integration

### From Ride Management Service

```java
@Autowired
private RestTemplate restTemplate;

@Value("${payment.service.url:http://localhost:8086}")
private String paymentServiceUrl;

public PaymentResponse createPayment(String rideId, Long userId, Double amount) {
    String url = paymentServiceUrl + "/payments/create";
    
    Map<String, Object> request = new HashMap<>();
    request.put("rideId", rideId);
    request.put("userId", userId);
    request.put("amount", amount);
    request.put("currency", "USD");
    request.put("paymentMethod", "CARD");
    request.put("description", "Payment for Ride #" + rideId);
    
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    
    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
    
    ResponseEntity<PaymentResponse> response = restTemplate.postForEntity(
        url, entity, PaymentResponse.class
    );
    
    return response.getBody();
}
```

### From Fare Service

```java
@Autowired
private PaymentServiceClient paymentServiceClient;

public FareResponse calculateFareAndCreatePayment(FareRequest request) {
    // Calculate fare
    Double fareAmount = calculateFare(request);
    
    // Create payment
    PaymentData payment = paymentServiceClient.createPayment(
        request.getRideId(),
        request.getUserId(),
        fareAmount,
        "Payment for ride from " + request.getPickupLocation() + " to " + request.getDropLocation()
    );
    
    // Return fare response with payment details
    return FareResponse.builder()
        .fareAmount(fareAmount)
        .paymentId(payment.getPaymentId())
        .paymentStatus(payment.getStatus())
        .stripeClientSecret(payment.getStripeClientSecret())
        .build();
}
```

## 🎨 Frontend Integration

### React/JavaScript Integration

#### 1. Install Stripe.js

```bash
npm install @stripe/stripe-js @stripe/react-stripe-js
```

#### 2. Setup Stripe Provider

```jsx
// App.jsx
import { loadStripe } from '@stripe/stripe-js';
import { Elements } from '@stripe/react-stripe-js';

const stripePromise = loadStripe('pk_test_your_publishable_key');

function App() {
  return (
    <Elements stripe={stripePromise}>
      <YourPaymentComponent />
    </Elements>
  );
}
```

#### 3. Create Payment Component

```jsx
// PaymentForm.jsx
import React, { useState } from 'react';
import { useStripe, useElements, CardElement } from '@stripe/react-stripe-js';
import axios from 'axios';

function PaymentForm({ rideId, userId, amount }) {
  const stripe = useStripe();
  const elements = useElements();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError(null);

    try {
      // Step 1: Create payment on backend
      const { data: payment } = await axios.post(
        'http://localhost:8086/payments/create',
        {
          rideId,
          userId,
          amount,
          currency: 'USD',
          paymentMethod: 'CARD',
          description: `Payment for Ride #${rideId}`
        }
      );

      // Step 2: Confirm payment with Stripe
      const { error: stripeError, paymentIntent } = await stripe.confirmCardPayment(
        payment.stripeClientSecret,
        {
          payment_method: {
            card: elements.getElement(CardElement),
          }
        }
      );

      if (stripeError) {
        setError(stripeError.message);
        setLoading(false);
        return;
      }

      // Step 3: Payment successful
      if (paymentIntent.status === 'succeeded') {
        setSuccess(true);
        console.log('Payment successful!', paymentIntent);
        // Redirect or show success message
      }

    } catch (err) {
      setError(err.response?.data?.message || 'Payment failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <CardElement />
      <button type="submit" disabled={!stripe || loading}>
        {loading ? 'Processing...' : `Pay $${amount}`}
      </button>
      {error && <div className="error">{error}</div>}
      {success && <div className="success">Payment successful!</div>}
    </form>
  );
}

export default PaymentForm;
```

#### 4. Alternative: Using Payment Element (Recommended)

```jsx
// ModernPaymentForm.jsx
import React, { useState, useEffect } from 'react';
import { useStripe, useElements, PaymentElement } from '@stripe/react-stripe-js';
import axios from 'axios';

function ModernPaymentForm({ rideId, userId, amount }) {
  const stripe = useStripe();
  const elements = useElements();
  const [clientSecret, setClientSecret] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    // Create payment on component mount
    axios.post('http://localhost:8086/payments/create', {
      rideId,
      userId,
      amount,
      currency: 'USD',
      paymentMethod: 'CARD',
      description: `Payment for Ride #${rideId}`
    }).then(({ data }) => {
      setClientSecret(data.stripeClientSecret);
    });
  }, [rideId, userId, amount]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLoading(true);

    const { error } = await stripe.confirmPayment({
      elements,
      confirmParams: {
        return_url: 'http://localhost:5173/payment-success',
      },
    });

    if (error) {
      console.error(error.message);
    }
    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit}>
      {clientSecret && <PaymentElement />}
      <button type="submit" disabled={!stripe || loading}>
        {loading ? 'Processing...' : `Pay $${amount}`}
      </button>
    </form>
  );
}

export default ModernPaymentForm;
```

### Axios Configuration

```javascript
// api/paymentService.js
import axios from 'axios';

const paymentAPI = axios.create({
  baseURL: 'http://localhost:8086/payments',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const createPayment = async (paymentData) => {
  const response = await paymentAPI.post('/create', paymentData);
  return response.data;
};

export const getPaymentById = async (paymentId) => {
  const response = await paymentAPI.get(`/${paymentId}`);
  return response.data;
};

export const getPaymentByRideId = async (rideId) => {
  const response = await paymentAPI.get(`/ride/${rideId}`);
  return response.data;
};

export const getUserPayments = async (userId) => {
  const response = await paymentAPI.get(`/user/${userId}`);
  return response.data;
};

export const cancelPayment = async (paymentId) => {
  const response = await paymentAPI.post(`/${paymentId}/cancel`);
  return response.data;
};

export default paymentAPI;
```

## 🧪 Testing

### Test Cards (Stripe Test Mode)

Use these test card numbers:

| Card Number | Description |
|------------|-------------|
| 4242 4242 4242 4242 | Successful payment |
| 4000 0000 0000 9995 | Declined payment |
| 4000 0025 0000 3155 | Requires authentication (3D Secure) |

- Use any future expiry date (e.g., 12/34)
- Use any 3-digit CVC
- Use any postal code

### Testing with cURL

```bash
# Create payment
curl -X POST http://localhost:8086/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "rideId": "RIDE-001",
    "userId": 1,
    "amount": 25.50,
    "currency": "USD",
    "paymentMethod": "CARD",
    "description": "Test payment"
  }'

# Get payment by ID
curl http://localhost:8086/payments/1

# Get payment by ride ID
curl http://localhost:8086/payments/ride/RIDE-001

# Cancel payment
curl -X POST http://localhost:8086/payments/1/cancel
```

### Testing with PowerShell

```powershell
# Create payment
$body = @{
    rideId = "RIDE-001"
    userId = 1
    amount = 25.50
    currency = "USD"
    paymentMethod = "CARD"
    description = "Test payment"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8086/payments/create" `
  -Method Post -Body $body -ContentType "application/json"
```

## 🔐 Security Best Practices

### 1. API Keys

- **Never** expose secret keys in frontend code
- Use publishable keys (`pk_test_`) in frontend
- Use secret keys (`sk_test_`) only in backend
- Store keys in environment variables

### 2. CORS Configuration

Update `CorsConfig.java` for production:

```java
config.setAllowedOrigins(Arrays.asList(
    "https://yourdomain.com",
    "https://www.yourdomain.com"
));
```

### 3. Validation

Always validate:
- User authentication before creating payments
- Payment amounts match fare calculations
- User owns the ride before payment

### 4. Webhook Security

For production, implement Stripe webhooks to handle:
- Payment success/failure notifications
- Refund notifications
- Dispute notifications

## 📊 Monitoring

### Check Payment Status

```javascript
// Poll payment status
const checkPaymentStatus = async (paymentId) => {
  const response = await axios.get(`http://localhost:8086/payments/${paymentId}`);
  return response.data.status;
};

// Usage
const status = await checkPaymentStatus(123);
console.log('Payment status:', status);
// Possible values: PENDING, PROCESSING, SUCCEEDED, FAILED, CANCELLED, REFUNDED
```

### View in Stripe Dashboard

1. Go to [Stripe Dashboard](https://dashboard.stripe.com/)
2. Navigate to **Payments**
3. Search by amount, customer, or metadata (rideId)

## 🐛 Error Handling

### Common Errors

```javascript
try {
  const payment = await createPayment(paymentData);
} catch (error) {
  if (error.response) {
    // Server responded with error
    switch (error.response.status) {
      case 400:
        console.error('Invalid payment data');
        break;
      case 404:
        console.error('Payment not found');
        break;
      case 500:
        console.error('Server error');
        break;
    }
  } else if (error.request) {
    // Request made but no response
    console.error('Payment service unavailable');
  } else {
    // Other errors
    console.error('Error:', error.message);
  }
}
```

## 📱 Mobile Integration

### React Native

```javascript
import { StripeProvider, CardField, useConfirmPayment } from '@stripe/stripe-react-native';

function PaymentScreen({ rideId, userId, amount }) {
  const { confirmPayment } = useConfirmPayment();

  const handlePayment = async () => {
    // Create payment
    const response = await fetch('http://localhost:8086/payments/create', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ rideId, userId, amount, currency: 'USD' })
    });
    const { stripeClientSecret } = await response.json();

    // Confirm payment
    const { error, paymentIntent } = await confirmPayment(stripeClientSecret, {
      paymentMethodType: 'Card',
    });

    if (error) {
      console.error('Payment failed:', error);
    } else {
      console.log('Payment successful:', paymentIntent);
    }
  };

  return (
    <StripeProvider publishableKey="pk_test_your_key">
      <CardField />
      <Button title="Pay" onPress={handlePayment} />
    </StripeProvider>
  );
}
```

## 🔄 Refunds

To implement refunds, add this endpoint to PaymentController:

```java
@PostMapping("/{paymentId}/refund")
public ResponseEntity<PaymentResponse> refundPayment(@PathVariable Long paymentId) {
    // Implementation in PaymentService
    PaymentResponse response = paymentService.refundPayment(paymentId);
    return ResponseEntity.ok(response);
}
```

## 📚 Additional Resources

- [Stripe API Documentation](https://stripe.com/docs/api)
- [Stripe.js Reference](https://stripe.com/docs/js)
- [React Stripe.js](https://stripe.com/docs/stripe-js/react)
- [Testing Stripe](https://stripe.com/docs/testing)

## 🆘 Support

For issues or questions:
1. Check service logs
2. Verify Stripe Dashboard for payment status
3. Test with Stripe test cards
4. Check network connectivity between services

---

**Ready to integrate!** 🚀
