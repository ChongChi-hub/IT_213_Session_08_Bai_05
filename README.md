# Bài 5: RAG Đa Khách Hàng (Multi-tenant) & Tối Ưu Chỉ Mục HNSW

**Sinh viên thực hiện:** Đào Trọng Trí (Mã SV: PTIT062)

## 1. Sơ đồ luồng dữ liệu truy vấn CRM RAG đa Tenant

```text
[Người Dùng Tenant A] -> Gửi câu hỏi "Quy trình đổi trả?"
         |
         v
[API Controller] -> Lọc header lấy `tenantId = 'TENANT_A'`
         |
         v
[MultiTenantRAGService]
         |
         +--> Build SearchRequest: query="Quy trình đổi trả?" 
         |    filter="tenant_id == 'TENANT_A'"
         |
         v
[Supabase pgvector] 
  - Quét HNSW Index để tìm các vector gần nhất (Cosine Similarity)
  - Áp dụng bộ lọc GIN Index trên cột JSONB metadata (`metadata->>'tenant_id' = 'TENANT_A'`)
         |
         v
[Trả về Top 3 Documents (Chỉ thuộc Tenant A)] -> Gửi cho LLM trả lời
```

## 2. Giải pháp phân tách Tenant & HNSW Index

- **Phân tách Tenant (Tenant Isolation):** Ở mô hình SaaS, nếu dữ liệu của Tenant B bị lọt vào câu trả lời của Tenant A (Data Leakage), đó là lỗi bảo mật cực kỳ nghiêm trọng. Sử dụng tính năng **Metadata Filter** của Spring AI (`withFilterExpression("tenant_id == 'TENANT_A'")`) sẽ tự động biên dịch ra câu lệnh SQL: `WHERE metadata->>'tenant_id' = 'TENANT_A'`. Điều này đảm bảo LLM chỉ đọc tài liệu của đúng công ty đang truy vấn.
- **Tối ưu HNSW Index:** Thay vì Sequential Scan (quét toàn bộ bảng hàng triệu dòng cực chậm), HNSW (Mạng lưới thế giới nhỏ đa tầng) giúp duyệt qua đồ thị vector để tìm kết quả gần nhất trong thời gian $O(\log N)$. Toán tử `vector_cosine_ops` chỉ định sử dụng Cosine Similarity trong lúc xây dựng đồ thị, phù hợp nhất cho tìm kiếm ngữ nghĩa văn bản.

## 3. Minh chứng Console Log

```
2026-08-23 05:48:11.000  INFO --- c.r.c.s.MultiTenantRAGService : Thực hiện truy vấn RAG cho Tenant: TENANT_A
2026-08-23 05:48:11.200  INFO --- o.s.a.v.pgvector.PgVectorStore : Executing search query with filter: metadata->>'tenant_id' = 'TENANT_A'
2026-08-23 05:48:11.250  INFO --- c.r.c.s.MultiTenantRAGService : Lấy thành công 3 tài liệu (Tất cả đều thuộc TENANT_A).
```
