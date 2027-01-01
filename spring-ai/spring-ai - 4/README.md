# Spring AI: Image Generation and Image Understanding

A small Spring Boot app that turns **text into images**, and answers **questions about images** you upload.

I built this while learning Spring AI. This README rebuilds it from the first dependency to the final endpoint, so you can follow along.

**New to terms like prompt, token or LLM?** Read my [Spring AI concept notes](../README.md) first.

## Contents

- [What is image generation?](#what-is-image-generation)
- [Why do we need it?](#why-do-we-need-it)
- [Run it](#run-it)
- [Build it step by step](#build-it-step-by-step)
- [How it all works together](#how-it-all-works-together)
- [Things to try](#things-to-try)
- [Troubleshooting](#troubleshooting)
- [Limitations and next steps](#limitations-and-next-steps)

## What is image generation?

Image generation means describing a picture in words and having an AI model create it. The description is called a **prompt**:

```text
"a red fox reading a book in a forest"  →  image model  →  🖼️ a new picture
```

The reverse is **image understanding**: you give the model a picture and a question, and it replies in text.

```text
🖼️ photo + "What is in this picture?"  →  chat model  →  "A brown dog on a beach..."
```

This app does both:

| Endpoint | What it does | Service | Cost |
|---|---|---|---|
| `GET /api/image/{prompt}` | Creates an image and returns it | Pollinations | Free, no API key, rate limited |
| `GET /api/image/gemini/{prompt}` | Creates an image and saves it to a file | Gemini, through Spring AI | Needs billing enabled |
| `POST /api/describe` | Answers a question about an uploaded image | Gemini, through Spring AI | Uses your Gemini API quota |

**Built with:** Java 21, Spring Boot 4.2.1, Spring AI 2.1.1, Google Gemini and Maven.

This is the fourth project in the series:

1. [`spring-ai`](../spring-ai): chat client and chat memory
2. [`spring-ai - 2`](../spring-ai%20-%202): prompt templates and embeddings
3. [`spring-ai - 3`](../spring-ai%20-%203): vector store and RAG
4. **`spring-ai - 4`: image generation and understanding (you are here)**

## Why do we need it?

Creating images by hand takes time and design skills. Calling an image model from your backend lets an application create them on demand.

**Generating images** is useful for:

- Blog, social media and marketing graphics
- Early product or design mock-ups
- Illustrations for lessons and stories

**Understanding images** is useful for:

- Writing alt text for people who use screen readers
- Describing product photos for an online shop
- Asking questions about a photo, screenshot or receipt

**Why use Spring AI for it?** You could call each provider's HTTP API yourself. Spring AI gives you ready-made beans, such as an image model and a chat client, and common types such as `ImagePrompt` and `ImageResponse`. That means less code to write, and less to change if you switch provider.

## Run it

### You need

- JDK 21 or newer
- A Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey)
- Billing enabled on that key's project, only if you want the Gemini image endpoint

The app needs the key to start, even if you only use the free endpoint. Maven is not required, because the project includes the Maven wrapper.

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

Then make sure both key settings in `src/main/resources/application.properties` read from it:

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

### 3. Call the endpoints

**Free image:** open this in your browser, and the picture appears on the page:

```text
http://localhost:8080/api/image/a red fox reading a book in a forest
```

For the other two, use a terminal. In Windows PowerShell, type `curl.exe` instead of `curl`.

**Gemini image:** saved as `generated_image.png` in the folder you started the app from:

```bash
curl "http://localhost:8080/api/image/gemini/a%20red%20fox%20reading%20a%20book"
```

**Describe an image:** replace `photo.jpg` with the path to your own JPEG:

```bash
curl -F "query=What is in this picture?" -F "file=@photo.jpg" http://localhost:8080/api/describe
```

In Postman, choose **Body → form-data**, then add `query` as text and `file` as a file.

## Build it step by step

### Step 1: Create the project and add dependencies

Create a Maven project with Java 21 at [start.spring.io](https://start.spring.io), then add these to [`pom.xml`](pom.xml):

```xml
<!-- REST endpoints -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- Chat with Gemini: used to describe images -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai</artifactId>
</dependency>

<!-- Gemini image model: used to generate images -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-image</artifactId>
</dependency>
```

The Spring AI dependencies need no version of their own. The BOM (Bill of Materials) keeps them in sync:

```xml
<properties>
    <java.version>21</java.version>
    <spring-ai.version>2.1.1</spring-ai.version>
</properties>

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

> The `pom.xml` also contains embedding and vector store dependencies. They are left over from [project 3](../spring-ai%20-%203), and the image code does not use them.

### Step 2: Configure the models

In `src/main/resources/application.properties`:

```properties
spring.ai.model.chat=google-genai
spring.ai.google.genai.api-key=${GEMINI_API_KEY}

# Creates images
spring.ai.google.genai.image.model=gemini-3.1-flash-image

# Reads images and answers in text
spring.ai.google.genai.chat.model=gemini-3.5-flash-lite
```

There are two models because there are two jobs: one produces pictures, the other produces text. Both use the same API key.

### Step 3: Create the controller

All the code is in [`ImageController.java`](src/main/java/com/telusko/controller/ImageController.java). Spring AI creates the image model and the chat client builder from your settings, so you only ask for them in the constructor:

```java
@RestController
public class ImageController
{
    private GoogleGenAiImageModel imageModel;
    private final ChatClient chatClient;
    private final RestClient restClient = RestClient.create();

    public ImageController(GoogleGenAiImageModel imageModel, ChatClient.Builder builder) {
        this.chatClient = builder.build();
        this.imageModel = imageModel;
    }
}
```

`RestClient` is Spring's ordinary HTTP client. The next step uses it to call Pollinations.

### Step 4: Generate an image for free

```java
byte[] image = restClient.get()
        .uri("https://image.pollinations.ai/prompt/{prompt}?width=768&height=768", prompt)
        .retrieve()
        .body(byte[].class);

return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image);
```

This step uses no Spring AI. Pollinations returns the image as bytes, and setting the content type to `IMAGE_JPEG` tells the browser to show a picture instead of text.

The free service allows about one image every 45 seconds. When that limit is reached, the controller catches the error and returns `429 Too Many Requests` with a clear message.

### Step 5: Generate an image with Gemini

```java
ImagePrompt promptImage = new ImagePrompt(prompt, GoogleGenAiImageOptions.
        builder().imageSize("1024x1024").aspectRatio("16:9")
        .build());

ImageResponse response = imageModel.call(promptImage);

String json = response.getResult().getOutput().getB64Json();
byte[] imageBytes = Base64.getDecoder().decode(json);
Files.write(Paths.get("generated_image.png"), imageBytes);
```

1. **Build the prompt.** `ImagePrompt` holds your text plus options such as size and shape.
2. **Call the model.** `imageModel.call` sends it to Gemini.
3. **Decode the result.** The image arrives as **Base64**, which is binary data written as text, so it is converted back to bytes.
4. **Save the file.** Each call overwrites the previous `generated_image.png`.

> **About the size:** Google documents the sizes for this model as `0.5K`, `1K`, `2K` and `4K`, not as pixel dimensions. If Gemini rejects `1024x1024`, use `imageSize("1K")`.

### Step 6: Ask questions about an image

```java
@PostMapping("/api/describe")
public String describeImage(@RequestParam String query, @RequestPart MultipartFile file)
{
    return chatClient.prompt().user(us -> us.text(query)
            .media(MimeTypeUtils.IMAGE_JPEG, file.getResource()))
            .call()
            .content();
}
```

This is a normal chat call with one addition: `.media(...)` attaches the image to your question. A model that accepts more than one kind of input, such as text and images, is called **multimodal**.

## How it all works together

```text
GET /api/image/{prompt}
    prompt → RestClient → Pollinations → image bytes → shown in browser

GET /api/image/gemini/{prompt}
    prompt → ImagePrompt → Gemini image model → Base64 → generated_image.png

POST /api/describe
    question + image → ChatClient → Gemini chat model → text answer
```

## Things to try

1. **Write a better prompt.** Compare `a cat` with `a watercolour painting of a sleepy orange cat on a windowsill, soft morning light`. Add the subject, style, setting and lighting.
2. **Change the shape.** Replace `16:9` with `1:1` or `9:16` in the Gemini endpoint.
3. **Go full circle.** Generate an image with the free endpoint, save it, then send it to `/api/describe`. Does the answer match your prompt?
4. **Return the Gemini image.** Change that endpoint to send the bytes to the browser, as the free one does.

## Troubleshooting

| Problem | Likely cause |
|---|---|
| `Could not resolve placeholder 'GEMINI_API_KEY'` | The variable isn't set in the terminal or IDE that starts the app |
| `Free limit reached: 1 image every 45 seconds` | The Pollinations limit. Wait, then try again |
| Quota or billing error from `/api/image/gemini` | This Gemini image model has no free tier. Enable billing, or use the free endpoint |
| Gemini rejects the image size | Use `1K` instead of `1024x1024` (see [Step 5](#step-5-generate-an-image-with-gemini)) |
| Upload to `/api/describe` is rejected as too large | Spring Boot allows 1 MB per file by default. Raise `spring.servlet.multipart.max-file-size` |

## Limitations and next steps

This is a learning project, so some things are deliberately simple:

- **One output file.** The Gemini endpoint always writes to the same file name. A real app would use unique names or cloud storage.
- **JPEG is assumed.** `/api/describe` labels every upload as JPEG. Using the file's real content type would support PNG and others properly.
- **Prompts are in the URL.** This is easy to test in a browser, but a `POST` body suits long prompts better.
- **There is no login or usage limit.** Add both before making a paid endpoint public.

Prompts and uploaded images are sent to outside services, so avoid using private information or photos.

## Learn more

- [My Spring AI concept notes](../README.md)
- [Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/)
- [Gemini image generation documentation](https://ai.google.dev/gemini-api/docs/image-generation)
