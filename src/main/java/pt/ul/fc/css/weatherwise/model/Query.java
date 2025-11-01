package pt.ul.fc.css.weatherwise.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Query {
    private String autor;
    private String localidade;
    private LocalDateTime dateTime;

    public Query(String autor, String localidade, LocalDateTime dateTime) {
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

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getDateTimeFormatted() {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
        return dateTime.format(formatter);
    }
}
