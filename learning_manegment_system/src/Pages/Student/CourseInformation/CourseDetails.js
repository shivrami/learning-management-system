import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Clock, Users, Star, Book, Play, Heart, ArrowLeft } from 'lucide-react';
import StudentHeader from '../Header/StudentHeader';

const CourseDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [course, setCourse] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isEnrolled, setIsEnrolled] = useState(false);
  const [isFavorite, setIsFavorite] = useState(false);

  const userId = localStorage.getItem("userId");
  const authToken = localStorage.getItem("authToken");

  useEffect(() => {
    fetchCourseDetails();
    if (userId && authToken) {
      checkEnrollmentStatus();
      checkFavoriteStatus();
    }
  }, [id]);

  const fetchCourseDetails = async () => {
    try {
      const response = await fetch(`http://localhost:8080/api/courses/${id}`);
      if (!response.ok) throw new Error('Failed to fetch course');
      const data = await response.json();
      setCourse(data);
    } catch (error) {
      console.error('Error fetching course:', error);
    } finally {
      setLoading(false);
    }
  };

  const checkEnrollmentStatus = async () => {
    try {
      const response = await fetch(`http://localhost:8080/api/student/enrollment-status/${id}`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      if (response.ok) {
        const data = await response.json();
        setIsEnrolled(data.isEnrolled);
      }
    } catch (error) {
      console.error('Error checking enrollment status:', error);
    }
  };

  const checkFavoriteStatus = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/student/favorites', {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      if (response.ok) {
        const favorites = await response.json();
        setIsFavorite(favorites.some(fav => fav.id === parseInt(id)));
      }
    } catch (error) {
      console.error('Error checking favorite status:', error);
    }
  };

  const handleEnrollment = async () => {
    if (!userId || !authToken) {
      navigate('/login', { 
        state: { 
          from: `/course/${id}`,
          message: 'Please login to enroll in the course' 
        } 
      });
      return;
    }

    if (course.isFree) {
      try {
        const response = await fetch(`http://localhost:8080/api/student/enroll/${id}`, {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${authToken}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          setIsEnrolled(true);
          navigate(`/course/${id}/learn`);
        } else {
          throw new Error('Enrollment failed');
        }
      } catch (error) {
        console.error('Error enrolling in course:', error);
      }
    } else {
      navigate(`/course/${id}/enroll`);
    }
  };

  const toggleFavorite = async () => {
    if (!userId || !authToken) return;

    try {
      const url = `http://localhost:8080/api/student/favorites/${id}`;
      const method = isFavorite ? 'DELETE' : 'POST';

      const response = await fetch(url, {
        method,
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: method === 'POST' ? JSON.stringify({}) : undefined
      });

      if (response.ok) {
        setIsFavorite(!isFavorite);
      }
    } catch (error) {
      console.error('Error toggling favorite:', error);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
        <StudentHeader />
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="text-center">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
            <p className="text-gray-600">Loading course details...</p>
          </div>
        </div>
      </div>
    );
  }

  if (!course) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
        <StudentHeader />
        <div className="flex items-center justify-center min-h-[60vh]">
          <div className="text-center">
            <Book className="w-16 h-16 text-gray-300 mx-auto mb-4" />
            <h3 className="text-xl font-semibold text-gray-500 mb-2">Course not found</h3>
            <button 
              onClick={() => navigate('/student/browsecourses')}
              className="text-blue-600 hover:text-blue-700 font-medium"
            >
              Back to Browse Courses
            </button>
          </div>
        </div>
      </div>
    );
  }

  const discountValid = course.discount && course.discount > 0;
  const discountPercentage = discountValid
    ? Math.round(((course.mrp - course.price) / course.mrp) * 100)
    : 0;

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
      <StudentHeader />
      
      <div className="max-w-6xl mx-auto px-6 py-8">
        <button
          onClick={() => navigate('/student/browsecourses')}
          className="flex items-center gap-2 text-gray-600 hover:text-gray-800 mb-6 transition-colors"
        >
          <ArrowLeft className="w-5 h-5" />
          Back to Courses
        </button>

        <div className="bg-white rounded-2xl shadow-xl overflow-hidden">
          <div className="md:flex">
            <div className="md:w-1/2">
              <div className="relative h-64 md:h-full">
                <img
                  src={`http://localhost:8080/images/${course.thumbnail}`}
                  alt={course.title}
                  className="w-full h-full object-cover"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/50 to-transparent" />
                <button
                  onClick={toggleFavorite}
                  className={`absolute top-4 right-4 p-2 rounded-full backdrop-blur-sm ${
                    isFavorite ? 'bg-red-500 text-white' : 'bg-white/80 text-gray-600'
                  } hover:scale-110 transition-all duration-300`}
                >
                  <Heart className={`w-5 h-5 ${isFavorite ? 'fill-current' : ''}`} />
                </button>
                {discountValid && (
                  <span className="absolute bottom-4 left-4 bg-red-500 text-white px-3 py-1 rounded-full text-sm font-bold">
                    {discountPercentage}% OFF
                  </span>
                )}
              </div>
            </div>

            <div className="md:w-1/2 p-8">
              <div className="mb-6">
                <span className={`inline-block px-3 py-1 rounded-full text-xs font-semibold mb-3 ${
                  course.status === 'PUBLISHED' 
                    ? 'bg-green-100 text-green-800' 
                    : 'bg-yellow-100 text-yellow-800'
                }`}>
                  {course.status}
                </span>
                <h1 className="text-3xl font-bold text-gray-800 mb-4">{course.title}</h1>
                <p className="text-gray-600 text-lg leading-relaxed">{course.description}</p>
              </div>

              <div className="flex items-center gap-6 mb-6 text-sm text-gray-500">
                <div className="flex items-center gap-2">
                  <Clock className="w-4 h-4" />
                  <span>12h 30m</span>
                </div>
                <div className="flex items-center gap-2">
                  <Users className="w-4 h-4" />
                  <span>2.5k students</span>
                </div>
                <div className="flex items-center gap-2">
                  <Star className="w-4 h-4 fill-current text-yellow-400" />
                  <span>4.8 (1.2k reviews)</span>
                </div>
              </div>

              <div className="mb-8">
                {course.isFree ? (
                  <div className="flex items-center gap-3">
                    <span className="text-3xl font-bold text-green-600">FREE</span>
                    <span className="bg-green-100 text-green-600 px-3 py-1 rounded-full text-sm font-medium">
                      Limited Time
                    </span>
                  </div>
                ) : (
                  <div className="flex items-center gap-4">
                    <span className="text-3xl font-bold text-blue-600">
                      ₹{course.price.toLocaleString()}
                    </span>
                    {discountValid && (
                      <div className="flex flex-col">
                        <span className="text-lg text-gray-400 line-through">
                          ₹{course.mrp.toLocaleString()}
                        </span>
                        <span className="text-sm text-red-600 font-medium">
                          Save ₹{course.discount.toLocaleString()}
                        </span>
                      </div>
                    )}
                  </div>
                )}
              </div>

              <div className="space-y-3">
                {isEnrolled ? (
                  <button
                    onClick={() => navigate(`/course/${id}/learn`)}
                    className="w-full bg-green-600 hover:bg-green-700 text-white py-4 px-6 rounded-xl font-semibold text-lg transition-all duration-300 flex items-center justify-center gap-2"
                  >
                    <Play className="w-5 h-5" />
                    Continue Learning
                  </button>
                ) : (
                  <button
                    onClick={handleEnrollment}
                    className="w-full bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700 text-white py-4 px-6 rounded-xl font-semibold text-lg transition-all duration-300"
                  >
                    {course.isFree ? 'Start Learning Free' : 'Enroll Now'}
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default CourseDetails;