package storage;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import java.util.function.Consumer;
import model.Activity;
import model.Note;
import model.PersonalDataStore;
import model.SensorReading;
import org.bson.Document;

/** MongoDB storage for the personal records. Algorithm examples remain in the data files. */
public final class MongoDataRepository implements AutoCloseable {
    private final MongoClient client;
    private final MongoDatabase database;

    public MongoDataRepository(String uri, String databaseName) {
        client = MongoClients.create(uri);
        database = client.getDatabase(databaseName);
        try {
            database.runCommand(new Document("ping", 1));
        } catch (RuntimeException e) {
            client.close();
            throw e;
        }
    }

    public void loadInto(PersonalDataStore store) {
        collection("activities").find().sort(Sorts.ascending("_id")).forEach((Consumer<Document>) d ->
            store.activities.add(new Activity(id(d), d.getString("date"), d.getString("name"),
                d.getString("category"), number(d, "durationMin").intValue(),
                number(d, "calories").intValue(), number(d, "intensity").intValue(), d.getString("notes"))));
        collection("notes").find().sort(Sorts.ascending("_id")).forEach((Consumer<Document>) d ->
            store.notes.add(new Note(id(d), d.getString("date"), d.getString("title"), d.getString("body"))));
        collection("sensors").find().sort(Sorts.ascending("_id")).forEach((Consumer<Document>) d ->
            store.sensors.add(new SensorReading(id(d), d.getString("timestamp"), d.getString("sensorName"),
                number(d, "value").doubleValue(), d.getString("unit"), d.getString("status"))));
    }

    public void seedIfEmpty(PersonalDataStore sample) {
        if (collection("activities").countDocuments() == 0) {
            for (int i = 0; i < sample.activities.size(); i++) {
                Activity a = sample.activities.get(i);
                collection("activities").insertOne(withId(Document.parse(a.toJson())));
            }
        }
        if (collection("notes").countDocuments() == 0) {
            for (int i = 0; i < sample.notes.size(); i++)
                collection("notes").insertOne(withId(Document.parse(sample.notes.get(i).toJson())));
        }
        if (collection("sensors").countDocuments() == 0) {
            for (int i = 0; i < sample.sensors.size(); i++)
                collection("sensors").insertOne(withId(Document.parse(sample.sensors.get(i).toJson())));
        }
    }

    /** Accept only the fields belonging to the selected record type. */
    public synchronized int save(String type, Integer requestedId, Document input) {
        MongoCollection<Document> c = collection(type);
        int id;
        if (requestedId == null) {
            Document last = c.find().sort(Sorts.descending("_id")).first();
            id = last == null ? 1 : Math.addExact(id(last), 1);
        } else {
            id = requestedId;
            if (c.find(Filters.eq("_id", id)).first() == null)
                throw new java.util.NoSuchElementException("Record not found");
        }
        Document out = new Document("_id", id);
        switch (type) {
            case "activities":
                out.append("date", required(input, "date")).append("name", required(input, "name"))
                    .append("category", required(input, "category"))
                    .append("durationMin", nonnegativeInt(input, "durationMin"))
                    .append("calories", nonnegativeInt(input, "calories"))
                    .append("intensity", nonnegativeInt(input, "intensity"))
                    .append("notes", optional(input, "notes"));
                break;
            case "notes":
                out.append("date", required(input, "date")).append("title", required(input, "title"))
                    .append("body", required(input, "body"));
                break;
            case "sensors":
                Object value = input.get("value");
                if (!(value instanceof Number) || !Double.isFinite(((Number) value).doubleValue()))
                    throw new IllegalArgumentException("value must be a finite number");
                out.append("timestamp", required(input, "timestamp"))
                    .append("sensorName", required(input, "sensorName"))
                    .append("value", ((Number) value).doubleValue())
                    .append("unit", required(input, "unit")).append("status", required(input, "status"));
                break;
            default: throw new IllegalArgumentException("Unknown collection");
        }
        if (requestedId == null) c.insertOne(out);
        else c.replaceOne(Filters.eq("_id", id), out);
        return id;
    }

    public synchronized void delete(String type, int id) {
        if (collection(type).deleteOne(Filters.eq("_id", id)).getDeletedCount() == 0)
            throw new java.util.NoSuchElementException("Record not found");
    }

    private MongoCollection<Document> collection(String type) {
        if (!"activities".equals(type) && !"notes".equals(type) && !"sensors".equals(type))
            throw new IllegalArgumentException("Unknown collection");
        return database.getCollection(type);
    }

    private static Document withId(Document d) {
        d.put("_id", d.remove("id"));
        return d;
    }
    private static int id(Document d) { return number(d, "_id").intValue(); }
    private static Number number(Document d, String key) {
        Object value = d.get(key);
        if (!(value instanceof Number)) throw new IllegalArgumentException(key + " must be a number");
        return (Number) value;
    }
    private static int nonnegativeInt(Document d, String key) {
        Number n = number(d, key);
        double v = n.doubleValue();
        if (v < 0 || v > Integer.MAX_VALUE || v != Math.floor(v))
            throw new IllegalArgumentException(key + " must be a nonnegative integer");
        return n.intValue();
    }
    private static String required(Document d, String key) {
        String s = optional(d, key);
        if (s.isEmpty()) throw new IllegalArgumentException(key + " is required");
        return s;
    }
    private static String optional(Document d, String key) {
        Object v = d.get(key);
        if (v == null) return "";
        if (!(v instanceof String)) throw new IllegalArgumentException(key + " must be text");
        return ((String) v).trim();
    }
    @Override public void close() { client.close(); }
}
