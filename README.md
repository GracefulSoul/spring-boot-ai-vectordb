# Spring Boot AI with pgvector and Ollama

Spring Boot 기반의 RAG (Retrieval Augmented Generation) 애플리케이션 샘플입니다.
PostgreSQL의 pgvector를 사용한 벡터 저장소와 Ollama를 활용한 로컬 LLM 통합을 보여줍니다.

## 프로젝트 개요

이 프로젝트는 다음 기술을 통합합니다:

- **Spring Boot 3.2.0**: 최신 Java 웹 프레임워크
- **PostgreSQL 18 + pgvector**: 고성능 벡터 데이터 저장 및 검색 (멀티스테이징 Dockerfile)
- **Ollama**: 로컬 실행 가능한 대형 언어 모델 (LLM)
- **Spring AI**: Spring Boot의 AI 통합 라이브러리

## 필수 요구사항

### 1. PostgreSQL 설치 및 pgvector 설정

#### Windows에서 PostgreSQL 설치:
```bash
# PostgreSQL 18.x (최신 권장) 설치
# https://www.postgresql.org/download/windows/
```

#### PostgreSQL 설정:
```sql
-- PostgreSQL에 접속
psql -U postgres

-- 데이터베이스 생성
CREATE DATABASE vectordb;

-- pgvector 확장 설치
\c vectordb
CREATE EXTENSION IF NOT EXISTS vector;

-- 사용자 생성 및 권한 설정
CREATE USER devuser WITH PASSWORD 'password123';
GRANT ALL PRIVILEGES ON DATABASE vectordb TO devuser;
```

### 2. Ollama 설치 및 모델 다운로드

#### Windows에서 Ollama 설치:
```bash
# Ollama 다운로드 및 설치
# https://ollama.ai/download

# 설치 후 Ollama 실행
ollama serve
```

#### 모델 다운로드:
```bash
# 터미널에서 모델 다운로드
ollama pull mistral      # Chat 모델
ollama pull nomic-embed-text  # Embedding 모델
```

### 3. Java 17 이상 설치

## 프로젝트 구조

```
spring-boot-ai-vectordb/
├── src/
│   ├── main/
│   │   ├── java/com/gracefulsoul/ai/
│   │   │   ├── controller/
│   │   │   │   └── RagController.java
│   │   │   ├── entity/
│   │   │   │   ├── Document.java
│   │   │   │   ├── DocumentRequest.java
│   │   │   │   └── RagRequest.java
│   │   │   ├── repository/
│   │   │   │   └── DocumentRepository.java
│   │   │   ├── service/
│   │   │   │   ├── EmbeddingService.java
│   │   │   │   └── RagService.java
│   │   │   └── SpringBootAiVectordbApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
└── pom.xml
```

## 주요 컴포넌트 설명

### 1. Document Entity
벡터 임베딩과 함께 문서를 저장하는 JPA Entity:
- `title`: 문서 제목
- `content`: 문서 내용
- `embedding`: pgvector로 저장된 벡터 임베딩 (float[])
- `source`: 문서 출처
- `metadata`: 추가 메타데이터 (JSON)

### 2. DocumentRepository
pgvector를 활용한 유사도 검색을 제공:
- `findSimilarDocuments()`: 쿼리와 유사한 문서 검색
- `findSimilarDocumentsWithThreshold()`: 유사도 임계값을 설정한 검색

### 3. EmbeddingService
Ollama의 `nomic-embed-text` 모델을 사용한 임베딩 생성:
- 텍스트를 384차원 벡터로 변환
- 배치 임베딩 지원

### 4. RagService (핵심 비즈니스 로직)
RAG 기반의 QA 시스템:
1. **addDocument()**: 문서 추가 및 임베딩 생성
2. **retrieveDocuments()**: 유사도 기반 문서 검색
3. **generateAnswer()**: 검색된 문서를 기반으로 답변 생성

### 5. RagController
REST API 엔드포인트:
- `POST /api/rag/documents`: 문서 추가
- `POST /api/rag/search`: 문서 검색
- `POST /api/rag/generate`: RAG 기반 답변 생성
- `GET /api/rag/documents`: 전체 문서 조회
- `DELETE /api/rag/documents/{id}`: 문서 삭제

## 빌드 및 실행

### 빌드:
```bash
mvn clean package
```

### 실행:
```bash
mvn spring-boot:run
```

또는:
```bash
java -jar target/spring-boot-ai-vectordb-1.0.0.jar
```

## API 사용 예제

### 1. 문서 추가

