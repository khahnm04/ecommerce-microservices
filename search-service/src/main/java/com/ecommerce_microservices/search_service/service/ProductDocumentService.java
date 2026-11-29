package com.ecommerce_microservices.search_service.service;

import com.ecommerce_microservices.search_service.document.ProductDocument;
import com.ecommerce_microservices.search_service.dto.request.SearchRequest;
import com.ecommerce_microservices.search_service.dto.response.PageResponse;

public interface ProductDocumentService {

    void saveProductDocument(ProductDocument document);

    void deleteProductDocument(String id);

    PageResponse<ProductDocument> getAllWithSearch(int page, int size, SearchRequest request);

}
