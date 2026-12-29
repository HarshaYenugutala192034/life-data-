package storage;

import main.DataLoader;
import model.PersonalDataStore;
import org.bson.Document;

/** Coordinates file-based examples and optional MongoDB persistence. */
public final class LifeDataService implements AutoCloseable {
    private final PersonalDataStore examples;
    private final MongoDataRepository mongo;

    private LifeDataService(PersonalDataStore examples, MongoDataRepository mongo) {
        this.examples = examples;
        this.mongo = mongo;
    }

    public static LifeDataService open(String dataDir) throws Exception {
        PersonalDataStore sample = DataLoader.loadAll(dataDir);
        if ("file".equalsIgnoreCase(System.getenv("LIFEDATA_STORAGE")))
            return new LifeDataService(sample, null);
        String uri = env("MONGODB_URI", "mongodb://localhost:27017");
        MongoDataRepository mongo = new MongoDataRepository(uri, env("MONGODB_DATABASE", "lifedata"));
        try {
            if ("true".equalsIgnoreCase(System.getenv("LIFEDATA_SEED"))) mongo.seedIfEmpty(sample);
            // Check the stored records at startup.
            LifeDataService service = new LifeDataService(sample, mongo);
            service.load();
            return service;
        } catch (RuntimeException e) {
            mongo.close();
            throw e;
        }
    }

    public static LifeDataService files(PersonalDataStore store) {
        return new LifeDataService(store, null);
    }

    public PersonalDataStore load() {
        if (mongo == null) return examples;
        PersonalDataStore store = new PersonalDataStore();
        store.pipeline = examples.pipeline;
        store.constraints = examples.constraints;
        mongo.loadInto(store);
        return store;
    }

    public String mode() { return mongo == null ? "file" : "mongodb"; }
    public boolean writable() { return mongo != null; }
    public int save(String type, Integer id, Document input) {
        if (mongo == null) throw new UnsupportedOperationException("File mode is read-only");
        return mongo.save(type, id, input);
    }
    public void delete(String type, int id) {
        if (mongo == null) throw new UnsupportedOperationException("File mode is read-only");
        mongo.delete(type, id);
    }
    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
    @Override public void close() { if (mongo != null) mongo.close(); }
}
