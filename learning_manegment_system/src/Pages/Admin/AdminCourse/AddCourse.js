import React, { useEffect, useState } from 'react';
import {
  Button, Form, FormGroup, Input, Label, Row, Col, FormFeedback
} from 'reactstrap'; // Import FormFeedback for validation messages
import { toast, ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

import AdminSidebar from '../AdminSidebar/AdminSidebar';
import { useNavigate } from 'react-router-dom';
import axiosInstance from '../../../utils/axiosInstance';
import './AddCourse.css'; 
import AdminHeader from '../Hearder/AdminHeader';
// Define constants for better readability
const COURSE_STATUS = {
  DRAFT: 'DRAFT',
  PUBLISHED: 'PUBLISHED'
};

const AddCourse = () => {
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
    status: COURSE_STATUS.DRAFT,
    subcategoryId: '',
    userId: userRole === 'INSTRUCTOR' ? userId : ''
  });

  const [thumbnail, setThumbnail] = useState(null);
  const [video, setVideo] = useState(null);
  const [subcategories, setSubcategories] = useState([]);
  const [instructors, setInstructors] = useState([]);
  const [errors, setErrors] = useState({}); // State to hold validation errors
  const [isSubmitting, setIsSubmitting] = useState(false); // State for submit button loading

  useEffect(() => {
    fetchSubcategories();
    if (userRole === 'ADMIN') {
      fetchInstructors();
    }
  }, [userRole]); // Depend on userRole if logic changes based on it

  // Function to calculate price based on mrp, discount, and isFree
  const calculatePrice = (mrp, discount, isFree) => {
    const parsedMrp = parseFloat(mrp) || 0;
    const parsedDiscount = parseFloat(discount) || 0;
    if (isFree) return 0;
    return Math.max(0, parsedMrp - parsedDiscount); // Ensure price doesn't go below 0
  };

  const validateForm = () => {
    let newErrors = {};
    if (!courseData.title.trim()) newErrors.title = 'Title is required.';
    if (!courseData.description.trim()) newErrors.description = 'Description is required.';
    if (!courseData.mrp || parseFloat(courseData.mrp) < 0) newErrors.mrp = 'MRP must be a positive number.';
    if (courseData.discount && parseFloat(courseData.discount) < 0) newErrors.discount = 'Discount cannot be negative.';
    if (parseFloat(courseData.discount) > parseFloat(courseData.mrp)) newErrors.discount = 'Discount cannot be more than MRP.';
    if (!courseData.subcategoryId) newErrors.subcategoryId = 'Subcategory is required.';
    if (userRole === 'ADMIN' && !courseData.userId) newErrors.userId = 'Instructor is required.';

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const fetchSubcategories = async () => {
    try {
      const res = await axiosInstance.get('/admin/subcategory');
      setSubcategories(res.data);
    } catch (err) {
      toast.error('Failed to load subcategories. Please try again.');
    }
  };

  const fetchInstructors = async () => {
    try {
      const res = await axiosInstance.get('/admin/instructors');
      setInstructors(res.data);
    } catch (err) {
      toast.error('Failed to load instructors. Please try again.');
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;

    setCourseData(prevData => {
      let updatedData = { ...prevData };

      if (type === 'checkbox' && name === 'isFree') {
        updatedData[name] = checked;
        updatedData.price = checked ? 0 : calculatePrice(prevData.mrp, prevData.discount, false);
      } else if (name === 'mrp' || name === 'discount') {
        updatedData[name] = value;
        updatedData.price = calculatePrice(
          name === 'mrp' ? value : prevData.mrp,
          name === 'discount' ? value : prevData.discount,
          prevData.isFree
        );
      } else {
        updatedData[name] = value;
      }
      return updatedData;
    });

    // Clear specific error as user types
    if (errors[name]) {
      setErrors(prevErrors => {
        const newErrors = { ...prevErrors };
        delete newErrors[name];
        return newErrors;
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);

    if (!validateForm()) {
      toast.error('Please correct the errors in the form.');
      setIsSubmitting(false);
      return;
    }

    const form = new FormData();
    Object.entries(courseData).forEach(([key, value]) => {
      form.append(key, value);
    });

    try {
      // Step 1: Create Course
      const response = await axiosInstance.post('/admin/courses', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      const courseId = response.data.id;

      // Step 2: Upload Thumbnail (if exists)
      if (thumbnail) {
        const thumbForm = new FormData();
        thumbForm.append('thumbnail', thumbnail);
        await axiosInstance.post(`/admin/courses/${courseId}/thumbnail`, thumbForm, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
      }

      // Step 3: Upload Video (if exists)
      if (video) {
        const videoForm = new FormData();
        videoForm.append('video', video);
        await axiosInstance.post(`/admin/courses/${courseId}/video`, videoForm, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
      }

      toast.success('Course created successfully!');
      // Reset form fields
      setCourseData({
        title: '',
        description: '',
        mrp: '',
        discount: '',
        price: '',
        isFree: false,
        status: COURSE_STATUS.DRAFT,
        subcategoryId: '',
        userId: userRole === 'INSTRUCTOR' ? userId : ''
      });
      setThumbnail(null);
      setVideo(null);
      setErrors({}); // Clear all errors on successful submission

      setTimeout(() => {
        navigate('/admin/courses');
      }, 1500);

    } catch (err) {
      console.error("Course creation error:", err);
      // More specific error messages could be handled based on err.response.data
      toast.error('Course creation failed! Please try again.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div id="layout-wrapper">
      <ToastContainer position="top-right" autoClose={3000} hideProgressBar={false} newestOnTop={false} closeOnClick rtl={false} pauseOnFocusLoss draggable pauseOnHover />
      <AdminHeader />
      <div className="app-menu navbar-menu">
        <AdminSidebar />
      </div>

      <div className="main-content">
        <div className="page-content">
          <div className="container-fluid">
            <h3 className="mb-4">Add New Course</h3>

            <div className="add-course-container">
              <Form onSubmit={handleSubmit} noValidate> {/* noValidate prevents browser's default validation */}
                <div className="form-section">
                  <h5>Course Information</h5>
                  <Row>
                    <Col md={6}>
                      <FormGroup>
                        <Label for="title">Title</Label>
                        <Input
                          id="title"
                          name="title"
                          value={courseData.title}
                          onChange={handleChange}
                          invalid={!!errors.title}
                          required
                          placeholder="Enter course title"
                        />
                        <FormFeedback>{errors.title}</FormFeedback>
                      </FormGroup>
                    </Col>

                    <Col md={6}>
                      {userRole === 'ADMIN' ? (
                        <FormGroup>
                          <Label for="userId">Instructor</Label>
                          <Input
                            type="select"
                            id="userId"
                            name="userId"
                            value={courseData.userId}
                            onChange={handleChange}
                            invalid={!!errors.userId}
                            required
                          >
                            <option value="">{instructors.length === 0 ? 'Loading Instructors...' : 'Select Instructor'}</option>
                            {instructors.map((inst) => (
                              <option key={inst.id} value={inst.id}>
                                {inst.fullname}
                              </option>
                            ))}
                          </Input>
                          <FormFeedback>{errors.userId}</FormFeedback>
                        </FormGroup>
                      ) : (
                        <FormGroup>
                          <Label>Instructor</Label>
                          <Input value={userFullname || 'N/A'} readOnly />
                        </FormGroup>
                      )}
                    </Col>
                  </Row>

                  <FormGroup>
                    <Label for="description">Description</Label>
                    <Input
                      type="textarea"
                      id="description"
                      name="description"
                      value={courseData.description}
                      onChange={handleChange}
                      invalid={!!errors.description}
                      required
                      placeholder="Provide a detailed description of the course content and learning outcomes."
                      rows="4"
                    />
                    <FormFeedback>{errors.description}</FormFeedback>
                  </FormGroup>
                </div>

                <div className="form-section">
                  <h5>Pricing & Access</h5>
                  <Row>
                    <Col md={4}>
                      <FormGroup>
                        <Label for="mrp">MRP (Maximum Retail Price)</Label>
                        <Input
                          type="number"
                          id="mrp"
                          name="mrp"
                          value={courseData.mrp}
                          onChange={handleChange}
                          invalid={!!errors.mrp}
                          required
                          placeholder="e.g., 999"
                          min="0"
                        />
                        <FormFeedback>{errors.mrp}</FormFeedback>
                      </FormGroup>
                    </Col>
                    <Col md={4}>
                      <FormGroup>
                        <Label for="discount">Discount</Label>
                        <Input
                          type="number"
                          id="discount"
                          name="discount"
                          value={courseData.discount}
                          onChange={handleChange}
                          invalid={!!errors.discount}
                          placeholder="e.g., 100"
                          min="0"
                          disabled={courseData.isFree} // Disable if free
                        />
                        <FormFeedback>{errors.discount}</FormFeedback>
                      </FormGroup>
                    </Col>
                    <Col md={4}>
                      <FormGroup>
                        <Label for="price">Final Price</Label>
                        <Input
                          type="number"
                          id="price"
                          name="price"
                          value={courseData.price}
                          readOnly
                          className="form-control-plaintext" // Makes it look like plain text
                        />
                      </FormGroup>
                    </Col>
                  </Row>

                  <Row className="align-items-center">
                    <Col md={6}>
                      <FormGroup check className="mt-2">
                        <Input
                          type="checkbox"
                          id="isFree"
                          name="isFree"
                          checked={courseData.isFree}
                          onChange={handleChange}
                        />
                        <Label check for="isFree">Mark as Free Course</Label>
                      </FormGroup>
                    </Col>

                    <Col md={6}>
                      <FormGroup>
                        <Label for="status">Status</Label>
                        <Input
                          type="select"
                          id="status"
                          name="status"
                          value={courseData.status}
                          onChange={handleChange}
                        >
                          <option value={COURSE_STATUS.DRAFT}>Draft</option>
                          <option value={COURSE_STATUS.PUBLISHED}>Published</option>
                        </Input>
                      </FormGroup>
                    </Col>
                  </Row>
                </div>

                <div className="form-section">
                  <h5>Category</h5>
                  <FormGroup>
                    <Label for="subcategoryId">Subcategory</Label>
                    <Input
                      type="select"
                      id="subcategoryId"
                      name="subcategoryId"
                      value={courseData.subcategoryId}
                      onChange={handleChange}
                      invalid={!!errors.subcategoryId}
                      required
                    >
                      <option value="">{subcategories.length === 0 ? 'Loading Subcategories...' : 'Select Subcategory'}</option>
                      {subcategories.map((sub) => (
                        <option key={sub.id} value={sub.id}>
                          {sub.name}
                        </option>
                      ))}
                    </Input>
                    <FormFeedback>{errors.subcategoryId}</FormFeedback>
                  </FormGroup>
                </div>

                <div className="form-section">
                  <h5>Media Upload</h5>
                  <FormGroup>
                    <Label for="thumbnail">Thumbnail Image</Label>
                    <Input
                      type="file"
                      id="thumbnail"
                      accept="image/*"
                      onChange={(e) => setThumbnail(e.target.files[0])}
                    />
                    {thumbnail && (
                      <div className="thumbnail-preview-wrapper mt-3">
                        <img
                          src={URL.createObjectURL(thumbnail)}
                          alt="Thumbnail Preview"
                          className="preview-image img-fluid rounded"
                        />
                        <Button
                          color="danger"
                          size="sm"
                          className="remove-media-button"
                          onClick={() => setThumbnail(null)}
                        >
                          &times; Remove
                        </Button>
                      </div>
                    )}
                  </FormGroup>

                  <FormGroup>
                    <Label for="video">Video File (Optional)</Label>
                    <Input
                      type="file"
                      id="video"
                      accept="video/*"
                      onChange={(e) => setVideo(e.target.files[0])}
                    />
                    {video && (
                      <div className="video-preview-wrapper mt-3">
                        <video controls className="preview-video img-fluid rounded">
                          <source src={URL.createObjectURL(video)} type={video.type} />
                          Your browser does not support the video tag.
                        </video>
                        <Button
                          color="danger"
                          size="sm"
                          className="remove-media-button"
                          onClick={() => setVideo(null)}
                        >
                          &times; Remove
                        </Button>
                      </div>
                    )}
                  </FormGroup>
                </div>

                <div className="text-end mt-4">
                  <Button color="success" type="submit" disabled={isSubmitting}>
                    {isSubmitting ? 'Creating Course...' : 'Create Course'}
                  </Button>
                </div>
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
    </div>
  );
};

export default AddCourse;