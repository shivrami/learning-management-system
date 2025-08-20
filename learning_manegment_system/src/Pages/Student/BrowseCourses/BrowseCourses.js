import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Book, BookOpen, Clock, Users, Star, Search, Grid, List, Filter, ChevronDown, ChevronLeft, ChevronRight } from 'lucide-react';
import StudentHeader from '../Header/StudentHeader';
import './BrowseCourses.css';

const BrowseCourses = () => {
  const [courses, setCourses] = useState([]);
  const [favoriteIds, setFavoriteIds] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [viewMode, setViewMode] = useState('grid');
  const [selectedStatus, setSelectedStatus] = useState('all');
  const [sortBy, setSortBy] = useState('newest');
  const [priceFilter, setPriceFilter] = useState('all');
  const [showFilters, setShowFilters] = useState(false);

  // Enhanced pagination state
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(12);
  const [totalCourses, setTotalCourses] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [paginatedCourses, setPaginatedCourses] = useState([]);

  const [enrolledCourses, setEnrolledCourses] = useState([]);

  const navigate = useNavigate();
  const userId = localStorage.getItem("userId");
  const authToken = localStorage.getItem("authToken");

  useEffect(() => {
    fetchAllCourses();
    fetchFavorites();
    fetchEnrolledCourses();
  }, []);

  // Update pagination when filters change
  useEffect(() => {
    setPage(0); // Reset to first page when filters change
    updatePagination();
  }, [searchTerm, selectedStatus, sortBy, priceFilter, courses]);

  // Update pagination when page or size changes
  useEffect(() => {
    updatePagination();
  }, [page, size]);

  const fetchAllCourses = async () => {
    try {
      setLoading(true);
      const response = await fetch('http://localhost:8080/api/courses');
      if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
      const data = await response.json();
      setCourses(data);
      setTotalCourses(data.length);
    } catch (error) {
      console.error('Failed to fetch courses:', error);
      setCourses([]);
      setTotalCourses(0);
    } finally {
      setLoading(false);
    }
  };

  const fetchFavorites = async () => {
    if (!userId || !authToken) return;
    try {
      const response = await fetch(`http://localhost:8080/api/student/favorites`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
      const data = await response.json();
      setFavoriteIds(data.map(c => c.id));
    } catch (error) {
      console.error('Failed to fetch favorites:', error);
      setFavoriteIds([]);
    }
  };

  const fetchEnrolledCourses = async () => {
    if (!userId || !authToken) return;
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

  const toggleFavorite = async (courseId, event) => {
    // Prevent card click when clicking favorite button
    event.stopPropagation();
    
    if (!userId || !authToken) {
      navigate('/login', { 
        state: { 
          from: '/browse-courses',
          message: 'Please login to add favorites' 
        } 
      });
      return;
    }

    const isFav = favoriteIds.includes(courseId);
    
    // Optimistic update
    setFavoriteIds(prev => 
      isFav ? prev.filter(id => id !== courseId) : [...prev, courseId]
    );

    try {

      const url = await fetch(`http://localhost:8080/api/student/favorites/${courseId}`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });

      
      
     
      const method = isFav ? 'DELETE' : 'POST';

      const response = await fetch(url, {
        method,
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: method === 'POST' ? JSON.stringify({}) : undefined
      });

      if (!response.ok) {
        // Revert optimistic update on error
        setFavoriteIds(prev => 
          isFav ? [...prev, courseId] : prev.filter(id => id !== courseId)
        );
        throw new Error(`HTTP error! status: ${response.status}`);
      }
    } catch (error) {
      console.error('Error toggling favorite:', error);
    }
  };

  const getFilteredAndSortedCourses = () => {
    let filtered = courses.filter(course => {
      const matchesSearch =
        course.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(searchTerm.toLowerCase());

      const matchesStatus =
        selectedStatus === 'all' || course.status.toLowerCase() === selectedStatus.toLowerCase();

      const matchesPrice = 
        priceFilter === 'all' || 
        (priceFilter === 'free' && course.isFree) ||
        (priceFilter === 'paid' && !course.isFree);

      return matchesSearch && matchesStatus && matchesPrice;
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

  const updatePagination = () => {
    const filtered = getFilteredAndSortedCourses();
    const totalFiltered = filtered.length;
    const calculatedTotalPages = Math.ceil(totalFiltered / size);
    
    setTotalPages(calculatedTotalPages);
    
    // Ensure current page is not greater than total pages
    const currentPage = Math.min(page, Math.max(0, calculatedTotalPages - 1));
    if (currentPage !== page) {
      setPage(currentPage);
    }
    
    const startIndex = currentPage * size;
    const endIndex = startIndex + size;
    const paginatedData = filtered.slice(startIndex, endIndex);
    
    setPaginatedCourses(paginatedData);
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      setPage(newPage);
    }
  };

  const handleSizeChange = (newSize) => {
    setSize(newSize);
    setPage(0); // Reset to first page when changing page size
  };

  const handleCourseAction = (course) => {
    if (!userId || !authToken) {
      navigate('/login', { 
        state: { 
          from: `/course/${course.id}`,
          message: 'Please login to access the course' 
        } 
      });
      return;
    }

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
    if (!userId || !authToken) return course.isFree ? 'Start Learning Free' : 'Enroll Now';
    
    const isEnrolled = enrolledCourses.includes(course.id);
    if (isEnrolled) return 'Continue Learning';
    
    return course.isFree ? 'Start Learning Free' : 'Enroll Now';
  };

  const renderCourseCard = (course) => {
    const isFavorite = favoriteIds.includes(course.id);
    const isEnrolled = enrolledCourses.includes(course.id);
    const finalPrice = course.price;
    const discountValid = course.discount && course.discount > 0;
    const discountPercentage = discountValid
      ? Math.round(((course.mrp - course.price) / course.mrp) * 100)
      : 0;

    return (
      <div
        key={course.id}
        className={`course-card ${viewMode === 'list' ? 'course-card--list' : ''}`}
        onClick={() => navigate(`/course/${course.id}`)}
        style={{ cursor: 'pointer' }}
      >
        <div className="course-card__image-container">
          <img
            src={`http://localhost:8080/images/${course.thumbnail}`}
            alt={`${course.title} Thumbnail`}
            className="course-card__image"
            loading="lazy"
          />

          <div className="course-card__overlay">
            {isEnrolled && (
              <span className="enrolled-badge">
                Enrolled
              </span>
            )}

            <button
              onClick={(e) => toggleFavorite(course.id, e)}
              className={`favorite-button ${isFavorite ? 'favorite-button--active' : ''}`}
              aria-label={isFavorite ? 'Remove from favorites' : 'Add to favorites'}
              type="button"
            >
              <Heart 
                className="favorite-button__icon" 
                fill={isFavorite ? 'currentColor' : 'none'}
              />
            </button>

            {discountValid && (
              <span className="discount-badge">
                {discountPercentage}% OFF
              </span>
            )}
          </div>
        </div>

        <div className="course-card__content">
          <div className="course-card__header">
            <h3 className="course-card__title">{course.title}</h3>
            <p className="course-card__description">{course.description}</p>
          </div>

          <div className="course-card__meta">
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

          <div className="course-card__pricing">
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
            className={`course-card__button ${isEnrolled ? 'course-card__button--enrolled' : ''}`}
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

  const renderPagination = () => {
    if (totalPages <= 1) return null;

    const pageNumbers = [];
    const maxVisiblePages = 5;
    let startPage = Math.max(0, page - Math.floor(maxVisiblePages / 2));
    let endPage = Math.min(totalPages - 1, startPage + maxVisiblePages - 1);

    if (endPage - startPage + 1 < maxVisiblePages) {
      startPage = Math.max(0, endPage - maxVisiblePages + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
      pageNumbers.push(i);
    }

    return (
      <div className="pagination">
        <div className="pagination__info">
          Showing {page * size + 1} - {Math.min((page + 1) * size, getFilteredAndSortedCourses().length)} of {getFilteredAndSortedCourses().length} courses
        </div>
        
        <div className="pagination__controls">
          <button
            onClick={() => handlePageChange(page - 1)}
            disabled={page === 0}
            className="pagination__button pagination__button--prev"
            aria-label="Previous page"
          >
            <ChevronLeft className="pagination__icon" />
            Previous
          </button>

          <div className="pagination__pages">
            {startPage > 0 && (
              <>
                <button
                  onClick={() => handlePageChange(0)}
                  className="pagination__page"
                >
                  1
                </button>
                {startPage > 1 && <span className="pagination__ellipsis">...</span>}
              </>
            )}

            {pageNumbers.map(pageNum => (
              <button
                key={pageNum}
                onClick={() => handlePageChange(pageNum)}
                className={`pagination__page ${page === pageNum ? 'pagination__page--active' : ''}`}
              >
                {pageNum + 1}
              </button>
            ))}

            {endPage < totalPages - 1 && (
              <>
                {endPage < totalPages - 2 && <span className="pagination__ellipsis">...</span>}
                <button
                  onClick={() => handlePageChange(totalPages - 1)}
                  className="pagination__page"
                >
                  {totalPages}
                </button>
              </>
            )}
          </div>

          <button
            onClick={() => handlePageChange(page + 1)}
            disabled={page >= totalPages - 1}
            className="pagination__button pagination__button--next"
            aria-label="Next page"
          >
            Next
            <ChevronRight className="pagination__icon" />
          </button>
        </div>

        <div className="pagination__size-selector">
          <label htmlFor="page-size">Items per page:</label>
          <select
            id="page-size"
            value={size}
            onChange={(e) => handleSizeChange(parseInt(e.target.value))}
            className="pagination__select"
          >
            <option value={6}>6</option>
            <option value={12}>12</option>
            <option value={24}>24</option>
            <option value={48}>48</option>
          </select>
        </div>
      </div>
    );
  };

  return (
    <div className="browse-courses">
      <StudentHeader />

      <div className="browse-courses__header">
        <div className="container">
          <div className="browse-courses__header-content">
            <div className="browse-courses__title-section">
              <h1 className="browse-courses__title">Browse Courses</h1>
              <p className="browse-courses__subtitle">Discover amazing courses and start your learning journey</p>
            </div>

            <div className="browse-courses__controls">
              <div className="search-container">
                <Search className="search-container__icon" />
                <input
                  type="text"
                  placeholder="Search courses..."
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
                Filters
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
                value={priceFilter}
                onChange={e => setPriceFilter(e.target.value)}
                className="filter-select"
              >
                <option value="all">All Prices</option>
                <option value="free">Free Only</option>
                <option value="paid">Paid Only</option>
              </select>

              <select
                value={sortBy}
                onChange={e => setSortBy(e.target.value)}
                className="filter-select"
              >
                <option value="newest">Newest First</option>
                <option value="title">Title A-Z</option>
                <option value="price-low">Price: Low to High</option>
                <option value="price-high">Price: High to Low</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <div className="browse-courses__content">
        <div className="container">
          <div className={`courses-grid ${viewMode === 'list' ? 'courses-grid--list' : ''}`}>
            {loading ? (
              <div className="loading-state">
                <div className="loading-spinner"></div>
                <p>Loading courses...</p>
              </div>
            ) : paginatedCourses.length > 0 ? (
              paginatedCourses.map(renderCourseCard)
            ) : (
              <div className="empty-state">
                <Book className="empty-state__icon" />
                <h3 className="empty-state__title">No courses found</h3>
                <p className="empty-state__description">Try adjusting your search or filter criteria</p>
              </div>
            )}
          </div>

          {renderPagination()}
        </div>
      </div>
    </div>
  );
};

export default BrowseCourses;