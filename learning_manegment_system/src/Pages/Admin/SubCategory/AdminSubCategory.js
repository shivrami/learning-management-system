import React, { useEffect, useState } from 'react';
import axios from 'axios';
import {
  Button, Modal, ModalHeader, ModalBody, Input
} from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import Header from '../../../includes/Header';
import AdminHeader from '../Hearder/AdminHeader';

// Debounce hook for search input
function useDebounce(value, delay) {
  const [debouncedValue, setDebouncedValue] = useState(value);
  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);
    return () => clearTimeout(handler);
  }, [value, delay]);
  return debouncedValue;
}

const AdminSubCategory = () => {
  const [subCategories, setSubCategories] = useState([]);
  const [categories, setCategories] = useState([]);
  const [formData, setFormData] = useState({ name: '', image: null, categoryId: '' });
  const [editingId, setEditingId] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [showDeleted, setShowDeleted] = useState(false);
  const [search, setSearch] = useState('');
  const [filterCategoryId, setFilterCategoryId] = useState('');

  const debouncedSearch = useDebounce(search, 500);
  const authToken = localStorage.getItem('authToken');

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    fetchSubCategories();
  }, [page, showDeleted, debouncedSearch, filterCategoryId]);

  const fetchSubCategories = async () => {
  const params = {
    page,
    size,
    filter: showDeleted ? 'deleted' : 'active',
  };

  try {
    let res;
    if (debouncedSearch) {
      // Use the search endpoint
      res = await axios.get(`http://localhost:8080/api/admin/subcategory/search`, {
  params: {
    page,
    size,
    name: debouncedSearch,
    filter: showDeleted ? 'deleted' : 'active',
    categoryId: filterCategoryId || null
  },
  headers: { Authorization: `Bearer ${authToken}` }
});

    } else {
      // Use paged endpoint
      res = await axios.get(`http://localhost:8080/api/admin/subcategory/paged`, {
        params,
        headers: { Authorization: `Bearer ${authToken}` }
      });
    }

    setSubCategories(res.data.content);
    setTotalPages(res.data.totalPages);
  } catch (err) {
    console.error(err);
    toast.error('Failed to fetch subcategories');
  }
};


  const fetchCategories = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/api/admin/category`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setCategories(res.data);
    } catch (err) {
      toast.error('Failed to fetch categories');
    }
  };

  const toggleModal = () => {
    setModalOpen(!modalOpen);
    if (!modalOpen) {
      setFormData({ name: '', image: null, categoryId: '' });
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
    data.append('categoryId', formData.categoryId);
    if (formData.image) data.append('image', formData.image);

    try {
      if (editingId) {
        await axios.put(`http://localhost:8080/api/admin/subcategory/${editingId}`, data, {
          headers: {
            'Content-Type': 'multipart/form-data',
            Authorization: `Bearer ${authToken}`
          }
        });
        toast.success('SubCategory updated');
      } else {
        await axios.post(`http://localhost:8080/api/admin/subcategory`, data, {
          headers: {
            'Content-Type': 'multipart/form-data',
            Authorization: `Bearer ${authToken}`
          }
        });
        toast.success('SubCategory created');
      }
      toggleModal();
      fetchSubCategories();
    } catch (err) {
      toast.error('Failed to save subcategory');
    }
  };

  const handleEdit = (subCat) => {
    setFormData({
      name: subCat.name,
      image: null,
      categoryId: subCat.categoryId
    });
    setEditingId(subCat.id);
    setModalOpen(true);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`http://localhost:8080/api/admin/subcategory/${id}`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('SubCategory deleted');
      fetchSubCategories();
    } catch (err) {
      toast.error('Delete failed');
    }
  };

  const handleRestore = async (id) => {
    try {
      await axios.put(`http://localhost:8080/api/admin/subcategory/restore/${id}`, null, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Restored successfully');
      fetchSubCategories();
    } catch (err) {
      toast.error('Restore failed');
    }
  };

  const handleActivate = async (id) => {
    try {
      await axios.put(`http://localhost:8080/api/admin/subcategory/activate/${id}`, null, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Activated');
      fetchSubCategories();
    } catch (err) {
      toast.error('Activation failed');
    }
  };

  const handleDeactivate = async (id) => {
    try {
      await axios.put(`http://localhost:8080/api/admin/subcategory/deactivate/${id}`, null, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      toast.success('Deactivated');
      fetchSubCategories();
    } catch (err) {
      toast.error('Deactivation failed');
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
              <h4>Admin SubCategory</h4>
              <Button color="primary" onClick={toggleModal}>Add SubCategory</Button>
            </div>

            <div className="row mb-3">
              <div className="col-md-4">
                <Input
                  placeholder="Search by SubCategory name"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                />
              </div>
              <div className="col-md-4">
                <Input
                  type="select"
                  value={filterCategoryId}
                  onChange={(e) => setFilterCategoryId(e.target.value)}
                >
                  <option value="">-- Filter by Category --</option>
                  {categories.map(cat => (
                    <option key={cat.id} value={cat.id}>{cat.name}</option>
                  ))}
                </Input>
              </div>
              <div className="col-md-4">
                <Button
                  color={showDeleted ? 'secondary' : 'success'}
                  onClick={() => setShowDeleted(!showDeleted)}
                >
                  {showDeleted ? 'Show Active' : 'Restore SubCategory'}
                </Button>
              </div>
            </div>

            <div className="card">
              <div className="card-body">
                <table className="table table-bordered">
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Category</th>
                      <th>Image</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {subCategories.length > 0 ? (
                      subCategories.map(sub => (
                        <tr key={sub.id}>
                          <td>{sub.name}</td>
                          <td>{sub.category?.name}</td>
                          <td>
                            {sub.image && (
                              <img
                                src={`http://localhost:8080/images/${sub.image}`}
                                alt={sub.name}
                                width="60"
                              />
                            )}
                          </td>
                          <td>
                            {sub.deletedDate ? (
                              <span className="badge bg-danger">Deleted</span>
                            ) : sub.active ? (
                              <span className="badge bg-success">Active</span>
                            ) : (
                              <span className="badge bg-warning">Inactive</span>
                            )}
                          </td>
                          <td>
                            <Button size="sm" color="warning" onClick={() => handleEdit(sub)}>Edit</Button>{' '}
                            {sub.deletedDate ? (
                              <Button size="sm" color="info" onClick={() => handleRestore(sub.id)}>Restore</Button>
                            ) : (
                              <>
                                <Button size="sm" color="danger" onClick={() => handleDelete(sub.id)}>Delete</Button>{' '}
                                {sub.active ? (
                                  <Button size="sm" color="secondary" onClick={() => handleDeactivate(sub.id)}>Deactivate</Button>
                                ) : (
                                  <Button size="sm" color="success" onClick={() => handleActivate(sub.id)}>Activate</Button>
                                )}
                              </>
                            )}
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan="5" className="text-center">No subcategories found.</td>
                      </tr>
                    )}
                  </tbody>
                </table>

                <div className="d-flex justify-content-between mt-3">
                  <Button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</Button>
                  <span>Page {page + 1} of {totalPages}</span>
                  <Button disabled={page + 1 === totalPages} onClick={() => setPage(page + 1)}>Next</Button>
                </div>
              </div>
            </div>

            <Modal isOpen={modalOpen} toggle={toggleModal}>
              <ModalHeader toggle={toggleModal}>
                {editingId ? 'Edit SubCategory' : 'Create SubCategory'}
              </ModalHeader>
              <ModalBody>
                <form onSubmit={handleSubmit}>
                <div className="mb-3">
                    <label>Parent Category</label>
                    <Input
                      type="select"
                      name="categoryId"
                      value={formData.categoryId}
                      onChange={handleChange}
                      required
                    >
                      <option value="">-- Select Category --</option>
                      {categories.map(cat => (
                        <option key={cat.id} value={cat.id}>{cat.name}</option>
                      ))}
                    </Input>
                  </div>
                  <div className="mb-3">
                  
                    <label>SubCategory Name</label>
                    <Input
                      type="text"
                      name="name"
                      value={formData.name}
                      onChange={handleChange}
                      required
                    />
                  </div>
                  
                  <div className="mb-3">
                    <label>SubCategory Image</label>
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
        </div>
      </div>
    </div>
  );
};

export default AdminSubCategory;
