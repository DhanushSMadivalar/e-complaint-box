// Centralized list of departments
// Update this file to add, remove, or modify departments

export const DEPARTMENTS = [
  'Artificial Intelligence and Machine Learning',
  'Computer Science and Engineering',
  'Computer Science and Engineering - Data Science',
  'Civil Engineering',
  'Electrical and Electronics Engineering',
  'Electronics and Communication Engineering',
  'Electronics and Telecommunication Engineering',
  'Information Science and Engineering',
  'Mechanical Engineering',
  'Robotics and Artificial Intelligence',
  'Master of Business Administration',
  'Master of Computer Applications',
  'Physics Department',
  'Chemistry Department',
  'Mathematics Department',
  'Sports Department'
];

// Helper function to check if a department is valid
export const isValidDepartment = (department) => {
  return DEPARTMENTS.includes(department);
};

// Helper function to get department options for select dropdowns
export const getDepartmentOptions = () => {
  return DEPARTMENTS.map(dept => ({
    value: dept,
    label: dept
  }));
};



