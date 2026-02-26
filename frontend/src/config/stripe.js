import { loadStripe } from '@stripe/stripe-js';

// Stripe publishable key from backend configuration
const STRIPE_PUBLISHABLE_KEY = 'pk_test_51Szje5HpNRIckUi4mQL5V3PUipLe5bpVOxcGkPYrh2nzO7DKNNAaBQvMJQuhE6xLBjzB1F6waqtikRpRhjUi32wy00inDjtufV';

// Initialize Stripe
export const stripePromise = loadStripe(STRIPE_PUBLISHABLE_KEY);
