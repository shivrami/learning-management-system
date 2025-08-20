import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, CreditCard, Shield, CheckCircle, Tag, X, Smartphone } from 'lucide-react';
import StudentHeader from '../Header/StudentHeader';
import 'bootstrap/dist/css/bootstrap.min.css';

const CourseEnrollment = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [course, setCourse] = useState(null);
  const [loading, setLoading] = useState(true);
  const [processing, setProcessing] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState('card');
  const [isAlreadyEnrolled, setIsAlreadyEnrolled] = useState(false);

  // Coupon related states
  const [couponCode, setCouponCode] = useState('');
  const [appliedCoupon, setAppliedCoupon] = useState(null);
  const [couponLoading, setCouponLoading] = useState(false);
  const [couponError, setCouponError] = useState('');
  const [finalAmount, setFinalAmount] = useState(0);
  const [discountAmount, setDiscountAmount] = useState(0);

  // Payment form states
  const [upiId, setUpiId] = useState('');
  const [cardNumber, setCardNumber] = useState('');
  const [expiryDate, setExpiryDate] = useState('');
  const [cvv, setCvv] = useState('');
  const [cardholderName, setCardholderName] = useState('');
  const [termsAccepted, setTermsAccepted] = useState(false);

  const userId = localStorage.getItem("userId");
  const authToken = localStorage.getItem("authToken");

  useEffect(() => {
    if (!userId || !authToken) {
      navigate('/login', {
        state: {
          from: `/course/${id}/enroll`,
          message: 'Please login to enroll in the course'
        }
      });
      return;
    }
    fetchCourseDetails();
    checkEnrollmentStatus();
  }, [id]);

  useEffect(() => {
    if (course) {
      setFinalAmount(course.price);
    }
  }, [course]);

  const fetchCourseDetails = async () => {
    try {
      // Using the controller's getCourseDetails endpoint
      const response = await fetch(`http://localhost:8080/api/courses/${id}`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      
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
      // Using the controller's getEnrollmentStatus endpoint
      const response = await fetch(`http://localhost:8080/api/courses/${id}/enrollment-status`, {
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        }
      });
      
      if (response.ok) {
        const data = await response.json();
        if (data.enrolled) {
          setIsAlreadyEnrolled(true);
        }
      }
    } catch (error) {
      console.error('Error checking enrollment status:', error);
    }
  };

  const handleApplyCoupon = async () => {
    if (!couponCode.trim()) {
      setCouponError('Please enter a coupon code');
      return;
    }

    setCouponLoading(true);
    setCouponError('');

    try {
      // Note: You'll need to create a coupon validation endpoint in your controller
      // For now, I'll simulate the coupon logic based on common patterns
      const response = await fetch('http://localhost:8080/api/student/validate-coupon', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          courseId: parseInt(id),
          couponCode: couponCode.trim(),
          originalAmount: course.price
        })
      });

      const result = await response.json();

      if (result.success) {
        setAppliedCoupon(result.data);
        setDiscountAmount(result.data.discountAmount);
        setFinalAmount(result.data.finalAmount);
        setCouponError('');
        
      } else {
        setCouponError(result.message || 'Invalid coupon code');
        setAppliedCoupon(null);
        setDiscountAmount(0);
        setFinalAmount(course.price);
      }
    } catch (error) {
      console.error('Error applying coupon:', error);
      setCouponError('Failed to apply coupon. Please try again.');
      setAppliedCoupon(null);
      setDiscountAmount(0);
      setFinalAmount(course.price);
    } finally {
      setCouponLoading(false);
    }
  };

  const handleRemoveCoupon = () => {
    setAppliedCoupon(null);
    setCouponCode('');
    setCouponError('');
    setDiscountAmount(0);
    setFinalAmount(course.price);
  };

  const validateForm = () => {
    if (!termsAccepted) {
      alert('Please accept the terms and conditions');
      return false;
    }

    // For paid courses, validate payment details
    if (finalAmount > 0) {
      if (paymentMethod === 'upi') {
        if (!upiId.trim()) {
          alert('Please enter your UPI ID');
          return false;
        }
        // Basic UPI ID validation
        const upiRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+$/;
        if (!upiRegex.test(upiId)) {
          alert('Please enter a valid UPI ID (e.g., yourname@paytm)');
          return false;
        }
      } else if (paymentMethod === 'card') {
        if (!cardNumber.trim() || !expiryDate.trim() || !cvv.trim() || !cardholderName.trim()) {
          alert('Please fill in all card details');
          return false;
        }
        
        // Validate card number (remove spaces and check length)
        const cleanCardNumber = cardNumber.replace(/\s/g, '');
        if (cleanCardNumber.length < 13 || cleanCardNumber.length > 19) {
          alert('Please enter a valid card number');
          return false;
        }
        
        // Validate expiry date format
        const expiryRegex = /^(0[1-9]|1[0-2])\/\d{2}$/;
        if (!expiryRegex.test(expiryDate)) {
          alert('Please enter a valid expiry date (MM/YY)');
          return false;
        }
        
        // Validate CVV
        if (cvv.length < 3) {
          alert('Please enter a valid CVV');
          return false;
        }
      } else if (paymentMethod === 'netbanking') {
        // For netbanking, we don't need additional validation
        // The bank will handle the authentication
      }
    }

    return true;
  };

  const handleEnrollment = async () => {
    if (isAlreadyEnrolled) {
      navigate(`/student/learn/${id}`);
      return;
    }

    if (!validateForm()) {
      return;
    }

    setProcessing(true);

    try {
      // Prepare enrollment data according to EnrollmentRequestDTO structure
      const enrollmentData = {
        courseId: parseInt(id),
        paymentMethod: finalAmount > 0 ? paymentMethod : 'card', // Default to card even for free courses
        amount: finalAmount,
        ...(appliedCoupon && { couponCode: appliedCoupon.couponCode }),
        // Add card details if card payment method is selected
        ...(paymentMethod === 'card' && finalAmount > 0 && {
          cardNumber: cardNumber.replace(/\s/g, ''), // Remove spaces
          expiryDate: expiryDate,
          cvv: cvv,
          cardholderName: cardholderName
        }),
        // Add UPI details if UPI payment method is selected
        ...(paymentMethod === 'upi' && finalAmount > 0 && { 
          upiId: upiId.trim() 
        })
      };

      // Using the controller's enrollInCourse endpoint
      const response = await fetch(`http://localhost:8080/api/courses/${id}/enroll`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(enrollmentData)
      });

      const result = await response.json();

      if (result.success) {
        // Show success message based on payment amount
        const successMessage = finalAmount === 0
          ? 'Congratulations! You got this course for FREE! 🎉'
          : 'Enrollment successful! Welcome to the course.';

        // Redirect to course learning page after successful enrollment
        navigate(`/student/learn/${id}`, {
          state: {
            message: successMessage,
            enrollmentData: result
          }
        });
      } else {
        throw new Error(result.message || 'Enrollment failed');
      }
    } catch (error) {
      console.error('Error enrolling in course:', error);
      alert(error.message || 'Enrollment failed. Please try again.');
    } finally {
      setProcessing(false);
    }
  };

  // Format card number input
  const handleCardNumberChange = (e) => {
    let value = e.target.value.replace(/\s+/g, '').replace(/[^0-9]/gi, '');
    let formattedValue = value.match(/.{1,4}/g)?.join(' ') || value;
    if (formattedValue.length <= 19) {
      setCardNumber(formattedValue);
    }
  };

  // Format expiry date input
  const handleExpiryDateChange = (e) => {
    let value = e.target.value.replace(/\D/g, '');
    if (value.length >= 2) {
      value = value.substring(0, 2) + '/' + value.substring(2, 4);
    }
    setExpiryDate(value);
  };

  // Format CVV input
  const handleCvvChange = (e) => {
    let value = e.target.value.replace(/\D/g, '');
    setCvv(value.substring(0, 3));
  };

  if (loading) {
    return (
      <div className="min-vh-100" style={{ background: 'linear-gradient(135deg, #dbeafe 0%, #ffffff 50%, #faf5ff 100%)' }}>
        <StudentHeader />
        <div className="container-fluid d-flex justify-content-center align-items-center" style={{ minHeight: '80vh' }}>
          <div className="text-center">
            <div className="spinner-border text-primary mb-4" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
            <p className="text-muted">Loading enrollment details...</p>
          </div>
        </div>
      </div>
    );
  }

  if (!course) {
    return (
      <div className="min-vh-100" style={{ background: 'linear-gradient(135deg, #dbeafe 0%, #ffffff 50%, #faf5ff 100%)' }}>
        <StudentHeader />
        <div className="container-fluid d-flex justify-content-center align-items-center" style={{ minHeight: '80vh' }}>
          <div className="text-center">
            <h3 className="h5 text-muted mb-3">Course not found</h3>
            <button
              onClick={() => navigate('/student/browsecourses')}
              className="btn btn-link fw-medium"
            >
              Back to Browse Courses
            </button>
          </div>
        </div>
      </div>
    );
  }

  if (isAlreadyEnrolled) {
    return (
      <div className="min-vh-100" style={{ background: 'linear-gradient(135deg, #dbeafe 0%, #ffffff 50%, #faf5ff 100%)' }}>
        <StudentHeader />
        <div className="container py-4">
          <div className="row justify-content-center">
            <div className="col-12 col-lg-8">
              <div className="card shadow-lg border-0 rounded-3">
                <div className="card-body p-4 p-md-5 text-center">
                  <CheckCircle className="text-success mb-3" size={48} />
                  <h2 className="mb-3">Already Enrolled!</h2>
                  <p className="text-muted mb-4">
                    You're already enrolled in "{course.title}". Continue your learning journey!
                  </p>
                  <div className="d-flex gap-3 justify-content-center">
                    <button
                      onClick={() => navigate(`/student/learn/${id}`)}
                      className="btn btn-success btn-lg"
                    >
                      Continue Learning
                    </button>
                    <button
                      onClick={() => navigate('/student/browsecourses')}
                      className="btn btn-outline-secondary"
                    >
                      Browse More Courses
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const discountValid = course.discount && course.discount > 0;
  const discountPercentage = discountValid
    ? Math.round(((course.mrp - course.price) / course.mrp) * 100)
    : 0;

  const isFreeEnrollment = finalAmount === 0;

  return (
    <div className="min-vh-100" style={{ background: 'linear-gradient(135deg, #dbeafe 0%, #ffffff 50%, #faf5ff 100%)' }}>
      <StudentHeader />

      <div className="container py-4">
        <div className="row justify-content-center">
          <div className="col-12 col-lg-10 col-xl-8">
            {/* Back Button */}
            <div className="mb-4">
              <button
                onClick={() => navigate(`/course/${id}/enroll`)}
                className="btn btn-link text-muted p-0 d-flex align-items-center"
                style={{ textDecoration: 'none' }}
              >
                <ArrowLeft className="me-2" size={20} />
                Back to Course Details
              </button>
            </div>

            <div className="row g-4">
              {/* Course Summary */}
              <div className="col-12">
                <div className="card shadow-lg border-0 rounded-3">
                  <div className="card-body p-4 p-md-5">
                    <h2 className="card-title text-center mb-4 fw-bold">Course Summary</h2>

                    {/* Course Info */}
                    <div className="row align-items-center mb-4">
                      <div className="col-md-3 text-center mb-3 mb-md-0">
                        <img
                          src={`http://localhost:8080/images/${course.thumbnail}`}
                          alt={course.title}
                          className="img-fluid rounded-3"
                          style={{ width: '120px', height: '80px', objectFit: 'cover' }}
                        />
                      </div>
                      <div className="col-md-9 text-center text-md-start">
                        <h3 className="h5 fw-semibold text-dark">{course.title}</h3>
                        <p className="text-muted small mt-2">
                          {course.description && course.description.length > 100
                            ? `${course.description.substring(0, 100)}...`
                            : course.description}
                        </p>
                        <div className="d-flex justify-content-center justify-content-md-start gap-3 mt-2">
                          {course.contentCount && <small className="text-muted">{course.contentCount} lessons</small>}
                          {course.formattedTotalLength && <small className="text-muted">{course.formattedTotalLength}</small>}
                          {course.modules && <small className="text-muted">{course.modules.length} modules</small>}
                        </div>
                      </div>
                    </div>

                    {/* Video Preview */}
                    {course.videoUrl && (
                      <div className="text-center mb-4">
                        <video
                          controls
                          className="img-fluid rounded-3"
                          style={{ maxWidth: '400px', width: '100%' }}
                        >
                          <source src={`http://localhost:8080/videos/${course.videoUrl}`} type="video/mp4" />
                          Your browser does not support the video tag.
                        </video>
                      </div>
                    )}

                    {/* Course Modules */}
                    {course.modules && course.modules.length > 0 && (
                      <div className="mb-4">
                        <h5 className="fw-semibold mb-3 text-center text-md-start">Course Modules</h5>
                        <ul className="list-group">
                          {course.modules.map((mod) => (
                            <li key={mod.id} className="list-group-item d-flex justify-content-between align-items-center">
                              <div>
                                <strong>{mod.sequence}. {mod.title}</strong>
                                <div className="text-muted small">
                                  {mod.contentCount} {mod.contentCount === 1 ? 'lesson' : 'lessons'} 
                                  {mod.formattedDuration && <span> • {mod.formattedDuration}</span>}
                                </div>
                              </div>
                              {mod.isFree && <span className="badge bg-success">Free Preview</span>}
                            </li>
                          ))}
                        </ul>
                      </div>
                    )}

                    {/* Benefits */}
                    <div className="alert alert-success mt-4">
                      <div className="d-flex align-items-center justify-content-center mb-2">
                        <CheckCircle className="me-2 text-success" size={20} />
                        <span className="fw-medium">What you'll get:</span>
                      </div>
                      <ul className="list-unstyled small text-success mb-0 text-center">
                        <li>• Lifetime access to course content</li>
                        <li>• Certificate of completion</li>
                        <li>• Direct access to instructor</li>
                        <li>• Mobile and desktop access</li>
                      </ul>
                    </div>
                  </div>
                </div>
              </div>

              <div className="col-12">
                <div className="card shadow-lg border-0 rounded-3">
                  <div className="card-body p-4 p-md-5">
                    {/* Coupon Section */}
                    <div className="alert alert-warning border-warning mb-4">
                      <div className="d-flex align-items-center justify-content-center mb-3">
                        <Tag className="me-2 text-warning" size={20} />
                        <span className="fw-medium text-warning-emphasis">Have a coupon code?</span>
                      </div>

                      {!appliedCoupon ? (
                        <div className="d-flex gap-2">
                          <input
                            type="text"
                            placeholder="Enter coupon code (try: FREECOURSE, SAVE20, FLAT100)"
                            value={couponCode}
                            onChange={(e) => setCouponCode(e.target.value.toUpperCase())}
                            className="form-control form-control-sm"
                          />
                          <button
                            onClick={handleApplyCoupon}
                            disabled={couponLoading || !couponCode.trim()}
                            className="btn btn-warning btn-sm"
                          >
                            {couponLoading ? 'Applying...' : 'Apply'}
                          </button>
                        </div>
                      ) : (
                        <div className="alert alert-success d-flex justify-content-between align-items-center mb-0">
                          <div className="d-flex align-items-center">
                            <CheckCircle className="me-2 text-success" size={20} />
                            <span className="fw-medium text-success-emphasis">
                              {appliedCoupon.couponCode} Applied!
                            </span>
                            {isFreeEnrollment && (
                              <span className="badge bg-success ms-2">FREE</span>
                            )}
                          </div>
                          <button
                            onClick={handleRemoveCoupon}
                            className="btn btn-sm btn-outline-success"
                          >
                            <X size={16} />
                          </button>
                        </div>
                      )}

                      {couponError && (
                        <div className="text-danger small mt-2 text-center">{couponError}</div>
                      )}
                    </div>

                    {/* Price Summary */}
                    <div className="border-top pt-4">
                      <div className="d-flex justify-content-between align-items-center mb-2">
                        <span className="text-muted">Course Price</span>
                        <span className="fw-semibold">
                          {discountValid && course.mrp ? (
                            <>
                              <span className="text-decoration-line-through text-muted me-2">
                                ₹{course.mrp.toLocaleString()}
                              </span>
                              <span>₹{course.price.toLocaleString()}</span>
                            </>
                          ) : (
                            `₹${course.price.toLocaleString()}`
                          )}
                        </span>
                      </div>

                      {discountValid && (
                        <div className="d-flex justify-content-between align-items-center mb-2">
                          <span className="text-success">Discount ({discountPercentage}% OFF)</span>
                          <span className="text-success fw-semibold">
                            -₹{course.discount.toLocaleString()}
                          </span>
                        </div>
                      )}

                      {appliedCoupon && discountAmount > 0 && (
                        <div className="d-flex justify-content-between align-items-center mb-2">
                          <span className="text-success">Coupon Discount</span>
                          <span className="text-success fw-semibold">
                            -₹{discountAmount.toLocaleString()}
                          </span>
                        </div>
                      )}

                      <div className="border-top pt-3">
                        <div className="d-flex justify-content-between align-items-center">
                          <span className="h5 fw-bold">Total Amount</span>
                          <span className={`h5 fw-bold ${isFreeEnrollment ? 'text-success' : 'text-primary'}`}>
                            {isFreeEnrollment ? 'FREE' : `₹${finalAmount.toLocaleString()}`}
                          </span>
                        </div>
                        {appliedCoupon && discountAmount > 0 && (
                          <div className="text-end small text-success">
                            You save ₹{discountAmount.toLocaleString()}!
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              {/* Payment Form */}
              <div className="col-12">
                <div className="card shadow-lg border-0 rounded-3">
                  <div className="card-body p-4 p-md-5">
                    <h2 className="card-title text-center mb-4 fw-bold">
                      {isFreeEnrollment ? 'Complete Enrollment' : 'Payment Details'}
                    </h2>

                    <form onSubmit={(e) => { e.preventDefault(); handleEnrollment(); }}>
                      {/* Payment Method Selection */}
                      {!isFreeEnrollment && (
                        <div className="mb-4">
                          <label className="form-label fw-medium text-center d-block mb-3">
                            Payment Method
                          </label>
                          <div className="d-flex flex-column gap-3">
                            <div className="form-check">
                              <input
                                className="form-check-input"
                                type="radio"
                                name="paymentMethod"
                                id="upi"
                                value="upi"
                                checked={paymentMethod === 'upi'}
                                onChange={(e) => setPaymentMethod(e.target.value)}
                              />
                              <label className="form-check-label d-flex align-items-center" htmlFor="upi">
                                <Smartphone className="me-2" size={16} />
                                UPI Payment (Recommended)
                              </label>
                            </div>
                            <div className="form-check">
                              <input
                                className="form-check-input"
                                type="radio"
                                name="paymentMethod"
                                id="card"
                                value="card"
                                checked={paymentMethod === 'card'}
                                onChange={(e) => setPaymentMethod(e.target.value)}
                              />
                              <label className="form-check-label d-flex align-items-center" htmlFor="card">
                                <CreditCard className="me-2" size={16} />
                                Credit/Debit Card
                              </label>
                            </div>
                            <div className="form-check">
                              <input
                                className="form-check-input"
                                type="radio"
                                name="paymentMethod"
                                id="netbanking"
                                value="netbanking"
                                checked={paymentMethod === 'netbanking'}
                                onChange={(e) => setPaymentMethod(e.target.value)}
                              />
                              <label className="form-check-label" htmlFor="netbanking">
                                Net Banking
                              </label>
                            </div>
                          </div>
                        </div>
                      )}

                      {/* UPI Details */}
                      {paymentMethod === 'upi' && !isFreeEnrollment && (
                        <div className="mb-4">
                          <label className="form-label fw-medium">
                            UPI ID <span className="text-danger">*</span>
                          </label>
                          <input
                            type="text"
                            className="form-control"
                            placeholder="yourname@paytm / yourname@phonepe / yourname@googlepay"
                            value={upiId}
                            onChange={(e) => setUpiId(e.target.value)}
                            required
                          />
                          <div className="form-text text-center">
                            Enter your UPI ID (e.g., 9876543210@paytm)
                          </div>
                        </div>
                      )}

                      {/* Card Details */}
                      {paymentMethod === 'card' && !isFreeEnrollment && (
                        <div className="mb-4">
                          <div className="mb-3">
                            <label className="form-label fw-medium">
                              Card Number <span className="text-danger">*</span>
                            </label>
                            <input
                              type="text"
                              className="form-control"
                              placeholder="1234 5678 9012 3456"
                              value={cardNumber}
                              onChange={handleCardNumberChange}
                              required
                            />
                          </div>
                          <div className="row mb-3">
                            <div className="col-6">
                              <label className="form-label fw-medium">
                                Expiry Date <span className="text-danger">*</span>
                              </label>
                              <input
                                type="text"
                                className="form-control"
                                placeholder="MM/YY"
                                value={expiryDate}
                                onChange={handleExpiryDateChange}
                                required
                              />
                            </div>
                            <div className="col-6">
                              <label className="form-label fw-medium">
                                CVV <span className="text-danger">*</span>
                              </label>
                              <input
                                type="text"
                                className="form-control"
                                placeholder="123"
                                value={cvv}
                                onChange={handleCvvChange}
                                required
                              />
                            </div>
                          </div>
                          <div className="mb-3">
                            <label className="form-label fw-medium">
                              Cardholder Name <span className="text-danger">*</span>
                            </label>
                            <input
                              type="text"
                              className="form-control"
                              placeholder="John Doe"
                              value={cardholderName}
                              onChange={(e) => setCardholderName(e.target.value)}
                              required
                            />
                          </div>
                        </div>
                      )}

                      {/* Security Notice */}
                      {!isFreeEnrollment && (
                        <div className="alert alert-info mb-4">
                          <div className="d-flex align-items-center justify-content-center mb-2">
                            <Shield className="me-2 text-info" size={20} />
                            <span className="fw-medium">Secure Payment</span>
                          </div>
                          <p className="small text-center mb-0">
                            Your payment information is encrypted and secure. We don't store your payment details.
                          </p>
                        </div>
                      )}

                      {/* Free Enrollment Notice */}
                      {isFreeEnrollment && (
                        <div className="alert alert-success mb-4">
                          <div className="d-flex align-items-center justify-content-center mb-2">
                            <CheckCircle className="me-2 text-success" size={20} />
                            <span className="fw-medium">🎉 Congratulations! This course is FREE for you!</span>
                          </div>
                          <p className="small text-center mb-0">
                            Thanks to your coupon code, you can enroll in this course at no cost.
                          </p>
                        </div>
                      )}

                      {/* Terms and Conditions */}
                      <div className="mb-4 text-center">
                        <div className="form-check d-inline-block">
                          <input
                            className="form-check-input"
                            type="checkbox"
                            id="terms"
                            checked={termsAccepted}
                            onChange={(e) => setTermsAccepted(e.target.checked)}
                            required
                          />
                          <label className="form-check-label small" htmlFor="terms">
                            I agree to the{' '}
                            <button type="button" className="btn btn-link p-0 small text-decoration-underline">
                              Terms & Conditions
                            </button>{' '}
                            and{' '}
                            <button type="button" className="btn btn-link p-0 small text-decoration-underline">
                              Privacy Policy
                            </button>
                          </label>
                        </div>
                      </div>

                      {/* Submit Button */}
                      <button
                        type="submit"
                        disabled={processing || !termsAccepted}
                        className={`btn btn-lg w-100 fw-semibold ${isFreeEnrollment
                          ? 'btn-success'
                          : 'btn-primary'
                          }`}
                        style={{
                          background: isFreeEnrollment
                            ? 'linear-gradient(135deg, #059669 0%, #047857 100%)'
                            : 'linear-gradient(135deg, #2563eb 0%, #7c3aed 100%)',
                          border: 'none'
                        }}
                      >
                        {processing ? (
                          <>
                            <span className="spinner-border spinner-border-sm me-2" role="status">
                              <span className="visually-hidden">Loading...</span>
                            </span>
                            {isFreeEnrollment ? 'Processing Enrollment...' : 'Processing Payment...'}
                          </>
                        ) : (
                          isFreeEnrollment
                            ? '🎉 Enroll for FREE!'
                            : `Pay ₹${finalAmount.toLocaleString()} & Enroll`
                        )}
                      </button>
                    </form>

                    <div className="text-center mt-4">
                      <small className="text-muted">
                        {isFreeEnrollment
                          ? 'Complete your free enrollment • No payment required'
                          : '30-day money-back guarantee • Cancel anytime'
                        }
                      </small>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default CourseEnrollment;