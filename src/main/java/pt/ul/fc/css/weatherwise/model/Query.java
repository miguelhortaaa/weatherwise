package pt.ul.fc.css.weatherwise.model;

public class Query {
    private String autor;
    private String localidade;
    private String dateTime;
    private WeatherData weatherData;

    public Query(String autor, String localidade, String dateTime, WeatherData weatherData) {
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

    public String getDateTime() {
        return dateTime;
    }

    public WeatherData getWeatherData() {
        return weatherData;
    }
}
