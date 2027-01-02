# Spring AI: Structured Output and Audio

A small Spring Boot app that does two things with Google Gemini:

- **Structured output:** turns an AI reply into Java objects instead of plain text
- **Audio:** converts speech to text, and text to speech

I built this while learning Spring AI. This README covers why each feature is needed and how to build it.

**New to terms like prompt, token or LLM?** Read my [Spring AI concept notes](../README.md) first.

## Contents

- [Overview](#overview)
- [Why do we need it?](#why-do-we-need-it)
- [1. Install the dependencies](#1-install-the-dependencies)
- [2. Configure the models](#2-configure-the-models)
- [3. Structured output converting](#3-structured-output-converting)
- [4. Audio converting](#4-audio-converting)
- [Run and test it](#run-and-test-it)
- [Troubleshooting](#troubleshooting)
- [Limitations and next steps](#limitations-and-next-steps)

## Overview

| Endpoint | Input | Output |
|---|---|---|
| `GET /api/movies?name=` | An actor, genre or similar | A list of movie names |
| `GET /api/movie?name=` | A movie name | One `Movie` object |
| `GET /api/moviesList?name=` | An actor, genre or similar | A list of `Movie` objects |
| `POST /api/speech-to-text` | An audio file | The spoken words as text |
| `POST /api/text-to-speech` | Text | WAV audio |

**Built with:** Java 21, Spring Boot 4.2.1, Spring AI 2.1.1, Google Gemini and Maven.

This is the fifth project in the series:

1. [`spring-ai`](../spring-ai): chat client and chat memory
2. [`spring-ai - 2`](../spring-ai%20-%202): prompt templates and embeddings
3. [`spring-ai - 3`](../spring-ai%20-%203): vector store and RAG
4. [`spring-ai - 4`](../spring-ai%20-%204): image generation and understanding
5. **`spring-ai - 5`: structured output and audio (you are here)**

## Why do we need it?

### Structured output

A chat model replies with text written for people:

```text
"Inception is a 2010 film directed by Christopher Nolan, starring..."
```

Code can't easily use that. To save the director in a database, you would have to search the sentence for it, and the wording can change on every call. Structured output gives you predictable fields instead:

```json
{
  "movieName": "Inception",
  "director": "Christopher Nolan",
  "leadActor": "Leonardo DiCaprio",
  "year": 2010
}
```

Now `movie.getDirector()` just works, and the object can be saved, sorted or returned to a frontend.

### Audio

People don't always want to type or read.

- **Speech to text** is useful for meeting notes, subtitles and voice commands.
- **Text to speech** is useful for reading content aloud, accessibility and voice assistants.

Together with a chat model, they are the building blocks of a voice assistant.

## 1. Install the dependencies

Create a Maven project with Java 21 at [start.spring.io](https://start.spring.io), then add these to [`pom.xml`](pom.xml):

```xml
<!-- REST endpoints -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- Chat with Gemini: structured output and speech to text -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai</artifactId>
</dependency>

<!-- Gemini text to speech -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-tts</artifactId>
</dependency>
```

Structured output needs no extra dependency, because the converters come with Spring AI.

The Spring AI dependencies have no version of their own. The BOM (Bill of Materials) keeps them in sync:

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

> The `pom.xml` also contains embedding, vector store and image dependencies from the earlier projects. The code here does not use them.

## 2. Configure the models

In `src/main/resources/application.properties`:

```properties
spring.ai.model.chat=google-genai
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}

# Structured output and speech to text
spring.ai.google.genai.chat.model=gemini-3.5-flash-lite

# Text to speech
spring.ai.google.genai.tts.model=gemini-2.5-flash-preview-tts

# Allow audio uploads up to 10 MB (Spring Boot's default is 1 MB per file)
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

`${GEMINI_API_KEY}` reads the key from an environment variable, so it never ends up in Git.

## 3. Structured output converting

Code: [`MovieController.java`](src/main/java/com/telusko/controller/MovieController.java) and [`Movie.java`](src/main/java/com/telusko/model/Movie.java)

### How it works

An **output converter** does two jobs:

1. **Before the call,** it adds format instructions to your prompt, such as "respond in JSON that matches this schema".
2. **After the call,** it turns the text reply into a Java object.

```text
your prompt + format instructions  →  Gemini  →  JSON text  →  converter  →  Movie object
```

You pass the converter to `.entity(...)`, which takes the place of `.content()`:

| You want | Converter |
|---|---|
| A list of simple values | `ListOutputConverter` |
| One object | `BeanOutputConverter<>(Movie.class)` |
| A list of objects | `BeanOutputConverter<>` with `ParameterizedTypeReference` |

### Step 1: Create the model class

The field names tell the AI which details to return, so choose clear ones:

```java
public class Movie
{
    private String movieName;
    private String director;
    private String leadActor;
    private int year;

    // getters and setters
}
```

### Step 2: Create the chat client

```java
public MovieController(GoogleGenAiChatModel chatModel) {
    this.chatClient = ChatClient.create(chatModel);
}
```

### Step 3: Get a list of names

```java
List<String> movies = chatClient.prompt()
        .user(u -> u.text("List top 5 movies {name}").param("name", name))
        .call()
        .entity(new ListOutputConverter(new DefaultConversionService()));
```

`{name}` is a placeholder that `.param(...)` fills in. This converter asks for comma-separated values and splits the reply into a `List<String>`.

> **Watch out:** a title that contains a comma, such as *The Good, the Bad and the Ugly*, can be split into two items. Use a list of objects when that matters.

### Step 4: Get one object

```java
Movie movie = chatClient.prompt()
        .user(u -> u.text("Give me details of the movie {name}").param("name", name))
        .call()
        .entity(new BeanOutputConverter<Movie>(Movie.class));
```

`BeanOutputConverter` builds a JSON schema from the `Movie` class, then maps the JSON reply onto it.

### Step 5: Get a list of objects

```java
List<Movie> movies = chatClient.prompt()
        .user(u -> u.text("Give me top 5 movies of {name}").param("name", name))
        .call()
        .entity(new BeanOutputConverter<List<Movie>>(
                new ParameterizedTypeReference<List<Movie>>() {}));
```

Java forgets the `Movie` part of `List<Movie>` at runtime (this is called **type erasure**), and `List<Movie>.class` is not valid Java. `ParameterizedTypeReference` keeps the full type so the converter knows what goes in the list.

> **Shortcut:** `.entity(Movie.class)` and `.entity(new ParameterizedTypeReference<List<Movie>>() {})` create the `BeanOutputConverter` for you. This project writes it out to show what is happening.

## 4. Audio converting

Code: [`AudioController.java`](src/main/java/com/telusko/controller/AudioController.java)

The two directions use different models:

```text
Speech to text:  audio file  →  ChatClient (chat model)         →  text
Text to speech:  text        →  GoogleGenAiTextToSpeechModel    →  WAV audio
```

### Step 1: Inject both models

Spring AI creates them from your settings:

```java
public AudioController(GoogleGenAiTextToSpeechModel speechModel, GoogleGenAiChatModel chatModel)
{
    this.speechModel = speechModel;
    this.chatClient = ChatClient.create(chatModel);
}
```

### Step 2: Speech to text

```java
@PostMapping("/api/speech-to-text")
public String speechText(@RequestPart MultipartFile audio)
{
    return chatClient.prompt()
            .user(u -> u
                    .text("Transcribe this audio. Return only the spoken words.")
                    .media(MimeTypeUtils.parseMimeType(audio.getContentType()), audio.getResource()))
            .call()
            .content();
}
```

The chat model is **multimodal**, meaning it accepts audio as well as text. `.media(...)` attaches the file, and the content type tells Gemini which audio format it is. "Return only the spoken words" stops the model adding its own comments.

### Step 3: Text to speech

```java
@PostMapping("/api/text-to-speech")
public byte[] textToSpeech(@RequestParam String text)
{
    TextToSpeechPrompt prompt = new TextToSpeechPrompt(text);
    return speechModel.call(prompt)
            .getResult()
            .getOutput();
}
```

The result is the audio as bytes. Spring AI returns WAV by default, so save it with a `.wav` extension.

The default voice is `Kore`. To change it, add a setting:

```properties
spring.ai.google.genai.tts.voice-name=Puck
```

## Run and test it

You need JDK 21 or newer and a Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey). Maven is included through the wrapper.

### Start the app

Run these from the project folder.

```powershell
# Windows PowerShell
$env:GEMINI_API_KEY = "your-key-here"
.\mvnw.cmd spring-boot:run
```

```bash
# macOS / Linux
export GEMINI_API_KEY="your-key-here"
./mvnw spring-boot:run
```

### Test structured output

Open these in your browser:

```text
http://localhost:8080/api/movies?name=Tom Hanks
http://localhost:8080/api/movie?name=Inception
http://localhost:8080/api/moviesList?name=Christopher Nolan
```

### Test audio

In Windows PowerShell, type `curl.exe` instead of `curl`.

**1. Turn text into speech.** This saves `speech.wav`, which you can play:

```bash
curl -X POST --data-urlencode "text=Hello, I am learning Spring AI" -o speech.wav http://localhost:8080/api/text-to-speech
```

**2. Turn it back into text:**

```bash
curl -F "audio=@speech.wav;type=audio/wav" http://localhost:8080/api/speech-to-text
```

The reply should be close to your original sentence.

In Postman, use **Body → form-data** with a file field named `audio`. For text to speech, use **Send and Download** to save the result.

## Troubleshooting

| Problem | Likely cause |
|---|---|
| `Could not resolve placeholder 'GEMINI_API_KEY'` | The variable isn't set in the terminal or IDE that starts the app |
| A JSON parsing error from a movie endpoint | The model's reply didn't match the schema. Try again, or make the prompt clearer |
| Speech to text rejects the file type | The upload has no proper audio type. With curl, add `;type=audio/wav` or `;type=audio/mp3` |
| The upload is rejected as too large | The file is over the 10 MB limit in `application.properties` |
| The saved speech file won't play | It may contain an error message instead of audio. Open it in a text editor to check |
| A quota or rate limit error | You have reached your Gemini API limit. Wait, or check your plan |

## Limitations and next steps

- **Facts can be wrong.** Structured output guarantees neither a valid reply nor a true one. It only shapes the answer, so check important details.
- **There is no error handling.** A failed AI call or an unreadable reply returns a server error. A real app would catch these and retry.
- **The audio response has no audio type.** Setting the content type to `audio/wav` would let browsers play it directly.
- **Ideas to try:** add a `genre` field to `Movie`, try another voice, or chain speech to text, chat and text to speech into a voice assistant.

Prompts and audio files are sent to Google, so avoid uploading private recordings.

## Learn more

- [My Spring AI concept notes](../README.md)
- [Spring AI: structured output](https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html)
- [Gemini: audio understanding](https://ai.google.dev/gemini-api/docs/audio)
- [Gemini: speech generation](https://ai.google.dev/gemini-api/docs/speech-generation)
