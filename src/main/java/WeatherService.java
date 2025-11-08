import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherService {

    private static final String API_KEY = "4ccc5344-c000-4802-b11f-28afad27f060";
    private static final String BASE_URL = "https://api.weather.yandex.ru/v2/forecast";

    public static void main(String[] args) {
        try {
            var lat = 55.75;
            var lon = 37.62;
            var limit = 7;

            var jsonResponse = getWeatherData(lat, lon, limit);

            System.out.println("Full JSON response:");
            System.out.println(jsonResponse);
            System.out.println();

            var weatherData = new JSONObject(jsonResponse);

            var currentTemp = weatherData.getJSONObject("fact").getInt("temp");
            System.out.println("Current temperature: " + currentTemp + " C");
            System.out.println();

            var avgTemp = calculateAverageTemperature(weatherData, limit);
            System.out.println("Average forecast temperature:");
            System.out.println("\tNumber of days for calculation: " + limit);
            System.out.printf("\tAverage temperature fo %d days: %.2f C%n", limit, avgTemp);

        } catch (Exception e) {
            System.err.println("Error getting weather data:");
            e.printStackTrace();
        }
    }

    private static String getWeatherData(double lat, double lon, int limit) throws Exception {
        var urlString = BASE_URL + "?lat=" + lat + "&lon=" + lon + "&limit=" + limit;
        var url = new URL(urlString);

        var connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("X-Yandex-Weather-Key", API_KEY);

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("HTTP error code: " + responseCode);
        }

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getInputStream())
        );
        var response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        connection.disconnect();

        return response.toString();
    }

    private static double calculateAverageTemperature(JSONObject weatherData, int limit) {
        var forecasts = weatherData.getJSONArray("forecasts");
        var sum = 0.;
        var daysToProcess = Math.min(limit, forecasts.length());

        System.out.println("Average forecast temperature day by day:");

        for (int i = 0; i < daysToProcess; i++) {
            var forecast = forecasts.getJSONObject(i);
            var parts = forecast.getJSONObject("parts");
            var day = parts.getJSONObject("day");

            var tempAvg = day.getInt("temp_avg");
            sum += tempAvg;

            System.out.printf("\t%s: %d C\n", forecast.getString("date"), tempAvg);
        }

        System.out.println();

        return daysToProcess > 0 ? sum / daysToProcess : 0;
    }
}