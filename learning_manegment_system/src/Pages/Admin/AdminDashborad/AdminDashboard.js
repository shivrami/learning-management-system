import React from 'react';

import Header from '../../../includes/Header';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';

const AdminDashboard = () => {
  const fullname = localStorage.getItem('userFullname');
  const role = localStorage.getItem('userRole');

  const handleLogout = () => {
    localStorage.clear();
    window.location.href = '/';
  };

  return (
    <>
      {/* Full-width fixed header */}
      <AdminHeader />

      {/* Sidebar and content layout */}
      <div className="container-fluid" style={{ marginTop: '70px' }}>
        <div className="row">
          {/* Sidebar */}
          <div className="col-md-2 col-lg-2 p-0">
            <AdminSidebar />
          </div>

          {/* Main Dashboard Content */}
          <div className="col-md-10 col-lg-10 p-4">
            <h2>Welcome, {fullname || 'Admin'}!</h2>
            <p>Role: {role || 'N/A'}</p>

            {/* Dashboard cards or charts can go here */}
            <div className="row">
              <div className="col-md-6">
                <div className="card">
                  <div className="card-body">
                    <h5 className="card-title">Users</h5>
                    <p className="card-text">Manage and view all users.</p>
                  </div>
                </div>
              </div>

              <div className="col-md-6">
                <div className="card">
                  <div className="card-body">
                    <h5 className="card-title">Reports</h5>
                    <p className="card-text">View recent reports and statistics.</p>
                  </div>
                </div>
              </div>
            </div>

            {/* Optional Logout Button */}
            <button className="btn btn-danger mt-4" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      </div>
    </>
  );
};

export default AdminDashboard;
