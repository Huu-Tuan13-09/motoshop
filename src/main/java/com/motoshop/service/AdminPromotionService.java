package com.motoshop.service;

import com.motoshop.dto.PromotionDto;
import com.motoshop.dto.PromotionForm;

import java.util.List;

/**
 * Nghiep vu quan tri ma khuyen mai (chi Admin).
 */
public interface AdminPromotionService {

    List<PromotionDto> listAll();

    PromotionForm getForm(Long id);

    Long create(PromotionForm form);

    void update(Long id, PromotionForm form);

    void toggleActive(Long id);

    void delete(Long id);
}
