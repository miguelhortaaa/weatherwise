package pt.ul.fc.css.weatherwise.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WeatherDataTest {

  @Test
  void testWeatherDataCreation() {
    WeatherData weatherData = new WeatherData("Lisboa", "Sol", 25.5);

    assertEquals("Lisboa", weatherData.getLocalidade());
    assertEquals("Sol", weatherData.getCondicao());
    assertEquals(25.5, weatherData.getTemperatura(), 0.001);
  }

  @Test
  void testWeatherDataWithNullValues() {
    WeatherData weatherData = new WeatherData(null, null, null);

    assertNull(weatherData.getLocalidade());
    assertNull(weatherData.getCondicao());
    assertNull(weatherData.getTemperatura());
  }
}
