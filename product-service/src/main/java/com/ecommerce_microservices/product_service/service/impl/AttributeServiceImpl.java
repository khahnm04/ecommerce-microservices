package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.entity.Attribute;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import com.ecommerce_microservices.product_service.dto.request.AttributeSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributeDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributePageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateAttributeResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateAttributeResponse;
import com.ecommerce_microservices.product_service.mapper.AttributeMapper;
import com.ecommerce_microservices.product_service.service.AttributeService;
import com.ecommerce_microservices.product_service.repository.AttributeRepository;
import com.ecommerce_microservices.product_service.repository.specification.AttributeSpecification;
import com.ecommerce_microservices.product_service.util.PageResponseUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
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
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.ecommerce_microservices.product_service.constant.PermissionConstant.ATTRIBUTE_VIEW;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.ATTRIBUTE_CREATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.ATTRIBUTE_UPDATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.ATTRIBUTE_TRASH;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.ATTRIBUTE_DELETE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ATTRIBUTE-SERVICE")
public class AttributeServiceImpl implements AttributeService {

    private final AttributeMapper attributeMapper;
    private final AttributeRepository attributeRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_VIEW + "')")
    public AttributeDetailResponse getAttributeDetailById(UUID id) {
        Attribute attribute = getAttributeById(id);
        return attributeMapper.toAttributeDetailResponse(attribute);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_VIEW + "')")
    public PageResponse<AttributePageResponse> getAllAttributes(int page, int size, AttributeSearchRequest request) {
        page = PageResponseUtil.normalizePage(page);
        size = PageResponseUtil.normalizeSize(size);
        Sort sort = Sort.by(Attribute::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Attribute> specification = Specification.allOf(
            AttributeSpecification.hasKeyword(request.keyword()),
            AttributeSpecification.isDeleted(request.isDeleted()),
            AttributeSpecification.dateBetween(request.startDate(), request.endDate())
        );

        Page<Attribute> attributePage = attributeRepository.findAll(specification, pageable);
        List<AttributePageResponse> attributePageResponse = attributePage.getContent()
            .stream()
            .map(attributeMapper::toAttributePageResponse)
            .toList();

        return PageResponse.fromPage(attributePage, attributePageResponse);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_CREATE + "')")
    public CreateAttributeResponse createAttribute(CreateAttributeRequest request) {
        Attribute attribute = attributeMapper.toAttribute(request);

        for (var valueRequest : request.attributeValues()) {
            AttributeValue attributeValue = attributeMapper.toAttributeValue(valueRequest);
            attribute.addAttributeValue(attributeValue);
        }

        try {
            attribute = attributeRepository.saveAndFlush(attribute);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Attribute creation failed, duplicate entry: name={}", attribute.getName());
            throw new ProductServiceException(ErrorCode.ATTRIBUTE_ALREADY_EXISTS);
        }
        return attributeMapper.toCreateAttributeResponse(attribute);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_UPDATE + "')")
    public UpdateAttributeResponse updateAttribute(UUID id, UpdateAttributeRequest request) {
        Attribute attribute = getAttributeById(id);
        attributeMapper.updateAttribute(attribute, request);
        updateAttributeValue(attribute, request);

        try {
            attribute = attributeRepository.saveAndFlush(attribute);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Attribute update failed, duplicate entry: name={}", attribute.getName());
            throw new ProductServiceException(ErrorCode.ATTRIBUTE_ALREADY_EXISTS);
        }
        return attributeMapper.toUpdateAttributeResponse(attribute);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_TRASH + "')")
    public void restoreAttribute(UUID id) {
        Attribute attribute = getSoftDeletedAttributeById(id);
        attribute.setDeletedAt(null);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_TRASH + "')")
    public void softDeleteAttribute(UUID id) {
        Attribute attribute = getAttributeById(id);
        attribute.setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + ATTRIBUTE_DELETE + "')")
    public void hardDeleteAttribute(UUID id) {
        Attribute attribute = getSoftDeletedAttributeById(id);
        attributeRepository.delete(attribute);
    }

    private Attribute getAttributeById(UUID id) {
        return attributeRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.ATTRIBUTE_NOT_FOUND));
    }

    private Attribute getSoftDeletedAttributeById(UUID id) {
        return attributeRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.ATTRIBUTE_NOT_FOUND));
    }

    private void updateAttributeValue(Attribute attribute, UpdateAttributeRequest request) {
        Map<UUID, AttributeValue> attributeValueMap = attribute.getAttributeValues()
            .stream()
            .collect(Collectors.toMap(AttributeValue::getId, Function.identity()));

        List<AttributeValue> attributeValues = request.attributeValues().stream()
            .map(attributeValueRequest -> {
                if (attributeValueRequest.id() == null) {
                    return AttributeValue.builder()
                        .label(attributeValueRequest.label())
                        .value(attributeValueRequest.value())
                        .build();
                }
                AttributeValue attributeValue = attributeValueMap.remove(attributeValueRequest.id());
                if (attributeValue == null) {
                    throw new ProductServiceException(ErrorCode.ATTRIBUTE_VALUE_NOT_FOUND);
                }
                attributeValue.setLabel(attributeValueRequest.label());
                attributeValue.setValue(attributeValueRequest.value());
                return attributeValue;
            })
            .toList();

        attribute.getAttributeValues().removeAll(attributeValueMap.values());
        attributeValues.forEach(attribute::addAttributeValue);
    }

}
