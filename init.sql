-- PostgreSQL initialization script for pgvector

-- Create pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Create documents table
CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(255),
    embedding vector(768),
    metadata JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TEXT SEARCH CONFIGURATION korean (COPY = simple);

-- 한국어 및 영문자에 대한 매핑 설정
ALTER TEXT SEARCH CONFIGURATION korean
ALTER MAPPING FOR asciiword, asciihword, hword_asciipart, word, hword, hword_part WITH simple;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_documents_title ON documents USING GIN(to_tsvector('korean', title));
CREATE INDEX IF NOT EXISTS idx_documents_content ON documents USING GIN(to_tsvector('korean', content));

-- Create vector index for similarity search
-- Using IVFFlat for faster approximate search
CREATE INDEX IF NOT EXISTS idx_documents_embedding ON documents 
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

-- Create trigger for updated_at
CREATE OR REPLACE FUNCTION update_documents_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER documents_updated_at_trigger
BEFORE UPDATE ON documents
FOR EACH ROW
EXECUTE FUNCTION update_documents_updated_at();

-- Sample data
INSERT INTO documents (title, content, source, metadata) VALUES
('Spring Boot 소개', 'Spring Boot는 Spring 기반 애플리케이션을 빠르게 개발할 수 있게 해주는 프레임워크입니다. 임베디드 서버(Tomcat, Jetty)를 포함하며, 자동 설정을 통해 복잡한 설정을 단순화합니다.', 'https://spring.io/projects/spring-boot', '{"category": "Spring", "version": "3.2"}'),
('pgvector란', 'pgvector는 PostgreSQL의 확장으로 벡터 데이터 타입과 연산을 지원합니다. 벡터 유사도 검색, HNSW 및 IVFFlat 인덱싱을 제공하여 머신러닝 및 AI 애플리케이션에 최적화되어 있습니다.', 'https://github.com/pgvector/pgvector', '{"category": "Database", "type": "Vector Store"}'),
('Ollama란', 'Ollama는 로컬 머신에서 대형 언어 모델(LLM)을 실행할 수 있는 오픈소스 도구입니다. Mistral, Llama2 등 다양한 모델을 지원하며 명령어로 쉽게 설치하고 실행할 수 있습니다.', 'https://ollama.ai', '{"category": "AI", "type": "LLM"}');
