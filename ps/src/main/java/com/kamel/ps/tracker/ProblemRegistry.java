package com.kamel.ps.tracker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;
import com.kamel.ps.tracker.model.ProblemRecord;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProblemRegistry {
    private static final Type LIST_TYPE = new TypeToken<List<ProblemRecord>>() {
    }.getType();

    private final Path projectRoot;
    private final Path registryFile;
    private final Gson gson;
    private List<ProblemRecord> problems = new ArrayList<>();

    public ProblemRegistry(Path projectRoot) {
        this.projectRoot = projectRoot;
        this.registryFile = projectRoot.resolve("tracker").resolve("problems.json");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
    }

    public Path getProjectRoot() {
        return projectRoot;
    }

    public List<ProblemRecord> getProblems() {
        return List.copyOf(problems);
    }

    public void load() throws IOException {
        if (!Files.exists(registryFile)) {
            Files.createDirectories(registryFile.getParent());
            problems = new ArrayList<>();
            save();
            return;
        }
        String json = Files.readString(registryFile, StandardCharsets.UTF_8);
        if (json.isBlank()) {
            problems = new ArrayList<>();
            return;
        }
        List<ProblemRecord> loaded = gson.fromJson(json, LIST_TYPE);
        problems = loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
        problems.sort(Comparator.comparing(ProblemRecord::getSolvedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
    }

    public void save() throws IOException {
        Files.createDirectories(registryFile.getParent());
        Files.writeString(registryFile, gson.toJson(problems), StandardCharsets.UTF_8);
    }

    public Optional<ProblemRecord> findById(String id) {
        return problems.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public boolean exists(String id) {
        return findById(id).isPresent();
    }

    public void add(ProblemRecord record) {
        if (exists(record.getId())) {
            throw new IllegalStateException("Problem already exists: " + record.getId());
        }
        problems.add(record);
        problems.sort(Comparator.comparing(ProblemRecord::getSolvedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
    }

    /** Imports new problems from disk; does not update existing registry entries. */
    public void syncFromFolders() throws IOException {
        walkMetadataFiles(this::importMetadataIfMissing);
    }

    /**
     * Merges every metadata.yml into problems.json (add new + update existing).
     * Call before regenerating README and charts on submit.
     */
    public void syncAllFromMetadata() throws IOException {
        walkMetadataFiles(this::mergeMetadataIntoRegistry);
        problems.sort(Comparator.comparing(ProblemRecord::getSolvedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        save();
    }

    private void walkMetadataFiles(java.util.function.Consumer<Path> action) throws IOException {
        Path problemsDir = projectRoot.resolve("problems");
        if (!Files.exists(problemsDir)) {
            return;
        }
        try (var stream = Files.walk(problemsDir)) {
            stream.filter(p -> p.getFileName().toString().equals("metadata.yml"))
                    .forEach(action);
        }
    }

    @SuppressWarnings("unchecked")
    private void importMetadataIfMissing(Path metadataPath) {
        try {
            ProblemRecord fromDisk = readMetadata(metadataPath);
            if (fromDisk == null || fromDisk.getId() == null || exists(fromDisk.getId())) {
                return;
            }
            SpacedRepetition.initializeNewProblem(fromDisk, LocalDate.now());
            problems.add(fromDisk);
        } catch (Exception ignored) {
            // skip malformed metadata during sync
        }
    }

    @SuppressWarnings("unchecked")
    private void mergeMetadataIntoRegistry(Path metadataPath) {
        try {
            ProblemRecord fromDisk = readMetadata(metadataPath);
            if (fromDisk == null || fromDisk.getId() == null) {
                return;
            }
            Optional<ProblemRecord> existing = findById(fromDisk.getId());
            if (existing.isEmpty()) {
                SpacedRepetition.initializeNewProblem(fromDisk, LocalDate.now());
                problems.add(fromDisk);
                return;
            }
            mergeRecord(existing.get(), fromDisk);
        } catch (Exception ignored) {
            // skip malformed metadata during sync
        }
    }

    private ProblemRecord readMetadata(Path metadataPath) throws IOException {
        Map<String, Object> meta;
        try (Reader reader = Files.newBufferedReader(metadataPath, StandardCharsets.UTF_8)) {
            meta = new Yaml().load(reader);
        }
        if (meta == null) {
            return null;
        }
        String folderPath = projectRoot.relativize(metadataPath.getParent()).toString().replace('\\', '/');
        return mapFromYaml(meta, folderPath);
    }

    private static void mergeRecord(ProblemRecord target, ProblemRecord fromDisk) {
        target.setTitle(fromDisk.getTitle());
        target.setUrl(fromDisk.getUrl());
        target.setPlatform(fromDisk.getPlatform());
        target.setDifficulty(fromDisk.getDifficulty());
        target.setTags(fromDisk.getTags());
        target.setFolderPath(fromDisk.getFolderPath());
        if (fromDisk.getSolvedAt() != null) {
            target.setSolvedAt(fromDisk.getSolvedAt());
        }
        target.setTimeComplexity(fromDisk.getTimeComplexity());
        target.setSpaceComplexity(fromDisk.getSpaceComplexity());
        target.setLastReviewedAt(fromDisk.getLastReviewedAt());
        target.setNextReviewAt(fromDisk.getNextReviewAt());
        target.setReviewCount(fromDisk.getReviewCount());
        target.setEaseFactor(fromDisk.getEaseFactor());
        target.setIntervalDays(fromDisk.getIntervalDays());
        target.setConfidence(fromDisk.getConfidence());
        target.setNotes(fromDisk.getNotes());
        target.setMistakes(fromDisk.getMistakes());
    }

    public void writeMetadataYaml(ProblemRecord record) throws IOException {
        Path folder = projectRoot.resolve(record.getFolderPath());
        Files.createDirectories(folder);

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("id", record.getId());
        meta.put("title", record.getTitle());
        meta.put("url", record.getUrl());
        meta.put("platform", record.getPlatform().name().toLowerCase());
        meta.put("difficulty", record.getDifficulty().name().toLowerCase());
        meta.put("tags", record.getTags());
        meta.put("solvedAt", record.getSolvedAt().toString());
        meta.put("timeComplexity", record.getTimeComplexity() != null ? record.getTimeComplexity() : "TBD");
        meta.put("spaceComplexity", record.getSpaceComplexity() != null ? record.getSpaceComplexity() : "TBD");
        meta.put("lastReviewedAt", record.getLastReviewedAt() != null ? record.getLastReviewedAt().toString() : null);
        meta.put("nextReviewAt", record.getNextReviewAt() != null ? record.getNextReviewAt().toString() : null);
        meta.put("reviewCount", record.getReviewCount());
        meta.put("easeFactor", record.getEaseFactor());
        meta.put("intervalDays", record.getIntervalDays());
        meta.put("confidence", record.getConfidence());
        meta.put("notes", record.getNotes());
        meta.put("mistakes", record.getMistakes());

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);
        Path out = folder.resolve("metadata.yml");
        try (Writer writer = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            yaml.dump(meta, writer);
        }
    }

    @SuppressWarnings("unchecked")
    private static ProblemRecord mapFromYaml(Map<String, Object> meta, String folderPath) {
        ProblemRecord r = new ProblemRecord();
        r.setId(stringVal(meta.get("id")));
        r.setTitle(stringVal(meta.get("title")));
        r.setUrl(stringVal(meta.get("url")));
        r.setPlatform(Platform.fromString(stringVal(meta.get("platform"))));
        r.setDifficulty(Difficulty.fromString(stringVal(meta.get("difficulty"))));
        Object tags = meta.get("tags");
        if (tags instanceof List<?> list) {
            r.setTags(list.stream().map(Object::toString).toList());
        }
        r.setFolderPath(folderPath);
        String solved = stringVal(meta.get("solvedAt"));
        if (solved != null) {
            r.setSolvedAt(LocalDate.parse(solved));
        }
        r.setTimeComplexity(stringVal(meta.get("timeComplexity")));
        r.setSpaceComplexity(stringVal(meta.get("spaceComplexity")));
        String next = stringVal(meta.get("nextReviewAt"));
        if (next != null) {
            r.setNextReviewAt(LocalDate.parse(next));
        }
        String last = stringVal(meta.get("lastReviewedAt"));
        if (last != null) {
            r.setLastReviewedAt(LocalDate.parse(last));
        }
        Object rc = meta.get("reviewCount");
        if (rc instanceof Number n) {
            r.setReviewCount(n.intValue());
        }
        Object ef = meta.get("easeFactor");
        if (ef instanceof Number n) {
            r.setEaseFactor(n.doubleValue());
        }
        Object idays = meta.get("intervalDays");
        if (idays instanceof Number n) {
            r.setIntervalDays(n.intValue());
        }
        Object conf = meta.get("confidence");
        if (conf instanceof Number n) {
            r.setConfidence(n.intValue());
        }
        r.setNotes(stringVal(meta.get("notes")));
        r.setMistakes(stringVal(meta.get("mistakes")));
        return r;
    }

    private static String stringVal(Object o) {
        return o == null ? null : o.toString();
    }
}
