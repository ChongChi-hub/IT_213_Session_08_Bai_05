package com.rikkei.crm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MultiTenantRAGService {

    private static final Logger log = LoggerFactory.getLogger(MultiTenantRAGService.class);
    private final VectorStore vectorStore;

    public MultiTenantRAGService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> searchForTenant(String userQuery, String tenantId) {
        log.info("Thực hiện truy vấn RAG cho Tenant: {}", tenantId);
        
        // Tích hợp metadata filter để chỉ lấy tài liệu của đúng tenant_id
        return vectorStore.similaritySearch(
                SearchRequest.query(userQuery)
                        .withTopK(3)
                        .withFilterExpression("tenant_id == '" + tenantId + "'")
        );
    }
}
