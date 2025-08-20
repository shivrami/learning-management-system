package com.rs.Learnin_Management_System.admin.serviceimpl;


import com.rs.Learnin_Management_System.admin.entity.Coupon;
import com.rs.Learnin_Management_System.admin.repository.CouponRepository;
import com.rs.Learnin_Management_System.admin.service.CouponService;
import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    @Override
    public Coupon createCoupon(Coupon coupon) {
        if (couponRepository.existsByCodeIgnoreCase(coupon.getCode())) {
            throw new IllegalArgumentException("Coupon code already exists");
        }
        return couponRepository.save(coupon);
    }

    @Override
    public Coupon updateCoupon(Long id, Coupon updatedCoupon) {
        Coupon existing = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));

        existing.setCode(updatedCoupon.getCode());
        existing.setDescription(updatedCoupon.getDescription());
        existing.setDiscountType(updatedCoupon.getDiscountType());
        existing.setDiscountValue(updatedCoupon.getDiscountValue());
        existing.setMinimumAmount(updatedCoupon.getMinimumAmount());
        existing.setMaximumDiscount(updatedCoupon.getMaximumDiscount());
        existing.setUsageLimit(updatedCoupon.getUsageLimit());
        existing.setValidFrom(updatedCoupon.getValidFrom());
        existing.setValidUntil(updatedCoupon.getValidUntil());
        existing.setIsActive(updatedCoupon.getIsActive());
        existing.setApplicableCourses(updatedCoupon.getApplicableCourses());
        existing.setUserSpecific(updatedCoupon.getUserSpecific());
        return couponRepository.save(existing);
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        couponRepository.delete(coupon);
    }

    @Override
    public Optional<Coupon> getCouponById(Long id) {
        return couponRepository.findById(id);
    }

    @Override
    public Optional<Coupon> getCouponByCode(String code) {
        return couponRepository.findByCodeAndIsActiveTrue(code);
    }

    @Override
    public List<Coupon> getAllActiveCoupons() {
        return couponRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }

    @Override
    public Page<Coupon> getAllActiveCouponsPaged(Pageable pageable) {
        return couponRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
    }

    @Override
    public List<Coupon> getAvailableCoupons() {
        return couponRepository.findAvailableCoupons(LocalDateTime.now());
    }

    @Override
    public Long countActiveCoupons() {
        return couponRepository.countByIsActiveTrue();
    }

    @Override
    public Long countUsedCoupons() {
        return couponRepository.countUsedCoupons();
    }
}
