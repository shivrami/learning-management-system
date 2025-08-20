import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';

// Admin Components
import AdminDashboard from './Pages/Admin/AdminDashborad/AdminDashboard';
import AdminLogin from './Pages/Admin/AdminLogin/AdminLogin';
import AdminCategory from './Pages/Admin/Category/AdminCategory';
import AdminSubCategory from './Pages/Admin/SubCategory/AdminSubCategory';
import AdminCourse from './Pages/Admin/AdminCourse/AdminCourse';
import AddCourse from './Pages/Admin/AdminCourse/AddCourse';
import EditCourse from './Pages/Admin/AdminCourse/EditCourse';
import CourseOverview from './Pages/Admin/AdminCourse/CourseOverview';
import AdminChapters from './Pages/Admin/AdminCourse/AdminChapters';
import AddCourseModule from './Pages/Admin/AdminCourseModule/AddCourseModule';
import AdminCourseModule from './Pages/Admin/AdminCourse/AdminCourseModule';
import EditCourseModule from './Pages/Admin/AdminCourseModule/EditCourseModul';
import ModuleContentManager from './Pages/Admin/ModuleContentManager/ModuleContentManager';
import AdminEnrollment from './Pages/Admin/Enrollment/AdminEnrollment ';
import AdminNotification from './Pages/Admin/NotificationPanel/AdminNotification';

// Student Components
import StudentDashboard from './Pages/Student/Dashborad/StudentDashborad';
import BrowseCourses from './Pages/Student/BrowseCourses/BrowseCourses';
import CourseLearning from './Pages/Student/CourseInformation/CourseLearning';
import CourseDetails from './Pages/Student/CourseInformation/CourseDetails';
import StudentLogin from './Pages/Student/StudentLogin/StudentLogin';
import CourseEnrollment from './Pages/Student/CourseInformation/CourseEnrollment';
import Favorites from './Pages/Student/CourseInformation/Favorites';
import MyCourses from './Pages/Student/CourseInformation/MyCourses';

const App = () => {
  return (
    <BrowserRouter>
      <Routes>
        {/* Default Route */}
        <Route path="/" element={<Navigate to="/student/login" />} />
        
        {/* Admin Routes */}
        <Route path="/admin/login" element={<AdminLogin />} />
        <Route path="/admin/dashboard" element={<AdminDashboard />} />
        <Route path="/admin/categories" element={<AdminCategory />} />
        <Route path="/admin/subcategories" element={<AdminSubCategory />} />
        <Route path="/admin/courses" element={<AdminCourse />} />
        <Route path="/admin/courses/add" element={<AddCourse />} />
        <Route path="/admin/edit-course/:courseId" element={<EditCourse />} /> 
        <Route path="/admin/chapters" element={<AdminChapters />} />
        <Route path="/admin/course-overview/:courseId" element={<CourseOverview />} />
        <Route path="/admin/course/:courseId/chapters" element={<AdminCourseModule />} />
        <Route path="/admin/course/:courseId/add-module" element={<AddCourseModule/>} />
        <Route path="/admin/course/:courseId/edit-module/:moduleId" element={<EditCourseModule />} />
        <Route path="/admin/module/:courseId/contents/:moduleId" element={<ModuleContentManager />} />
        <Route path="/admin/enrollment" element={<AdminEnrollment />} />
        <Route path="/admin/notification" element={<AdminNotification />} />

        {/* Student Authentication Routes */}
        <Route path="/login" element={<StudentLogin />} />
        <Route path="/student/login" element={<StudentLogin />} />
        
        {/* Student Dashboard Routes */}
        <Route path="/student/dashboard" element={<StudentDashboard />} />
        <Route path="/student/browsecourses" element={<BrowseCourses />} />
        <Route path="/student/favorites" element={<Favorites />} />
        <Route path="/student/myCourses" element={<MyCourses />} />
        
        {/* Course Routes */}
        <Route path="/course/:id" element={<CourseEnrollment />} />
        <Route path="/course/:id/enroll" element={<CourseEnrollment />} />
        
        {/* NEW: Course Learning Route - This is what you need to add */}
        <Route path="/student/course/:courseId/learn" element={<CourseLearning />} />
        
        {/* Alternative route patterns you might want to consider */}
        <Route path="/learn/:courseId" element={<CourseLearning />} />
        <Route path="/student/learn/:courseId" element={<CourseLearning />} />
        
        {/* Fallback Route */}
        <Route path="*" element={<Navigate to="/student/login" />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;