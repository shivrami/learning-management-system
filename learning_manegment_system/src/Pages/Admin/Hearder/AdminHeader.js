import React, { useEffect, useState } from "react";
import axios from "axios";
import { toast } from 'react-toastify';

const AdminHeader = () => {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [userFullname, setUserFullname] = useState("Admin");
  const [loading, setLoading] = useState(false);
  const [showDropdown, setShowDropdown] = useState(false);

  const authToken = localStorage.getItem('authToken');
  const userId = localStorage.getItem("userId");

  // Fetch notifications from backend
  const fetchNotifications = async () => {
    if (!userId || !authToken) return;
    
    try {
      setLoading(true);
      
      // Get unread notifications (limit to recent 10 for header display)
      const response = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}/unread`,
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      
      // Limit to 5 most recent for dropdown display
      setNotifications(response.data.slice(0, 5));
      
      // Get unread count
      const countResponse = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}/unread-count`,
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      
      setUnreadCount(countResponse.data.unreadCount);
    } catch (error) {
      console.error("Error fetching notifications:", error);
      // Don't show error toast in header to avoid spam
    } finally {
      setLoading(false);
    }
  };

  // Fetch user profile info
  const fetchUserProfile = async () => {
    if (!userId || !authToken) return;
    
    try {
      const response = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}`,
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      setUserFullname(response.data.fullname || "Admin");
    } catch (error) {
      console.error("Error fetching user profile:", error);
    }
  };

  // Mark notification as read
  const markAsRead = async (notificationId, event) => {
    event.stopPropagation();
    
    try {
      await axios.put(
        `http://localhost:8080/api/notifications/${notificationId}/read?userId=${userId}`,
        {},
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      
      // Refresh notifications
      fetchNotifications();
    } catch (error) {
      console.error("Error marking notification as read:", error);
    }
  };

  // Mark all as read
  const markAllAsRead = async () => {
    try {
      await axios.put(
        `http://localhost:8080/api/notifications/user/${userId}/read-all`,
        {},
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      
      // Refresh notifications
      fetchNotifications();
      toast.success('All notifications marked as read');
    } catch (error) {
      console.error("Error marking all notifications as read:", error);
      toast.error('Failed to mark notifications as read');
    }
  };

  // Format timestamp for display
  const formatTime = (timestamp) => {
    const now = new Date();
    const notifTime = new Date(timestamp);
    const diffInMinutes = Math.floor((now - notifTime) / (1000 * 60));
    
    if (diffInMinutes < 1) return 'Just now';
    if (diffInMinutes < 60) return `${diffInMinutes}m ago`;
    if (diffInMinutes < 1440) return `${Math.floor(diffInMinutes / 60)}h ago`;
    return `${Math.floor(diffInMinutes / 1440)}d ago`;
  };

  // Truncate message for display
  const truncateMessage = (message, maxLength = 50) => {
    return message.length > maxLength 
      ? message.substring(0, maxLength) + '...' 
      : message;
  };

  useEffect(() => {
    fetchNotifications();
    fetchUserProfile();
    
    // Set up auto-refresh every 30 seconds
    const interval = setInterval(fetchNotifications, 30000);
    
    return () => clearInterval(interval);
  }, []);

  // Handle click outside to close dropdown
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (!event.target.closest('.notification-dropdown')) {
        setShowDropdown(false);
      }
    };

    if (showDropdown) {
      document.addEventListener('click', handleClickOutside);
    }

    return () => {
      document.removeEventListener('click', handleClickOutside);
    };
  }, [showDropdown]);

  const toggleFullscreen = () => {
    const docElm = document.documentElement;
    if (!document.fullscreenElement) {
      if (docElm.requestFullscreen) docElm.requestFullscreen();
      else if (docElm.mozRequestFullScreen) docElm.mozRequestFullScreen();
      else if (docElm.webkitRequestFullscreen) docElm.webkitRequestFullscreen();
      else if (docElm.msRequestFullscreen) docElm.msRequestFullscreen();
    } else {
      if (document.exitFullscreen) document.exitFullscreen();
      else if (document.mozCancelFullScreen) document.mozCancelFullScreen();
      else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
      else if (document.msExitFullscreen) document.msExitFullscreen();
    }
  };

  const toggleDarkMode = () => {
    document.body.classList.toggle("dark-mode");
  };

  return (
    <header id="page-topbar">
      <div className="layout-width">
        <div className="navbar-header d-flex justify-content-between align-items-center">
          {/* Fullscreen and Theme Toggle */}
          <div className="d-flex align-items-center gap-2">
            <button
              className="btn btn-icon btn-ghost-secondary rounded-circle"
              onClick={toggleFullscreen}
              title="Toggle Fullscreen"
            >
              <i className="bx bx-fullscreen fs-22" />
            </button>
            <button
              className="btn btn-icon btn-ghost-secondary rounded-circle"
              onClick={toggleDarkMode}
              title="Toggle Dark Mode"
            >
              <i className="bx bx-moon fs-22" />
            </button>
          </div>

          {/* Notifications */}
          <div className="d-flex align-items-center">
            <div className="dropdown topbar-head-dropdown ms-1 header-item notification-dropdown">
              <button
                className="btn btn-icon btn-ghost-secondary rounded-circle position-relative"
                onClick={() => setShowDropdown(!showDropdown)}
                title="Notifications"
              >
                <i className="bx bx-bell fs-22" />
                {unreadCount > 0 && (
                  <span className="position-absolute topbar-badge fs-10 translate-middle badge rounded-pill bg-danger">
                    {unreadCount > 99 ? '99+' : unreadCount}
                  </span>
                )}
              </button>

              {showDropdown && (
                <div className="dropdown-menu dropdown-menu-lg dropdown-menu-end p-0 show" style={{ minWidth: '320px' }}>
                  <div className="dropdown-head bg-primary bg-pattern rounded-top p-3">
                    <div className="d-flex justify-content-between align-items-center">
                      <h6 className="m-0 text-white">Notifications</h6>
                      {unreadCount > 0 && (
                        <button 
                          className="btn btn-sm btn-outline-light"
                          onClick={markAllAsRead}
                          disabled={loading}
                        >
                          Mark all read
                        </button>
                      )}
                    </div>
                  </div>
                  
                  <div style={{ maxHeight: "300px", overflowY: "auto" }}>
                    {loading ? (
                      <div className="dropdown-item text-center text-muted py-3">
                        <i className="bx bx-loader-alt bx-spin"></i> Loading...
                      </div>
                    ) : notifications.length > 0 ? (
                      notifications.map((notif) => (
                        <div
                          key={notif.id}
                          className={`dropdown-item border-bottom py-3 px-3 position-relative ${!notif.read ? 'bg-light' : ''}`}
                          style={{ cursor: 'pointer' }}
                        >
                          <div className="d-flex justify-content-between align-items-start">
                            <div className="flex-grow-1">
                              <div className="d-flex justify-content-between align-items-center mb-1">
                                <small className="text-primary fw-medium">
                                  {notif.senderName}
                                </small>
                                <small className="text-muted">
                                  {formatTime(notif.timestamp)}
                                </small>
                              </div>
                              <p className="mb-1 text-dark">
                                {truncateMessage(notif.message, 60)}
                              </p>
                              {!notif.read && (
                                <button
                                  className="btn btn-sm btn-outline-primary"
                                  onClick={(e) => markAsRead(notif.id, e)}
                                  style={{ fontSize: '11px', padding: '2px 8px' }}
                                >
                                  Mark as read
                                </button>
                              )}
                            </div>
                            {!notif.read && (
                              <span 
                                className="position-absolute top-0 start-0 mt-3 ms-2 badge badge-sm bg-primary rounded-circle"
                                style={{ width: '8px', height: '8px', padding: '0' }}
                              ></span>
                            )}
                          </div>
                        </div>
                      ))
                    ) : (
                      <div className="dropdown-item text-center text-muted py-4">
                        <i className="bx bx-bell-off fs-24 mb-2 d-block"></i>
                        No new notifications
                      </div>
                    )}
                  </div>
                  
                  <div className="p-2 border-top d-grid">
                    <a 
                      href="/admin/notification" 
                      className="btn btn-sm btn-link text-center"
                      onClick={() => setShowDropdown(false)}
                    >
                      <i className="bx bx-right-arrow-alt"></i> View All Notifications
                    </a>
                  </div>
                </div>
              )}
            </div>

            {/* User Avatar */}
            <div className="dropdown ms-sm-3 header-item topbar-user">
              <button
                className="btn material-shadow-none"
                id="page-header-user-dropdown"
                data-bs-toggle="dropdown"
                aria-haspopup="true"
                aria-expanded="false"
              >
                <img
                  className="rounded-circle header-profile-user"
                  src="/Theme/assets/images/users/avatar-1.jpg"
                  alt="Avatar"
                />
                <span className="d-none d-xl-inline-block ms-2">
                  {userFullname}
                </span>
                <i className="mdi mdi-chevron-down d-none d-xl-inline-block" />
              </button>
              
              {/* User Dropdown Menu */}
              <div className="dropdown-menu dropdown-menu-end">
                <h6 className="dropdown-header">Welcome {userFullname}!</h6>
                <a className="dropdown-item" href="/admin/profile">
                  <i className="mdi mdi-account-circle text-muted fs-16 align-middle me-1"></i>
                  <span className="align-middle">Profile</span>
                </a>
                <a className="dropdown-item" href="/admin/settings">
                  <i className="mdi mdi-cog-outline text-muted fs-16 align-middle me-1"></i>
                  <span className="align-middle">Settings</span>
                </a>
                <div className="dropdown-divider"></div>
                <a className="dropdown-item" href="/logout">
                  <i className="mdi mdi-logout text-muted fs-16 align-middle me-1"></i>
                  <span className="align-middle" data-key="t-logout">Logout</span>
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};

export default AdminHeader;