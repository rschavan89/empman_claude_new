import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api';

const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * EmployeeService - API client for employee operations
 */
const EmployeeService = {
  /**
   * Get all employees
   * @returns {Promise<Array>} List of employees
   */
  getAllEmployees: async () => {
    try {
      const response = await axiosInstance.get('/employees');
      return response.data;
    } catch (error) {
      console.error('Error fetching employees:', error);
      throw error;
    }
  },

  /**
   * Get employee by ID
   * @param {number} id - Employee ID
   * @returns {Promise<Object>} Employee data
   */
  getEmployeeById: async (id) => {
    try {
      const response = await axiosInstance.get(`/employees/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching employee ${id}:`, error);
      throw error;
    }
  },

  /**
   * Create new employee
   * @param {Object} employeeData - Employee data
   * @returns {Promise<Object>} Created employee
   */
  createEmployee: async (employeeData) => {
    try {
      const response = await axiosInstance.post('/employees', employeeData);
      return response.data;
    } catch (error) {
      console.error('Error creating employee:', error);
      throw error;
    }
  },

  /**
   * Update employee
   * @param {number} id - Employee ID
   * @param {Object} employeeData - Updated employee data
   * @returns {Promise<Object>} Updated employee
   */
  updateEmployee: async (id, employeeData) => {
    try {
      const response = await axiosInstance.put(`/employees/${id}`, employeeData);
      return response.data;
    } catch (error) {
      console.error(`Error updating employee ${id}:`, error);
      throw error;
    }
  },

  /**
   * Delete employee
   * @param {number} id - Employee ID
   * @returns {Promise<void>}
   */
  deleteEmployee: async (id) => {
    try {
      await axiosInstance.delete(`/employees/${id}`);
    } catch (error) {
      console.error(`Error deleting employee ${id}:`, error);
      throw error;
    }
  },
};

export default EmployeeService;
