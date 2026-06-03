package com.resumeanalyzer.resume_analyzer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class GeminiService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    public String analyzeResume(String resumeText, String targetRole) throws IOException, InterruptedException {

        String prompt = "Analyze this resume for someone applying for the role of '" + targetRole + "'. " +
    "Return ONLY a valid JSON object with these fields: " +
    "ats_score (number 0-100), " +
    "skills_found (array of strings), " +
    "missing_skills (array of strings missing for " + targetRole + "), " +
    "role_match_percentage (number 0-100), " +
    "strengths (array of 3 strings), " +
    "improvements (array of 3 strings), " +
    "job_roles (array of 3 suitable job titles), " +
    "courses (array of 3 objects with fields: name (string), platform (string), url (use only these base URLs: https://www.coursera.org/search?query=" + targetRole.replace(" ", "%20") + " for Coursera or https://www.udemy.com/courses/search/?q=" + targetRole.replace(" ", "%20") + " for Udemy or https://www.youtube.com/results?search_query=" + targetRole.replace(" ", "%20") + "+course for YouTube)), " +
    "job_links (array of 3 objects with fields: title (string), company (string), platform (string), url (real working LinkedIn jobs search URL like https://www.linkedin.com/jobs/search/?keywords=" + targetRole.replace(" ", "%20") + ")). " +
    "Make sure all URLs are real and working. " +
    "Resume: " + resumeText.replace("\"", "'").replace("\n", " ").replace("\r", " ");

        String requestBody = "{" +
            "\"model\": \"llama-3.3-70b-versatile\"," +
            "\"messages\": [{" +
            "\"role\": \"user\"," +
            "\"content\": \"" + prompt.replace("\\", "\\\\").replace("\"", "\\\"") + "\"" +
            "}]," +
            "\"temperature\": 0.7" +
            "}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(GROQ_URL))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + apiKey.trim())
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());

        JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();

        if (jsonResponse.has("error")) {
            return "{\"error\": \"" + jsonResponse.get("error").toString() + "\"}";
        }

        String text = jsonResponse
            .getAsJsonArray("choices")
            .get(0).getAsJsonObject()
            .getAsJsonObject("message")
            .get("content").getAsString();

        text = text.replace("```json", "").replace("```", "").trim();
        return text;
    }
}