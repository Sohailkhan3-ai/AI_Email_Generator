package com.email.Email_Generator.EmailApp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.util.retry.Retry;
import java.time.Duration;

import java.util.Map;

@Service

public  class EmailGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(EmailGeneratorService.class);
    private final WebClient webClient;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public EmailGeneratorService(WebClient.Builder webClientBuilder){
        this.webClient = webClientBuilder.build();
    }

    public String generateEmailReply(EmailRequest emailRequest){

        //Built a prompt here
        try {


            String prompt = buildPrompt(emailRequest);

            // craft a request

            Map<String, Object> requestBody = Map.of(
                    "contents", new Object[]{
                            Map.of("parts", new Object[]{
                                    Map.of("text", prompt)

                            })
                    }
            );

            //Do request and get response

            String response = webClient.post()
                    .uri(geminiApiUrl + geminiApiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                            .filter(e -> e instanceof WebClientResponseException w
                                    && (w.getStatusCode().value() == 503 || w.getStatusCode().value() == 429))
                            .onRetryExhaustedThrow((spec, signal) -> signal.failure()))
                    .block();



            // Extract Response and Return

            return extractResponseContent(response);

        } catch (WebClientResponseException e) {
            String errorBody = e.getResponseBodyAsString();
            logger.error("Gemini API returned {}: {}", e.getStatusCode(), errorBody);
            return "Error calling Gemini API (" + e.getStatusCode() + "): " + errorBody;
        } catch (Exception e) {
            logger.error("Error calling Gemini API", e);
            return "Error calling Gemini API: " + e.getMessage();
        }


    }

    private String extractResponseContent(String response) {

        try{

            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e){
            return "Error processing request : " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a professional email reply for the following email content. Please don't genrate a subject line here");

        if(emailRequest.getTone() != null  && !emailRequest.getTone().isEmpty()){
            prompt.append("Use a").append(emailRequest.getTone()).append(" tone.");
        }
        prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());

        return prompt.toString();
    }
}

