package pt.ul.fc.css.weatherwise.model;

import java.security.Timestamp;

public class Query {
    private String autor;
    private String localidade;
    private Timestamp dateTime;

    public Query(String autor, String localidade, Timestamp dateTime) {
        this.autor = autor;
        this.localidade = localidade;
        this.dateTime = dateTime;
    }

    public String getAutor() {
        return autor;
    }

    public String getLocalidade() {
        return localidade;
    }

    public Timestamp getDateTime() {
        return dateTime;
    }
}
