// Ride statuses
export const RIDE_STATUS = {
  REQUESTED: 'REQUESTED',
  ACCEPTED: 'ACCEPTED',
  IN_PROGRESS: 'IN_PROGRESS',
  COMPLETED: 'COMPLETED',
  CANCELLED: 'CANCELLED'
};

// Ride types
export const RIDE_TYPE = {
  ECONOMY: 'ECONOMY',
  PREMIUM: 'PREMIUM',
  SHARED: 'SHARED'
};

// User roles
export const USER_ROLE = {
  USER: 'USER',      // Regular user/rider
  DRIVER: 'DRIVER',
  ADMIN: 'ADMIN'
};

// Payment statuses
export const PAYMENT_STATUS = {
  PENDING: 'PENDING',
  COMPLETED: 'COMPLETED',
  FAILED: 'FAILED'
};

// Map configuration
export const MAP_CONFIG = {
  DEFAULT_CENTER: [28.6139, 77.2090], // Delhi coordinates
  DEFAULT_ZOOM: 13,
  PICKUP_MARKER_COLOR: 'green',
  DROP_MARKER_COLOR: 'red',
  ROUTE_COLOR: '#0ea5e9'
};
