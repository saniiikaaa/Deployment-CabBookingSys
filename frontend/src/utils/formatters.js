// Format currency
export const formatCurrency = (amount) => {
  if (amount === null || amount === undefined || isNaN(amount)) return '₹0';
  
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0
  }).format(amount);
};

// Format date
export const formatDate = (dateString) => {
  if (!dateString) return 'N/A';
  
  try {
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return 'Invalid Date';
    
    return new Intl.DateTimeFormat('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  } catch (error) {
    console.error('Error formatting date:', error);
    return 'Invalid Date';
  }
};

// Format time duration (accepts seconds or minutes)
export const formatDuration = (time) => {
  if (!time || isNaN(time)) return 'N/A';
  
  // If time is very large, assume it's in seconds, otherwise minutes
  const minutes = time > 1000 ? time / 60 : time;
  
  if (minutes < 60) {
    return `${Math.round(minutes)} min`;
  }
  const hours = Math.floor(minutes / 60);
  const mins = Math.round(minutes % 60);
  return `${hours}h ${mins}m`;
};

// Format distance
export const formatDistance = (meters) => {
  if (!meters || isNaN(meters)) return 'N/A';
  
  if (meters < 1000) {
    return `${Math.round(meters)} m`;
  }
  return `${(meters / 1000).toFixed(1)} km`;
};

// Get status badge color
export const getStatusColor = (status) => {
  const colors = {
    REQUESTED: 'orange',
    ACCEPTED: 'blue',
    IN_PROGRESS: 'purple',
    COMPLETED: 'green',
    CANCELLED: 'red',
    PENDING: 'orange',
    FAILED: 'red'
  };
  return colors[status] || 'gray';
};
