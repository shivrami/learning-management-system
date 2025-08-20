import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import { toast } from 'react-toastify';

const StudentHeader = () => {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [showDropdown, setShowDropdown] = useState(false);
  const [studentName, setStudentName] = useState('Student');

  const authToken = localStorage.getItem('authToken');
  const userId = localStorage.getItem("userId");

  const fetchNotifications = async () => {
    if (!userId || !authToken) return;
    try {
      const response = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}/unread`,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      setNotifications(response.data.slice(0, 5));

      const countResponse = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}/unread-count`,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      setUnreadCount(countResponse.data.unreadCount);
    } catch (error) {
      console.error("Error fetching student notifications", error);
    }
  };

 

  const markAllAsRead = async () => {
    try {
      await axios.put(
        `http://localhost:8080/api/notifications/user/${userId}/read-all`,
        {},
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      fetchNotifications();
      toast.success('All notifications marked as read');
    } catch (error) {
      toast.error('Failed to mark all notifications as read');
    }
  };

  const fetchStudentProfile = async () => {
    if (!userId || !authToken) return;
    try {
      const response = await axios.get(
        `http://localhost:8080/api/notifications/user/${userId}`,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      setStudentName(response.data.fullname || "Student");
    } catch (error) {
      console.error("Error fetching student profile", error);
    }
  };

  const formatTime = (timestamp) => {
    const now = new Date();
    const time = new Date(timestamp);
    const diff = Math.floor((now - time) / 60000);
    if (diff < 1) return "Just now";
    if (diff < 60) return `${diff}m ago`;
    if (diff < 1440) return `${Math.floor(diff / 60)}h ago`;
    return `${Math.floor(diff / 1440)}d ago`;
  };

  const toggleFullscreen = () => {
    const doc = document.documentElement;
    if (!document.fullscreenElement) {
      doc.requestFullscreen?.();
    } else {
      document.exitFullscreen?.();
    }
  };

  const toggleDarkMode = () => {
    document.body.classList.toggle("dark-mode");
  };

  useEffect(() => {
    fetchNotifications();
    fetchStudentProfile();
    const interval = setInterval(fetchNotifications, 30000);
    return () => clearInterval(interval);
  }, []);

  return (
    <header style={{ padding: '1rem', backgroundColor: '#f4f4f4', borderBottom: '1px solid #ddd' }}>
      <div className="d-flex justify-content-between align-items-center">
        {/* Navigation Links */}
        <nav className="d-flex gap-3">
          <Link to="/">Browse Courses</Link>
          <Link to="/student/myCourses">My Courses</Link>
          <Link to="/student/favorite">Favorites</Link>
        </nav>

        {/* Right-side Tools */}
        <div className="d-flex align-items-center gap-3">
          {/* Fullscreen */}
          <button onClick={toggleFullscreen} title="Toggle Fullscreen" className="btn btn-sm btn-outline-secondary">
            <i className="bx bx-fullscreen"></i>
          </button>

          {/* Dark Mode */}
          <button onClick={toggleDarkMode} title="Toggle Dark Mode" className="btn btn-sm btn-outline-secondary">
            <i className="bx bx-moon"></i>
          </button>

       
           

          {/* Avatar */}
          <div className="dropdown">
            <button className="btn btn-sm btn-outline-secondary dropdown-toggle" data-bs-toggle="dropdown">
              <img
                src="/Theme/assets/images/users/avatar-1.jpg"
                alt="avatar"
                className="rounded-circle"
                style={{ width: 30, height: 30, marginRight: 5 }}
              />
              {studentName}
            </button>
            <div className="dropdown-menu dropdown-menu-end">
              <Link to="/student/profile" className="dropdown-item">Profile</Link>
              <Link to="/student/settings" className="dropdown-item">Settings</Link>
              <div className="dropdown-divider"></div>
              <a href="/logout" className="dropdown-item">Logout</a>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};

export default StudentHeader;
