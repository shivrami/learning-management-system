import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

import {
  Button, Input, UncontrolledDropdown, DropdownToggle, DropdownMenu, DropdownItem
} from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';


const AdminCourse = () => {
  const [courses, setCourses] = useState([]);
  const [search, setSearch] = useState('');
  const authToken = localStorage.getItem('authToken');
  const navigate = useNavigate();

  const fetchCourses = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/courses`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setCourses(res.data);
    } catch (err) {
      toast.error('Failed to fetch courses');
    }
  };

  useEffect(() => {
    fetchCourses();
  }, []);

  const handleAction = async (action, id) => {
    const endpointMap = {
      activate: `/activate/${id}`,
      deactivate: `/deactivate/${id}`,
      free: `/free/${id}`,
      paid: `/paid/${id}`
    };

    try {
      if (action === 'delete') {
        await axios.delete(`http://localhost:8080/api/admin/courses/${id}`, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
      } else {
        await axios.put(`http://localhost:8080/api/admin/courses${endpointMap[action]}`, null, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
      }

      toast.success(`Course ${action}d`);
      fetchCourses();
    } catch (err) {
      toast.error(`Failed to ${action} course`);
    }
  };


  return (
    <div id="layout-wrapper">
      <ToastContainer />
      <AdminHeader />
      <div className="app-menu navbar-menu">
        <AdminSidebar />
      </div>

      <div className="main-content">
        <div className="page-content">
          <div className="container-fluid">

            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4>Admin Course</h4>
              <Button color="primary" onClick={() => navigate('/admin/courses/add')}>
                Add Course
              </Button>
            </div>


            <div className="row mb-3">
              <div className="col-md-4">
                <Input
                  placeholder="Search by course title"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                />
              </div>
            </div>

            <div className="card">
              <div className="card-body">
                <table className="table table-bordered">
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Free</th>
                      <th>Price</th>
                      <th>Instructor</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {courses.length > 0 ? (
                      courses.map(course => (
                        <tr key={course.id}>
                          {/* Title */}
                          <td className="d-flex align-items-center">
                            <img
                              src={`http://localhost:8080/images/${course.thumbnail}`}
                              alt={course.title}
                              width="100"
                              onError={(e) => (e.target.src = '/fallback-thumbnail.jpg')} // Optional fallback
                            />
                            <span>{course.title.length > 30 ? course.title.slice(0, 30) + '...' : course.title}</span>
                          </td>



                          {/* Is Free with bullet toggle */}
                          <td>
                            <button
                              className={`btn btn-sm ${course.isFree ? 'btn-success' : 'btn-secondary'} rounded-circle`}
                              style={{ width: '10px', height: '10px', padding: '0', marginRight: '6px' }}
                              onClick={() =>
                                handleAction(course.isFree ? 'paid' : 'free', course.id)
                              }
                            />
                            {course.isFree ? 'Yes' : 'No'}
                          </td>

                          {/* Price */}
                          <td>₹{course.price}</td>

                          {/* Instructor */}
                          <td>{course.instructor?.fullname || 'N/A'}</td>

                          {/* Active Status with toggle button */}
                          <td>
                            <button
                              className={`btn btn-sm ${course.active ? 'btn-success' : 'btn-warning'} rounded-circle`}
                              style={{ width: '10px', height: '10px', padding: '0', marginRight: '6px' }}
                              onClick={() =>
                                handleAction(course.active ? 'deactivate' : 'activate', course.id)
                              }
                            />
                            {course.active ? 'Active' : 'Inactive'}
                          </td>

                          {/* Action Dropdown */}
                          <td>
                            <UncontrolledDropdown>
                              <DropdownToggle
                                className="btn btn-outline-secondary btn-sm dropdown-toggle"
                                tag="button"
                              >
                                <i className="bi bi-three-dots-vertical"></i>
                              </DropdownToggle>
                              <DropdownMenu>
                                <DropdownItem onClick={() => navigate(`/admin/course-overview/${course.id}`)}>
                                  <i className="bi bi-eye me-2"></i> Overview
                                </DropdownItem>

                                <DropdownItem onClick={() => navigate(`/admin/edit-course/${course.id}`)}>
                                  <i className="bi bi-pencil-square me-2"></i> Edit
                                </DropdownItem>

                                <DropdownItem onClick={() => handleAction('delete', course.id)}>
                                  <i className="bi bi-trash3 me-2 text-danger"></i> Delete
                                </DropdownItem>
                              </DropdownMenu>
                            </UncontrolledDropdown>
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan="6" className="text-center">No courses found.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminCourse;
