import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  BookOpen, Clock, Users, Star, Search, Filter, ChevronDown, 
  Play, CheckCircle, Trophy, Calendar, BarChart3, Award,
  GraduationCap, Target, TrendingUp, Book
} from 'lucide-react';
import StudentHeader from '../Header/StudentHeader';
import './MyCourses.css';

const MyCourses = () => {
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('all');
  const [sortBy, setSortBy] = useState('recent');
  const [showFilters, setShowFilters] = useState(false);
  const [stats, setStats] = useState({
    total: 0,
    completed: 0,
    inProgress: 0,
    totalHours: 0
  });

  const navigate = useNavigate();
  const userId = localStorage.getItem("userId");
  const authToken = localStorage.getItem("authToken");

  useEffect(() => {
    if (!userId || !authToken) {
      navigate('/login', { 
        state: { 
          from: '/my-courses',
          message: 'Please login to view your courses' 
        } 
      });
      return;
    }
    
    fetchEnrollments();
  }, [userId, authToken, navigate]);

  useEffect(() => {
    calculateStats();
  }, [enrollments]);

  const fetchEnrollments = async () => {
    try {
      setLoading(true);
      const response = await fetch('http://localhost:8080/api/student/enrollments', {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      
      if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
      const data = await response.json();
      
      // Assuming the API returns enrollment data with course details
      setEnrollments(data);
    } catch (error) {
      console.error('Failed to fetch enrollments:', error);
      setEnrollments([]);
    } finally {
      setLoading(false);
    }
  };

  const calculateStats = () => {
    const total = enrollments.length;
    const completed = enrollments.filter(e => e.completionPercentage === 100).length;
    const inProgress = enrollments.filter(e => e.completionPercentage > 0 && e.completionPercentage < 100).length;
    
    // Calculate total hours (this would come from your API in real implementation)
    const totalHours = enrollments.reduce((acc, enrollment) => {
      return acc + (enrollment.totalHours || 0);
    }, 0);

    setStats({ total, completed, inProgress, totalHours });
  };

  const getFilteredAndSortedEnrollments = () => {
    let filtered = enrollments.filter(enrollment => {
      const course = enrollment.course || enrollment; // Handle different API response structures
      
      const matchesSearch =
        course.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(searchTerm.toLowerCase());

      const matchesStatus = 
        statusFilter === 'all' ||
        (statusFilter === 'completed' && enrollment.completionPercentage === 100) ||
        (statusFilter === 'in-progress' && enrollment.completionPercentage > 0 && enrollment.completionPercentage < 100) ||
        (statusFilter === 'not-started' && enrollment.completionPercentage === 0);

      return matchesSearch && matchesStatus;
    });

    // Sort enrollments
    filtered.sort((a, b) => {
      switch (sortBy) {
        case 'progress':
          return b.completionPercentage - a.completionPercentage;
        case 'title':
          const titleA = a.course?.title || a.title;
          const titleB = b.course?.title || b.title;
          return titleA.localeCompare(titleB);
        case 'recent':
        default:
          return new Date(b.enrollmentDate || b.enrolledAt || 0) - new Date(a.enrollmentDate || a.enrolledAt || 0);
      }
    });

    return filtered;
  };

  const handleCourseAction = (enrollment) => {
    const courseId = enrollment.courseId || enrollment.course?.id || enrollment.id;
    
    if (enrollment.completionPercentage === 100) {
      navigate(`/course/${courseId}/certificate`);
    } else {
      navigate(`/course/${courseId}/learn`);
    }
  };

  const getStatusBadge = (completionPercentage) => {
    if (completionPercentage === 100) {
      return <span className="status-badge status-badge--completed">Completed</span>;
    } else if (completionPercentage > 0) {
      return <span className="status-badge status-badge--in-progress">In Progress</span>;
    } else {
      return <span className="status-badge status-badge--not-started">Not Started</span>;
    }
  };

  const getButtonText = (enrollment) => {
    if (enrollment.completionPercentage === 100) return 'View Certificate';
    if (enrollment.completionPercentage > 0) return 'Continue Learning';
    return 'Start Course';
  };

  const getButtonIcon = (enrollment) => {
    if (enrollment.completionPercentage === 100) return <Award className="button-icon" />;
    if (enrollment.completionPercentage > 0) return <Play className="button-icon" />;
    return <BookOpen className="button-icon" />;
  };

  const renderEnrollmentCard = (enrollment) => {
    const course = enrollment.course || enrollment; // Handle different API response structures
    const completionPercentage = enrollment.completionPercentage || 0;
    const enrollmentDate = enrollment.enrollmentDate || enrollment.enrolledAt;

    return (
      <div
        key={enrollment.id || enrollment.enrollmentId}
        className="enrollment-card"
        onClick={() => navigate(`/course/${enrollment.courseId || course.id}`)}
        style={{ cursor: 'pointer' }}
      >
        <div className="enrollment-card__image-container">
          <img
            src={`http://localhost:8080/images/${course.thumbnail}`}
            alt={`${course.title} Thumbnail`}
            className="enrollment-card__image"
            loading="lazy"
          />

          <div className="enrollment-card__overlay">
            {getStatusBadge(completionPercentage)}
            
            <div className="progress-circle">
              <svg className="progress-circle__svg" width="60" height="60">
                <circle
                  className="progress-circle__bg"
                  cx="30"
                  cy="30"
                  r="25"
                  fill="none"
                  stroke="rgba(255,255,255,0.3)"
                  strokeWidth="4"
                />
                <circle
                  className="progress-circle__progress"
                  cx="30"
                  cy="30"
                  r="25"
                  fill="none"
                  stroke="white"
                  strokeWidth="4"
                  strokeLinecap="round"
                  strokeDasharray={`${2 * Math.PI * 25}`}
                  strokeDashoffset={`${2 * Math.PI * 25 * (1 - completionPercentage / 100)}`}
                />
              </svg>
              <span className="progress-circle__text">{completionPercentage}%</span>
            </div>
          </div>
        </div>

        <div className="enrollment-card__content">
          <div className="enrollment-card__header">
            <h3 className="enrollment-card__title">{course.title}</h3>
            <p className="enrollment-card__description">{course.description}</p>
          </div>

          <div className="enrollment-card__progress-bar">
            <div 
              className="progress-bar__fill"
              style={{ width: `${completionPercentage}%` }}
            ></div>
          </div>

          <div className="enrollment-card__meta">
            <div className="course-meta">
              <BookOpen className="course-meta__icon" />
              <span>{course.contentCount || 0} Modules</span>
            </div>
            <div className="course-meta">
              <Clock className="course-meta__icon" />
              <span>{course.formattedTotalLength || 'N/A'}</span>
            </div>
            <div className="course-meta">
              <Calendar className="course-meta__icon" />
              <span>Enrolled {new Date(enrollmentDate).toLocaleDateString()}</span>
            </div>
          </div>

          <div className="enrollment-card__stats">
            {enrollment.lastAccessedAt && (
              <div className="stat">
                <span className="stat__label">Last accessed:</span>
                <span className="stat__value">
                  {new Date(enrollment.lastAccessedAt).toLocaleDateString()}
                </span>
              </div>
            )}
            {enrollment.timeSpent && (
              <div className="stat">
                <span className="stat__label">Time spent:</span>
                <span className="stat__value">{enrollment.timeSpent}h</span>
              </div>
            )}
          </div>

          <button 
            className={`enrollment-card__button ${completionPercentage === 100 ? 'enrollment-card__button--completed' : ''}`}
            onClick={(e) => {
              e.stopPropagation();
              handleCourseAction(enrollment);
            }}
          >
            {getButtonIcon(enrollment)}
            {getButtonText(enrollment)}
          </button>
        </div>
      </div>
    );
  };

  const renderStatsCards = () => (
    <div className="stats-grid">
      <div className="stat-card">
        <div className="stat-card__icon">
          <BookOpen />
        </div>
        <div className="stat-card__content">
          <div className="stat-card__number">{stats.total}</div>
          <div className="stat-card__label">Total Courses</div>
        </div>
      </div>

      <div className="stat-card">
        <div className="stat-card__icon stat-card__icon--completed">
          <CheckCircle />
        </div>
        <div className="stat-card__content">
          <div className="stat-card__number">{stats.completed}</div>
          <div className="stat-card__label">Completed</div>
        </div>
      </div>

      <div className="stat-card">
        <div className="stat-card__icon stat-card__icon--progress">
          <TrendingUp />
        </div>
        <div className="stat-card__content">
          <div className="stat-card__number">{stats.inProgress}</div>
          <div className="stat-card__label">In Progress</div>
        </div>
      </div>

      <div className="stat-card">
        <div className="stat-card__icon stat-card__icon--time">
          <Clock />
        </div>
        <div className="stat-card__content">
          <div className="stat-card__number">{stats.totalHours}h</div>
          <div className="stat-card__label">Learning Time</div>
        </div>
      </div>
    </div>
  );

  const filteredEnrollments = getFilteredAndSortedEnrollments();

  return (
    <div className="my-courses">
      <StudentHeader />

      <div className="my-courses__header">
        <div className="container">
          <div className="my-courses__header-content">
            <div className="my-courses__title-section">
              <h1 className="my-courses__title">
                <GraduationCap className="my-courses__title-icon" />
                My Learning Journey
              </h1>
              <p className="my-courses__subtitle">
                Track your progress and continue learning
              </p>
            </div>

            <div className="my-courses__controls">
              <div className="search-container">
                <Search className="search-container__icon" />
                <input
                  type="text"
                  placeholder="Search your courses..."
                  value={searchTerm}
                  onChange={e => setSearchTerm(e.target.value)}
                  className="search-input"
                />
              </div>

              <button 
                className="filter-toggle"
                onClick={() => setShowFilters(!showFilters)}
              >
                <Filter className="filter-toggle__icon" />
                Filter & Sort
                <ChevronDown className={`filter-toggle__chevron ${showFilters ? 'filter-toggle__chevron--open' : ''}`} />
              </button>
            </div>
          </div>

          {renderStatsCards()}

          <div className={`filters-panel ${showFilters ? 'filters-panel--open' : ''}`}>
            <div className="filters-grid">
              <select
                value={statusFilter}
                onChange={e => setStatusFilter(e.target.value)}
                className="filter-select"
              >
                <option value="all">All Courses</option>
                <option value="in-progress">In Progress</option>
                <option value="completed">Completed</option>
                <option value="not-started">Not Started</option>
              </select>

              <select
                value={sortBy}
                onChange={e => setSortBy(e.target.value)}
                className="filter-select"
              >
                <option value="recent">Recently Enrolled</option>
                <option value="progress">By Progress</option>
                <option value="title">Title A-Z</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <div className="my-courses__content">
        <div className="container">
          <div className="enrollments-grid">
            {loading ? (
              <div className="loading-state">
                <div className="loading-spinner"></div>
                <p>Loading your courses...</p>
              </div>
            ) : filteredEnrollments.length > 0 ? (
              filteredEnrollments.map(renderEnrollmentCard)
            ) : enrollments.length === 0 ? (
              <div className="empty-state">
                <Book className="empty-state__icon" />
                <h3 className="empty-state__title">No courses yet</h3>
                <p className="empty-state__description">
                  Start your learning journey by enrolling in courses
                </p>
                <button 
                  className="empty-state__button"
                  onClick={() => navigate('/browse-courses')}
                >
                  Browse Courses
                </button>
              </div>
            ) : (
              <div className="empty-state">
                <Search className="empty-state__icon" />
                <h3 className="empty-state__title">No courses match your filters</h3>
                <p className="empty-state__description">
                  Try adjusting your search or filter criteria
                </p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default MyCourses;