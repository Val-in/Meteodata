import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherApp {
    public static void main(String[] args) throws IOException, InterruptedException {

        double lat = 52.52;
        double lon = 13.405;
        int limit = 7;

        String apiKey = "646fd0e0-063d-49a9-a77e-0faa3a5206dd";

        HttpClient client = HttpClient.newHttpClient();
        String url = String.format("https://api.weather.yandex.ru/v2/forecast?lat=%f&lon=%f&limit=%d", lat, lon, limit);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Yandex-Weather-Key", apiKey)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("Ошибка: получен статус " + response.statusCode());
                System.err.println(response.body());
                return;
            }

        JSONObject json = new JSONObject(response.body());

        int currentTemp = json.getJSONObject("fact").getInt("temp");
        System.out.println("\nТекущая температура: " + currentTemp + "°C");

        JSONArray forecasts = json.getJSONArray("forecasts");
        double sumTemp = 0;
        int count = 0;

        for (int i = 0; i < forecasts.length(); i++) {
            JSONObject day = forecasts.getJSONObject(i);
            JSONObject parts = day.getJSONObject("parts").getJSONObject("day");
            int tempAvg = parts.getInt("temp_avg");
            sumTemp += tempAvg;
            count++;
        }

        double averageTemp = sumTemp / count;
        System.out.println("Средняя температура за " + count + " дня(ей): " + averageTemp + "°C");

        System.out.println("Полный ответ от сервера:\n" + response.body());

        } catch (IOException | InterruptedException e) {
            System.err.println("Ошибка при запросе: " + e.getMessage());
        }
    }
}
