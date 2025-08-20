import React, { useEffect, useState } from "react";
import axios from "axios";

const Header = () => {
  const [notifications, setNotifications] = useState([]);
  const [userFullname, setUserFullname] = useState("Admin"); // fallback name

  // Fetch notifications from backend
  useEffect(() => {
    const fetchNotifications = async () => {
      try {
        const userId = localStorage.getItem("userId"); // assuming userId is stored in localStorage
        const response = await axios.get(
          `http://localhost:8080/api/admin/notifications/user/${userId}`
        );
        setNotifications(response.data);
      } catch (error) {
        console.error("Error fetching notifications:", error);
      }
    };

    fetchNotifications();
  }, []);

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
            >
              <i className="bx bx-fullscreen fs-22" />
            </button>
            <button
              className="btn btn-icon btn-ghost-secondary rounded-circle"
              onClick={toggleDarkMode}
            >
              <i className="bx bx-moon fs-22" />
            </button>
          </div>

          {/* Notifications */}
          <div className="d-flex align-items-center">
            <div className="dropdown topbar-head-dropdown ms-1 header-item">
              <button
                className="btn btn-icon btn-ghost-secondary rounded-circle position-relative"
                id="page-header-notifications-dropdown"
                data-bs-toggle="dropdown"
                aria-haspopup="true"
                aria-expanded="false"
              >
                <i className="bx bx-bell fs-22" />
                {notifications.length > 0 && (
                  <span className="position-absolute topbar-badge fs-10 translate-middle badge rounded-pill bg-danger">
                    {notifications.length}
                  </span>
                )}
              </button>

              <div className="dropdown-menu dropdown-menu-lg dropdown-menu-end p-0">
                <div className="dropdown-head bg-primary bg-pattern rounded-top p-3">
                  <h6 className="m-0 text-white">Notifications</h6>
                </div>
                <div style={{ maxHeight: "250px", overflowY: "auto" }}>
                  {notifications.length > 0 ? (
                    notifications.map((notif, index) => (
                      <div
                        key={index}
                        className="dropdown-item text-wrap py-2 px-3 border-bottom"
                      >
                        <span className="text-muted small">{notif.message}</span>
                      </div>
                    ))
                  ) : (
                    <div className="dropdown-item text-center text-muted py-3">
                      No new notifications
                    </div>
                  )}
                </div>
                <div className="p-2 border-top d-grid">
                  <a
                    href="/admin/notifitation"
                    className="btn btn-sm btn-link text-center"
                  >
                    View All
                  </a>
                </div>
              </div>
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
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;
