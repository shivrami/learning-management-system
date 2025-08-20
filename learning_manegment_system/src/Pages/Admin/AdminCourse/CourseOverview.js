import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';

import AdminSidebar from '../AdminSidebar/AdminSidebar';
import { ToastContainer, toast } from 'react-toastify';
import './CourseOverview.css';
import AdminHeader from '../Hearder/AdminHeader';

const CourseOverview = () => {
  const { courseId } = useParams();
  const [course, setCourse] = useState(null);
  const authToken = localStorage.getItem('authToken');

  useEffect(() => {
    fetchCourse();
  }, [courseId]);

  const fetchCourse = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/courses/${courseId}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setCourse(res.data);
    } catch (error) {
      toast.error('Failed to fetch course data');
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
            <div className="course-overview-container">
              <h3>Course Overview</h3>

              {course ? (
                <div className="table-responsive">
                  <table className="table table-bordered table-striped">
                    <tbody>
                      <tr>
                        <th>Title</th>
                        <td>{course.title}</td>
                      </tr>
                      <tr>
                        <th>Description</th>
                        <td>{course.description}</td>
                      </tr>
                      <tr>
                        <th>MRP</th>
                        <td>₹{course.mrp}</td>
                      </tr>
                      <tr>
                        <th>Discount</th>
                        <td>₹{course.discount}</td>
                      </tr>
                      <tr>
                        <th>Price</th>
                        <td>₹{course.price}</td>
                      </tr>
                      <tr>
                        <th>Status</th>
                        <td>{course.status}</td>
                      </tr>
                      <tr>
                        <th>Is Free</th>
                        <td>{course.isFree ? 'Yes' : 'No'}</td>
                      </tr>
                      <tr>
                        <th>Subcategory</th>
                        <td>{course.subcategory?.name}</td>
                      </tr>
                      {course.thumbnail && (
                        <tr>
                          <th>Thumbnail</th>
                          <td>
                            <img
                              src={`http://localhost:8080/images/${course.thumbnail}`}
                              alt="Thumbnail"
                              className="img-thumbnail"
                              style={{ maxWidth: '200px' }}
                            />
                          </td>
                        </tr>
                      )}
                      {course.videoUrl && (
                        <tr>
                          <th>Video</th>
                          <td>
                            <video controls style={{ maxWidth: '400px', width: '100%' }}>
                              <source src={`http://localhost:8080/videos/${course.videoUrl}`} />
                              Your browser does not support the video tag.
                            </video>
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              ) : (
                <p className="loading-message">Loading course details...</p>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default CourseOverview;
