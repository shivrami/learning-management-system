import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';

const StudentLogin = () => {
  const [formData, setFormData] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const location = useLocation();

  const from = location.state?.from || '/student/browsecourses';
  const message = location.state?.message;

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    try {
      const response = await fetch('http://localhost:8080/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData),
      });

      if (!response.ok) throw new Error('Login failed');

      const data = await response.json();
      localStorage.setItem('authToken', data.refreshToken);
      localStorage.setItem('userId', data.userId);
      localStorage.setItem('userRole', 'student');

      navigate(from, { replace: true });
    } catch (error) {
      setError('Invalid email or password');
    }
  };

  return (
    <div style={{ maxWidth: 400, margin: '50px auto', padding: 20, border: '1px solid #ccc' }}>
      <h2>Student Login</h2>
      {message && <p style={{ color: 'blue' }}>{message}</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      <form onSubmit={handleSubmit}>
        <div>
          <label>Email:</label><br />
          <input
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            required
          /><br /><br />
        </div>

        <div>
          <label>Password:</label><br />
          <input
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
          /><br /><br />
        </div>

        <button type="submit">Login</button>
      </form>

      <p>
        Don't have an account?{' '}
        <button onClick={() => navigate('/student/register')} style={{ color: 'blue' }}>
          Register here
        </button>
      </p>
    </div>
  );
};

export default StudentLogin;