```bash
curl -X POST http://localhost:8080/api/rag/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot 소개",
    "content": "Spring Boot는 Spring 기반의 웹 애플리케이션을 빠르게 개발할 수 있게 해주는 프레임워크입니다.",
    "source": "https://spring.io",
    "metadata": "{\"category\": \"spring\"}"
  }'
```

### 2. 문서 검색

```bash
curl -X POST http://localhost:8080/api/rag/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Spring 프레임워크란?",
    "limit": 5
  }'
```

### 3. RAG 기반 답변 생성

```bash
curl -X POST http://localhost:8080/api/rag/generate \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Spring Boot의 장점은 무엇인가요?",
    "limit": 3
  }'
```

## 아키텍처 다이어그램

```
┌────────────────────────────────────┐
│            REST Client             │
└────────────────┬───────────────────┘
                 │
                 ▼
         ┌───────────────────┐
         │   RagController   │
         └──────────┬────────┘
                    │
         ┌──────────┴───────────┐
         │                      │
         ▼                      ▼
    ┌─────────────────┐  ┌──────────────────┐
    │   RagService    │  │ EmbeddingService │
    └────────┬────────┘  └────────┬─────────┘
             │                    │
             │         ┌──────────┴─────────┐
             │         │                    │
             ▼         ▼                    ▼
        ┌──────────────────────┐   ┌─────────────────┐
        │ DocumentRepository   │   │   Ollama API    │
        │  (pgvector search)   │   │  (Embedding)    │
        └──────────┬───────────┘   └────────┬────────┘
                   │                        │
                   ▼                        ▼
        ┌──────────────────────┐   ┌─────────────────┐
        │  PostgreSQL + Vector │   │  Local LLM      │
        │    (Document + Vec)  │   │  (Ollama)       │
        └──────────────────────┘   └─────────────────┘
```

## pgvector 유사도 검색 (Cosine Similarity)

pgvector는 여러 유사도 측정 방식을 제공합니다:

```sql
-- Cosine Similarity (기본값)
SELECT * FROM documents
ORDER BY embedding <=> query_embedding
LIMIT 5;

-- L2 Distance (Euclidean)
SELECT * FROM documents
ORDER BY embedding <-> query_embedding
LIMIT 5;

-- Inner Product
SELECT * FROM documents
ORDER BY embedding <#> query_embedding
LIMIT 5;
```

이 프로젝트에서는 **Cosine Similarity (`<=>`)**를 사용합니다.

## Spring AI 주요 특징

### Embedding Model
```java
// Ollama nomic-embed-text 모델 사용
EmbeddingModel embeddingModel;
var embedding = embeddingModel.embed("입력 텍스트");
```

### Chat Model
```java
// Ollama mistral 모델 사용
ChatModel chatModel;
Prompt prompt = new Prompt(messages);
chatModel.call(prompt);
```

## 성능 고려사항

### 1. 벡터 인덱스
```sql
-- 성능 향상을 위한 인덱스 추가
CREATE INDEX ON documents USING ivfflat (embedding vector_cosine_ops);
```

### 2. 배치 처리
대량의 문서 추가 시 배치 처리:
```java
public void addDocumentsBatch(List<DocumentRequest> requests) {
    requests.forEach(req -> addDocument(...));
}
```

### 3. 임베딩 캐싱
동일한 텍스트에 대한 중복 임베딩 생성 피하기

## 설정 파일 (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/vectordb
    username: postgres
    password: postgres
  
  ai:
    ollama:
      base-url: http://localhost:11434
      embedding:
        model: nomic-embed-text
      chat:
        model: mistral
        options:
          temperature: 0.7
```

## 문제 해결

### 1. Ollama 연결 실패
```
Connection refused: localhost:11434
```
해결책: Ollama 서버 실행 확인 (`ollama serve`)

### 2. pgvector 확장 없음
```
ERROR: extension "vector" does not exist
```
해결책: `CREATE EXTENSION IF NOT EXISTS vector;` 실행

### 3. 모델 로드 실패
```
model not found
```
해결책: `ollama pull mistral` 및 `ollama pull nomic-embed-text` 실행

## 참고 자료

- [Spring AI 문서](https://github.com/spring-projects/spring-ai)
- [pgvector GitHub](https://github.com/pgvector/pgvector)
- [Ollama 공식 사이트](https://ollama.ai)
- [PostgreSQL 벡터 검색](https://www.postgresql.org/)

## 라이선스

MIT License

## 작성자

GracefulSoul (Kim)
- GitHub: https://github.com/GracefulSoul
- Blog: https://gracefulsoul.github.io
