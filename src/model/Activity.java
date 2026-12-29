package model;

import util.JsonWriter;

public class Activity {
    public final int id;
    public final String date;
    public final String name;
    public final String category;
    public final int durationMin;
    public final int calories;
    public final int intensity;
    public final String notes;

    public Activity(int id, String date, String name, String category,
                    int durationMin, int calories, int intensity, String notes) {
        this.id = id;
        this.date = date;
        this.name = name;
        this.category = category;
        this.durationMin = durationMin;
        this.calories = calories;
        this.intensity = intensity;
        this.notes = notes;
    }

    public String toJson() {
        return "{\"id\":" + id
                + ",\"date\":" + JsonWriter.escape(date)
                + ",\"name\":" + JsonWriter.escape(name)
                + ",\"category\":" + JsonWriter.escape(category)
                + ",\"durationMin\":" + durationMin
                + ",\"calories\":" + calories
                + ",\"intensity\":" + intensity
                + ",\"notes\":" + JsonWriter.escape(notes) + "}";
    }
}
