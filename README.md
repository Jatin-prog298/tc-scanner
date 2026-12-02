# T&C Red Flag Scanner

Paste a Terms & Conditions / Privacy Policy URL (or text) and get a 1-10 risk score,
a Safe / Caution / High Risk badge, and the top 3 red flags in plain English.

Stack: Java 17+, Spring Boot 3, Maven, Jsoup, Google Gemini free tier. Everything runs in one project.

## 1. Get a free Gemini API key
https://aistudio.google.com/apikey (no credit card needed)

## 2. Set the key as an environment variable
- Windows (PowerShell): `setx GEMINI_API_KEY "your-key-here"`   then close and reopen the terminal
- Mac/Linux: `export GEMINI_API_KEY="your-key-here"`

## 3. Run
You need JDK 17+ (`java -version`) and Maven 3.9+ (`mvn -version`).

    mvn spring-boot:run

(Optional: generate the Maven Wrapper once with `mvn wrapper:wrapper`, then use `./mvnw spring-boot:run`.)

Open http://localhost:8080

## 4. Test
    mvn test

## Troubleshooting
- "no Gemini API key": env var not visible. Restart the terminal/IDE after setting it.
- HTTP 400/403/404 from AI: wrong key, or the model name is retired. Edit `gemini.model`
  in `src/main/resources/application.properties` to a current free-tier model from AI Studio.
- 429: free-tier rate limit. Wait a minute.
- Site blocks bots / JavaScript-only page: use the "Paste text" tab.
- Port in use: change `server.port` in application.properties.

## Project layout
    src/main/java/com/example/tcscanner/
      controller/  AnalysisController      (POST /api/analyze)
      service/     ScraperService          (Jsoup: URL -> clean text)
                   AiAnalysisService       (Gemini call + JSON parsing)
      model/       AnalyzeRequest, AnalysisResult, RedFlag
      exception/   ApiException, GlobalExceptionHandler
      config/      GeminiProperties
    src/main/resources/static/index.html   (the web page)
    src/main/resources/application.properties
