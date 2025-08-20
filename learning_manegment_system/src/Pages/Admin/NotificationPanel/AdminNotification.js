import React, { useEffect, useState, useCallback } from 'react';
import {
  Button, Modal, ModalHeader, ModalBody, ModalFooter,
  Input, Label, FormGroup, Form, Table, Container, Row, Col,
  Badge, Card, CardBody, CardHeader, Spinner, Alert,
  Pagination, PaginationItem, PaginationLink
} from 'reactstrap';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import axios from 'axios';
import dayjs from 'dayjs';
import AdminSidebar from '../AdminSidebar/AdminSidebar';
import AdminHeader from '../Hearder/AdminHeader';


const AdminNotification = () => {
  const [modal, setModal] = useState(false);
  const [message, setMessage] = useState('');
  const [sendToType, setSendToType] = useState('user');
  const [selectedUserId, setSelectedUserId] = useState('');
  const [selectedRole, setSelectedRole] = useState('');
  const [notifications, setNotifications] = useState([]);
  const [searchUserId, setSearchUserId] = useState('');
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [sendingNotification, setSendingNotification] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const [filterRead, setFilterRead] = useState('all');
  const [currentPage, setCurrentPage] = useState(1);
  const [itemsPerPage, setItemsPerPage] = useState(10);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');

  const authToken = localStorage.getItem('authToken');
  const currentAdminId = localStorage.getItem('userId');

  const toggleModal = () => {
    setModal(!modal);
    if (!modal) {
      // Reset form when opening modal
      setMessage('');
      setSelectedUserId('');
      setSelectedRole('');
      setSendToType('user');
    }
  };

  const showError = (message) => {
    setError(message);
    toast.error(message);
  };

  const showSuccess = (message) => {
    setError('');
    toast.success(message);
  };

  const fetchAllUsers = useCallback(async () => {
    try {
      setLoading(true);
      setError('');
      const res = await axios.get(`http://localhost:8080/api/admin/users`, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      setUsers(res.data || []);
    } catch (err) {
      console.error('Error fetching users:', err);
      const errorMsg = err.response?.data?.message || 'Failed to load users';
      showError(errorMsg);
    } finally {
      setLoading(false);
    }
  }, [authToken]);

  const fetchNotifications = useCallback(async (userId) => {
    if (!userId) return;
    
    try {
      setLoading(true);
      setError('');
      let url = `http://localhost:8080/api/notifications/user/${userId}`;
      
      // Apply filter if not 'all'
      if (filterRead !== 'all') {
        const isRead = filterRead === 'read';
        url = `http://localhost:8080/api/notifications/user/${userId}/filter?isRead=${isRead}`;
      }

      const [notificationsRes, unreadRes] = await Promise.all([
        axios.get(url, {
          headers: { Authorization: `Bearer ${authToken}` }
        }),
        axios.get(`http://localhost:8080/api/notifications/user/${userId}/unread-count`, {
          headers: { Authorization: `Bearer ${authToken}` }
        })
      ]);

      setNotifications(notificationsRes.data || []);
      setUnreadCount(unreadRes.data?.unreadCount || 0);
      setCurrentPage(1); // Reset to first page when fetching new data
      
    } catch (err) {
      console.error('Error fetching notifications:', err);
      const errorMsg = err.response?.data?.message || 'Failed to fetch notifications';
      showError(errorMsg);
      setNotifications([]);
      setUnreadCount(0);
    } finally {
      setLoading(false);
    }
  }, [authToken, filterRead]);

  const handleSearch = () => {
    if (!searchUserId) {
      toast.warning('Please select a user');
      return;
    }
    fetchNotifications(searchUserId);
  };

  const validateNotificationForm = () => {
    if (!message.trim()) {
      toast.warning('Please enter a message');
      return false;
    }
    if (message.trim().length > 500) {
      toast.warning('Message must be 500 characters or less');
      return false;
    }
    if (sendToType === 'user' && !selectedUserId) {
      toast.warning('Please select a user');
      return false;
    }
    if (sendToType === 'role' && !selectedRole) {
      toast.warning('Please select a role');
      return false;
    }
    return true;
  };

  const handleSendNotification = async () => {
    if (!validateNotificationForm()) return;

    try {
      setSendingNotification(true);
      setError('');
      
      if (sendToType === 'user') {
        await axios.post(`http://localhost:8080/api/admin/notifications`, {
          senderId: parseInt(currentAdminId),
          receiverId: parseInt(selectedUserId),
          message: message.trim()
        }, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
        showSuccess('Notification sent successfully to user');
      } else {
        const response = await axios.post(`http://localhost:8080/api/notifications/send`, null, {
          params: {
            senderId: currentAdminId,
            receiverRole: selectedRole,
            message: message.trim()
          },
          headers: { Authorization: `Bearer ${authToken}` }
        });
        const count = response.data?.length || 0;
        showSuccess(`Notification sent successfully to ${count} users with ${selectedRole} role`);
      }

      setModal(false);
      
      // Refresh notifications if we're currently viewing someone's notifications
      if (searchUserId) {
        fetchNotifications(searchUserId);
      }
    } catch (err) {
      console.error('Error sending notification:', err);
      const errorMsg = err.response?.data?.message || 'Failed to send notification';
      showError(errorMsg);
    } finally {
      setSendingNotification(false);
    }
  };

  const markAsRead = async (notificationId) => {
    if (!searchUserId) return;
    
    try {
      await axios.put(`http://localhost:8080/api/notifications/${notificationId}/read?userId=${searchUserId}`, {}, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      
      // Update local state instead of refetching all data
      setNotifications(prev => 
        prev.map(notif => 
          notif.id === notificationId 
            ? { ...notif, read: true }
            : notif
        )
      );
      setUnreadCount(prev => Math.max(0, prev - 1));
      showSuccess('Notification marked as read');
    } catch (err) {
      console.error('Error marking notification as read:', err);
      const errorMsg = err.response?.data?.message || 'Failed to mark notification as read';
      showError(errorMsg);
    }
  };

  const markAllAsRead = async () => {
    if (!searchUserId) return;
    
    try {
      const res = await axios.put(`http://localhost:8080/api/notifications/user/${searchUserId}/read-all`, {}, {
        headers: { Authorization: `Bearer ${authToken}` }
      });
      
      // Update local state
      setNotifications(prev => prev.map(notif => ({ ...notif, read: true })));
      setUnreadCount(0);
      showSuccess(`${res.data.updatedCount} notifications marked as read`);
    } catch (err) {
      console.error('Error marking all notifications as read:', err);
      const errorMsg = err.response?.data?.message || 'Failed to mark all notifications as read';
      showError(errorMsg);
    }
  };

  const deleteNotification = async (notificationId) => {
    if (!searchUserId) return;
    
    if (window.confirm('Are you sure you want to delete this notification?')) {
      try {
        await axios.delete(`http://localhost:8080/api/notifications/${notificationId}?userId=${searchUserId}`, {
          headers: { Authorization: `Bearer ${authToken}` }
        });
        
        // Update local state
        setNotifications(prev => prev.filter(notif => notif.id !== notificationId));
        // If deleted notification was unread, decrease unread count
        const deletedNotif = notifications.find(n => n.id === notificationId);
        if (deletedNotif && !deletedNotif.read) {
          setUnreadCount(prev => Math.max(0, prev - 1));
        }
        showSuccess('Notification deleted successfully');
      } catch (err) {
        console.error('Error deleting notification:', err);
        const errorMsg = err.response?.data?.message || 'Failed to delete notification';
        showError(errorMsg);
      }
    }
  };

  const handleFilterChange = (newFilter) => {
    setFilterRead(newFilter);
    if (searchUserId) {
      setTimeout(() => fetchNotifications(searchUserId), 100);
    }
  };

  const getSelectedUserName = () => {
    const user = users.find(u => u.id.toString() === searchUserId);
    return user ? `${user.fullname} (${user.email})` : '';
  };

  // Filter users based on search term
  const filteredUsers = users.filter(user => 
    user.fullname.toLowerCase().includes(searchTerm.toLowerCase()) ||
    user.email.toLowerCase().includes(searchTerm.toLowerCase())
  );

  // Pagination logic
  const indexOfLastItem = currentPage * itemsPerPage;
  const indexOfFirstItem = indexOfLastItem - itemsPerPage;
  const currentNotifications = notifications.slice(indexOfFirstItem, indexOfLastItem);
  const totalPages = Math.ceil(notifications.length / itemsPerPage);

  const handlePageChange = (pageNumber) => {
    setCurrentPage(pageNumber);
  };

  const formatTimestamp = (timestamp) => {
    return dayjs(timestamp).format('MMM DD, YYYY HH:mm');
  };

  useEffect(() => {
    if (authToken) {
      fetchAllUsers();
    }
  }, [fetchAllUsers, authToken]);

  // Auto-refresh notifications every 30 seconds if viewing a user's notifications
  useEffect(() => {
    if (!searchUserId) return;
    
    const interval = setInterval(() => {
      fetchNotifications(searchUserId);
    }, 30000);
    
    return () => clearInterval(interval);
  }, [searchUserId, fetchNotifications]);

  return (
    <>
      <AdminSidebar />
      <div className="main-content">
        <AdminHeader />
        <Container className="mt-4">
          <ToastContainer position="top-right" autoClose={3000} />
          
          {error && (
            <Alert color="danger" className="mb-3">
              {error}
            </Alert>
          )}
          
          <Card>
            <CardHeader className="d-flex justify-content-between align-items-center">
              <h4 className="mb-0">Notification Management</h4>
              <Button 
                color="success" 
                onClick={toggleModal}
                disabled={loading || sendingNotification}
              >
                <i className="fas fa-plus me-2"></i>
                Send Notification
              </Button>
            </CardHeader>
            <CardBody>
              <Row className="mb-4">
                <Col md="5">
                  <Label>Select User to View Notifications</Label>
                  <Input
                    type="select"
                    value={searchUserId}
                    onChange={(e) => setSearchUserId(e.target.value)}
                    disabled={loading}
                  >
                    <option value="">-- Select User --</option>
                    {filteredUsers.map(user => (
                      <option key={user.id} value={user.id}>
                        {user.fullname} ({user.email}) - {user.role}
                      </option>
                    ))}
                  </Input>
                </Col>
                <Col md="3" className="d-flex align-items-end">
                  <Button 
                    color="primary" 
                    onClick={handleSearch}
                    disabled={loading || !searchUserId}
                    className="me-2"
                  >
                    {loading ? <Spinner size="sm" /> : <i className="fas fa-search me-1"></i>}
                    Search
                  </Button>
                </Col>
                {searchUserId && (
                  <Col md="3" className="d-flex align-items-end">
                    <Button 
                      color="info" 
                      onClick={markAllAsRead}
                      disabled={loading || unreadCount === 0}
                    >
                      <i className="fas fa-check-double me-1"></i>
                      Mark All Read
                    </Button>
                  </Col>
                )}
              </Row>

              {searchUserId && (
                <>
                  <Row className="mb-3">
                    <Col md="12">
                      <div className="d-flex justify-content-between align-items-center mb-3">
                        <h5 className="mb-0">Notifications for: {getSelectedUserName()}</h5>
                        <div className="d-flex gap-2">
                          <Badge color="info" pill>Total: {notifications.length}</Badge>
                          <Badge color="warning" pill>Unread: {unreadCount}</Badge>
                        </div>
                      </div>
                      
                      <div className="d-flex justify-content-between align-items-center">
                        <div>
                          <Label className="me-2">Filter:</Label>
                          <div className="btn-group" role="group">
                            <Button
                              size="sm"
                              color={filterRead === 'all' ? 'primary' : 'outline-primary'}
                              onClick={() => handleFilterChange('all')}
                            >
                              All ({notifications.length})
                            </Button>
                            <Button
                              size="sm"
                              color={filterRead === 'unread' ? 'warning' : 'outline-warning'}
                              onClick={() => handleFilterChange('unread')}
                            >
                              Unread ({unreadCount})
                            </Button>
                            <Button
                              size="sm"
                              color={filterRead === 'read' ? 'success' : 'outline-success'}
                              onClick={() => handleFilterChange('read')}
                            >
                              Read ({notifications.length - unreadCount})
                            </Button>
                          </div>
                        </div>
                        
                        <div className="d-flex align-items-center">
                          <Label className="me-2 mb-0">Show:</Label>
                          <Input
                            type="select"
                            value={itemsPerPage}
                            onChange={(e) => {
                              setItemsPerPage(parseInt(e.target.value));
                              setCurrentPage(1);
                            }}
                            style={{ width: 'auto' }}
                          >
                            <option value={5}>5</option>
                            <option value={10}>10</option>
                            <option value={20}>20</option>
                            <option value={50}>50</option>
                          </Input>
                        </div>
                      </div>
                    </Col>
                  </Row>

                  {loading ? (
                    <div className="text-center py-4">
                      <Spinner color="primary" />
                      <p className="mt-2">Loading notifications...</p>
                    </div>
                  ) : currentNotifications.length > 0 ? (
                    <>
                      <Table bordered striped responsive hover>
                        <thead className="table-dark">
                          <tr>
                            <th width="5%">#</th>
                            <th width="10%">Status</th>
                            <th width="40%">Message</th>
                            <th width="15%">From</th>
                            <th width="15%">Created</th>
                            <th width="15%">Actions</th>
                          </tr>
                        </thead>
                        <tbody>
                          {currentNotifications.map((notif, index) => (
                            <tr key={notif.id} className={!notif.read ? 'table-warning' : ''}>
                              <td>{indexOfFirstItem + index + 1}</td>
                              <td>
                                <Badge color={notif.read ? 'success' : 'warning'} pill>
                                  {notif.read ? 'Read' : 'Unread'}
                                </Badge>
                              </td>
                              <td className="text-break">{notif.message}</td>
                              <td>{notif.senderName || 'System'}</td>
                              <td>{formatTimestamp(notif.timestamp)}</td>
                              <td>
                                <div className="d-flex gap-1">
                                  {!notif.read && (
                                    <Button
                                      size="sm"
                                      color="info"
                                      onClick={() => markAsRead(notif.id)}
                                      title="Mark as read"
                                    >
                                      <i className="fas fa-check"></i>
                                    </Button>
                                  )}
                                  <Button
                                    size="sm"
                                    color="danger"
                                    onClick={() => deleteNotification(notif.id)}
                                    title="Delete notification"
                                  >
                                    <i className="fas fa-trash"></i>
                                  </Button>
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </Table>

                      {totalPages > 1 && (
                        <div className="d-flex justify-content-center mt-3">
                          <Pagination>
                            <PaginationItem disabled={currentPage === 1}>
                              <PaginationLink 
                                previous 
                                onClick={() => handlePageChange(currentPage - 1)}
                              />
                            </PaginationItem>
                            
                            {[...Array(Math.min(totalPages, 5))].map((_, i) => {
                              let pageNumber;
                              if (totalPages <= 5) {
                                pageNumber = i + 1;
                              } else if (currentPage <= 3) {
                                pageNumber = i + 1;
                              } else if (currentPage >= totalPages - 2) {
                                pageNumber = totalPages - 4 + i;
                              } else {
                                pageNumber = currentPage - 2 + i;
                              }
                              
                              return (
                                <PaginationItem 
                                  key={pageNumber} 
                                  active={currentPage === pageNumber}
                                >
                                  <PaginationLink onClick={() => handlePageChange(pageNumber)}>
                                    {pageNumber}
                                  </PaginationLink>
                                </PaginationItem>
                              );
                            })}
                            
                            <PaginationItem disabled={currentPage === totalPages}>
                              <PaginationLink 
                                next 
                                onClick={() => handlePageChange(currentPage + 1)}
                              />
                            </PaginationItem>
                          </Pagination>
                        </div>
                      )}
                    </>
                  ) : (
                    <div className="text-center py-4">
                      <i className="fas fa-bell-slash fa-3x text-muted mb-3"></i>
                      <p className="text-muted">
                        {filterRead === 'all' ? 'No notifications found for this user.' :
                         filterRead === 'read' ? 'No read notifications found for this user.' :
                         'No unread notifications found for this user.'}
                      </p>
                    </div>
                  )}
                </>
              )}
            </CardBody>
          </Card>

          {/* Send Notification Modal */}
          <Modal isOpen={modal} toggle={toggleModal} size="lg">
            <ModalHeader toggle={toggleModal}>
              <i className="fas fa-paper-plane me-2"></i>
              Send Notification
            </ModalHeader>
            <ModalBody>
              <Form>
                <FormGroup>
                  <Label for="sendToType">
                    <i className="fas fa-users me-1"></i>
                    Send To
                  </Label>
                  <Input
                    type="select"
                    id="sendToType"
                    value={sendToType}
                    onChange={(e) => setSendToType(e.target.value)}
                    disabled={sendingNotification}
                  >
                    <option value="user">Specific User</option>
                    <option value="role">All Users by Role</option>
                  </Input>
                </FormGroup>

                {sendToType === 'user' && (
                  <FormGroup>
                    <Label for="userSelect">
                      <i className="fas fa-user me-1"></i>
                      Select User
                    </Label>
                    <Input
                      id="userSelect"
                      type="select"
                      value={selectedUserId}
                      onChange={(e) => setSelectedUserId(e.target.value)}
                      disabled={sendingNotification}
                    >
                      <option value="">-- Select User --</option>
                      {users.map(user => (
                        <option key={user.id} value={user.id}>
                          {user.fullname} ({user.email}) - {user.role}
                        </option>
                      ))}
                    </Input>
                  </FormGroup>
                )}

                {sendToType === 'role' && (
                  <FormGroup>
                    <Label for="roleSelect">
                      <i className="fas fa-user-tag me-1"></i>
                      Select Role
                    </Label>
                    <Input
                      id="roleSelect"
                      type="select"
                      value={selectedRole}
                      onChange={(e) => setSelectedRole(e.target.value)}
                      disabled={sendingNotification}
                    >
                      <option value="">-- Select Role --</option>
                      <option value="ADMIN">Admin</option>
                      <option value="INSTRUCTOR">Instructor</option>
                      <option value="STUDENT">Student</option>
                    </Input>
                  </FormGroup>
                )}

                <FormGroup>
                  <Label for="message">
                    <i className="fas fa-comment me-1"></i>
                    Message
                  </Label>
                  <Input
                    type="textarea"
                    id="message"
                    rows="4"
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    placeholder="Enter your message here..."
                    maxLength="500"
                    disabled={sendingNotification}
                  />
                  <small className={`form-text ${message.length > 450 ? 'text-warning' : 'text-muted'}`}>
                    {message.length}/500 characters
                  </small>
                </FormGroup>
              </Form>
            </ModalBody>
            <ModalFooter>
              <Button 
                color="primary" 
                onClick={handleSendNotification}
                disabled={sendingNotification}
              >
                {sendingNotification ? (
                  <>
                    <Spinner size="sm" className="me-2" />
                    Sending...
                  </>
                ) : (
                  <>
                    <i className="fas fa-paper-plane me-2"></i>
                    Send Notification
                  </>
                )}
              </Button>
              <Button 
                color="secondary" 
                onClick={toggleModal}
                disabled={sendingNotification}
              >
                <i className="fas fa-times me-1"></i>
                Cancel
              </Button>
            </ModalFooter>
          </Modal>
        </Container>
      </div>
    </>
  );
};

export default AdminNotification;