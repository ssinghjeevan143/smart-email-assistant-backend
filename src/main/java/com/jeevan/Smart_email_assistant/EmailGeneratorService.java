package com.jeevan.Smart_email_assistant;


import java.util.*;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailGeneratorService {

    private final WebClient webClient;
    private final String apiKey;
    private final String model;

    public EmailGeneratorService(WebClient.Builder webClientBuilder,
                                 @Value("${gemini.api.url}") String baseUrl,
                                 @Value("${gemini.api.key}") String geminiApiKey,
                                 @Value("${gemini.api.model:gemini-3.5-flash-lite}") String model) {
        this.apiKey = geminiApiKey;
        this.model = model;
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();

    }


    public String generateEmailReply(EmailRequest emailRequest) {
        if(emailRequest.getEmailContent() == null || emailRequest.getEmailContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email Content is Required");

        }
        return callGemini(buildReplyPrompt(emailRequest));
    }


    public String composeEmail(ComposeRequest composeRequest) {
        if(composeRequest.getPrompt() == null || composeRequest.getPrompt().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prompt is Required");
        }
        return callGemini(buildComposePrompt(composeRequest));
    }


//----------------- Gemini api call------------------
    public String callGemini(String prompt) {
        // Build the body as objects so the prompt (newlines, quotes) is JSON-escaped correctly
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)))));


        String response = webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/v1beta/models/" + model + ":generateContent")
                        .build())
                .header("x-goog-api-key", apiKey)
                .header("content-type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractResponseContent(response);

    }
// EXTRACTING TEXT FROM THE RESPONSE
    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asString();
        }catch (Exception e){
            throw new RuntimeException("Error parsing response" + e);
        }
    }

    //---------------------PROMPTS---------------------

    private String toneOrDefault(String tone) {
        return (tone == null || tone.isBlank()) ? "professional" : tone.trim();
    }


    // Reply to email
    private String buildReplyPrompt(EmailRequest emailRequest) {
        return "Write exactly one reply to the mail below.\n\n"
                +"Tone: " + toneOrDefault(emailRequest.getTone()) + ".\n\n"
                +"Rules:\n"
                + "- Give only a single reply. Do not offer options, alternatives or variations.\n"
                + "- Do not add any introduction, explanation, notes or commentary.\n"
                + "- Do not write a subject line.\n"
                + "- Output only the email body, starting with the greeting and ending with the sign-off.\n"
                + "- Do not use markdown formatting.\n\n"
                + "Original email:\n"
                + emailRequest.getEmailContent();
    }


    // compose email
    private String buildComposePrompt(ComposeRequest composeRequest) {
        return "Write exactly ONE new email based on the request below.\n\n"
                + "Tone: " + toneOrDefault(composeRequest.getTone()) + ".\n\n"
                + "Rules:\n"
                + "- The first line must be \"Subject: \" followed by a short, clear subject.\n"
                + "- Then a blank line, then the email body, starting with a greeting and ending with a sign-off.\n"
                + "- Give only a single email. Do not offer options, alternatives or variations.\n"
                + "- Do not add any introduction, explanation, notes or commentary before or after the email.\n"
                + "- Do not invent specific facts such as names, dates or numbers that the request does not give. "
                + "Where one is needed, use a short placeholder in square brackets, like [Manager's Name], [Start Date] or [Your Name].\n"
                + "- Keep it concise and natural, the way a real person would write it.\n"
                + "- Do not use markdown formatting.\n\n"
                + "Request:\n"
                + composeRequest.getPrompt();
    }
}
