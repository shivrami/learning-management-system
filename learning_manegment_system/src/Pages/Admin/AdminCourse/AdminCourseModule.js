import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { Button } from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import { useParams, useNavigate } from 'react-router-dom';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import 'react-toastify/dist/ReactToastify.css';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';

const AdminCourseModule = () => {
  const { courseId } = useParams();
  const [courseModules, setCourseModules] = useState([]);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [showDeleted, setShowDeleted] = useState(false);
  const authToken = localStorage.getItem('authToken') || '';
  const navigate = useNavigate();

  useEffect(() => {
    if (courseId) {
      fetchCourseModules(courseId, page, showDeleted);
    }
  }, [courseId, page, showDeleted]);

  const fetchCourseModules = async (courseId, page, showDeleted) => {
    try {
      const res = await axios.get(
        `http://localhost:8080/api/admin/course-module/list/${courseId}`,
        {
          headers: { Authorization: `Bearer ${authToken}` }
        }
      );
      const data = res.data.content || res.data;
      const sorted = [...data].sort((a, b) => a.sequence - b.sequence);
      setCourseModules(sorted);
      setTotalPages(res.data.totalPages ?? 1);
    } catch {
      toast.error('Failed to fetch modules');
    }
  };

  const handleEdit = (mod) => navigate(`/admin/course/${courseId}/edit-module/${mod.id}`);

  const handleDelete = async (id) => {
    try {
      await axios.delete(
        `http://localhost:8080/api/admin/course-module/delete/${id}`,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      toast.success('Module deleted');
      fetchCourseModules(courseId, page, showDeleted);
    } catch {
      toast.error('Delete failed');
    }
  };

  const handleRestore = async (id) => {
    try {
      await axios.put(
        `http://localhost:8080/api/admin/course-module/restore/${id}`,
        null,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      toast.success('Module restored');
      fetchCourseModules(courseId, page, showDeleted);
    } catch {
      toast.error('Restore failed');
    }
  };

  const handleMakeFree = async (id) => {
    try {
      await axios.put(
        `http://localhost:8080/api/admin/course-module/make-free/${id}`,
        null,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      toast.success('Module made Free');
      fetchCourseModules(courseId, page, showDeleted);
    } catch {
      toast.error('Failed to make Free');
    }
  };

  const handleMakePaid = async (id) => {
    try {
      await axios.put(
        `http://localhost:8080/api/admin/course-module/make-paid/${id}`,
        null,
        { headers: { Authorization: `Bearer ${authToken}` } }
      );
      toast.success('Module made Paid');
      fetchCourseModules(courseId, page, showDeleted);
    } catch {
      toast.error('Failed to make Paid');
    }
  };

  const handleDragEnd = async (result) => {
    if (!result.destination) return;

    const reordered = [...courseModules];
    const [moved] = reordered.splice(result.source.index, 1);
    reordered.splice(result.destination.index, 0, moved);
    setCourseModules(reordered);

    const updated = reordered.map((mod, index) => ({
      id: mod.id,
      sequence: index + 1
    }));

    try {
      await axios.put(`http://localhost:8080/api/admin/course-module/update-sequence`, updated, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Module sequence updated');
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
        <div className="page-content container-fluid">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4>Modules for Course ID: {courseId}</h4>
            <div className="d-flex gap-2">
              <Button
                color={showDeleted ? 'secondary' : 'warning'}
                onClick={() => setShowDeleted(!showDeleted)}
              >
                {showDeleted ? 'Show Active' : 'Show Deleted'}
              </Button>
              <Button
                color="primary"
                onClick={() => navigate(`/admin/course/${courseId}/add-module`)}
              >
                Add Module
              </Button>
            </div>
          </div>

          <div className="card">
            <div className="card-body">
              <DragDropContext onDragEnd={handleDragEnd}>
                <Droppable droppableId="modules">
                  {(provided) => (
                    <table
                      className="table table-striped align-middle"
                      ref={provided.innerRef}
                      {...provided.droppableProps}
                    >
                      <thead>
                        <tr>
                        <th>Sequence</th>
                          <th>Title</th>
                          
                          <th>Content Count</th>
                          <th>Content Length</th>
                          <th>Free/Paid</th>
                          <th>Add Content</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {courseModules.length === 0 ? (
                          <tr>
                            <td colSpan="7" className="text-center">No modules found</td>
                          </tr>
                        ) : (
                          courseModules.map((mod, index) => (
                            <Draggable key={mod.id} draggableId={mod.id.toString()} index={index}>
                              {(provided) => (
                                <tr
                                  ref={provided.innerRef}
                                  {...provided.draggableProps}
                                  {...provided.dragHandleProps}
                                  className="align-middle"
                                >
                                  <td>{index + 1}</td> 
                                  <td>{mod.title}</td>
                                  
                                  <td>{mod.contentCount || 0}</td>
                                  <td>{mod.totalLength || 0}</td>
                                  <td>
                                    <button
                                      className={`btn btn-sm ${mod.isFree ? 'btn-success' : 'btn-danger'} rounded-pill`}
                                      onClick={() =>
                                        mod.isFree ? handleMakePaid(mod.id) : handleMakeFree(mod.id)
                                      }
                                    >
                                      {mod.isFree ? 'Free' : 'Paid'}
                                    </button>
                                  </td>
                                  <td>
                                    <Button
                                      size="sm"
                                      color="info"
                                      onClick={() => navigate(`/admin/module/${courseId}/contents/${mod.id}`)}
                                    >
                                      View Contents
                                    </Button>
                                  </td>
                                  <td>
                                    <div className="d-flex gap-2 flex-wrap">
                                      {!mod.deleted ? (
                                        <>
                                          <Button size="sm" color="success" onClick={() => handleEdit(mod)}>Edit</Button>
                                          <Button size="sm" color="danger" onClick={() => handleDelete(mod.id)}>Delete</Button>
                                        </>
                                      ) : (
                                        <Button size="sm" color="secondary" onClick={() => handleRestore(mod.id)}>Restore</Button>
                                      )}
                                    </div>
                                  </td>
                                </tr>
                              )}
                            </Draggable>
                          ))
                        )}
                        {provided.placeholder}
                      </tbody>
                    </table>
                  )}
                </Droppable>
              </DragDropContext>

              <div className="d-flex justify-content-between align-items-center mt-3">
                <Button
                  color="secondary"
                  disabled={page === 0}
                  onClick={() => setPage(prev => Math.max(prev - 1, 0))}
                >
                  Previous
                </Button>
                <span>Page {page + 1} of {totalPages}</span>
                <Button
                  color="secondary"
                  disabled={page + 1 >= totalPages}
                  onClick={() => setPage(prev => prev + 1)}
                >
                  Next
                </Button>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  );
};

export default AdminCourseModule;
