import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Book, BookOpen, Clock, Users, Star, Search, Grid, List, Filter, ChevronDown, Trash2, ShoppingCart } from 'lucide-react';
import StudentHeader from '../Header/StudentHeader';
import './Favorites.css';

const Favorites = () => {
  const [favorites, setFavorites] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [viewMode, setViewMode] = useState('grid');
  const [sortBy, setSortBy] = useState('newest');
  const [showFilters, setShowFilters] = useState(false);
  const [enrolledCourses, setEnrolledCourses] = useState([]);

  const navigate = useNavigate();
  const userId = localStorage.getItem("userId");
  const authToken = localStorage.getItem("authToken");

  useEffect(() => {
    if (!userId || !authToken) {
      navigate('/login', { 
        state: { 
          from: '/favorites',
          message: 'Please login to view your favorites' 
        } 
      });
      return;
    }
    
    fetchFavorites();
    fetchEnrolledCourses();
  }, [userId, authToken, navigate]);

  const fetchFavorites = async () => {
    try {
      setLoading(true);
      const response = await fetch(`http://localhost:8080/api/student/favorites`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      
      if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
      const data = await response.json();
      setFavorites(data);
    } catch (error) {
      console.error('Failed to fetch favorites:', error);
      setFavorites([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchEnrolledCourses = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/student/enrolled-courses', {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
      const data = await response.json();
      setEnrolledCourses(data.map(c => c.id));
    } catch (error) {
      console.error('Failed to fetch enrolled courses:', error);
      setEnrolledCourses([]);
    }
  };

  const removeFavorite = async (courseId, event) => {
    event.stopPropagation();
    
    // Optimistic update
    const originalFavorites = [...favorites];
    setFavorites(prev => prev.filter(course => course.id !== courseId));

    try {
      const response = await fetch(`http://localhost:8080/api/student/favorites/${courseId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });

      if (!response.ok) {
        // Revert optimistic update on error
        setFavorites(originalFavorites);
        throw new Error(`HTTP error! status: ${response.status}`);
      }
    } catch (error) {
      console.error('Error removing favorite:', error);
    }
  };

  const getFilteredAndSortedCourses = () => {
    let filtered = favorites.filter(course => {
      const matchesSearch =
        course.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(searchTerm.toLowerCase());
      return matchesSearch;
    });

    // Sort courses
    filtered.sort((a, b) => {
      switch (sortBy) {
        case 'price-low':
          return (a.isFree ? 0 : a.price) - (b.isFree ? 0 : b.price);
        case 'price-high':
          return (b.isFree ? 0 : b.price) - (a.isFree ? 0 : a.price);
        case 'title':
          return a.title.localeCompare(b.title);
        case 'newest':
        default:
          return new Date(b.createdAt || 0) - new Date(a.createdAt || 0);
      }
    });

    return filtered;
  };

  const handleCourseAction = (course) => {
    const isEnrolled = enrolledCourses.includes(course.id);

    if (isEnrolled) {
      navigate(`/course/${course.id}/learn`);
    } else if (course.isFree) {
      navigate(`/course/${course.id}`);
    } else {
      navigate(`/course/${course.id}/enroll`);
    }
  };

  const getButtonText = (course) => {
    const isEnrolled = enrolledCourses.includes(course.id);
    if (isEnrolled) return 'Continue Learning';
    return course.isFree ? 'Start Learning Free' : 'Enroll Now';
  };

  const renderCourseCard = (course) => {
    const isEnrolled = enrolledCourses.includes(course.id);
    const finalPrice = course.price;
    const discountValid = course.discount && course.discount > 0;
    const discountPercentage = discountValid
      ? Math.round(((course.mrp - course.price) / course.mrp) * 100)
      : 0;

    return (
      <div
        key={course.id}
        className={`favorite-card ${viewMode === 'list' ? 'favorite-card--list' : ''}`}
        onClick={() => navigate(`/course/${course.id}`)}
        style={{ cursor: 'pointer' }}
      >
        <div className="favorite-card__image-container">
          <img
            src={`http://localhost:8080/images/${course.thumbnail}`}
            alt={`${course.title} Thumbnail`}
            className="favorite-card__image"
            loading="lazy"
          />

          <div className="favorite-card__overlay">
            {isEnrolled && (
              <span className="enrolled-badge">
                Enrolled
              </span>
            )}

            <button
              onClick={(e) => removeFavorite(course.id, e)}
              className="remove-favorite-button"
              aria-label="Remove from favorites"
              title="Remove from favorites"
            >
              <Trash2 className="remove-favorite-button__icon" />
            </button>

            {discountValid && (
              <span className="discount-badge">
                {discountPercentage}% OFF
              </span>
            )}
          </div>
        </div>

        <div className="favorite-card__content">
          <div className="favorite-card__header">
            <h3 className="favorite-card__title">{course.title}</h3>
            <p className="favorite-card__description">{course.description}</p>
          </div>

          <div className="favorite-card__meta">
            <div className="course-meta">
              <BookOpen className="course-meta__icon" />
              <span>{course.contentCount || 0} Modules</span>
            </div>
            <div className="course-meta">
              <Clock className="course-meta__icon" />
              <span>{course.formattedTotalLength || 'N/A'}</span>
            </div>
            <div className="course-meta">
              <Users className="course-meta__icon" />
              <span>2.5k students</span>
            </div>
            <div className="course-meta">
              <Star className="course-meta__icon course-meta__icon--star" />
              <span>4.8</span>
            </div>
          </div>

          <div className="favorite-card__pricing">
            {course.isFree ? (
              <div className="price-free">
                <span className="price-free__text">FREE</span>
                <span className="price-free__badge">Limited Time</span>
              </div>
            ) : (
              <div className="price-paid">
                <span className="price-paid__current">₹{finalPrice.toLocaleString()}</span>
                {discountValid && (
                  <div className="price-paid__discount">
                    <span className="price-paid__original">₹{course.mrp.toLocaleString()}</span>
                    <span className="price-paid__savings">Save ₹{course.discount.toLocaleString()}</span>
                  </div>
                )}
              </div>
            )}
          </div>

          <button 
            className={`favorite-card__button ${isEnrolled ? 'favorite-card__button--enrolled' : ''}`}
            onClick={(e) => {
              e.stopPropagation();
              handleCourseAction(course);
            }}
          >
            {getButtonText(course)}
          </button>
        </div>
      </div>
    );
  };

  const filteredCourses = getFilteredAndSortedCourses();

  return (
    <div className="favorites">
      <StudentHeader />

      <div className="favorites__header">
        <div className="container">
          <div className="favorites__header-content">
            <div className="favorites__title-section">
              <h1 className="favorites__title">
                <Heart className="favorites__title-icon" fill="currentColor" />
                My Favorite Courses
              </h1>
              <p className="favorites__subtitle">
                {favorites.length} course{favorites.length !== 1 ? 's' : ''} in your favorites
              </p>
            </div>

            <div className="favorites__controls">
              <div className="search-container">
                <Search className="search-container__icon" />
                <input
                  type="text"
                  placeholder="Search favorites..."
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
                Sort
                <ChevronDown className={`filter-toggle__chevron ${showFilters ? 'filter-toggle__chevron--open' : ''}`} />
              </button>

              <div className="view-toggle">
                <button
                  onClick={() => setViewMode('grid')}
                  className={`view-toggle__button ${viewMode === 'grid' ? 'view-toggle__button--active' : ''}`}
                  aria-label="Grid view"
                >
                  <Grid className="view-toggle__icon" />
                </button>
                <button
                  onClick={() => setViewMode('list')}
                  className={`view-toggle__button ${viewMode === 'list' ? 'view-toggle__button--active' : ''}`}
                  aria-label="List view"
                >
                  <List className="view-toggle__icon" />
                </button>
              </div>
            </div>
          </div>

          <div className={`filters-panel ${showFilters ? 'filters-panel--open' : ''}`}>
            <div className="filters-grid">
              <select
                value={sortBy}
                onChange={e => setSortBy(e.target.value)}
                className="filter-select"
              >
                <option value="newest">Recently Added</option>
                <option value="title">Title A-Z</option>
                <option value="price-low">Price: Low to High</option>
                <option value="price-high">Price: High to Low</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <div className="favorites__content">
        <div className="container">
          <div className={`favorites-grid ${viewMode === 'list' ? 'favorites-grid--list' : ''}`}>
            {loading ? (
              <div className="loading-state">
                <div className="loading-spinner"></div>
                <p>Loading your favorites...</p>
              </div>
            ) : filteredCourses.length > 0 ? (
              filteredCourses.map(renderCourseCard)
            ) : favorites.length === 0 ? (
              <div className="empty-state">
                <Heart className="empty-state__icon" />
                <h3 className="empty-state__title">No favorites yet</h3>
                <p className="empty-state__description">
                  Browse courses and click the heart icon to add them to your favorites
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
                <h3 className="empty-state__title">No courses match your search</h3>
                <p className="empty-state__description">
                  Try adjusting your search terms
                </p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Favorites;