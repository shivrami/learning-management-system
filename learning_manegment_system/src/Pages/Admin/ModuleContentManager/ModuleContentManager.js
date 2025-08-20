// [Imports remain unchanged]
import React, { useEffect, useState } from 'react';
import axios from 'axios';
import {
  Button, Card, CardBody, CardTitle, Form, FormGroup, Label, Input, Collapse
} from 'reactstrap';
import { useParams, useNavigate } from 'react-router-dom';
import { toast, ToastContainer } from 'react-toastify';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import 'react-toastify/dist/ReactToastify.css';

import Header from '../../../includes/Header';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';

const ModuleContentManager = () => {
    const { courseId, moduleId } = useParams();
  const navigate = useNavigate();
  const authToken = localStorage.getItem('authToken');

  const [contents, setContents] = useState([]);
  const [collapse, setCollapse] = useState(false);
  const [editingId, setEditingId] = useState(null);

  const [title, setTitle] = useState('');
  const [fileType, setFileType] = useState('video');
 
  const [durationMinutes, setDurationMinutes] = useState('');
  const [file, setFile] = useState(null);

  useEffect(() => {
    fetchContents();
  }, [moduleId]);

  const fetchContents = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/course-chapter-content/by-module/${moduleId}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      const sorted = res.data.sort((a, b) => a.sequence - b.sequence);
      setContents(sorted);
    } catch {
      toast.error('Failed to load contents');
    }
  };

  const resetForm = () => {
    setEditingId(null);
    setTitle('');
    setFileType('video');
 
    setDurationMinutes('');
    setFile(null);
    setCollapse(false);
  };

  const handleUpload = async (e) => {
    e.preventDefault();

    if (!title) {
      toast.error('Title is required');
      return;
    }

    try {
      const formData = new FormData();
      formData.append('title', title);
      formData.append('fileType', fileType);

      formData.append('durationMinutes', durationMinutes);
      formData.append('moduleId', moduleId);
      if (file) formData.append('file', file);

      if (editingId) {
        await axios.put(`http://localhost:8080/api/admin/course-chapter-content/update/${editingId}`, formData, {
          headers: {
            Authorization: `Bearer ${authToken}`,
            'Content-Type': 'multipart/form-data'
          }
        });
        toast.success('Content updated');
      } else {
        // Auto-assign sequence as last + 1
        formData.append('sequence', contents.length + 1);
        await axios.post(`http://localhost:8080/api/admin/course-chapter-content/create`, formData, {
          headers: {
            Authorization: `Bearer ${authToken}`,
            'Content-Type': 'multipart/form-data'
          }
        });
        toast.success('Content uploaded');
      }

      resetForm();
      fetchContents();
    } catch {
      toast.error(editingId ? 'Update failed' : 'Upload failed');
    }
  };

  const handleEdit = (item) => {
    setEditingId(item.id);
    setTitle(item.title);
    setFileType(item.fileType);

    setDurationMinutes(item.durationMinutes);
    setCollapse(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this content?')) return;
    try {
      await axios.delete(`http://localhost:8080/api/admin/course-chapter-content/delete/${id}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Content deleted');
      fetchContents();
    } catch {
      toast.error('Delete failed');
    }
  };

  const handleDragEnd = async (result) => {
    if (!result.destination) return;

    const reordered = Array.from(contents);
    const [movedItem] = reordered.splice(result.source.index, 1);
    reordered.splice(result.destination.index, 0, movedItem);

    setContents(reordered);

    const updatedList = reordered.map((item, index) => ({
      id: item.id,
      sequence: index + 1
    }));

    try {
      await axios.put(
        'http://localhost:8080/api/admin/course-chapter-content/update-sequence',
        updatedList,
        {
          headers: {
            Authorization: `Bearer ${authToken}`
          }
        }
      );
      toast.success('Sequence updated');
      fetchContents();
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
  <Button
    color="dark"
    onClick={() => navigate(`/admin/course/${courseId}/chapters`)}
  >
    ← Back to Chapters
  </Button>
  
</div>


            <Card className="shadow-sm">
              <CardBody>
                <CardTitle tag="h4" className="mb-4">
                  Module ID: {moduleId} - Contents
                </CardTitle>

                <Button color={collapse ? 'secondary' : 'primary'} onClick={() => setCollapse(!collapse)}>
                  {collapse ? 'Cancel' : (editingId ? 'Edit Content' : 'Add New Content')}
                </Button>

                <Collapse isOpen={collapse} className="mt-3">
                  <Form onSubmit={handleUpload}>
                    <FormGroup>
                      <Label>Title</Label>
                      <Input value={title} onChange={(e) => setTitle(e.target.value)} />
                    </FormGroup>
                    <FormGroup>
                      <Label>Duration (minutes)</Label>
                      <Input type="number" value={durationMinutes} onChange={(e) => setDurationMinutes(e.target.value)} />
                    </FormGroup>
                    <FormGroup>
                      <Label>File Type</Label>
                      <Input type="select" value={fileType} onChange={(e) => setFileType(e.target.value)}>
                        <option value="video">Video</option>
                        <option value="pdf">PDF</option>
                        <option value="text">Text</option>
                        <option value="image">Image</option>
                        <option value="audio">Audio</option>
                      </Input>
                    </FormGroup>
                    <FormGroup>
                      <Label>Upload File</Label>
                      <Input type="file" onChange={(e) => setFile(e.target.files[0])} />
                    </FormGroup>
                 
                    <Button color="success" type="submit" className="mt-3">
                      {editingId ? 'Update' : 'Upload'}
                    </Button>
                  </Form>
                </Collapse>

                <hr className="mt-4" />

                <h5>Chapter Contents (Drag to Reorder)</h5>
                {contents.length === 0 ? (
                  <p>No contents found.</p>
                ) : (
                  <DragDropContext onDragEnd={handleDragEnd}>
                    <Droppable droppableId="content-list">
                      {(provided) => (
                        <ul
                          className="list-unstyled"
                          {...provided.droppableProps}
                          ref={provided.innerRef}
                        >
                          {contents.map((c, index) => (
                            <Draggable key={c.id} draggableId={c.id.toString()} index={index}>
                              {(provided) => (
                                <li
                                  ref={provided.innerRef}
                                  {...provided.draggableProps}
                                  {...provided.dragHandleProps}
                                  className="d-flex justify-content-between align-items-center mb-2 border-bottom pb-2"
                                >
                                  <div>
                                    <strong>{index + 1}.</strong> {c.title} ({c.fileType}) -{' '}
                                    {c.durationMinutes} min 
                                  </div>
                                  <div>
                                    <Button color="info" size="sm" className="me-2" onClick={() => handleEdit(c)}>Edit</Button>
                                    <Button color="danger" size="sm" onClick={() => handleDelete(c.id)}>Delete</Button>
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

export default ModuleContentManager;
