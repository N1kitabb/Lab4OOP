package com.example.demo.service;
import com.example.demo.model.Lesson;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ScheduleService {
    private static final int HTTP_OK = 200;
    private static final long CACHE_TTL_MS = 60_000;

    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    private JsonObject cachedSchedule;
    private long lastFetchTime = 0;

    public JsonObject getFullScheduleJson() throws Exception {
        long now = System.currentTimeMillis();
        if (cachedSchedule != null && (now - lastFetchTime) < CACHE_TTL_MS) {
            return cachedSchedule;
        }

        String url = "https://digital.etu.ru/api/mobile/schedule";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "JavaBotApp")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != HTTP_OK) {
            throw new Exception("API вернул код " + response.statusCode());
        }

        cachedSchedule = gson.fromJson(response.body(), JsonObject.class);
        lastFetchTime = now;
        return cachedSchedule;
    }

    public boolean groupExists(String group) throws Exception {
        JsonObject root = getFullScheduleJson();
        return root.has(group);
    }

    public List<Lesson> getLessonsForDay(String group, int dayIndex, int weekType) throws Exception {
        JsonObject root = getFullScheduleJson();

        if (!root.has(group)) {
            return Collections.emptyList();
        }

        JsonObject groupObj = root.getAsJsonObject(group);
        List<Lesson> lessons = new ArrayList<>();

        if (groupObj.has("days")) {
            JsonObject daysObj = groupObj.getAsJsonObject("days");
            String dayKey = String.valueOf(dayIndex);

            if (daysObj.has(dayKey)) {
                JsonObject dayObj = daysObj.getAsJsonObject(dayKey);
                if (dayObj.has("lessons")) {
                    JsonArray lessonsArray = dayObj.getAsJsonArray("lessons");
                    for (JsonElement el : lessonsArray) {
                        JsonObject l = el.getAsJsonObject();

                        int week = l.has("week") ? l.get("week").getAsInt() : 1;
                        if (week != weekType) continue;

                        String start = l.has("start_time") ? l.get("start_time").getAsString() : "";
                        String end = l.has("end_time") ? l.get("end_time").getAsString() : "";
                        String time = start + "-" + end;

                        String name = l.has("name") ? l.get("name").getAsString() : "Без названия";
                        String room = l.has("room") ? l.get("room").getAsString() : "";
                        String teacher = l.has("teacher") ? l.get("teacher").getAsString() : "";

                        lessons.add(new Lesson(time, name, room, teacher, week));
                    }
                }
            }
        }
        return lessons;
    }
}