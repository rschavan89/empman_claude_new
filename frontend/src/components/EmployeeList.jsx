import React, { useState, useEffect } from 'react';
import EmployeeService from '../services/EmployeeService';

function EmployeeList({ onAddClick, onEditClick, refreshTrigger }) {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [sortField, setSortField] = useState('name');
  const [sortOrder, setSortOrder] = useState('asc');

  useEffect(() => {
    fetchEmployees();
  }, [refreshTrigger]);

  const fetchEmployees = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await EmployeeService.getAllEmployees();
      setEmployees(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch employees');
      console.error('Error fetching employees:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this employee?')) {
      try {
        await EmployeeService.deleteEmployee(id);
        setEmployees(employees.filter(emp => emp.id !== id));
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to delete employee');
      }
    }
  };

  const handleSort = (field) => {
    if (sortField === field) {
      setSortOrder(sortOrder === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortOrder('asc');
    }
  };

  const sortedEmployees = [...employees].sort((a, b) => {
    const aVal = a[sortField];
    const bVal = b[sortField];

    let comparison = 0;
    if (typeof aVal === 'number') {
      comparison = aVal - bVal;
    } else {
      comparison = aVal.toString().localeCompare(bVal.toString());
    }

    return sortOrder === 'asc' ? comparison : -comparison;
  });

  if (loading) {
    return <div className="loading">Loading employees...</div>;
  }

  return (
    <div className="table-container">
      <div className="table-header">
        <h2>Employees</h2>
        <button className="btn-primary add-button" onClick={onAddClick}>
          + Add Employee
        </button>
      </div>

      {error && <div className="error-box">{error}</div>}

      {employees.length === 0 ? (
        <div className="empty-state">
          <h3>No employees found</h3>
          <p>Click "Add Employee" to create the first employee</p>
        </div>
      ) : (
        <table>
          <thead>
            <tr>
              <th onClick={() => handleSort('name')}>
                Name {sortField === 'name' && (sortOrder === 'asc' ? '▲' : '▼')}
              </th>
              <th onClick={() => handleSort('email')}>
                Email {sortField === 'email' && (sortOrder === 'asc' ? '▲' : '▼')}
              </th>
              <th onClick={() => handleSort('department')}>
                Department {sortField === 'department' && (sortOrder === 'asc' ? '▲' : '▼')}
              </th>
              <th onClick={() => handleSort('salary')}>
                Salary {sortField === 'salary' && (sortOrder === 'asc' ? '▲' : '▼')}
              </th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {sortedEmployees.map((employee) => (
              <tr key={employee.id}>
                <td>{employee.name}</td>
                <td>{employee.email}</td>
                <td>{employee.department}</td>
                <td>${Number(employee.salary).toFixed(2)}</td>
                <td>
                  <div className="action-buttons">
                    <button
                      className="btn-primary"
                      onClick={() => onEditClick(employee)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn-danger"
                      onClick={() => handleDelete(employee.id)}
                    >
                      Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default EmployeeList;
