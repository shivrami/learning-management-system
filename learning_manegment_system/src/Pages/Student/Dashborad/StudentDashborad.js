import React, { useState, useEffect } from 'react';
import { Heart, Book, User, Search, Filter, Star } from 'lucide-react';

const StudentDashborad = () => {
  const [courses, setCourses] = useState([]);
  const [favorites, setFavorites] = useState([]);
  const [activeTab, setActiveTab] = useState('browse');
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterFree, setFilterFree] = useState('all');

  // Mock student ID - in real app, this would come from authentication
  const STUDENT_ID = 1;

  useEffect(() => {
    if (activeTab === 'browse') {
      fetchCourses();
    } else if (activeTab === 'favorites') {
      fetchFavorites();
    }
  }, [activeTab]);

  const fetchCourses = async () => {
    setLoading(true);
    try {
      const response = await fetch('http://localhost:8080/api/courses');
      if (response.ok) {
        const data = await response.json();
        setCourses(data);
      }
    } catch (error) {
      console.error('Error fetching courses:', error);
      // Mock data for demo
      setCourses([
        {
          id: 1,
          title: "DSA in C++",
          description: "Basic of DSA",
          mrp: 1000.00,
          discount: 199.00,
          price: 801.00,
          thumbnail: null,
          isFree: false,
          subcategoryId: 1,
          video: null,
          status: "PUBLISHED",
          userId: 1,
          finalPrice: 602.00,
          discountValid: true,
          freeCourse: false,
          priceValid: true
        },
        {
          id: 2,
          title: "React for Beginners",
          description: "Learn React from scratch",
          mrp: 1500.00,
          discount: 300.00,
          price: 1200.00,
          thumbnail: null,
          isFree: false,
          subcategoryId: 2,
          video: null,
          status: "PUBLISHED",
          userId: 2,
          finalPrice: 900.00,
          discountValid: true,
          freeCourse: false,
          priceValid: true
        },
        {
          id: 3,
          title: "JavaScript Fundamentals",
          description: "Master JavaScript basics",
          mrp: 0.00,
          discount: 0.00,
          price: 0.00,
          thumbnail: null,
          isFree: true,
          subcategoryId: 3,
          video: null,
          status: "PUBLISHED",
          userId: 3,
          finalPrice: 0.00,
          discountValid: false,
          freeCourse: true,
          priceValid: true
        }
      ]);
    }
    setLoading(false);
  };

  const fetchFavorites = async () => {
    setLoading(true);
    try {
      const response = await fetch(`http://localhost:8080/api/favorites/${STUDENT_ID}`);
      if (response.ok) {
        const data = await response.json();
        setFavorites(data);
      }
    } catch (error) {
      console.error('Error fetching favorites:', error);
      // Mock favorites data
      setFavorites([
        {
          id: 1,
          title: "DSA in C++",
          description: "Basic of DSA",
          mrp: 1000.00,
          discount: 199.00,
          price: 801.00,
          thumbnail: null,
          isFree: false,
          subcategoryId: 1,
          video: null,
          status: "PUBLISHED",
          userId: 1,
          finalPrice: 602.00,
          discountValid: true,
          freeCourse: false,
          priceValid: true
        }
      ]);
    }
    setLoading(false);
  };

  const toggleFavorite = async (courseId) => {
    // This would call your favorites API
    console.log('Toggle favorite for course:', courseId);
    // For demo, just update local state
    const isFavorite = favorites.some(fav => fav.id === courseId);
    if (isFavorite) {
      setFavorites(favorites.filter(fav => fav.id !== courseId));
    } else {
      const course = courses.find(c => c.id === courseId);
      if (course) {
        setFavorites([...favorites, course]);
      }
    }
  };

  const filteredCourses = () => {
    let filtered = activeTab === 'favorites' ? favorites : courses;
    
    if (searchTerm) {
      filtered = filtered.filter(course => 
        course.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }
    
    if (filterFree !== 'all') {
      filtered = filtered.filter(course => 
        filterFree === 'free' ? course.isFree : !course.isFree
      );
    }
    
    return filtered;
  };

  const CourseCard = ({ course }) => {
    const isFavorite = favorites.some(fav => fav.id === course.id);
    
    return (
      <div className="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-lg transition-shadow duration-300">
        <div className="h-48 bg-gradient-to-br from-blue-400 to-purple-600 flex items-center justify-center relative">
          {course.thumbnail ? (
            <img src={course.thumbnail} alt={course.title} className="w-full h-full object-cover" />
          ) : (
            <Book className="text-white text-6xl" />
          )}
          <button
            onClick={() => toggleFavorite(course.id)}
            className={`absolute top-3 right-3 p-2 rounded-full ${
              isFavorite ? 'bg-red-500 text-white' : 'bg-white text-gray-400'
            } hover:scale-110 transition-transform`}
          >
            <Heart className={`w-5 h-5 ${isFavorite ? 'fill-current' : ''}`} />
          </button>
        </div>
        
        <div className="p-6">
          <h3 className="text-xl font-bold text-gray-800 mb-2">{course.title}</h3>
          <p className="text-gray-600 mb-4 line-clamp-2">{course.description}</p>
          
          <div className="flex items-center justify-between mb-4">
            {course.isFree ? (
              <span className="text-2xl font-bold text-green-600">FREE</span>
            ) : (
              <div className="flex items-center space-x-2">
                <span className="text-2xl font-bold text-blue-600">₹{course.finalPrice}</span>
                {course.discountValid && (
                  <>
                    <span className="text-lg text-gray-400 line-through">₹{course.mrp}</span>
                    <span className="text-sm bg-red-100 text-red-600 px-2 py-1 rounded">
                      ₹{course.discount} OFF
                    </span>
                  </>
                )}
              </div>
            )}
          </div>
          
          <div className="flex items-center justify-between">
            <span className={`px-3 py-1 rounded-full text-sm ${
              course.status === 'PUBLISHED' 
                ? 'bg-green-100 text-green-600' 
                : 'bg-yellow-100 text-yellow-600'
            }`}>
              {course.status}
            </span>
            
            <button className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors">
              {course.isFree ? 'Start Learning' : 'Enroll Now'}
            </button>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <div className="flex items-center space-x-4">
              <Book className="text-blue-600 w-8 h-8" />
              <h1 className="text-2xl font-bold text-gray-800">LearnHub</h1>
            </div>
            
            <nav className="flex space-x-8">
              <button
                onClick={() => setActiveTab('browse')}
                className={`px-4 py-2 rounded-lg font-medium transition-colors ${
                  activeTab === 'browse'
                    ? 'bg-blue-100 text-blue-600'
                    : 'text-gray-600 hover:text-blue-600'
                }`}
              >
                Browse Courses
              </button>
              <button
                onClick={() => setActiveTab('my-courses')}
                className={`px-4 py-2 rounded-lg font-medium transition-colors ${
                  activeTab === 'my-courses'
                    ? 'bg-blue-100 text-blue-600'
                    : 'text-gray-600 hover:text-blue-600'
                }`}
              >
                My Courses
              </button>
              <button
                onClick={() => setActiveTab('favorites')}
                className={`px-4 py-2 rounded-lg font-medium transition-colors ${
                  activeTab === 'favorites'
                    ? 'bg-blue-100 text-blue-600'
                    : 'text-gray-600 hover:text-blue-600'
                }`}
              >
                Favorites
              </button>
            </nav>
            
            <div className="flex items-center space-x-4">
              <User className="text-gray-600 w-6 h-6" />
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Page Title */}
        <div className="mb-8">
          <h2 className="text-3xl font-bold text-gray-800 mb-2">
            {activeTab === 'browse' && 'Browse Courses'}
            {activeTab === 'my-courses' && 'My Courses'}
            {activeTab === 'favorites' && 'Favorite Courses'}
          </h2>
          <p className="text-gray-600">
            {activeTab === 'browse' && 'Discover new skills and advance your career'}
            {activeTab === 'my-courses' && 'Continue your learning journey'}
            {activeTab === 'favorites' && 'Your saved courses for later'}
          </p>
        </div>

        {/* Search and Filter Bar */}
        {(activeTab === 'browse' || activeTab === 'favorites') && (
          <div className="bg-white p-6 rounded-lg shadow-sm mb-8">
            <div className="flex flex-col md:flex-row md:items-center md:justify-between space-y-4 md:space-y-0 md:space-x-4">
              <div className="relative flex-1 max-w-md">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
                <input
                  type="text"
                  placeholder="Search courses..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              
              <div className="flex items-center space-x-4">
                <Filter className="text-gray-400 w-5 h-5" />
                <select
                  value={filterFree}
                  onChange={(e) => setFilterFree(e.target.value)}
                  className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value="all">All Courses</option>
                  <option value="free">Free Only</option>
                  <option value="paid">Paid Only</option>
                </select>
              </div>
            </div>
          </div>
        )}

        {/* My Courses Tab Content */}
        {activeTab === 'my-courses' && (
          <div className="text-center py-12">
            <Book className="mx-auto text-gray-400 w-16 h-16 mb-4" />
            <h3 className="text-xl font-semibold text-gray-600 mb-2">No enrolled courses yet</h3>
            <p className="text-gray-500 mb-6">Start learning by enrolling in a course</p>
            <button
              onClick={() => setActiveTab('browse')}
              className="bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors"
            >
              Browse Courses
            </button>
          </div>
        )}

        {/* Course Grid */}
        {(activeTab === 'browse' || activeTab === 'favorites') && (
          <>
            {loading ? (
              <div className="flex justify-center items-center py-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
              </div>
            ) : filteredCourses().length > 0 ? (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                {filteredCourses().map((course) => (
                  <CourseCard key={course.id} course={course} />
                ))}
              </div>
            ) : (
              <div className="text-center py-12">
                <Search className="mx-auto text-gray-400 w-16 h-16 mb-4" />
                <h3 className="text-xl font-semibold text-gray-600 mb-2">
                  {activeTab === 'favorites' ? 'No favorites yet' : 'No courses found'}
                </h3>
                <p className="text-gray-500">
                  {activeTab === 'favorites' 
                    ? 'Start adding courses to your favorites list' 
                    : 'Try adjusting your search or filter criteria'
                  }
                </p>
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
};

export default StudentDashborad;