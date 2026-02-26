import { useState, useEffect } from 'react';
import { Bell, X } from 'lucide-react';
import axios from 'axios';

const NotificationBell = () => {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [showDropdown, setShowDropdown] = useState(false);
  const [loading, setLoading] = useState(false);

  // Get userId from the user object stored in localStorage
  const getUserId = () => {
    const userStr = localStorage.getItem('user');
    if (userStr && userStr !== 'undefined') {
      try {
        const user = JSON.parse(userStr);
        return user.id;
      } catch (error) {
        console.error('Failed to parse user data:', error);
        return null;
      }
    }
    return null;
  };

  const userId = getUserId();
  const token = localStorage.getItem('token');

  // Fetch notifications
  const fetchNotifications = async () => {
    console.log('🔔 [NotificationBell] fetchNotifications called');
    console.log('   userId:', userId);
    console.log('   token:', token ? 'EXISTS' : 'MISSING');
    
    if (!userId || !token) {
      console.warn('⚠️ [NotificationBell] Missing userId or token, skipping fetch');
      return;
    }

    try {
      setLoading(true);
      const url = `http://localhost:8056/notifications/user/${userId}`;
      console.log('📡 [NotificationBell] Fetching from:', url);
      
      const response = await axios.get(url, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      console.log('✅ [NotificationBell] Response received');
      console.log('   Status:', response.status);
      console.log('   Data:', response.data);
      console.log('   Count:', response.data?.length || 0);

      if (response.data) {
        setNotifications(response.data);
        // Count unread notifications (status = PENDING or SENT)
        const unread = response.data.filter(
          (n) => n.status === 'PENDING' || n.status === 'SENT'
        ).length;
        setUnreadCount(unread);
        console.log('   Unread count:', unread);
      }
    } catch (error) {
      console.error('❌ [NotificationBell] Error fetching notifications:', error);
      console.error('   Error message:', error.message);
      console.error('   Response status:', error.response?.status);
      console.error('   Response data:', error.response?.data);
    } finally {
      setLoading(false);
    }
  };

  // Poll for new notifications every 10 seconds
  useEffect(() => {
    fetchNotifications();
    const interval = setInterval(fetchNotifications, 10000);
    return () => clearInterval(interval);
  }, [userId]);

  const toggleDropdown = () => {
    setShowDropdown(!showDropdown);
    if (!showDropdown) {
      fetchNotifications();
    }
  };

  const getNotificationIcon = (type) => {
    switch (type) {
      case 'RIDE_CREATED':
        return '🚗';
      case 'DRIVER_ASSIGNED':
        return '👤';
      case 'RIDE_STARTED':
        return '🏁';
      case 'RIDE_COMPLETED':
        return '✅';
      case 'RIDE_CANCELLED':
        return '❌';
      case 'PAYMENT_COMPLETED':
        return '💳';
      default:
        return '📢';
    }
  };

  const formatTime = (timestamp) => {
    const date = new Date(timestamp);
    const now = new Date();
    const diff = Math.floor((now - date) / 1000); // seconds

    if (diff < 60) return 'Just now';
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return date.toLocaleDateString();
  };

  return (
    <>
      {/* Bell Icon Button */}
      <div className="notification-bell-container">
        <button
          onClick={toggleDropdown}
          className="notification-bell-button"
          aria-label="Notifications"
        >
          <Bell size={24} />
          {unreadCount > 0 && (
            <span className="notification-badge">
              {unreadCount > 9 ? '9+' : unreadCount}
            </span>
          )}
        </button>
      </div>

      {/* Backdrop Overlay */}
      {showDropdown && (
        <div
          className="notification-backdrop"
          onClick={() => setShowDropdown(false)}
        />
      )}

      {/* Notification Dropdown Panel */}
      {showDropdown && (
        <div className="notification-panel">
          {/* Header */}
          <div className="notification-header">
            <div className="notification-header-content">
              <Bell size={20} className="notification-header-icon" />
              <h3 className="notification-title">Notifications</h3>
              {unreadCount > 0 && (
                <span className="notification-count-badge">
                  {unreadCount} new
                </span>
              )}
            </div>
            <button
              onClick={() => setShowDropdown(false)}
              className="notification-close-btn"
              aria-label="Close notifications"
            >
              <X size={20} />
            </button>
          </div>

          {/* Notifications List */}
          <div className="notification-list">
            {loading ? (
              <div className="notification-loading">
                <div className="notification-spinner"></div>
                <p>Loading notifications...</p>
              </div>
            ) : notifications.length === 0 ? (
              <div className="notification-empty">
                <div className="notification-empty-icon">🔔</div>
                <p className="notification-empty-title">No notifications yet</p>
                <p className="notification-empty-subtitle">We'll notify you when something arrives</p>
              </div>
            ) : (
              notifications.map((notification, index) => (
                <div
                  key={notification.id}
                  className={`notification-item ${
                    notification.status === 'PENDING' || notification.status === 'SENT'
                      ? 'notification-item-unread'
                      : ''
                  }`}
                  style={{
                    animationDelay: `${index * 0.05}s`
                  }}
                >
                  <div className="notification-item-icon-wrapper">
                    <div className={`notification-item-icon notification-icon-${notification.type?.toLowerCase() || 'default'}`}>
                      {getNotificationIcon(notification.type)}
                    </div>
                  </div>
                  
                  <div className="notification-item-content">
                    <div className="notification-item-header">
                      <p className="notification-item-subject">
                        {notification.subject}
                      </p>
                      {(notification.status === 'PENDING' || notification.status === 'SENT') && (
                        <span className="notification-unread-dot"></span>
                      )}
                    </div>
                    <p className="notification-item-message">
                      {notification.message}
                    </p>
                    <div className="notification-item-footer">
                      <span className="notification-item-time">
                        {formatTime(notification.createdAt)}
                      </span>
                      <span className={`notification-status notification-status-${notification.status?.toLowerCase() || 'default'}`}>
                        {notification.status}
                      </span>
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>

          {/* Footer */}
          {notifications.length > 0 && (
            <div className="notification-footer">
              <button
                onClick={() => setShowDropdown(false)}
                className="notification-view-all-btn"
              >
                View All Notifications
              </button>
            </div>
          )}
        </div>
      )}

      {/* Styles */}
      <style>{`
        /* Container */
        .notification-bell-container {
          position: relative;
          display: inline-block;
        }

        /* Bell Button */
        .notification-bell-button {
          position: relative;
          padding: 0.5rem;
          color: #4b5563;
          background: transparent;
          border: none;
          border-radius: 9999px;
          cursor: pointer;
          transition: all 0.2s;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .notification-bell-button:hover {
          color: #2563eb;
          background-color: #f3f4f6;
        }

        /* Badge */
        .notification-badge {
          position: absolute;
          top: 0;
          right: 0;
          display: inline-flex;
          align-items: center;
          justify-center;
          min-width: 20px;
          height: 20px;
          padding: 0 6px;
          font-size: 0.75rem;
          font-weight: 700;
          color: white;
          background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
          border-radius: 9999px;
          box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
          transform: translate(50%, -50%);
          animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
        }

        @keyframes pulse {
          0%, 100% {
            opacity: 1;
          }
          50% {
            opacity: 0.8;
          }
        }

        /* Backdrop */
        .notification-backdrop {
          position: fixed;
          inset: 0;
          background-color: rgba(0, 0, 0, 0.3);
          z-index: 99998;
          animation: fadeIn 0.2s ease-out;
        }

        /* Notification Panel */
        .notification-panel {
          position: fixed;
          top: 70px;
          right: 20px;
          width: 420px;
          max-width: calc(100vw - 40px);
          max-height: calc(100vh - 100px);
          background: white;
          border-radius: 16px;
          box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
          z-index: 99999;
          display: flex;
          flex-direction: column;
          animation: slideDown 0.3s ease-out;
          overflow: hidden;
        }

        @keyframes slideDown {
          from {
            opacity: 0;
            transform: translateY(-20px);
          }
          to {
            opacity: 1;
            transform: translateY(0);
          }
        }

        @keyframes fadeIn {
          from {
            opacity: 0;
          }
          to {
            opacity: 1;
          }
        }

        /* Header */
        .notification-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 1.25rem 1.5rem;
          background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
          border-bottom: 1px solid rgba(255, 255, 255, 0.1);
        }

        .notification-header-content {
          display: flex;
          align-items: center;
          gap: 0.75rem;
          flex: 1;
        }

        .notification-header-icon {
          color: white;
        }

        .notification-title {
          font-size: 1.125rem;
          font-weight: 700;
          color: white;
          margin: 0;
        }

        .notification-count-badge {
          background: white;
          color: #2563eb;
          font-size: 0.75rem;
          font-weight: 700;
          padding: 0.25rem 0.625rem;
          border-radius: 9999px;
        }

        .notification-close-btn {
          padding: 0.5rem;
          color: white;
          background: rgba(255, 255, 255, 0.1);
          border: none;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.2s;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .notification-close-btn:hover {
          background: rgba(255, 255, 255, 0.2);
        }

        /* List */
        .notification-list {
          flex: 1;
          overflow-y: auto;
          background: white;
        }

        .notification-list::-webkit-scrollbar {
          width: 6px;
        }

        .notification-list::-webkit-scrollbar-track {
          background: #f1f5f9;
        }

        .notification-list::-webkit-scrollbar-thumb {
          background: #cbd5e1;
          border-radius: 3px;
        }

        .notification-list::-webkit-scrollbar-thumb:hover {
          background: #94a3b8;
        }

        /* Loading */
        .notification-loading {
          padding: 3rem 2rem;
          text-align: center;
          background: white;
        }

        .notification-spinner {
          display: inline-block;
          width: 32px;
          height: 32px;
          border: 4px solid #e5e7eb;
          border-top-color: #2563eb;
          border-radius: 50%;
          animation: spin 1s linear infinite;
        }

        @keyframes spin {
          to {
            transform: rotate(360deg);
          }
        }

        .notification-loading p {
          margin-top: 1rem;
          color: #6b7280;
          font-size: 0.875rem;
        }

        /* Empty State */
        .notification-empty {
          padding: 3rem 2rem;
          text-align: center;
          background: white;
        }

        .notification-empty-icon {
          font-size: 4rem;
          margin-bottom: 1rem;
        }

        .notification-empty-title {
          font-size: 1rem;
          font-weight: 600;
          color: #374151;
          margin: 0 0 0.5rem 0;
        }

        .notification-empty-subtitle {
          font-size: 0.875rem;
          color: #9ca3af;
          margin: 0;
        }

        /* Notification Item */
        .notification-item {
          display: flex;
          gap: 1rem;
          padding: 1rem 1.5rem;
          border-bottom: 1px solid #f3f4f6;
          background: white;
          cursor: pointer;
          transition: all 0.2s;
          animation: slideIn 0.3s ease-out both;
        }

        @keyframes slideIn {
          from {
            opacity: 0;
            transform: translateX(-20px);
          }
          to {
            opacity: 1;
            transform: translateX(0);
          }
        }

        .notification-item:hover {
          background: linear-gradient(90deg, #eff6ff 0%, white 100%);
        }

        .notification-item-unread {
          background: linear-gradient(90deg, #eff6ff 0%, white 100%);
          border-left: 4px solid #2563eb;
        }

        .notification-item-icon-wrapper {
          flex-shrink: 0;
        }

        .notification-item-icon {
          width: 48px;
          height: 48px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 1.5rem;
          border-radius: 12px;
        }

        .notification-icon-ride_created {
          background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
        }

        .notification-icon-driver_assigned {
          background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
        }

        .notification-icon-ride_started {
          background: linear-gradient(135deg, #e9d5ff 0%, #d8b4fe 100%);
        }

        .notification-icon-ride_completed {
          background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
        }

        .notification-icon-ride_cancelled {
          background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
        }

        .notification-icon-payment_completed {
          background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
        }

        .notification-icon-default {
          background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
        }

        .notification-item-content {
          flex: 1;
          min-width: 0;
        }

        .notification-item-header {
          display: flex;
          align-items: flex-start;
          justify-content: space-between;
          gap: 0.5rem;
          margin-bottom: 0.5rem;
        }

        .notification-item-subject {
          font-size: 0.9375rem;
          font-weight: 600;
          color: #111827;
          margin: 0;
          line-height: 1.4;
        }

        .notification-unread-dot {
          flex-shrink: 0;
          width: 8px;
          height: 8px;
          background: #2563eb;
          border-radius: 50%;
          margin-top: 4px;
        }

        .notification-item-message {
          font-size: 0.875rem;
          color: #6b7280;
          margin: 0 0 0.75rem 0;
          line-height: 1.5;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }

        .notification-item-footer {
          display: flex;
          align-items: center;
          gap: 0.75rem;
        }

        .notification-item-time {
          font-size: 0.75rem;
          color: #9ca3af;
          font-weight: 500;
        }

        .notification-status {
          font-size: 0.75rem;
          font-weight: 600;
          padding: 0.25rem 0.625rem;
          border-radius: 9999px;
        }

        .notification-status-sent {
          background: #d1fae5;
          color: #065f46;
        }

        .notification-status-pending {
          background: #fef3c7;
          color: #92400e;
        }

        .notification-status-failed {
          background: #fee2e2;
          color: #991b1b;
        }

        .notification-status-default {
          background: #f3f4f6;
          color: #374151;
        }

        /* Footer */
        .notification-footer {
          padding: 1rem 1.5rem;
          background: #f9fafb;
          border-top: 1px solid #e5e7eb;
        }

        .notification-view-all-btn {
          width: 100%;
          padding: 0.625rem 1rem;
          font-size: 0.875rem;
          font-weight: 600;
          color: #2563eb;
          background: white;
          border: 1px solid #e5e7eb;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.2s;
        }

        .notification-view-all-btn:hover {
          background: #eff6ff;
          border-color: #2563eb;
        }

        /* Responsive */
        @media (max-width: 640px) {
          .notification-panel {
            top: 60px;
            right: 10px;
            left: 10px;
            width: auto;
            max-width: none;
          }
        }
      `}</style>
    </>
  );
};

export default NotificationBell;
