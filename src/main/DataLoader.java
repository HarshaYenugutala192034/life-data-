package main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import model.Activity;
import model.ConstraintProblem;
import model.Note;
import model.PersonalDataStore;
import model.PipelineGraph;
import model.SensorReading;
import util.DynamicArray;

public class DataLoader {

    public static PersonalDataStore loadAll(String dataDir) throws IOException {
        PersonalDataStore store = new PersonalDataStore();
        loadActivities(new File(dataDir, "activities.txt"), store);
        loadNotes(new File(dataDir, "notes.txt"), store);
        loadSensors(new File(dataDir, "sensors.txt"), store);
        store.pipeline = loadPipeline(new File(dataDir, "pipeline.txt"));
        store.constraints = loadConstraints(new File(dataDir, "constraints.txt"));
        return store;
    }

    private static void loadActivities(File file, PersonalDataStore store) throws IOException {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|");
                if (p.length >= 8) {
                    store.activities.add(new Activity(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(), p[2].trim(), p[3].trim(),
                        Integer.parseInt(p[4].trim()),
                        Integer.parseInt(p[5].trim()),
                        Integer.parseInt(p[6].trim()),
                        p[7].trim()
                    ));
                }
            }
        }
    }

    private static void loadNotes(File file, PersonalDataStore store) throws IOException {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|", 4);
                if (p.length >= 4) {
                    store.notes.add(new Note(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(), p[2].trim(), p[3].trim()
                    ));
                }
            }
        }
    }

    private static void loadSensors(File file, PersonalDataStore store) throws IOException {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|");
                if (p.length >= 6) {
                    store.sensors.add(new SensorReading(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(), p[2].trim(),
                        Double.parseDouble(p[3].trim()),
                        p[4].trim(), p[5].trim()
                    ));
                }
            }
        }
    }

    private static PipelineGraph loadPipeline(File file) throws IOException {
        int nodes = 0, source = 0, sink = 0;
        String[] labels = new String[0];
        DynamicArray<PipelineGraph.EdgeDef> edges = new DynamicArray<>();
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    String[] p = line.split("\\|");
                    String tag = p[0].trim();
                    if ("NODES".equals(tag)) nodes = Integer.parseInt(p[1].trim());
                    else if ("LABELS".equals(tag)) labels = p[1].trim().split(",");
                    else if ("SOURCE".equals(tag)) source = Integer.parseInt(p[1].trim());
                    else if ("SINK".equals(tag)) sink = Integer.parseInt(p[1].trim());
                    else if ("EDGE".equals(tag) && p.length >= 5) {
                        edges.add(new PipelineGraph.EdgeDef(
                            Integer.parseInt(p[1].trim()),
                            Integer.parseInt(p[2].trim()),
                            Integer.parseInt(p[3].trim()),
                            Integer.parseInt(p[4].trim())
                        ));
                    }
                }
            }
        }
        return new PipelineGraph(nodes, labels, source, sink, edges);
    }

    private static ConstraintProblem loadConstraints(File file) throws IOException {
        String[] vars = new String[0];
        DynamicArray<int[]> clauses = new DynamicArray<>();
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    String[] p = line.split("\\|");
                    if ("VARS".equals(p[0].trim())) {
                        vars = p[1].trim().split(",");
                    } else if ("CLAUSE".equals(p[0].trim())) {
                        int[] c = new int[p.length - 1];
                        for (int i = 1; i < p.length; i++) c[i - 1] = Integer.parseInt(p[i].trim());
                        clauses.add(c);
                    }
                }
            }
        }
        return new ConstraintProblem(vars, clauses);
    }
}
