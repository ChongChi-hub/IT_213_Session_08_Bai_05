-- Kích hoạt extension pgvector (nếu chưa có)
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Tạo bảng vector_store
CREATE TABLE IF NOT EXISTS vector_store (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    content TEXT,
    metadata JSONB,
    embedding VECTOR(768)
);

-- Tối ưu chỉ mục HNSW (Hierarchical Navigable Small World)
-- Sử dụng vector_cosine_ops cho đo lường Cosine Similarity 
-- m = 16 (số kết nối tối đa mỗi node), ef_construction = 64 (kích thước danh sách ứng viên)
CREATE INDEX ON vector_store USING hnsw (embedding vector_cosine_ops) WITH (m = 16, ef_construction = 64);

-- Lọc JSONB hiệu suất cao cho Multi-tenant
CREATE INDEX ON vector_store_metadata_idx USING gin (metadata);
