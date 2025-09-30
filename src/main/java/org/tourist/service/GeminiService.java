package org.tourist.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.tourist.dto.GeminiDto;
import org.tourist.dto.Root;
import org.tourist.dto.Root1;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;



@Service
//@RequiredArgsConstructor
public class GeminiService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Value("${gemini.api.url}")
    private String GeminiURL;

    @Value("${GOOGLE_API_KEY}")
    private String Gemini_API;

    @Value("${google.api.key:}")
    private String googleApiKey;

    @Value("${google.api.cx:}")
    private String googleCx;

    private static final String LOCATION_PROMPT =
            "For the place '%s' give me ONLY the following lines (no extra text):\n" +
                    "Country: <country name>\n" +
                    "Region: <region / state / province name>\n" +
                    "Best Season: <Spring|Summer|Fall|Winter|Year‑round>\n" +
                    "Do NOT add any other words, markdown or explanations.";

    public static String buildTravelDescription(String place) {
        return String.format(
                "First generate a title, then write a friendly, engaging travel description of 200–300 words for '%s'. " +
                        "Highlight its top tourist spots, natural beauty, and cultural charm. " +
                        "Praise the destination in a warm, inviting tone that makes readers want to visit. Mention there Food culture. Where this place located like region, district and state even country of that place and also add one paragraph to add budget according",
                place
        );
    }

    public String generateReply(String place) {
        String prompt = buildTravelDescription(place);

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 400
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = GeminiURL
                + "?key=" + Gemini_API;

        HttpEntity<String> entity;
        try {
            entity = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON error", e);
        }

        String response = restTemplate.postForObject(url, entity, String.class);
        GeminiDto gemini = new GeminiDto();

        gemini.setDescription(extractResponseContent(response));
        return gemini.toString();
    }


    public Map<String, String> generateLocationDetails(String place) {
        String prompt = String.format(LOCATION_PROMPT, place);

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.3,          // low temperature → stable format
                        "maxOutputTokens", 150
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = GeminiURL + "?key=" + Gemini_API;
        HttpEntity<String> entity;
        try {
            entity = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to build Gemini request", e);
        }

        String rawResponse = restTemplate.postForObject(url, entity, String.class);
        String content = extractResponseContent(rawResponse);

        // ---- Parse the simple “Key: Value” lines ----
        Map<String, String> result = new HashMap<>();
        if (content != null) {
            String[] lines = content.split("\\r?\\n");
            for (String line : lines) {
                if (line.startsWith("Country:")) {
                    result.put("country", line.substring("Country:".length()).trim());
                } else if (line.startsWith("Region:")) {
                    result.put("region", line.substring("Region:".length()).trim());
                } else if (line.startsWith("Best Season:")) {
                    result.put("bestSeason", line.substring("Best Season:".length()).trim());
                }
            }
        }

        // ---- Default fall‑backs (never return null) ----
        result.putIfAbsent("country", "Unknown");
        result.putIfAbsent("region", "Unknown");
        result.putIfAbsent("bestSeason", "Year‑round");
        return result;
    }

//    private String extractResponseContent(String response) {
//        try {
//            Root1 root = objectMapper.readValue(response, Root1.class);
//            return root.getCandidates().get(0).content.getParts().get(0).getText();
//        } catch (Exception e) {
//            return "Error processing message: " + e.getMessage();
//        }
//    }

    private String extractResponseContent(String response) {
        try {
            Root1 root = objectMapper.readValue(response, Root1.class);
            return root.getCandidates().get(0).getContent().getParts().get(0).getText();
        } catch (Exception e) {
            return "Error processing message: " + e.getMessage();
        }
    }




    public List<String> fetchImagesFromGoogle(String location) {

        if (googleApiKey == null || googleApiKey.isBlank() || googleCx == null || googleCx.isBlank()) {
            return Collections.emptyList();
        }
        String url = "https://www.googleapis.com/customsearch/v1?q=" + location
                + "&cx=" + googleCx
                + "&key=" + googleApiKey
                + "&searchType=image&num=10";


        Map resp = restTemplate.getForObject(url, HashMap.class);
        List<String> images = new ArrayList<>();
        if (resp != null && resp.containsKey("items")) {
            List<Map> items = (List<Map>) resp.get("items");
            for (Map item : items) {
                Object link = item.get("link");
                if (link != null) images.add(link.toString());
            }
        }
        // custom Ways to consume Api
//        Root resp = restTemplate.getForObject(url, Root.class);
//        List<String> images = new ArrayList<>();
//        if (resp != null && resp.containsKey("items")) {
//            List<Map> items = (List<Map>) resp.get("items");
//            for (Map item : items) {
//                Object link = item.get("link");
//                if (link != null) images.add(link.toString());
//            }
//        }
        return images;
    }

//    private String buildPrompt(GeminiDto emailRequest) {
//        StringBuilder prompt = new StringBuilder();
//        String
//        prompt.append("Generate a professional email reply for the following content. Please don't generate the subject line ");
//        if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()){
//            prompt.append("Use a").append(emailRequest.getTone()).append(" tone.");
//        }
//        prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());
//        return prompt.toString();
//    }


    //    public String generateText(String place){
////     String Url = GeminiURL+"?key="+Gemini_API;
//        String prompt = buildTravelDescription(place);
//        GenerateContentResponse response =
//                client.models.generateContent(
//                        "gemini-2.5-flash",
//                        prompt,
//                        null);
//
//       return response.text();
//    }
}
