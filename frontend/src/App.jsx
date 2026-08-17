import React, { useState } from 'react';
import './App.css';
import EmployeeList from './components/EmployeeList';
import EmployeeForm from './components/EmployeeForm';

function App() {
  const [currentPage, setCurrentPage] = useState('list');
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [refreshList, setRefreshList] = useState(0);

  const handleAddClick = () => {
    setSelectedEmployee(null);
    setCurrentPage('form');
  };

  const handleEditClick = (employee) => {
    setSelectedEmployee(employee);
    setCurrentPage('form');
  };

  const handleFormSubmit = () => {
    setCurrentPage('list');
    setRefreshList(refreshList + 1);
  };

  const handleCancel = () => {
    setCurrentPage('list');
    setSelectedEmployee(null);
  };

  return (
    <div className="app-container">
      <header className="app-header">
        <h1>Employee Management</h1>
        <nav className="app-nav">
          <button
            className={`nav-button ${currentPage === 'list' ? 'active' : ''}`}
            onClick={() => setCurrentPage('list')}
          >
            Employees
          </button>
        </nav>
      </header>

      <main className="app-main">
        {currentPage === 'list' && (
          <EmployeeList
            onAddClick={handleAddClick}
            onEditClick={handleEditClick}
            refreshTrigger={refreshList}
          />
        )}

        {currentPage === 'form' && (
          <EmployeeForm
            employee={selectedEmployee}
            onSubmit={handleFormSubmit}
            onCancel={handleCancel}
          />
        )}
      </main>

      <footer className="app-footer">
        <p>&copy; 2024 Employee Management Application</p>
      </footer>
    </div>
  );
}

export default App;
