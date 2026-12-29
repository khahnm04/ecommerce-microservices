package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.dto.request.CategorySearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateCategoryResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateCategoryResponse;
import com.ecommerce_microservices.product_service.mapper.CategoryMapper;
import com.ecommerce_microservices.product_service.service.CategoryService;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.specification.CategorySpecification;
import com.ecommerce_microservices.product_service.util.PageResponseUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.ecommerce_microservices.product_service.constant.PermissionConstant.CATEGORY_VIEW;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.CATEGORY_CREATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.CATEGORY_UPDATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.CATEGORY_TRASH;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.CATEGORY_DELETE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "CATEGORY-SERVICE")
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_VIEW + "')")
    public CategoryDetailResponse getCategoryDetailById(UUID id) {
        Category category = getCategoryById(id);
        return categoryMapper.toCategoryDetailResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CategoryPageResponse> getAllCategories(int page, int size, CategorySearchRequest request) {
        page = PageResponseUtil.normalizePage(page);
        size = PageResponseUtil.normalizeSize(size);
        Sort sort = Sort.by(Category::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Category> specification = Specification.allOf(
            CategorySpecification.hasKeyword(request.keyword()),
            CategorySpecification.isDeleted(request.isDeleted()),
            CategorySpecification.dateBetween(request.startDate(), request.endDate()),
            CategorySpecification.hasStatus(request.status())
        );

        Page<Category> categoryPage = categoryRepository.findAll(specification, pageable);
        List<CategoryPageResponse> categoryPageResponse = categoryPage.getContent()
            .stream()
            .map(categoryMapper::toCategoryPageResponse)
            .toList();

        return PageResponse.fromPage(categoryPage, categoryPageResponse);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_CREATE + "')")
    public CreateCategoryResponse createCategory(CreateCategoryRequest request) {
        Category category = categoryMapper.toCategory(request);
        category.setStatus(request.status() == null ? CategoryStatus.ACTIVE : request.status());

        if (request.parentId() != null) {
            Category parent = getCategoryById(request.parentId());
            category.setParent(parent);
        }

        try {
            category = categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Category creation failed, duplicate entry: name={}", category.getName());
            throw new ProductServiceException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }
        return categoryMapper.toCreateCategoryResponse(category);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_UPDATE + "')")
    public UpdateCategoryResponse updateCategory(UUID id, UpdateCategoryRequest request) {
        Category category = getCategoryById(id);
        categoryMapper.updateCategory(category, request);

        if (request.parentId() != null) {
            Category parent = getCategoryById(request.parentId());
            if (!categoryRepository.isParentValid(id, request.parentId())) {
                throw new ProductServiceException(ErrorCode.CATEGORY_PARENT_INVALID);
            }
            category.setParent(parent);
        }

        try {
            category = categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Category update failed, duplicate entry: name={}", category.getName());
            throw new ProductServiceException(ErrorCode.CATEGORY_ALREADY_EXISTS);
        }
        return categoryMapper.toUpdateCategoryResponse(category);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_TRASH + "')")
    public void restoreCategory(UUID id) {
        Category category = getSoftDeletedCategoryById(id);
        category.setDeletedAt(null);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_TRASH + "')")
    public void softDeleteCategory(UUID id) {
        Category category = getCategoryById(id);
        category.setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + CATEGORY_DELETE + "')")
    public void hardDeleteCategory(UUID id) {
        Category category = getSoftDeletedCategoryById(id);
        if (categoryRepository.existsByParentId(id)) {
            throw new ProductServiceException(ErrorCode.CATEGORY_HAS_CHILDREN);
        }
        categoryRepository.delete(category);
    }

    private Category getCategoryById(UUID id) {
        return categoryRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private Category getSoftDeletedCategoryById(UUID id) {
        return categoryRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.CATEGORY_NOT_FOUND));
    }

}
