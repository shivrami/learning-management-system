import React, { useState, useEffect } from 'react';
import axios from 'axios';
import {
  Button, Form, FormGroup, Label, Input, Card, CardBody, CardTitle
} from 'reactstrap';
import { useParams, useNavigate } from 'react-router-dom';
import { toast, ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import Header from '../../../includes/Header';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';



const EditCourseModule = () => {
  const { courseId, moduleId } = useParams();
  const navigate = useNavigate();
  const [title, setTitle] = useState('');
  const [details, setDetails] = useState('');
  const [isFree, setIsFree] = useState(true);
  const [serialNumber, setSerialNumber] = useState('');
  const authToken = localStorage.getItem('authToken');

  useEffect(() => {
    if (!authToken) {
      toast.error('Unauthorized! Please login.');
      navigate('/login');
    } else {
      fetchModuleDetails();
    }
  }, [authToken]);

  const fetchModuleDetails = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/course-module/${moduleId}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      const data = res.data;
      setTitle(data.title || '');
      setDetails(data.details || '');
      setIsFree(data.isFree || false);
      setSerialNumber(data.serialNumber || '');
    } catch (err) {
      toast.error('Failed to load module');
      console.error(err);
    }
  };

  const handleUpdate = async (e) => {
    e.preventDefault();

    const dto = {
      title,
      details,
      isFree,
      courseId: parseInt(courseId),
      serialnumber: parseInt(serialNumber),
    };

    try {
      await axios.put(
        `http://localhost:8080/api/admin/course-module/update/${moduleId}`,
        dto,
        {
          headers: {
            Authorization: `Bearer ${authToken}`,
            'Content-Type': 'application/json',
          },
        }
      );
      toast.success('Module updated successfully!');
      navigate(`/admin/course/${courseId}/chapters`);
    } catch (err) {
      console.error(err);
      toast.error('Module update failed!');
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

            <Button
              color="secondary"
              onClick={() => navigate(`/admin/course/${courseId}/chapters`)}
              className="mb-3"
            >
              ← Back to Chapters
            </Button>

            <Card>
              <CardBody>
                <CardTitle tag="h4">Edit Module (ID: {moduleId})</CardTitle>
                <Form onSubmit={handleUpdate}>
                  <FormGroup>
                    <Label>Module Title *</Label>
                    <Input
                      type="text"
                      value={title}
                      onChange={(e) => setTitle(e.target.value)}
                      required
                    />
                  </FormGroup>

                  <FormGroup>
                    <Label>Details</Label>
                    <Input
                      type="textarea"
                      value={details}
                      onChange={(e) => setDetails(e.target.value)}
                    />
                  </FormGroup>

                  <FormGroup>
                    <Label>Serial Number *</Label>
                    <Input
                      type="number"
                      value={serialNumber}
                      onChange={(e) => setSerialNumber(e.target.value)}
                      required
                      min="1"
                    />
                  </FormGroup>

                  <FormGroup check className="mb-3">
                    <Label check>
                      <Input
                        type="checkbox"
                        checked={isFree}
                        onChange={() => setIsFree(!isFree)}
                      />
                      {' '}Mark as Free
                    </Label>
                  </FormGroup>

                  <Button type="submit" color="primary">Update Module</Button>
                </Form>
              </CardBody>
            </Card>

          </div>
        </div>
      </div>
    </div>
  );
};

export default EditCourseModule;
