import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import {
  Button, Form, FormGroup, Input, Label, Row, Col
} from 'reactstrap';
import { toast, ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';

const EditCourse = () => {
  const { courseId } = useParams();
  const authToken = localStorage.getItem('authToken');
  const userRole = localStorage.getItem('userRole');
  const userFullname = localStorage.getItem('userFullname');
  const userId = localStorage.getItem('userId');
  const navigate = useNavigate();

  const [courseData, setCourseData] = useState({
    title: '',
    description: '',
    mrp: '',
    discount: '',
    price: '',
    isFree: false,
    status: 'DRAFT',
    subcategoryId: '',
    userId: userRole === 'INSTRUCTOR' ? userId : ''
  });

  const [thumbnail, setThumbnail] = useState(null);
  const [video, setVideo] = useState(null);
  const [subcategories, setSubcategories] = useState([]);
  const [instructors, setInstructors] = useState([]);

  useEffect(() => {
    fetchSubcategories();
    fetchCourseDetails();
    if (userRole === 'ADMIN') {
      fetchInstructors();
    }
  }, []);

  const fetchSubcategories = async () => {
    try {
      const res = await axios.get('http://localhost:8080/api/admin/subcategory', {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setSubcategories(res.data);
    } catch (err) {
      toast.error('Failed to load subcategories');
    }
  };

  const fetchInstructors = async () => {
    try {
      const res = await axios.get('http://localhost:8080/api/admin/instructors', {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setInstructors(res.data);
    } catch (err) {
      toast.error('Failed to load instructors');
    }
  };

  const fetchCourseDetails = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/courses/${courseId}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      const data = res.data;
      setCourseData({
        title: data.title,
        description: data.description,
        mrp: data.mrp,
        discount: data.discount,
        price: data.price,
        isFree: data.isFree,
        status: data.status,
        subcategoryId: data.subcategoryId,
        userId: data.userId
      });
    } catch (err) {
      toast.error('Failed to fetch course details');
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;

    if (type === 'checkbox') {
      const updatedData = {
        ...courseData,
        [name]: checked,
        price: checked ? 0 : courseData.mrp - courseData.discount
      };
      setCourseData(updatedData);
    } else if (name === 'mrp' || name === 'discount') {
      const updated = {
        ...courseData,
        [name]: value,
      };
      updated.price = updated.isFree ? 0 : updated.mrp - updated.discount;
      setCourseData(updated);
    } else {
      setCourseData({ ...courseData, [name]: value });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const form = new FormData();
    Object.entries(courseData).forEach(([key, value]) => {
      form.append(key, value);
    });

    try {
      await axios.put(`http://localhost:8080/api/admin/courses/${courseId}`, form, {
        headers: {
          'Content-Type': 'multipart/form-data',
          Authorization: `Bearer ${authToken}`,
        },
      });

      // Optional: re-upload thumbnail if changed
      if (thumbnail) {
        const thumbForm = new FormData();
        thumbForm.append('thumbnail', thumbnail);
        await axios.post(`http://localhost:8080/api/admin/courses/${courseId}/thumbnail`, thumbForm, {
          headers: {
            'Content-Type': 'multipart/form-data',
            Authorization: `Bearer ${authToken}`,
          },
        });
      }

      // Optional: re-upload video if changed
      if (video) {
        const videoForm = new FormData();
        videoForm.append('video', video);
        await axios.post(`http://localhost:8080/api/admin/courses/${courseId}/video`, videoForm, {
          headers: {
            'Content-Type': 'multipart/form-data',
            Authorization: `Bearer ${authToken}`,
          },
        });
      }

      toast.success('Course updated successfully!');
      setTimeout(() => {
        navigate('/admin/courses');
      }, 1500);
    } catch (err) {
      console.error(err);
      toast.error('Course update failed!');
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
            <h3 className="mb-4">Edit Course</h3>
            <Form onSubmit={handleSubmit}>
              <Row>
                <Col md={6}>
                  <FormGroup>
                    <Label>Title</Label>
                    <Input name="title" value={courseData.title} onChange={handleChange} required />
                  </FormGroup>
                </Col>
                <Col md={6}>
                  {userRole === 'ADMIN' ? (
                    <FormGroup>
                      <Label>Instructor</Label>
                      <Input type="select" name="userId" value={courseData.userId} onChange={handleChange} required>
                        <option value="">Select Instructor</option>
                        {instructors.map((inst) => (
                          <option key={inst.id} value={inst.id}>{inst.fullname}</option>
                        ))}
                      </Input>
                    </FormGroup>
                  ) : (
                    <FormGroup>
                      <Label>Instructor</Label>
                      <Input value={userFullname} readOnly />
                    </FormGroup>
                  )}
                </Col>
              </Row>

              <FormGroup>
                <Label>Description</Label>
                <Input type="textarea" name="description" value={courseData.description} onChange={handleChange} required />
              </FormGroup>

              <Row>
                <Col md={4}>
                  <FormGroup>
                    <Label>MRP</Label>
                    <Input type="number" name="mrp" value={courseData.mrp} onChange={handleChange} required />
                  </FormGroup>
                </Col>
                <Col md={4}>
                  <FormGroup>
                    <Label>Discount</Label>
                    <Input type="number" name="discount" value={courseData.discount} onChange={handleChange} />
                  </FormGroup>
                </Col>
                <Col md={4}>
                  <FormGroup>
                    <Label>Price</Label>
                    <Input type="number" name="price" value={courseData.isFree ? 0 : courseData.price} readOnly />
                  </FormGroup>
                </Col>
              </Row>

              <Row>
                <Col md={6}>
                  <FormGroup check>
                    <Input type="checkbox" name="isFree" checked={courseData.isFree} onChange={handleChange} />
                    <Label check>Free Course</Label>
                  </FormGroup>
                </Col>
                <Col md={6}>
                  <FormGroup>
                    <Label>Status</Label>
                    <Input type="select" name="status" value={courseData.status} onChange={handleChange}>
                      <option value="DRAFT">Draft</option>
                      <option value="PUBLISHED">Published</option>
                    </Input>
                  </FormGroup>
                </Col>
              </Row>

              <FormGroup>
                <Label>Subcategory</Label>
                <Input type="select" name="subcategoryId" value={courseData.subcategoryId} onChange={handleChange} required>
                  <option value="">Select Subcategory</option>
                  {subcategories.map((sub) => (
                    <option key={sub.id} value={sub.id}>{sub.name}</option>
                  ))}
                </Input>
              </FormGroup>

              <FormGroup>
                <Label>Thumbnail Image</Label>
                <Input type="file" accept="image/*" onChange={(e) => setThumbnail(e.target.files[0])} />
                {thumbnail && (
                  <img src={URL.createObjectURL(thumbnail)} alt="Thumbnail Preview" style={{ width: '200px', marginTop: '10px' }} />
                )}
              </FormGroup>

              <FormGroup>
                <Label>Video File</Label>
                <Input type="file" accept="video/*" onChange={(e) => setVideo(e.target.files[0])} />
                {video && (
                  <video controls width="320" style={{ marginTop: '10px' }}>
                    <source src={URL.createObjectURL(video)} type={video.type} />
                    Your browser does not support the video tag.
                  </video>
                )}
              </FormGroup>

              <Button color="primary" type="submit">Update Course</Button>
            </Form>
          </div>

          <footer className="footer">
            <div className="container-fluid">
              <div className="text-center">
                <p className="mb-0">© {new Date().getFullYear()} Your LMS Platform</p>
              </div>
            </div>
          </footer>
        </div>
      </div>
    </div>
  );
};

export default EditCourse;
