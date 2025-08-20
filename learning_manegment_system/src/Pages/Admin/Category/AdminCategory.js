import React, { useEffect, useState } from 'react';
import { Button, Modal, ModalHeader, ModalBody, Input } from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

import AdminSidebar from '../AdminSidebar/AdminSidebar';
import Header from '../../../includes/Header';
import axiosInstance from '../../../utils/axiosInstance';
import AdminHeader from '../Hearder/AdminHeader';


const AdminCategory = () => {
  const [categories, setCategories] = useState([]);
  const [formData, setFormData] = useState({ name: '', image: null });
  const [editingId, setEditingId] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [showDeleted, setShowDeleted] = useState(false);

  useEffect(() => {
    fetchCategories();
  }, [page, showDeleted]);

  const fetchCategories = async () => {
    try {
      const res = await axiosInstance.get(
        `/admin/category/paged?page=${page}&size=${size}&filter=${showDeleted ? 'deleted' : 'active'}`
      );
      setCategories(res.data.content);
      setTotalPages(res.data.totalPages);
    } catch (err) {
      toast.error('Failed to fetch categories');
    }
  };

  const toggleModal = () => {
    setModalOpen(!modalOpen);
    if (!modalOpen) {
      setFormData({ name: '', image: null });
      setEditingId(null);
    }
  };

  const handleChange = (e) => {
    const { name, value, files } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: files ? files[0] : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const data = new FormData();
    data.append('name', formData.name);
    if (formData.image) data.append('image', formData.image);

    try {
      if (editingId) {
        await axiosInstance.put(`/admin/category/${editingId}`, data, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        toast.success('Category updated successfully');
      } else {
        await axiosInstance.post('/admin/category', data, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        toast.success('Category created successfully');
      }
      fetchCategories();
      toggleModal();
    } catch (err) {
      toast.error('Failed to save category');
    }
  };

  const handleEdit = (cat) => {
    setFormData({ name: cat.name, image: null });
    setEditingId(cat.id);
    setModalOpen(true);
  };

  const handleDelete = async (id) => {
    try {
      await axiosInstance.delete(`/admin/category/${id}`);
      toast.success('Category deleted');
      fetchCategories();
    } catch (err) {
      toast.error('Failed to delete category');
    }
  };

  const handleRestore = async (id) => {
    try {
      await axiosInstance.put(`/admin/category/restore/${id}`);
      toast.success('Category restored');
      fetchCategories();
    } catch (err) {
      toast.error('Failed to restore category');
    }
  };

  const handleDeactivate = async (id) => {
    try {
      await axiosInstance.put(`/admin/category/deactivate/${id}`);
      toast.success('Category deactivated');
      fetchCategories();
    } catch (err) {
      toast.error('Failed to deactivate category');
    }
  };

  const handleActivate = async (id) => {
    try {
      await axiosInstance.put(`/admin/category/activate/${id}`);
      toast.success('Category activated');
      fetchCategories();
    } catch (err) {
      toast.error('Failed to activate category');
    }
  };


  return (
    <div id="layout-wrapper">
      <ToastContainer />

      {/* Top Header */}
      <AdminHeader />
      

      {/* Sidebar */}
      <div className="app-menu navbar-menu">
        <AdminSidebar />
      </div>

      {/* Main Content */}
      <div className="main-content">
        <div className="page-content">
          <div className="container-fluid">

            {/* Header Row */}
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="mb-0">Admin Category</h4>
              <Button color="primary" onClick={toggleModal}>Add Category</Button>
            </div>

            {/* Toggle Deleted/Active */}
            <div className="mb-3">
              <Button
                color={showDeleted ? 'secondary' : 'success'}
                onClick={() => setShowDeleted(!showDeleted)}
              >
                {showDeleted ? 'Show Active' : 'Restore Category '}
              </Button>
            </div>

            {/* Categories Table */}
            <div className="card">
              <div className="card-body">
                <div className="table-responsive">
                  <table className="table table-bordered">
                    <thead>
                      <tr>
                        <th>Name</th>
                        <th>Image</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {categories.length > 0 ? (
                        categories.map((cat) => (
                          <tr key={cat.id}>
                            <td>{cat.name}</td>
                            <td>
                              {cat.image && (
                                <img
                                  src={`http://localhost:8080/images/${cat.image}`}
                                  alt={cat.name}
                                  width="100"
                                />
                              )}
                            </td>
                            <td>
                              {cat.deletedDate ? (
                                <span className="badge bg-danger">Deleted</span>
                              ) : cat.active ? (
                                <span className="badge bg-success">Active</span>
                              ) : (
                                <span className="badge bg-warning">Inactive</span>
                              )}
                            </td>
                            
                            <td>
                              <Button color="warning" size="sm" onClick={() => handleEdit(cat)}>Edit</Button>{' '}
                              {cat.deletedDate ? (
                                <Button color="info" size="sm" onClick={() => handleRestore(cat.id)}>Restore</Button>
                              ) : (
                                <>
                                  <Button color="danger" size="sm" onClick={() => handleDelete(cat.id)}>Delete</Button>{' '}
                                  {cat.active ? (
                                    <Button color="secondary" size="sm" onClick={() => handleDeactivate(cat.id)}>Deactivate</Button>
                                  ) : (
                                    <Button color="success" size="sm" onClick={() => handleActivate(cat.id)}>Activate</Button>
                                  )}
                                </>
                              )}
                            </td>
                          </tr>
                        ))
                      ) : (
                        <tr>
                          <td colSpan="4" className="text-center">No categories found.</td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>

                {/* Pagination */}
                <div className="d-flex justify-content-between align-items-center mt-3">
                  <Button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</Button>
                  <span>Page {page + 1} of {totalPages}</span>
                  <Button disabled={page + 1 === totalPages} onClick={() => setPage(page + 1)}>Next</Button>
                </div>
              </div>
            </div>

          </div>
        </div>
      </div>

      {/* Modal for Add/Edit */}
      <Modal isOpen={modalOpen} toggle={toggleModal}>
        <ModalHeader toggle={toggleModal}>{editingId ? 'Edit Category' : 'Create Category'}</ModalHeader>
        <ModalBody>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label">Category Name</label>
              <Input
                type="text"
                name="name"
                value={formData.name}
                onChange={handleChange}
                required
              />
            </div>
                        <div className="mb-3">
              <label className="form-label">Category Image</label>
              <Input
                type="file"
                name="image"
                onChange={handleChange}
              />
            </div>
            <div className="text-end">
              <Button type="submit" color="primary">
                {editingId ? 'Update' : 'Create'}
              </Button>
            </div>
          </form>
        </ModalBody>
      </Modal>
    </div>
  );
};

export default AdminCategory;

