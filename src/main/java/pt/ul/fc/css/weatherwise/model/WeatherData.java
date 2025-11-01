package pt.ul.fc.css.weatherwise.model;

public class WeatherData {
    private String localidade;
    private String condicao;
    private Double temperatura;

    public WeatherData(String localidade, String condicao, Double temperatura) { ;
        this.localidade = localidade;
        this.condicao = condicao;
        this.temperatura = temperatura;
    }

    public String getLocalidade() {
        return localidade;
    }

    public String getCondicao() {
        return condicao;
    }

    public Double getTemperatura() {
        return temperatura;
    }
}
