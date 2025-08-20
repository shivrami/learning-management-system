import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Home,
  LayoutDashboard,
  BookOpen,
  FolderOpen,
  Folder,
  Book,
  FileText,
  Users,
  FileBarChart,
  Settings,
  Bell
} from 'lucide-react';

const AdminSidebar = () => {
  const [courseManagementOpen, setCourseManagementOpen] = useState(false);
  const [isHovered, setIsHovered] = useState(false);
  const navigate = useNavigate();

  const handleMouseEnter = () => {
    setIsHovered(true);
    setCourseManagementOpen(true);
  };

  const handleMouseLeave = () => {
    setIsHovered(false);
    setCourseManagementOpen(false);
  };

  const toggleCourseManagement = () => {
    setCourseManagementOpen(!courseManagementOpen);
  };

  const handleNavigation = (path) => {
    navigate(path);
  };

  return (
    <div
      className={`app-menu navbar-menu ${isHovered ? 'expanded' : 'collapsed'}`}
      onMouseEnter={handleMouseEnter}
      onMouseLeave={handleMouseLeave}
    >
      {/* Logo */}
      <div className="navbar-brand-box">
        <div
          className="logo logo-dark cursor-pointer"
          onClick={() => handleNavigation('/admin/dashboard')}
        >
          <span className="logo-sm">
            <Home size={20} />
          </span>
          <span className="logo-lg">
            <img src="/Theme/assets/images/logo-sm.png" alt="logo" height="17" />
          </span>
        </div>
      </div>

      {/* Sidebar content */}
      <div id="scrollbar">
        <div className="container-fluid">
          <ul className="navbar-nav" id="navbar-nav">

            {/* Dashboard */}
            <li className="nav-item">
              <div
                className="nav-link menu-link"
                onClick={() => handleNavigation('/admin/dashboard')}
                style={{ cursor: 'pointer' }}
              >
                <LayoutDashboard size={18} />
                {isHovered && <span>Dashboard</span>}
              </div>
            </li>

            {/* Course Management */}
            <li className="nav-item">
              <a
                className={`nav-link menu-link ${courseManagementOpen ? '' : 'collapsed'}`}
                href="#courseManagement"
                role="button"
                aria-expanded={courseManagementOpen}
                aria-controls="courseManagement"
                onClick={(e) => {
                  e.preventDefault();
                  toggleCourseManagement();
                }}
              >
                <BookOpen size={18} />
                {isHovered && <span>Course Management</span>}
              </a>
              <div
                className={`collapse menu-dropdown ${isHovered ? 'show' : ''}`}
                id="courseManagement"
              >
                <ul className="nav nav-sm flex-column">
                  <li className="nav-item">
                    <div
                      className="nav-link"
                      onClick={() => handleNavigation('/admin/categories')}
                      style={{ cursor: 'pointer' }}
                    >
                      <FolderOpen size={16} />
                      Category
                    </div>
                  </li>
                  <li className="nav-item">
                    <div
                      className="nav-link"
                      onClick={() => handleNavigation('/admin/subcategories')}
                      style={{ cursor: 'pointer' }}
                    >
                      <Folder size={16} />
                      Sub Category
                    </div>
                  </li>
                  <li className="nav-item">
                    <div
                      className="nav-link"
                      onClick={() => handleNavigation('/admin/courses')}
                      style={{ cursor: 'pointer' }}
                    >
                      <Book size={16} />
                      Course
                    </div>
                  </li>
                  <li className="nav-item">
                    <div
                      className="nav-link"
                      onClick={() => handleNavigation('/admin/chapters')}
                      style={{ cursor: 'pointer' }}
                    >
                      <FileText size={16} />
                      Chapter
                    </div>
                  </li>
                </ul>
              </div>
            </li>

            {/* Enrollment */}
            <li className="nav-item ">
              <div
                className="nav-link menu-link"
                onClick={() => handleNavigation('/admin/enrollment')}
                style={{ cursor: 'pointer' }}
              >
                <Users size={18} />
                {isHovered && <span>Enrollment</span>}
              </div>
            </li>

            {/* Notifications */}
            <li className="nav-item">
              <div
                className="nav-link menu-link"
                onClick={() => handleNavigation('/admin/notifitation')}
                style={{ cursor: 'pointer' }}
              >
                <Bell size={18} />
                {isHovered && <span>Notifications</span>}
              </div>
            </li>

            {/* Reports */}
            <li className="nav-item">
              <div
                className="nav-link menu-link"
                onClick={() => handleNavigation('/admin/reports')}
                style={{ cursor: 'pointer' }}
              >
                <FileBarChart size={18} />
                {isHovered && <span>Reports</span>}
              </div>
            </li>

            {/* Settings */}
            <li className="nav-item">
              <div
                className="nav-link menu-link"
                onClick={() => handleNavigation('/admin/settings')}
                style={{ cursor: 'pointer' }}
              >
                <Settings size={18} />
                {isHovered && <span>Settings</span>}
              </div>
            </li>

          </ul>
        </div>
      </div>
      <div className="sidebar-background"></div>
    </div>
  );
};

export default AdminSidebar;
