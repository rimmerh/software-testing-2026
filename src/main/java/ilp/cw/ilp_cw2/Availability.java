package ilp.cw.ilp_cw2;

import java.time.LocalDate;
import java.time.LocalTime;

public class Availability {
    private String dayOfWeek;
    private String from;
    private String until;

    public Availability() {}
    public Boolean availableAt(LocalDate date, LocalTime time)
    {
        return (date.getDayOfWeek().toString().equals(dayOfWeek) && !time.isAfter(LocalTime.parse(until)) && !time.isBefore(LocalTime.parse(from)));
    }
    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getUntil() {
        return until;
    }

    public void setUntil(String until) {
        this.until = until;
    }
}
