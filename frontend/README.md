# Cab Booking System - Frontend

A modern, role-based cab booking application built with React, TypeScript, and Tailwind CSS.

## 🚀 Quick Start

### Prerequisites
- Node.js 18+ 
- npm or yarn
- Backend API running on http://localhost:8056

### Installation

```bash
# Install dependencies
npm install

# Create .env file
cp .env.example .env

# Start development server
npm run dev
```

The app will be available at http://localhost:5173

## 📋 Features

### Rider Features
- ✅ Book rides with pickup & drop locations
- ✅ View estimated time & cost
- ✅ Track ride on map
- ✅ View ride history
- ✅ Cancel rides
- ✅ Pay via Stripe

### Driver Features
- ✅ Accept/Reject ride requests
- ✅ View pickup & drop on map
- ✅ Start/End rides
- ✅ Generate bills
- ✅ View ride history

## 🛠️ Tech Stack

- React 18 + TypeScript
- Vite
- Tailwind CSS
- React Router v6
- Zustand (State Management)
- Axios (HTTP Client)
- React Leaflet (Maps)
- Stripe (Payments)
- React Hot Toast (Notifications)

## 📁 Project Structure

```
src/
├── api/          # API service layer
├── components/   # Reusable components
├── pages/        # Page components
├── store/        # State management
├── hooks/        # Custom hooks
├── types/        # TypeScript types
└── utils/        # Utility functions
```

## 🔐 Environment Variables

Create a `.env` file:

```env
VITE_API_URL=http://localhost:8056
VITE_STRIPE_PUBLIC_KEY=your_stripe_public_key
```

## 📝 Available Scripts

```bash
# Development
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

## 🧪 Testing

### Test Accounts

**Rider:**
- Email: rider@example.com
- Password: password123

**Driver:**
- Email: driver@example.com
- Password: password123

## 📖 Documentation

See [FRONTEND_IMPLEMENTATION.md](./FRONTEND_IMPLEMENTATION.md) for detailed documentation.

## 🤝 Integration with Backend

The frontend connects to your Spring Boot backend via API Gateway (port 8056).

### API Endpoints:
- Authentication: `/users/*`
- Rides: `/rides/*`
- Routes: `/routes/*`
- Fare: `/fare/*`
- Payments: `/payments/*`
- Drivers: `/cab/*`

## 🎨 UI/UX

- Responsive design (mobile-first)
- Role-based dashboards
- Interactive maps
- Real-time updates
- Toast notifications
- Loading states

## 🚀 Deployment

### Build for production:
```bash
npm run build
```

### Deploy to:
- Vercel: `vercel deploy`
- Netlify: `netlify deploy`
- Docker: See Dockerfile

## 📦 Docker Support

```bash
# Build image
docker build -t cab-booking-frontend .

# Run container
docker run -p 5173:5173 cab-booking-frontend
```

## 🐛 Troubleshooting

### CORS Issues
- Ensure backend CORS is configured for `http://localhost:5173`
- Check API Gateway configuration

### Map Not Loading
- Verify Leaflet CSS is imported
- Check coordinates are valid numbers

### Payment Failing
- Verify Stripe public key in `.env`
- Check Stripe test mode is enabled

## 📄 License

MIT

## 👥 Support

For issues or questions, please contact the development team.

---

**Happy Coding!** 🚀
