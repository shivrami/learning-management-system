package com.rs.Learnin_Management_System.admin.service;

import com.rs.Learnin_Management_System.admin.entity.Coupon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CouponService {
    
    Coupon createCoupon(Coupon coupon);

    Coupon updateCoupon(Long id, Coupon coupon);

    void deleteCoupon(Long id);

    Optional<Coupon> getCouponById(Long id);

    Optional<Coupon> getCouponByCode(String code);

    List<Coupon> getAllActiveCoupons();

    Page<Coupon> getAllActiveCouponsPaged(Pageable pageable);

    List<Coupon> getAvailableCoupons();

    Long countActiveCoupons();

    Long countUsedCoupons();
}
