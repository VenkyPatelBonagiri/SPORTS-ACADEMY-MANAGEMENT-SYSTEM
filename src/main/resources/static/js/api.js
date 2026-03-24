/**
 * API Service for Sports Academy Management System
 * Handles all fetch requests to the Spring Boot REST backend.
 */

const API_BASE = '/api';

const api = {
  // === SYSTEM ===
  checkHealth: async () => {
    try {
      const res = await fetch(`${API_BASE}/students`); 
      return res.ok || res.status === 401 || res.status === 403 || res.status === 200;
    } catch {
      return false;
    }
  },

  // === AUTH ===
  auth: {
    login: async (email, password) => {
      const res = await fetch(`${API_BASE}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });
      if (!res.ok) {
        let err;
        try { err = await res.json(); } catch(e) { throw new Error('Invalid email or password'); }
        throw new Error(err.message || 'Invalid email or password');
      }
      return res.json();
    },
    register: async (name, email, password) => {
      const res = await fetch(`${API_BASE}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, password })
      });
      if (!res.ok) {
        let err;
        try { err = await res.json(); } catch(e) { throw new Error('Registration failed'); }
        throw new Error(err.message || 'Registration failed');
      }
      return res.json();
    }
  },

  // === STUDENTS ===
  students: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/students`);
      if (!res.ok) throw new Error('Failed to fetch students');
      return res.json();
    },
    create: async (data) => {
      const res = await fetch(`${API_BASE}/students`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
        const err = await res.json();
        throw new Error(err.message || 'Failed to create student');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/students/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update student');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/students/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete student');
      return res.text();
    }
  },

  // === COACHES ===
  coaches: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/coaches`);
      if (!res.ok) throw new Error('Failed to fetch coaches');
      return res.json();
    },
    create: async (data) => {
      const res = await fetch(`${API_BASE}/coaches`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
          const err = await res.json();
          throw new Error(err.message || 'Failed to create coach');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/coaches/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update coach');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/coaches/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete coach');
      return res.text();
    }
  },

  // === SPORTS ===
  sports: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/sports`);
      if (!res.ok) throw new Error('Failed to fetch sports');
      return res.json();
    },
    create: async (data) => {
      const res = await fetch(`${API_BASE}/sports`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
          const err = await res.json();
          throw new Error(err.message || 'Failed to create sport');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/sports/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update sport');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/sports/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete sport');
      return res.text();
    }
  },

  // === ENROLLMENTS ===
  enrollments: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/enrollments`);
      if (!res.ok) throw new Error('Failed to fetch enrollments');
      return res.json();
    },
    create: async (studentId, sportId, coachId, data) => {
       const url = new URL(`${window.location.origin}${API_BASE}/enrollments`);
       url.searchParams.append('studentId', studentId);
       url.searchParams.append('sportId', sportId);
       if (coachId) url.searchParams.append('coachId', coachId);

      const res = await fetch(url.toString(), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
          const err = await res.json();
          throw new Error(err.message || 'Failed to create enrollment');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/enrollments/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update enrollment');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/enrollments/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete enrollment');
      return res.text();
    }
  },

  // === SESSIONS ===
  sessions: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/sessions`);
      if (!res.ok) throw new Error('Failed to fetch sessions');
      return res.json();
    },
    create: async (sportId, coachId, data) => {
      const url = new URL(`${window.location.origin}${API_BASE}/sessions`);
      url.searchParams.append('sportId', sportId);
      url.searchParams.append('coachId', coachId);

      const res = await fetch(url.toString(), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
          const err = await res.json();
          throw new Error(err.message || 'Failed to schedule session');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/sessions/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update session');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/sessions/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete session');
      return res.text();
    }
  },

  // === PAYMENTS ===
  payments: {
    getAll: async () => {
      const res = await fetch(`${API_BASE}/payments`);
      if (!res.ok) throw new Error('Failed to fetch payments');
      return res.json();
    },
    create: async (studentId, sportId, data) => {
      const url = new URL(`${window.location.origin}${API_BASE}/payments`);
      url.searchParams.append('studentId', studentId);
      url.searchParams.append('sportId', sportId);

      const res = await fetch(url.toString(), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) {
          const err = await res.json();
          throw new Error(err.message || 'Failed to record payment');
      }
      return res.json();
    },
    update: async (id, data) => {
      const res = await fetch(`${API_BASE}/payments/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error('Failed to update payment');
      return res.json();
    },
    delete: async (id) => {
      const res = await fetch(`${API_BASE}/payments/${id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Failed to delete payment');
      return res.text();
    }
  }
};
