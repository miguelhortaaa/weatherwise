package pt.ul.fc.css.weatherwise.model;

import java.time.LocalDateTime;

import org.springframework.cglib.core.Local;

public class Query {
    private String autor;
    private String localidade;
    private LocalDateTime dateTime;
    private WeatherData weatherData;

    public Query(String autor, String localidade, LocalDateTime dateTime, WeatherData weatherData) {
        this.autor = autor;
        this.localidade = localidade;
        this.dateTime = dateTime;
        this.weatherData = weatherData;
    }

    public String getAutor() {
        return autor;
    }

    public String getLocalidade() {
        return localidade;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public WeatherData getWeatherData() {
        return weatherData;
    }
}
