package model;

import util.DynamicArray;
import util.JsonWriter;

public class PersonalDataStore {
    public final DynamicArray<Activity> activities;
    public final DynamicArray<Note> notes;
    public final DynamicArray<SensorReading> sensors;
    public PipelineGraph pipeline;
    public ConstraintProblem constraints;

    public PersonalDataStore() {
        this.activities = new DynamicArray<>();
        this.notes = new DynamicArray<>();
        this.sensors = new DynamicArray<>();
    }

    public String getCombinedNotesText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < notes.size(); i++) {
            if (i > 0) sb.append(" | ");
            Note n = notes.get(i);
            sb.append(n.title).append(": ").append(n.body);
        }
        return sb.toString();
    }

    public String[] getCanonicalSensorNames() {
        return new String[]{
            "HeartRate", "Steps", "SleepDuration", "BodyTemperature",
            "BloodOxygen", "RespirationRate", "CaloriesBurned", "Hydration"
        };
    }

    public int totalSteps() {
        int total = 0;
        for (int i = 0; i < sensors.size(); i++) {
            SensorReading r = sensors.get(i);
            if ("Steps".equalsIgnoreCase(r.sensorName) || "St3ps".equalsIgnoreCase(r.sensorName)) {
                total += (int) Math.round(r.value);
            }
        }
        return total;
    }

    public int totalCalories() {
        int total = 0;
        for (int i = 0; i < activities.size(); i++) {
            total += activities.get(i).calories;
        }
        return total;
    }

    public int totalDurationMin() {
        int total = 0;
        for (int i = 0; i < activities.size(); i++) {
            total += activities.get(i).durationMin;
        }
        return total;
    }

    public double averageHeartRate() {
        double sum = 0;
        int count = 0;
        for (int i = 0; i < sensors.size(); i++) {
            SensorReading r = sensors.get(i);
            if ("HeartRate".equalsIgnoreCase(r.sensorName) || "H3artRate".equalsIgnoreCase(r.sensorName)) {
                sum += r.value;
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    public String toSummaryJson() {
        return "{\"activityCount\":" + activities.size()
                + ",\"noteCount\":" + notes.size()
                + ",\"sensorCount\":" + sensors.size()
                + ",\"totalSteps\":" + totalSteps()
                + ",\"totalCalories\":" + totalCalories()
                + ",\"totalDurationMin\":" + totalDurationMin()
                + ",\"avgHeartRate\":" + JsonWriter.round(averageHeartRate())
                + ",\"canonicalSensors\":" + JsonWriter.stringArray(getCanonicalSensorNames())
                + ",\"javaUtilInEngine\":false}";
    }

    public String toFullJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"summary\":").append(toSummaryJson()).append(",\"activities\":[");
        for (int i = 0; i < activities.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(activities.get(i).toJson());
        }
        sb.append("],\"notes\":[");
        for (int i = 0; i < notes.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(notes.get(i).toJson());
        }
        sb.append("],\"sensors\":[");
        for (int i = 0; i < sensors.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(sensors.get(i).toJson());
        }
        sb.append("],\"pipeline\":").append(pipeline == null ? "null" : pipeline.toJson());
        sb.append(",\"constraints\":").append(constraints == null ? "null" : constraints.toJson());
        sb.append('}');
        return sb.toString();
    }
}
