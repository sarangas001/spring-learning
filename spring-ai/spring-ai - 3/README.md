# Spring AI: Vector Store and RAG

A small Spring Boot app that answers questions about a product catalogue using **your own data**, not just what the AI model already knows.

I built this while learning Spring AI. This README rebuilds it from the first dependency to the final endpoint, so you can follow along.

**New to terms like embedding, token or RAG?** Read my [Spring AI concept notes](../README.md) first.

## Contents

- [What is this?](#what-is-this)
- [Why is this important?](#why-is-this-important)
- [Run it](#run-it)
- [Build it step by step](#build-it-step-by-step)
- [How it all works together](#how-it-all-works-together)
- [Things to try](#things-to-try)
- [Troubleshooting](#troubleshooting)
- [Limitations and next steps](#limitations-and-next-steps)

## What is this?

The app reads a text file of 10 products, stores it in a searchable form, and exposes three endpoints. Each one builds on the one before:

| Endpoint | What it does | Concept |
|---|---|---|
| `POST /api/embeddings?text=...` | Turns text into numbers | Embedding |
| `GET /api/products?query=...` | Finds the stored text closest in meaning to your query | Similarity search |
| `GET /api/answer?query=...` | Finds relevant text, then has Gemini answer from it | RAG |

**Built with:** Java 21, Spring Boot 4.2.1, Spring AI 2.1.1, Google Gemini and Maven.

This is the third project in the series:

1. [`spring-ai`](../spring-ai): chat client and chat memory
2. [`spring-ai - 2`](../spring-ai%20-%202): prompt templates and embeddings
3. **`spring-ai - 3`: vector store and RAG (you are here)**

## Why is this important?

A language model only knows what it was trained on. It has never seen your product list, company policies or internal documents. Ask about them and it may say it doesn't know, or confidently make something up.

**Retrieval Augmented Generation (RAG)** addresses this by looking up relevant text first and giving it to the model along with the question.

- **Answers come from your data.** The model reads your text before it replies.
- **No retraining.** When the data changes, you update the data, not the model.
- **Search by meaning.** "Something for my wrist pain" can match an ergonomic mouse, even without shared keywords.
- **Smaller prompts.** With a large document set, you send only the relevant parts.

The same pattern is behind support chatbots, document search and internal knowledge assistants. RAG reduces made-up answers, but does not remove them completely.

## Run it

### You need

- JDK 21 or newer
- A Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey)

Maven is not required, because the project includes the Maven wrapper.

### 1. Set your API key

Keep the key in an environment variable so it never ends up in Git.

```powershell
# Windows PowerShell
$env:GEMINI_API_KEY = "your-key-here"
```

```bash
# macOS / Linux
export GEMINI_API_KEY="your-key-here"
```

Then check that both key settings in `src/main/resources/application.properties` read from it:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
```

### 2. Start the app

Run this from the project folder, in the same terminal:

```powershell
.\mvnw.cmd spring-boot:run     # Windows
```

```bash
./mvnw spring-boot:run         # macOS / Linux
```

During startup you should see `Added chunks: 2`, followed by the product text. That means the data has been loaded.

### 3. Call the endpoints

In Windows PowerShell, type `curl.exe` instead of `curl`.

```bash
curl -X POST "http://localhost:8080/api/embeddings?text=wireless%20mouse"
curl "http://localhost:8080/api/products?query=something%20for%20running"
curl "http://localhost:8080/api/answer?query=How%20much%20is%20the%20yoga%20mat"
```

The last answer should mention **$19.99**, the price in [`product_details.txt`](src/main/resources/product_details.txt). The wording will vary between calls.

## Build it step by step

### Step 1: Create the project and add dependencies

Create a Maven project with Java 21 at [start.spring.io](https://start.spring.io), then add these to [`pom.xml`](pom.xml):

| Dependency | Why it is needed |
|---|---|
| `spring-boot-starter-webmvc` | REST endpoints |
| `spring-ai-starter-model-google-genai` | Chat with Gemini |
| `spring-ai-starter-model-google-genai-embedding` | Turn text into embeddings |
| `spring-ai-vector-store` | `VectorStore` and the in-memory `SimpleVectorStore` |
| `spring-ai-vector-store-advisor` | `QuestionAnswerAdvisor`, which performs RAG |

The Spring AI dependencies need no version of their own. The BOM (Bill of Materials) keeps them in sync:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>${spring-ai.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

> Older tutorials may call the last dependency `spring-ai-advisors-vector-store`. This project uses `spring-ai-vector-store-advisor`.

### Step 2: Configure the models

In `application.properties`:

```properties
spring.application.name=spring-ai

# Chat model: writes the answers
spring.ai.model.chat=google-genai
spring.ai.google.genai.api-key=${GEMINI_API_KEY}

# Embedding model: turns text into numbers
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
spring.ai.google.genai.embedding.text.dimensions=2
```

There are **two models with two jobs**: one writes text and the other measures meaning.

`dimensions` is how many numbers describe each piece of text. I use `2` because the output is easy to read while learning, but two numbers can hold very little meaning, so search results will be poor. For useful results, try `768`.

### Step 3: Create an embedding

Spring Boot creates the `EmbeddingModel` for you, so you can inject it and call it:

```java
@PostMapping("/api/embeddings")
public float[] embeddings(@RequestParam("text") String text)
{
    return embeddingModel.embed(text);
}
```

You get back one number per dimension. Texts with similar meanings get similar numbers, and everything after this step relies on that.

### Step 4: Create a vector store

A vector store saves text together with its embedding. [`AppConfig.java`](src/main/java/com/telusko/config/AppConfig.java) defines one:

```java
@Bean
public VectorStore vectorStore(EmbeddingModel model)
{
    return SimpleVectorStore.builder(model).build();
}
```

It takes the embedding model because it embeds both the text you store and the queries you search with. `SimpleVectorStore` lives in memory, so there is no database to install.

### Step 5: Load the data at startup

[`DataInitializer.java`](src/main/java/com/telusko/utils/DataInitializer.java) runs once when the app starts, because of `@PostConstruct`:

```java
TextReader textReader = new TextReader(new ClassPathResource("product_details.txt"));

TokenTextSplitter splitter = TokenTextSplitter.builder()
        .withChunkSize(500)
        .withChunkOverlap(50)
        .build();

List<Document> docs = splitter.split(textReader.get());

vectorStore.add(docs);
```

1. **Read** the file into a `Document`.
2. **Split** it into chunks of about 500 tokens. The 50-token overlap repeats some text between neighbouring chunks, so less context is lost at a cut.
3. **Store** the chunks. `add` calls the embedding model for you.

**Why split at all?** One embedding for a whole file blurs every topic together. Smaller chunks have a clearer meaning and are easier to match.

### Step 6: Search by meaning

```java
vectorStore.similaritySearch(
        SearchRequest.builder().query(query).topK(2).build());
```

The query is embedded and compared with every stored chunk. `topK(2)` returns the two closest matches.

There is no AI-written answer yet. This endpoint returns the raw chunks, which makes it the best place to check whether search is finding the right text.

### Step 7: Put it together with RAG

```java
return chatClient
        .prompt(query)
        .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
        .call()
        .content();
```

An **advisor** can change a request before it reaches the model. `QuestionAnswerAdvisor` searches the vector store with your question and adds the matching text to the prompt. That one line is what turns a normal chat call into RAG.

Steps 3, 6 and 7 are all in [`EmbeddingModelController.java`](src/main/java/com/telusko/controller/EmbeddingModelController.java).

## How it all works together

**Once, at startup:**

```text
product_details.txt → TextReader → TokenTextSplitter → EmbeddingModel → VectorStore
```

**On every call to `/api/answer`:**

```text
Your question
     │
     ▼
QuestionAnswerAdvisor ── searches ──► VectorStore
     │                                    │
     │ ◄──────── matching chunks ─────────┘
     ▼
Question + matching chunks
     │
     ▼
   Gemini
     │
     ▼
Answer based on your data
```

## Things to try

1. **See what RAG adds.** Remove the `.advisors(...)` line and ask for the yoga mat's price again.
2. **Use smaller chunks.** The 10 products currently make only 2 chunks, so `topK(2)` always returns everything. With `withChunkSize(100)` and `withChunkOverlap(20)` you get 8 chunks, and search has a real choice to make.
3. **Use more dimensions.** After making smaller chunks, compare `/api/products` results with `dimensions=2` and `dimensions=768`.
4. **Use your own data.** Replace the contents of `product_details.txt`, restart, and ask about it.
5. **Ask about something that isn't there.** Try "Do you sell bicycles?" and see how the model responds.

## Troubleshooting

| Problem | Likely cause |
|---|---|
| `Could not resolve placeholder 'GEMINI_API_KEY'` | The variable isn't set in the terminal or IDE that starts the app |
| Startup fails with an API key or permission error | The key is wrong. Data is embedded at startup, so a bad key stops the app from starting |
| Quota or rate limit error | You reached your Gemini usage limit. Wait, or check your quota in Google AI Studio |
| Search results look unrelated | `dimensions` is too low, or the chunks are too large |
| `mvnw test` fails without a key | The test starts the full app, which calls the embedding API |

## Limitations and next steps

This is a learning project, so some things are deliberately simple:

- **Data is not saved.** The store is in memory, so every restart embeds the file again. A real app would use a database such as PostgreSQL with pgvector, Redis or Chroma.
- **Chunks ignore product boundaries.** The splitter counts tokens, so a product can be cut in half. One `Document` per product would suit this data better.
- **There is no error handling or security** on the endpoints.

## Learn more

- [My Spring AI concept notes](../README.md)
- [Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/)
