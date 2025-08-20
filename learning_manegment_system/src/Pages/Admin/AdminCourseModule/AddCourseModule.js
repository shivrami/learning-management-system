import React, { useEffect, useState } from 'react';
import axios from 'axios';
import {
  Button, Card, CardBody, CardTitle, Form, FormGroup, Label, Input, Collapse
} from 'reactstrap';
import { useParams, useNavigate } from 'react-router-dom';
import { toast, ToastContainer } from 'react-toastify';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import 'react-toastify/dist/ReactToastify.css';


import AdminSidebar from '../AdminSidebar/AdminSidebar';
import Header from '../../../includes/Header';
import AdminHeader from '../Hearder/AdminHeader';

const AddCourseModule = () => {
  const { courseId } = useParams();
  const navigate = useNavigate();
  const authToken = localStorage.getItem('authToken');

  const [modules, setModules] = useState([]);
  const [collapse, setCollapse] = useState(false);
  const [editingId, setEditingId] = useState(null);

  const [title, setTitle] = useState('');
  const [details, setDetails] = useState('');
  const [serialNumber, setSerialNumber] = useState(1);
  const [isFree, setIsFree] = useState(true);

  useEffect(() => {
    fetchModules();
  }, [courseId]);

  useEffect(() => {
    setSerialNumber(modules.length + 1);
  }, [modules]);

  const fetchModules = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/course-module/list/${courseId}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      const sorted = res.data.sort((a, b) => a.sequence - b.sequence);
      setModules(sorted);
    } catch {
      toast.error('Failed to fetch modules');
    }
  };

  const resetForm = () => {
    setEditingId(null);
    setTitle('');
    setDetails('');
    setSerialNumber(modules.length + 1);
    setIsFree(true);
    setCollapse(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!title) return toast.error('Title is required');

    const data = {
      title,
      details,
      sequence: serialNumber,
      isFree,
      courseId
    };

    try {
      if (editingId) {
        await axios.put(`http://localhost:8080/api/admin/course-module/update/${editingId}`, data, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
        toast.success('Module updated');
      } else {
        await axios.post(`http://localhost:8080/api/admin/course-module/create/${courseId}`, data, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
        toast.success('Module created');
      }
      resetForm();
      fetchModules();
    } catch {
      toast.error(editingId ? 'Update failed' : 'Creation failed');
    }
  };

  const handleEdit = (mod) => {
    setEditingId(mod.id);
    setTitle(mod.title);
    setDetails(mod.details || '');
    setSerialNumber(mod.sequence || 1);
    setIsFree(mod.isFree);
    setCollapse(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this module?')) return;
    try {
      await axios.delete(`http://localhost:8080/api/admin/course-module/delete/${id}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Deleted successfully');
      fetchModules();
    } catch {
      toast.error('Delete failed');
    }
  };

  const handleDragEnd = async (result) => {
    if (!result.destination) return;

    const reordered = [...modules];
    const [moved] = reordered.splice(result.source.index, 1);
    reordered.splice(result.destination.index, 0, moved);

    const updated = reordered.map((mod, index) => ({
      id: mod.id,
      sequence: index + 1
    }));

    setModules(
      reordered.map((mod, index) => ({
        ...mod,
        sequence: index + 1
      }))
    );

    try {
      await axios.put(`http://localhost:8080/api/admin/course-module/update-sequence`, updated, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Sequence updated');
      fetchModules();
    } catch {
      toast.error('Failed to update sequence');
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
              <Button color="dark" onClick={() => navigate(`/admin/course/${courseId}/chapters`)}>
                ← Back to Modules
              </Button>
            </div>

            <Card className="shadow-sm">
              <CardBody>
                <CardTitle tag="h4" className="mb-4">
                  Course ID: {courseId} - Manage Modules
                </CardTitle>

                <Button color={collapse ? 'secondary' : 'primary'} onClick={() => setCollapse(!collapse)}>
                  {collapse ? 'Cancel' : (editingId ? 'Edit Module' : 'Add New Module')}
                </Button>

                <Collapse isOpen={collapse} className="mt-3">
                  <Form onSubmit={handleSubmit}>
                    <FormGroup>
                      <Label>Title *</Label>
                      <Input value={title} onChange={(e) => setTitle(e.target.value)} required />
                    </FormGroup>
                    <FormGroup>
                      <Label>Details</Label>
                      <Input type="textarea" value={details} onChange={(e) => setDetails(e.target.value)} />
                    </FormGroup>
                    <FormGroup>
                      <Label>Serial Number</Label>
                      <Input type="number" value={serialNumber} disabled readOnly />
                    </FormGroup>
                    <FormGroup check>
                      <Label check>
                        <Input type="checkbox" checked={isFree} onChange={() => setIsFree(!isFree)} />{' '}
                        Free Module
                      </Label>
                    </FormGroup>
                    <Button type="submit" color="success" className="mt-3">
                      {editingId ? 'Update' : 'Create'}
                    </Button>
                  </Form>
                </Collapse>

                <hr className="mt-4" />
                <h5>Course Modules (Drag to Reorder)</h5>

                {modules.length === 0 ? (
                  <p>No modules available.</p>
                ) : (
                  <DragDropContext onDragEnd={handleDragEnd}>
                    <Droppable droppableId="module-list">
                      {(provided) => (
                        <ul
                          className="list-unstyled"
                          {...provided.droppableProps}
                          ref={provided.innerRef}
                        >
                          {modules
                            .sort((a, b) => a.sequence - b.sequence)
                            .map((mod, index) => (
                              <Draggable key={mod.id} draggableId={mod.id.toString()} index={index}>
                                {(provided) => (
                                  <li
                                    ref={provided.innerRef}
                                    {...provided.draggableProps}
                                    {...provided.dragHandleProps}
                                    className="d-flex justify-content-between align-items-center border-bottom pb-2 mb-2"
                                  >
                                    <div>
                                      <strong>{index + 1}.</strong> {mod.title} (Sequence: {mod.sequence}) -{' '}
                                      {mod.isFree ? 'Free' : 'Paid'}
                                    </div>
                                    <div>
                                      <Button color="info" size="sm" className="me-2" onClick={() => handleEdit(mod)}>Edit</Button>
                                      <Button color="danger" size="sm" onClick={() => handleDelete(mod.id)}>Delete</Button>
                                    </div>
                                  </li>
                                )}
                              </Draggable>
                            ))}
                          {provided.placeholder}
                        </ul>
                      )}
                    </Droppable>
                  </DragDropContext>
                )}
              </CardBody>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AddCourseModule;
