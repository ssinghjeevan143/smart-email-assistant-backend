# Smart Email Assistant Backend

A Spring Boot REST API that turns rough prompts and existing email content into polished, natural email messages using Google Gemini.

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-ready-blue?logo=docker&logoColor=white)](https://www.docker.com/)
[![License](https://img.shields.io/badge/license-not%20specified-lightgrey)](#license)

## ✨ Features

- Generate a concise reply to an existing email
- Compose a complete new email from a natural-language prompt
- Customize the email tone, including professional, friendly, or formal
- Call Google Gemini through Spring WebFlux `WebClient`
- Return only the email body or subject-plus-body—without unwanted Markdown
- Validate missing email content and prompts
- Support cross-origin requests for frontend integrations
- Run locally with Maven or through Docker

## 🛠️ Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.1.1
- **AI provider:** Google Gemini
- **HTTP client:** Spring WebFlux / `WebClient`
- **JSON:** Jackson
- **Boilerplate reduction:** Lombok
- **Build tool:** Maven
- **Container:** Docker with Eclipse Temurin 21

## 🧭 Project Structure

```text
src/
├── main/
│   ├── java/com/jeevan/Smart_email_assistant/
│   │   ├── SmartEmailAssistantApplication.java  # Spring Boot entry point
│   │   ├── EmailGeneratorController.java        # REST API endpoints
│   │   ├── EmailGeneratorService.java           # Prompts and Gemini integration
│   │   ├── AppConfig.java                       # WebClient configuration
│   │   ├── EmailRequest.java                    # Reply request model
│   │   └── ComposeRequest.java                  # Compose request model
│   └── resources/
│       └── application.properties               # Gemini configuration
└── test/
    └── java/com/jeevan/Smart_email_assistant/
        └── SmartEmailAssistantApplicationTests.java
```

The controller receives HTTP requests and delegates work to the email generator service. The service builds a carefully constrained Gemini prompt, sends it with `WebClient`, and extracts the generated text from the API response.

## 🔌 API Endpoints

Base URL:

```text
http://localhost:8080/api/email
```

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/email/generate` | Generate a reply to an existing email |
| `POST` | `/api/email/compose` | Compose a new email |

### Generate an Email Reply

**Request:**

```bash
curl -X POST http://localhost:8080/api/email/generate \
  -H "Content-Type: application/json" \
  -d '{
    "emailContent": "Thanks for your feedback. Can we move the meeting to Friday?",
    "tone": "friendly"
  }'
```

**Response:**

```text
Hi,

Absolutely, Friday works for me. Thank you for checking!

Best regards
```

### Compose a New Email

**Request:**

```bash
curl -X POST http://localhost:8080/api/email/compose \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Ask my manager for two days of leave next month for a family event",
    "tone": "professional"
  }'
```

**Response:**

```text
Subject: Request for Leave

Dear [Manager's Name],

I am writing to request two days of leave next month for a family event. Please let me know if you need any additional information.

Thank you for your consideration.

Best regards,
[Your Name]
```

## ⚙️ Configuration

Create the following environment variables before starting the application:

| Variable | Required | Description |
|---|---:|---|
| `GEMINI_API_KEY` | Yes | Google Gemini API key |
| `GEMINI_API_URL` | Yes | Gemini API base URL |
| `GEMINI_API_MODEL` | No | Gemini model name; defaults to `gemini-3.5-flash-lite` |

### Linux and macOS

```bash
export GEMINI_API_KEY="your-gemini-api-key"
export GEMINI_API_URL="https://generativelanguage.googleapis.com"
export GEMINI_API_MODEL="gemini-3.5-flash-lite"
```

### Windows PowerShell

```powershell
$env:GEMINI_API_KEY="your-gemini-api-key"
$env:GEMINI_API_URL="https://generativelanguage.googleapis.com"
$env:GEMINI_API_MODEL="gemini-3.5-flash-lite"
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven 3.10+ or the included Maven Wrapper
- A Google Gemini API key

### Clone and Run Locally

```bash
git clone https://github.com/ssinghjeevan143/smart-email-assistant-backend.git
cd smart-email-assistant-backend
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application starts on port `8080` by default.

### Run Tests

```bash
./mvnw test
```

The current test suite includes a Spring context loading test.

## 🐳 Docker

### Build the Image

```bash
docker build -t smart-email-assistant-backend .
```

### Run the Container

```bash
docker run --rm -p 8080:8080 \
  -e GEMINI_API_KEY="your-gemini-api-key" \
  -e GEMINI_API_URL="https://generativelanguage.googleapis.com" \
  -e GEMINI_API_MODEL="gemini-3.5-flash-lite" \
  smart-email-assistant-backend
```

To use a custom application port:

```bash
docker run --rm -p 9090:9090 \
  -e PORT=9090 \
  -e GEMINI_API_KEY="your-gemini-api-key" \
  -e GEMINI_API_URL="https://generativelanguage.googleapis.com" \
  smart-email-assistant-backend
```

The Docker build uses Maven 3.9 with Java 21, copies the JAR into an Eclipse Temurin 21 JRE image, and exposes port `8080`.

## 🔐 Security Notes

- Never commit Gemini API keys or other secrets
- Use environment variables or a secrets manager in deployed environments
- Restrict `@CrossOrigin` behavior to trusted frontend domains before production deployment
- Consider rate limiting and authentication for public API deployments

## 🧪 Example Requests

### Friendly Reply

```bash
curl -X POST http://localhost:8080/api/email/generate \
  -H "Content-Type: application/json" \
  -d '{"emailContent":"Are you available for a quick call tomorrow?","tone":"friendly"}'
```

### Formal Email

```bash
curl -X POST http://localhost:8080/api/email/compose \
  -H "Content-Type: application/json" \
  -d '{"prompt":"Write a formal thank-you email after a job interview","tone":"formal"}'
```

## 🗺️ Roadmap

Potential improvements for future releases:

- Add API authentication
- Add request and response logging
- Support multiple AI providers
- Add persistent prompt history
- Add streaming responses
- Improve automated test coverage
- Add OpenAPI/Swagger documentation
- Add frontend integration documentation

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Open a pull request

```bash
git checkout -b feature/your-feature
```

## License

No license file is currently included. Add one before distributing or reusing the project commercially.
