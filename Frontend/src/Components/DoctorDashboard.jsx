import React, { useState, useEffect } from 'react';
import axios from 'axios';
import '../theme.css';

const DoctorDashboard = ({ user, onLogout }) => {
  const [appointments, setAppointments] = useState([]);

  useEffect(() => {
    fetchAppointments();
  }, []);

  const fetchAppointments = async () => {
    try {
      const res = await axios.get(`http://localhost:8080/myAppointments/${user.id}`);
      setAppointments(res.data);
    } catch (e) {
      console.error(e);
    }
  };

  const handleStatusChange = async (appointmentId, status) => {
    try {
      await axios.put(`http://localhost:8080/noShow/${appointmentId}?status=${status}`);
      alert(`Status updated to ${status}`);
      fetchAppointments();
    } catch (e) {
      alert('Failed to update status');
    }
  };

  return (
    <div className="container">
      <header className="flex" style={{ marginBottom: '2rem' }}>
        <div>
          <h1 style={{ fontSize: '1.2rem' }}>Doctor Portal</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Welcome, Dr. {user.name}</p>
        </div>
        <button className="secondary" onClick={onLogout}>Logout</button>
      </header>

      <div className="card">
        <h2 style={{ marginBottom: '1.5rem' }}>Today's Schedule</h2>
        {appointments.length === 0 ? (
          <p style={{ color: 'var(--text-secondary)' }}>No appointments scheduled for today.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ borderBottom: '1px solid var(--border)', textAlign: 'left' }}>
                <th style={{ padding: '1rem 0' }}>Patient</th>
                <th style={{ padding: '1rem 0' }}>Time</th>
                <th style={{ padding: '1rem 0' }}>Mail</th>
                <th style={{ padding: '1rem 0' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((app, idx) => (
                <tr key={idx} style={{ borderBottom: '1px solid var(--border)' }}>
                  <td style={{ padding: '1rem 0' }}>{app.patientName}</td>
                  <td style={{ padding: '1rem 0' }}>{app.appointmentTime}:00</td>
                  <td style={{ padding: '1rem 0' }}>{app.patientMail}</td>
                  <td style={{ padding: '1rem 0' }}>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      <button 
                        className="secondary" 
                        style={{ padding: '0.25rem 0.5rem', fontSize: '0.8rem' }}
                        onClick={() => handleStatusChange(app.appointmentId, 'Checked-in')}
                      >
                        Check-in
                      </button>
                      <button 
                        className="secondary" 
                        style={{ padding: '0.25rem 0.5rem', fontSize: '0.8rem', color: '#dc3545', borderColor: '#dc3545' }}
                        onClick={() => handleStatusChange(app.appointmentId, 'No Show')}
                      >
                        No Show
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default DoctorDashboard;
