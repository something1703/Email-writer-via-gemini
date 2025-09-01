package com.example.email_writer.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.Objects;

@Service
public class EmailGeneratorService {
    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;
    private final WebClient webClient;

    public EmailGeneratorService(WebClient.Builder webClient) {
        this.webClient = webClient.build();
    }

    public String generateEmailRequest(EmailRequest email){
        String prompt=buildPrompt(email);
        Map<String, Object> requestBody=Map.of(
                "contents" ,new Object[]{
                        Map.of("parts",new Object[]{
                                Map.of("text",prompt)
                        })
                }
        );
       String response= webClient.post().uri(geminiApiUrl+geminiApiKey).header("Content-Type","application/json")
               .bodyValue(requestBody).retrieve().bodyToMono(String.class).block();


        return extractResponseContent(response);
    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper=new ObjectMapper();
            JsonNode json=mapper.readTree(response);
            return json.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        }
        catch (Exception e){
            return e.getMessage();
        }

    }

    private String buildPrompt(EmailRequest email) {
        StringBuilder prompt=new StringBuilder();
        prompt.append("Generate a profession email for the following email content and please dont generate a subject line, i will be giving the tone for the mail too and donot give me any options, just one options and no like give me any scope of improvemtns , a ready to send email with like some content to fill in just thats it and also dont tell me what you thinlk ,a simple straightforward thing which is ready to send, thanks bro and donot give your extra input just the mail reply\n");
        if(email.getTone()!=null && !email.getTone().trim().isEmpty()){
            prompt.append("set the tone of the email as").append(email.getTone()).append("tone");
        }
        prompt.append("\nOriginal email content:").append(email.getEmailContent());
        return prompt.toString();
    }

}
