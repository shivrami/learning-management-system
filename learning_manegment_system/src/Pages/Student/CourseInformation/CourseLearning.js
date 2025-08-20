import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams } from 'react-router-dom';

import 'bootstrap/dist/css/bootstrap.min.css';
import {
  Play,
  Pause,
  SkipForward,
  SkipBack,
  CheckCircle,
  FileText,
  Video,
  Download,
  Clock,
  BookOpen,
  User,
  ChevronDown,
  ChevronRight,
  ExternalLink,
  Award,
  Target,
  PlayCircle,
  PauseCircle,
  Volume2,
  Maximize,
  Settings,
} from 'lucide-react';

const CourseLearning = ({ courseId: paramCourseId }) => {
  const params = useParams();
  const courseId = paramCourseId || params.courseId;

  // Note: In production, these should come from a secure context/store
  const studentId = localStorage.getItem('userId');
  const authToken = localStorage.getItem('authToken');

  // State
  const [courseData, setCourseData] = useState(null);
  const [currentContent, setCurrentContent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [contentLoading, setContentLoading] = useState(false);
  const [error, setError] = useState(null);
  const [expandedModules, setExpandedModules] = useState(new Set());
  const [videoProgress, setVideoProgress] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  const [completionLoading, setCompletionLoading] = useState(false);
  const [fileUrl, setFileUrl] = useState(null);
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);

  // Refs
  const videoRef = useRef(null);

  // Generic API helper
  const apiCall = useCallback(
    async (url, options = {}) => {
      try {
        const response = await fetch(url, {
          ...options,
          headers: {
            Authorization: `Bearer ${authToken}`,
            'Content-Type': 'application/json',
            ...(options.headers || {}),
          },
        });

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        return await response.json();
      } catch (err) {
        console.error('API call failed:', err);
        throw err;
      }
    },
    [authToken]
  );

  // Load a specific content item
  const loadContent = useCallback(
    async (contentId) => {
      try {
        setContentLoading(true);
        setIsPlaying(false);
        setVideoProgress(0);

        const contentData = await apiCall(
          `http://localhost:8080/api/student/learning/content/${studentId}/${courseId}/${contentId}`
        );
        setCurrentContent(contentData);

        // Fire & forget: update last activity
        apiCall(
          `http://localhost:8080/api/student/learning/activity/${studentId}/${contentId}`,
          { method: 'POST' }
        ).catch((err) => console.warn('Failed to update activity:', err));
      } catch (err) {
        setError('Failed to load content');
        console.error('Error loading content:', err);
      } finally {
        setContentLoading(false);
      }
    },
    [apiCall, courseId, studentId]
  );

  // Fetch course + modules
  const fetchCourseData = useCallback(async () => {
    try {
      setLoading(true);
      const data = await apiCall(
        `http://localhost:8080/api/student/learning/course/${studentId}/${courseId}`
      );
      setCourseData(data);

      // Expand all modules initially
      const moduleIds = new Set(data.modules?.map((m) => m.id) || []);
      setExpandedModules(moduleIds);

      // Auto-select first content if none selected
      if (!currentContent && data.modules?.length > 0) {
        const firstModule = data.modules[0];
        if (firstModule.contents?.length > 0) {
          const firstContent = firstModule.contents[0];
          await loadContent(firstContent.id);
        }
      }
    } catch (err) {
      setError('Failed to load course data');
      console.error('Error fetching course data:', err);
    } finally {
      setLoading(false);
    }
  }, [apiCall, courseId, currentContent, loadContent, studentId]);

  // Mark content as completed
  const markAsCompleted = useCallback(
    async (contentId) => {
      try {
        setCompletionLoading(true);
        await apiCall(
          `http://localhost:8080/api/student/learning/complete/${studentId}/${courseId}/${contentId}`,
          { method: 'POST' }
        );
        // Refresh to update progress
        await fetchCourseData();
      } catch (err) {
        console.error('Failed to mark as completed:', err);
      } finally {
        setCompletionLoading(false);
      }
    },
    [apiCall, courseId, fetchCourseData, studentId]
  );

  // Prev/Next navigation
  const navigateContent = useCallback(
    async (direction) => {
      if (!courseData?.modules || !currentContent) return;

      const allContents =
        courseData.modules.flatMap((module) =>
          module.contents?.map((content) => ({ ...content, moduleId: module.id })) || []
        ) || [];

      const currentIndex = allContents.findIndex((c) => c.id === currentContent.id);
      const nextIndex = direction === 'next' ? currentIndex + 1 : currentIndex - 1;

      if (nextIndex >= 0 && nextIndex < allContents.length) {
        const nextContent = allContents[nextIndex];
        await loadContent(nextContent.id);
      }
    },
    [courseData, currentContent, loadContent]
  );

  // Expand/collapse module
  const toggleModule = (moduleId) => {
    setExpandedModules((prev) => {
      const next = new Set(prev);
      if (next.has(moduleId)) next.delete(moduleId);
      else next.add(moduleId);
      return next;
    });
  };

  // Video controls with better error handling
  const handlePlayPause = async () => {
    if (!videoRef.current) return;
    
    try {
      if (isPlaying) {
        videoRef.current.pause();
        setIsPlaying(false);
      } else {
        // Check if video is still in document before playing
        if (document.contains(videoRef.current)) {
          await videoRef.current.play();
          setIsPlaying(true);
        }
      }
    } catch (error) {
      console.warn('Video play/pause error:', error);
      setIsPlaying(false);
    }
  };

  const handleVideoProgress = () => {
    if (!videoRef.current || !videoRef.current.duration || !document.contains(videoRef.current)) return;
    const progress = (videoRef.current.currentTime / videoRef.current.duration) * 100;
    setVideoProgress(progress);
  };

  // Authenticated fetch for module files -> returns blob URL
  const fetchFileWithAuth = useCallback(
    async (filePath) => {
      try {
        const response = await fetch(`http://localhost:8080/module/${filePath}`, {
          headers: { Authorization: `Bearer ${authToken}` },
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const blob = await response.blob();
        return URL.createObjectURL(blob);
      } catch (err) {
        console.error('File fetch failed:', err);
        return null;
      }
    },
    [authToken]
  );

  const formatDuration = (minutes) => {
    if (!minutes && minutes !== 0) return '0m';
    const hrs = Math.floor(minutes / 60);
    const mins = minutes % 60;
    return hrs > 0 ? `${hrs}h ${mins}m` : `${mins}m`;
  };

  const getContentIcon = (fileType, isCompleted) => {
    if (isCompleted) return <CheckCircle size={18} className="text-success" />;
    switch (fileType?.toLowerCase()) {
      case 'video':
        return <Video size={18} className="text-primary" />;
      default:
        return <FileText size={18} className="text-secondary" />;
    }
  };

  const getFileTypeFromPath = (filePath) => {
    if (!filePath) return null;
    const extension = filePath.split('.').pop()?.toLowerCase();
    const videoExtensions = ['mp4', 'webm', 'ogg', 'avi', 'mov', 'mkv'];
    const documentExtensions = ['pdf', 'doc', 'docx', 'txt'];
    const imageExtensions = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'svg', 'webp'];

    if (videoExtensions.includes(extension)) return 'video';
    if (documentExtensions.includes(extension)) return 'document';
    if (imageExtensions.includes(extension)) return 'image';
    return 'file';
  };

  // Initial load
  useEffect(() => {
    if (studentId && courseId && authToken) {
      fetchCourseData();
    } else {
      setError('Please login to access this course');
      setLoading(false);
    }
  }, [studentId, courseId, authToken, fetchCourseData]);

  // Fetch & manage blob URL for current content's file
  useEffect(() => {
    let revokedPrevious = false;
    let active = true;

    const run = async () => {
      // Clean previous blob URL first
      setFileUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return null;
      });

      if (currentContent?.filePath) {
        const url = await fetchFileWithAuth(currentContent.filePath);
        if (active) setFileUrl(url);
      } else {
        setFileUrl(null);
      }
    };

    run();

    return () => {
      active = false;
      setFileUrl((prev) => {
        if (prev && !revokedPrevious) {
          URL.revokeObjectURL(prev);
          revokedPrevious = true;
        }
        return null;
      });
    };
  }, [currentContent, fetchFileWithAuth]);

  // Ensure video element reloads when content changes
  useEffect(() => {
    if (videoRef.current) {
      videoRef.current.load();
    }
  }, [currentContent]);

  if (loading) {
    return (
      <div className="min-vh-100 bg-gradient-to-br from-primary/5 to-secondary/5 d-flex align-items-center justify-content-center">
        <div className="text-center p-5">
          <div className="spinner-border text-primary mb-4" style={{ width: '3rem', height: '3rem' }} role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <h4 className="text-primary mb-2">Loading Your Course</h4>
          <p className="text-muted">Please wait while we prepare your learning experience...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-vh-100 bg-light d-flex align-items-center justify-content-center">
        <div className="container">
          <div className="row justify-content-center">
            <div className="col-md-6">
              <div className="card border-0 shadow-lg">
                <div className="card-body text-center p-5">
                  <div className="text-danger mb-4">
                    <i className="bi bi-exclamation-triangle-fill" style={{ fontSize: '3rem' }}></i>
                  </div>
                  <h4 className="text-danger mb-3">Oops! Something went wrong</h4>
                  <p className="text-muted mb-4">{error}</p>
                  <button onClick={() => window.location.reload()} className="btn btn-primary px-4">
                    <i className="bi bi-arrow-clockwise me-2"></i>
                    Try Again
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const getNavigationInfo = () => {
    if (!courseData?.modules || !currentContent) {
      return { hasPrevious: false, hasNext: false };
    }
    const allContents =
      courseData.modules.flatMap((module) =>
        module.contents?.map((content) => ({ ...content, moduleId: module.id })) || []
      ) || [];

    const currentIndex = allContents.findIndex((c) => c.id === currentContent.id);

    return {
      hasPrevious: currentIndex > 0,
      hasNext: currentIndex < allContents.length - 1,
    };
  };

  const navigation = getNavigationInfo();

  return (
    <div className="min-vh-100" style={{ backgroundColor: '#f8f9fa' }}>
      <div className="container-fluid p-0">
        <div className="row g-0">
          {/* Enhanced Sidebar */}
          <div className={`col-12 col-lg-4 col-xl-3 ${sidebarCollapsed ? 'd-none d-lg-block' : ''}`}>
            <div className="bg-white border-end h-100 d-flex flex-column shadow-sm">
              {/* Course Header */}
              <div className="p-4 border-bottom bg-gradient" style={{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }}>
                <div className="text-white">
                  <h1 className="h5 fw-bold mb-2 text-white">{courseData?.title}</h1>
                  <div className="d-flex align-items-center gap-2 mb-3 opacity-90">
                    <User size={16} />
                    <span className="small">{courseData?.instructorName}</span>
                  </div>
                  
                  {/* Enhanced Progress Bar */}
                  <div className="mb-2">
                    <div className="d-flex justify-content-between small mb-1 opacity-90">
                      <span>Course Progress</span>
                      <span>{Math.round(courseData?.progressPercentage || 0)}%</span>
                    </div>
                    <div className="progress bg-white bg-opacity-25" style={{ height: '8px' }}>
                      <div
                        className="progress-bar bg-warning"
                        role="progressbar"
                        style={{ width: `${courseData?.progressPercentage || 0}%` }}
                        aria-valuenow={Math.round(courseData?.progressPercentage || 0)}
                        aria-valuemin="0"
                        aria-valuemax="100"
                      />
                    </div>
                  </div>
                  
                  {/* Course Stats */}
                  <div className="d-flex gap-3 small opacity-90">
                    <div className="d-flex align-items-center gap-1">
                      <Target size={14} />
                      <span>{courseData?.modules?.length || 0} Modules</span>
                    </div>
                    <div className="d-flex align-items-center gap-1">
                      <Clock size={14} />
                      <span>{formatDuration(courseData?.totalDuration || 0)}</span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Modules List */}
              <div className="flex-grow-1 overflow-auto p-3">
                {courseData?.modules?.map((module, moduleIndex) => (
                  <div key={module.id} className="mb-3">
                    <button
                      onClick={() => toggleModule(module.id)}
                      className="w-100 btn btn-light border-0 d-flex align-items-center justify-content-between text-start p-3 rounded-3 shadow-sm hover-shadow-lg transition-all"
                      style={{ transition: 'all 0.2s ease' }}
                    >
                      <div className="d-flex align-items-center gap-3">
                        <div className="text-primary">
                          {expandedModules.has(module.id) ? (
                            <ChevronDown size={18} />
                          ) : (
                            <ChevronRight size={18} />
                          )}
                        </div>
                        <div className="flex-grow-1">
                          <div className="fw-semibold text-dark">
                            Module {moduleIndex + 1}: {module.title}
                          </div>
                          <div className="small text-muted mt-1">
                            {module.contentCount} lessons • {formatDuration(module.totalLength)}
                          </div>
                        </div>
                      </div>
                      <div className="text-end">
                        <div className="badge bg-primary-subtle text-primary">
                          {Math.round(module.progressPercentage || 0)}%
                        </div>
                      </div>
                    </button>

                    {/* Module Contents */}
                    {expandedModules.has(module.id) && (
                      <div className="ms-4 mt-2">
                        {module.contents?.map((content, contentIndex) => (
                          <button
                            key={content.id}
                            onClick={() => loadContent(content.id)}
                            className={`btn w-100 text-start d-flex align-items-center gap-3 p-3 mb-2 rounded-3 border-0 transition-all ${
                              currentContent?.id === content.id
                                ? 'bg-primary text-white shadow-sm'
                                : 'btn-light hover-bg-light'
                            }`}
                            style={{ transition: 'all 0.2s ease' }}
                          >
                            <div className="d-flex align-items-center gap-3 flex-grow-1">
                              <div className="text-center" style={{ width: '24px' }}>
                                <span className="badge bg-secondary rounded-pill small">
                                  {contentIndex + 1}
                                </span>
                              </div>
                              {getContentIcon(content.fileType, content.completed)}
                              <div className="flex-grow-1">
                                <div className="fw-medium text-truncate">{content.title}</div>
                                <div className={`small ${currentContent?.id === content.id ? 'text-white-50' : 'text-muted'}`}>
                                  {formatDuration(content.durationMinutes)}
                                </div>
                              </div>
                            </div>
                            <div className="text-end">
                              {content.free && (
                                <span className="badge bg-success small">Free</span>
                              )}
                              {content.completed && (
                                <CheckCircle size={16} className="text-success ms-2" />
                              )}
                            </div>
                          </button>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* Enhanced Main Content */}
          <div className="col-12 col-lg-8 col-xl-9 d-flex flex-column">
            {contentLoading ? (
              <div className="flex-grow-1 d-flex align-items-center justify-content-center bg-white">
                <div className="text-center p-5">
                  <div className="spinner-border text-primary mb-3" style={{ width: '2.5rem', height: '2.5rem' }} role="status">
                    <span className="visually-hidden">Loading...</span>
                  </div>
                  <h5 className="text-primary">Loading Content...</h5>
                  <p className="text-muted">Please wait while we prepare your lesson</p>
                </div>
              </div>
            ) : currentContent ? (
              <>
                {/* Enhanced Header */}
                <div className="bg-white border-bottom shadow-sm">
                  <div className="p-4">
                    <div className="row align-items-center">
                      <div className="col-md-8">
                        <nav aria-label="breadcrumb">
                          <ol className="breadcrumb mb-2">
                            <li className="breadcrumb-item">
                              <span className="text-muted small">{currentContent.moduleTitle}</span>
                            </li>
                            <li className="breadcrumb-item active" aria-current="page">
                              <span className="small">Current Lesson</span>
                            </li>
                          </ol>
                        </nav>
                        <h1 className="h4 fw-bold mb-3 text-dark">{currentContent.title}</h1>
                        <div className="d-flex align-items-center gap-4 flex-wrap">
                          <div className="d-flex align-items-center gap-2 text-muted">
                            <Clock size={16} />
                            <span className="small">{formatDuration(currentContent.durationMinutes)}</span>
                          </div>
                          {currentContent.completed && (
                            <div className="d-flex align-items-center gap-2 text-success">
                              <Award size={16} />
                              <span className="small fw-medium">Completed</span>
                            </div>
                          )}
                        </div>
                      </div>
                      <div className="col-md-4">
                        <div className="d-flex align-items-center justify-content-md-end gap-2 mt-3 mt-md-0">
                          <button
                            onClick={() => navigateContent('previous')}
                            className="btn btn-outline-primary d-flex align-items-center gap-2"
                            disabled={!navigation.hasPrevious}
                            title="Previous lesson"
                          >
                            <SkipBack size={16} />
                            <span className="d-none d-sm-inline">Previous</span>
                          </button>
                          <button
                            onClick={() => navigateContent('next')}
                            className="btn btn-outline-primary d-flex align-items-center gap-2"
                            disabled={!navigation.hasNext}
                            title="Next lesson"
                          >
                            <span className="d-none d-sm-inline">Next</span>
                            <SkipForward size={16} />
                          </button>
                          {!currentContent.completed && (
                            <button
                              onClick={() => markAsCompleted(currentContent.id)}
                              disabled={completionLoading}
                              className="btn btn-success d-flex align-items-center gap-2"
                            >
                              {completionLoading ? (
                                <>
                                  <div className="spinner-border spinner-border-sm" role="status">
                                    <span className="visually-hidden">Loading...</span>
                                  </div>
                                  <span>Marking...</span>
                                </>
                              ) : (
                                <>
                                  <CheckCircle size={16} />
                                  <span>Complete</span>
                                </>
                              )}
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                {/* Enhanced Content Display */}
                <div className="flex-grow-1 p-4 bg-light">
                  {currentContent.filePath ? (
                    (() => {
                      const detectedFileType =
                        getFileTypeFromPath(currentContent.filePath) ||
                        currentContent.fileType;

                      if (detectedFileType === 'video') {
                        return (
                          <div className="card border-0 shadow-lg overflow-hidden">
                            <div className="bg-dark position-relative">
                              <video
                                ref={videoRef}
                                key={fileUrl || 'no-file'}
                                src={fileUrl || undefined}
                                className="w-100"
                                style={{ maxHeight: '70vh' }}
                                controls
                                onTimeUpdate={handleVideoProgress}
                                onPlay={() => setIsPlaying(true)}
                                onPause={() => setIsPlaying(false)}
                                onError={(e) => {
                                  console.error('Video error:', e);
                                }}
                              >
                                Your browser does not support the video tag.
                              </video>
                            </div>
                            
                            {/* Enhanced Video Controls */}
                            <div className="card-footer bg-white border-0 p-3">
                              <div className="d-flex align-items-center gap-3">
                                <button 
                                  className="btn btn-primary rounded-circle p-2" 
                                  onClick={handlePlayPause}
                                  title={isPlaying ? 'Pause' : 'Play'}
                                >
                                  {isPlaying ? <Pause size={18} /> : <Play size={18} />}
                                </button>
                                <div className="flex-grow-1">
                                  <div className="progress" style={{ height: '8px' }}>
                                    <div
                                      className="progress-bar bg-primary"
                                      role="progressbar"
                                      style={{ width: `${videoProgress}%` }}
                                      aria-valuenow={videoProgress}
                                      aria-valuemin="0"
                                      aria-valuemax="100"
                                    />
                                  </div>
                                </div>
                                <div className="text-muted small">
                                  {Math.round(videoProgress)}%
                                </div>
                              </div>
                            </div>
                          </div>
                        );
                      }

                      if (detectedFileType === 'document') {
                        return (
                          <div className="card border-0 shadow-lg h-100">
                            <div className="card-header bg-white border-bottom-0 d-flex align-items-center justify-content-between">
                              <h6 className="card-title mb-0 text-muted">
                                <FileText size={18} className="me-2" />
                                Document Viewer
                              </h6>
                              {currentContent.filePath && (
                                <a
                                  href={`http://localhost:8080/module/${currentContent.filePath}`}
                                  target="_blank"
                                  rel="noopener noreferrer"
                                  className="btn btn-outline-primary btn-sm d-flex align-items-center gap-2"
                                >
                                  <ExternalLink size={14} />
                                  Open in new tab
                                </a>
                              )}
                            </div>
                            <div className="card-body p-0">
                              {fileUrl ? (
                                <iframe
                                  src={fileUrl}
                                  className="w-100 border-0"
                                  style={{ height: '70vh' }}
                                  title={currentContent.title}
                                  onError={(e) => {
                                    console.error('Document preview error:', e);
                                  }}
                                />
                              ) : (
                                <div className="p-5 text-center">
                                  <FileText size={64} className="text-muted mb-3" />
                                  <h5 className="text-muted">Preview not available</h5>
                                  <p className="text-muted">Unable to preview this document in browser.</p>
                                </div>
                              )}
                            </div>
                          </div>
                        );
                      }

                      if (detectedFileType === 'image') {
                        return (
                          <div className="card border-0 shadow-lg">
                            <div className="card-body text-center p-4">
                              {fileUrl ? (
                                <img
                                  src={fileUrl}
                                  alt={currentContent.title}
                                  className="img-fluid rounded-3 shadow"
                                  style={{ maxHeight: '70vh' }}
                                  onError={(e) => {
                                    console.error('Image load error:', e);
                                  }}
                                />
                              ) : (
                                <div className="py-5 text-muted">
                                  <div className="spinner-border text-primary mb-3" role="status">
                                    <span className="visually-hidden">Loading...</span>
                                  </div>
                                  <p>Loading image...</p>
                                </div>
                              )}
                            </div>
                          </div>
                        );
                      }

                      // Fallback generic file
                      return (
                        <div className="card border-0 shadow-lg">
                          <div className="card-body text-center p-5">
                            <FileText size={80} className="text-primary mb-4" />
                            <h4 className="card-title mb-3">{currentContent.title}</h4>
                            <p className="text-muted mb-4 lead">
                              This file is available for download or viewing in a new tab.
                            </p>
                            <div className="d-flex justify-content-center gap-3 flex-wrap">
                              {currentContent.filePath && (
                                <>
                                  <a
                                    href={`http://localhost:8080/module/${currentContent.filePath}`}
                                    target="_blank"
                                    rel="noopener noreferrer"
                                    className="btn btn-primary btn-lg d-flex align-items-center gap-2"
                                  >
                                    <ExternalLink size={20} />
                                    Open in new tab
                                  </a>
                                  <a
                                    href={`http://localhost:8080/module/${currentContent.filePath}`}
                                    download
                                    className="btn btn-outline-secondary btn-lg d-flex align-items-center gap-2"
                                  >
                                    <Download size={20} />
                                    Download
                                  </a>
                                </>
                              )}
                            </div>
                          </div>
                        </div>
                      );
                    })()
                  ) : (
                    <div className="card border-0 shadow-lg">
                      <div className="card-body text-center p-5">
                        <BookOpen size={80} className="text-muted mb-4" />
                        <h4 className="card-title text-muted mb-3">No content file available</h4>
                        <p className="text-muted lead">This lesson doesn't have an associated file.</p>
                      </div>
                    </div>
                  )}
                </div>
              </>
            ) : (
              <div className="flex-grow-1 d-flex align-items-center justify-content-center bg-white">
                <div className="text-center p-5">
                  <BookOpen size={100} className="text-primary mb-4" />
                  <h3 className="h4 fw-bold text-primary mb-3">Ready to Learn?</h3>
                  <p className="text-muted lead mb-4">Choose any lesson from the sidebar to begin your learning journey.</p>
                  <div className="d-flex justify-content-center">
                    <button 
                      onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
                      className="btn btn-outline-primary d-lg-none"
                    >
                      <ChevronRight size={18} className="me-2" />
                      View Course Content
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
      
      {/* Mobile Sidebar Toggle */}
      <div className="d-lg-none position-fixed bottom-0 end-0 m-3">
        <button
          onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
          className="btn btn-primary rounded-circle p-3 shadow-lg"
          style={{ width: '60px', height: '60px' }}
        >
          {sidebarCollapsed ? <ChevronRight size={24} /> : <ChevronDown size={24} />}
        </button>
      </div>

      {/* Mobile Sidebar Overlay */}
      {!sidebarCollapsed && (
        <div className="d-lg-none position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50" style={{ zIndex: 1040 }}>
          <div className="position-fixed top-0 start-0 h-100 bg-white shadow-lg" style={{ width: '85%', maxWidth: '400px', zIndex: 1041 }}>
            <div className="d-flex justify-content-between align-items-center p-3 border-bottom">
              <h6 className="mb-0 fw-bold">Course Content</h6>
              <button
                onClick={() => setSidebarCollapsed(true)}
                className="btn-close"
                aria-label="Close"
              ></button>
            </div>
            
            {/* Mobile Course Info */}
            <div className="p-3 bg-gradient" style={{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }}>
              <div className="text-white">
                <h6 className="fw-bold mb-2 text-white">{courseData?.title}</h6>
                <div className="d-flex align-items-center gap-2 mb-3 opacity-90">
                  <User size={14} />
                  <span className="small">{courseData?.instructorName}</span>
                </div>
                <div className="mb-2">
                  <div className="d-flex justify-content-between small mb-1 opacity-90">
                    <span>Progress</span>
                    <span>{Math.round(courseData?.progressPercentage || 0)}%</span>
                  </div>
                  <div className="progress bg-white bg-opacity-25" style={{ height: '6px' }}>
                    <div
                      className="progress-bar bg-warning"
                      style={{ width: `${courseData?.progressPercentage || 0}%` }}
                    />
                  </div>
                </div>
              </div>
            </div>

            {/* Mobile Modules List */}
            <div className="overflow-auto p-3" style={{ height: 'calc(100vh - 200px)' }}>
              {courseData?.modules?.map((module, moduleIndex) => (
                <div key={module.id} className="mb-3">
                  <button
                    onClick={() => toggleModule(module.id)}
                    className="w-100 btn btn-light border-0 d-flex align-items-center justify-content-between text-start p-2 rounded"
                  >
                    <div className="d-flex align-items-center gap-2">
                      {expandedModules.has(module.id) ? (
                        <ChevronDown size={16} />
                      ) : (
                        <ChevronRight size={16} />
                      )}
                      <div>
                        <div className="fw-medium small">Module {moduleIndex + 1}</div>
                        <div className="text-muted" style={{ fontSize: '0.75rem' }}>
                          {module.contentCount} lessons
                        </div>
                      </div>
                    </div>
                    <div className="badge bg-primary-subtle text-primary small">
                      {Math.round(module.progressPercentage || 0)}%
                    </div>
                  </button>

                  {expandedModules.has(module.id) && (
                    <div className="ms-3 mt-2">
                      {module.contents?.map((content) => (
                        <button
                          key={content.id}
                          onClick={() => {
                            loadContent(content.id);
                            setSidebarCollapsed(true);
                          }}
                          className={`btn w-100 text-start d-flex align-items-center gap-2 p-2 mb-1 rounded border-0 ${
                            currentContent?.id === content.id
                              ? 'bg-primary text-white'
                              : 'btn-light'
                          }`}
                        >
                          {getContentIcon(content.fileType, content.completed)}
                          <div className="flex-grow-1">
                            <div className="fw-medium small text-truncate">{content.title}</div>
                            <div className={`${currentContent?.id === content.id ? 'text-white-50' : 'text-muted'}`} style={{ fontSize: '0.7rem' }}>
                              {formatDuration(content.durationMinutes)}
                            </div>
                          </div>
                          {content.completed && (
                            <CheckCircle size={14} className="text-success" />
                          )}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      <style jsx>{`
        .hover-shadow-lg:hover {
          box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15) !important;
        }
        
        .hover-bg-light:hover {
          background-color: #f8f9fa !important;
        }
        
        .transition-all {
          transition: all 0.2s ease;
        }
        
        .bg-gradient {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
        }
        
        @media (max-width: 991.98px) {
          .container-fluid {
            padding: 0;
          }
        }
        
        .progress-bar {
          transition: width 0.6s ease;
        }
        
        .card {
          transition: transform 0.2s ease, box-shadow 0.2s ease;
        }
        
        .card:hover {
          transform: translateY(-2px);
        }
        
        .btn {
          transition: all 0.2s ease;
        }
        
        .btn:hover {
          transform: translateY(-1px);
        }
      `}</style>
    </div>
  );
};

export default CourseLearning;