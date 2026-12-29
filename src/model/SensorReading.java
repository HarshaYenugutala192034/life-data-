package model;

import util.JsonWriter;

public class SensorReading {
    public final int id;
    public final String timestamp;
    public final String sensorName;
    public final double value;
    public final String unit;
    public final String status;

    public SensorReading(int id, String timestamp, String sensorName,
                         double value, String unit, String status) {
        this.id = id;
        this.timestamp = timestamp;
        this.sensorName = sensorName;
        this.value = value;
        this.unit = unit;
        this.status = status;
    }

    public String toJson() {
        return "{\"id\":" + id
                + ",\"timestamp\":" + JsonWriter.escape(timestamp)
                + ",\"sensorName\":" + JsonWriter.escape(sensorName)
                + ",\"value\":" + JsonWriter.round(value)
                + ",\"unit\":" + JsonWriter.escape(unit)
                + ",\"status\":" + JsonWriter.escape(status) + "}";
    }
}
