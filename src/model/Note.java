package model;

import util.JsonWriter;

public class Note {
    public final int id;
    public final String date;
    public final String title;
    public final String body;

    public Note(int id, String date, String title, String body) {
        this.id = id;
        this.date = date;
        this.title = title;
        this.body = body;
    }

    public String toJson() {
        return "{\"id\":" + id
                + ",\"date\":" + JsonWriter.escape(date)
                + ",\"title\":" + JsonWriter.escape(title)
                + ",\"body\":" + JsonWriter.escape(body) + "}";
    }
}
