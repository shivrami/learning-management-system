import React, { useEffect, useState } from 'react';
import axios from 'axios';
import {
  Button, Input
} from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import AdminSidebar from '../AdminSidebar/AdminSidebar';

import { useNavigate } from 'react-router-dom';
import AdminHeader from '../Hearder/AdminHeader';

const AdminChapters = () => {
  const [courses, setCourses] = useState([]);
  const authToken = localStorage.getItem('authToken');
  const navigate = useNavigate();
  

  useEffect(() => {
    fetchCourses();
  }, []);

  const fetchCourses = async () => {
    try {
      const res = await axios.get('http://localhost:8080/api/admin/courses', {
        headers: { Authorization: `Bearer ${authToken}` }
      });

      // Handle both paginated or plain list responses
      const courseList = Array.isArray(res.data) ? res.data : res.data.content || [];
      setCourses(courseList);
    } catch (err) {
      console.error(err);
      toast.error('Failed to fetch courses');
    }
  };

  const handleViewChapters = (courseId) => {
      navigate(`/admin/course/${courseId}/chapters`);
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
              <h4>Admin Modules</h4>
            </div>

            <div className="card">
              <div className="card-body">
                <table className="table table-bordered">
                  <thead>
                    <tr>
                      <th>Thumbnail</th>
                      <th>Course Name</th>
                      <th>Category</th>
                      <th>Price</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {courses.length > 0 ? (
                      courses.map((course) => (
                        <tr key={course.id}>
                          <td>
                            {course.thumbnail && (
                              <img
                                src={`http://localhost:8080/images/${course.thumbnail}`}
                                alt={course.name}
                                width="60"
                              />
                            )}
                          </td>
                          <td>{course.title}</td>
                          <td>{course.subcategory?.name || '—'}</td>
                          <td>₹{course.price || 0}</td>
                          <td>
                            <Button
                              size="sm"
                              color="info"
                              onClick={() => handleViewChapters(course.id)}
                            >
                              View Chapters
                            </Button>
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan="5" className="text-center">No courses found.</td>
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

export default AdminChapters;
