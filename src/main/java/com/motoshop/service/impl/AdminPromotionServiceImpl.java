package com.motoshop.service.impl;

import com.motoshop.dto.PromotionDto;
import com.motoshop.dto.PromotionForm;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.enums.PromotionType;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.PromotionRepository;
import com.motoshop.service.AdminPromotionService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cai dat nghiep vu CRUD va bat/tat ma khuyen mai cho Admin.
 */
@Service
public class AdminPromotionServiceImpl implements AdminPromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    public AdminPromotionServiceImpl(PromotionRepository promotionRepository, OrderRepository orderRepository) {
        this.promotionRepository = promotionRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionDto> listAll() {
        return promotionRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(p -> new PromotionDto(
                        p.getId(),
                        p.getCode(),
                        p.getType(),
                        p.getType() == PromotionType.PERCENT ? "Phần trăm (%)" : "Số tiền cố định (VNĐ)",
                        p.getPromoValue(),
                        p.getValidFrom(),
                        p.getValidTo(),
                        p.isActive()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PromotionForm getForm(Long id) {
        Promotion p = findOrThrow(id);
        PromotionForm form = new PromotionForm();
        form.setId(p.getId());
        form.setCode(p.getCode());
        form.setType(p.getType());
        form.setPromoValue(p.getPromoValue());
        form.setValidFrom(p.getValidFrom());
        form.setValidTo(p.getValidTo());
        form.setActive(p.isActive());
        return form;
    }

    @Override
    @Transactional
    public Long create(PromotionForm form) {
        String normalizedCode = form.getCode().trim().toUpperCase();
        validateDatesAndValue(form);
        if (promotionRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
            throw new IllegalArgumentException("Mã khuyến mãi '" + normalizedCode + "' đã tồn tại.");
        }

        Promotion promotion = new Promotion();
        applyFields(promotion, form, normalizedCode);
        return promotionRepository.save(promotion).getId();
    }

    @Override
    @Transactional
    public void update(Long id, PromotionForm form) {
        Promotion promotion = findOrThrow(id);
        String normalizedCode = form.getCode().trim().toUpperCase();
        validateDatesAndValue(form);

        promotionRepository.findByCodeIgnoreCase(normalizedCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Mã khuyến mãi '" + normalizedCode + "' đã thuộc về bản ghi khác.");
                });

        applyFields(promotion, form, normalizedCode);
        promotionRepository.save(promotion);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        Promotion promotion = findOrThrow(id);
        promotion.setActive(!promotion.isActive());
        promotionRepository.save(promotion);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Promotion promotion = findOrThrow(id);
        if (orderRepository.existsByPromotionId(id)) {
            throw new IllegalStateException("Không thể xóa mã khuyến mãi đã gắn với đơn hàng. Hãy tắt kích hoạt thay thế.");
        }
        promotionRepository.delete(promotion);
    }

    private Promotion findOrThrow(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã khuyến mãi #" + id));
    }

    private void validateDatesAndValue(PromotionForm form) {
        if (form.getValidTo().isBefore(form.getValidFrom())) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.");
        }
        if (form.getType() == PromotionType.PERCENT && form.getPromoValue().compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Khuyến mãi theo phần trăm không được vượt quá 100%.");
        }
    }

    private void applyFields(Promotion target, PromotionForm form, String normalizedCode) {
        target.setCode(normalizedCode);
        target.setType(form.getType());
        target.setPromoValue(form.getPromoValue());
        target.setValidFrom(form.getValidFrom());
        target.setValidTo(form.getValidTo());
        target.setActive(form.isActive());
    }
}
