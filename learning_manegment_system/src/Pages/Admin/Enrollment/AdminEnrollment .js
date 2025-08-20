import React, { useEffect, useState } from 'react';
import axios from 'axios';
import {
  Button, Modal, ModalHeader, ModalBody, Input, Table
} from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import Header from '../../../includes/Header';
import AdminHeader from '../Hearder/AdminHeader';

const AdminEnrollment = () => {
  const [enrollments, setEnrollments] = useState([]);
  const [courses, setCourses] = useState([]);
  const [students, setStudents] = useState([]);
  const [formData, setFormData] = useState({
    enrollmentDate: '',
    isCompleted: false,
    price: '',
    discount: '',
    mrp: '',
    paymentMethod: '',
    studentId: '',
    courseId: '',
    appliedCoupon: ''
  });

  const [modalOpen, setModalOpen] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const authToken = localStorage.getItem('authToken');

  useEffect(() => {
    fetchEnrollments();
    fetchCourses();
  //  fetchStudents();
  }, [page]);

const fetchEnrollments = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/admin/enrollments`, {
      headers: { Authorization: `Bearer ${authToken}` }
    });
    setEnrollments(res.data); // Assuming the response is a simple array
  } catch (err) {
    toast.error('Failed to load enrollments');
  }
};


  const fetchCourses = async () => {
    const res = await axios.get(`http://localhost:8080/api/admin/courses`, {
      headers: { Authorization: `Bearer ${authToken}` }
    });
    setCourses(res.data);
  };

//   const fetchStudents = async () => {
//     const res = await axios.get(`http://localhost:8080/api/admin/user/students`, {
//       headers: { Authorization: `Bearer ${authToken}` }
//     });
//     setStudents(res.data);
//   };

  const toggleModal = () => {
    setModalOpen(!modalOpen);
    setFormData({
      enrollmentDate: '',
      isCompleted: false,
      price: '',
      discount: '',
      mrp: '',
      paymentMethod: '',
      studentId: '',
      courseId: '',
      appliedCoupon: ''
    });
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axios.post(`http://localhost:8080/api/admin/enrollment`, formData, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Enrollment created');
      toggleModal();
      fetchEnrollments();
    } catch (err) {
      toast.error('Failed to create enrollment');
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
              <h4>Enrollment Management</h4>
              <Button color="primary" onClick={toggleModal}>Add Enrollment</Button>
            </div>

            <Table bordered>
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Course</th>
                  <th>Date</th>
                  <th>Price</th>
                  <th>Discount</th>
                  <th>MRP</th>
                  <th>Status</th>
                  <th>Method</th>
                  <th>Coupon</th>
                </tr>
              </thead>
              <tbody>
                {enrollments.length > 0 ? enrollments.map(e => (
                  <tr key={e.id}>
                    <td>{e.student?.fullName}</td>
                    <td>{e.course?.title}</td>
                    <td>{e.enrollmentDate}</td>
                    <td>{e.price}</td>
                    <td>{e.discount}</td>
                    <td>{e.mrp}</td>
                    <td>{e.isCompleted ? "Completed" : "In Progress"}</td>
                    <td>{e.paymentMethod}</td>
                    <td>{e.appliedCoupon || '-'}</td>
                  </tr>
                )) : (
                  <tr><td colSpan="9" className="text-center">No enrollments found</td></tr>
                )}
              </tbody>
            </Table>

            <div className="d-flex justify-content-between">
              <Button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</Button>
              <span>Page {page + 1} of {totalPages}</span>
              <Button disabled={page + 1 === totalPages} onClick={() => setPage(page + 1)}>Next</Button>
            </div>

            <Modal isOpen={modalOpen} toggle={toggleModal}>
              <ModalHeader toggle={toggleModal}>Add Enrollment</ModalHeader>
              <ModalBody>
                <form onSubmit={handleSubmit}>
                  <div className="mb-2">
                    <label>Student</label>
                    <Input name="studentId" type="select" value={formData.studentId} onChange={handleChange} required>
                      <option value="">Select Student</option>
                      {students.map(s => (
                        <option key={s.id} value={s.id}>{s.fullName}</option>
                      ))}
                    </Input>
                  </div>

                  <div className="mb-2">
                    <label>Course</label>
                    <Input name="courseId" type="select" value={formData.courseId} onChange={handleChange} required>
                      <option value="">Select Course</option>
                      {courses.map(c => (
                        <option key={c.id} value={c.id}>{c.title}</option>
                      ))}
                    </Input>
                  </div>

                  <div className="mb-2">
                    <label>Date</label>
                    <Input type="date" name="enrollmentDate" value={formData.enrollmentDate} onChange={handleChange} required />
                  </div>

                  <div className="mb-2">
                    <label>Price</label>
                    <Input type="number" name="price" value={formData.price} onChange={handleChange} required />
                  </div>

                  <div className="mb-2">
                    <label>Discount</label>
                    <Input type="number" name="discount" value={formData.discount} onChange={handleChange} />
                  </div>

                  <div className="mb-2">
                    <label>MRP</label>
                    <Input type="number" name="mrp" value={formData.mrp} onChange={handleChange} required />
                  </div>

                  <div className="mb-2">
                    <label>Payment Method</label>
                    <Input name="paymentMethod" value={formData.paymentMethod} onChange={handleChange} required />
                  </div>

                  <div className="mb-2">
                    <label>Applied Coupon</label>
                    <Input name="appliedCoupon" value={formData.appliedCoupon} onChange={handleChange} />
                  </div>

                  <div className="mb-3 form-check">
                    <Input type="checkbox" className="form-check-input" name="isCompleted" checked={formData.isCompleted} onChange={handleChange} />
                    <label className="form-check-label">Mark as Completed</label>
                  </div>

                  <Button type="submit" color="primary" block>Create</Button>
                </form>
              </ModalBody>
            </Modal>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminEnrollment;
