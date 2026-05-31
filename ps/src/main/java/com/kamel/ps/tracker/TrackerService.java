package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;
import com.kamel.ps.tracker.model.ProblemRecord;
import com.kamel.ps.tracker.model.ReviewGrade;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class TrackerService {
    private final Path projectRoot;
    private final ProblemRegistry registry;
    private final LocalDate today;

    public TrackerService(Path projectRoot, LocalDate today) throws Exception {
        this.projectRoot = projectRoot;
        this.today = today;
        this.registry = new ProblemRegistry(projectRoot);
        registry.load();
        registry.syncFromFolders();
    }

    public Path getProjectRoot() {
        return projectRoot;
    }

    public void add(String url, Difficulty difficulty, String leetcodeNumber) throws Exception {
        UrlParser.ParsedUrl parsed = UrlParser.parse(url);
        if (registry.exists(parsed.id())) {
            throw new IllegalStateException("Problem already tracked: " + parsed.id()
                    + " at " + registry.findById(parsed.id()).orElseThrow().getFolderPath());
        }

        String folderName = parsed.platform() == Platform.LEETCODE && leetcodeNumber != null
                ? UrlParser.buildFolderName(leetcodeNumber, parsed.slug())
                : parsed.slug();

        ProblemRecord record = new ProblemRecord();
        record.setId(parsed.id());
        record.setTitle(parsed.title());
        record.setUrl(url);
        record.setPlatform(parsed.platform());
        record.setDifficulty(difficulty);
        record.setSolvedAt(today);
        record.setTimeComplexity("TBD");
        record.setSpaceComplexity("TBD");
        record.setFolderPath(ProblemScaffolder.folderPath(parsed.platform(), difficulty, folderName));

        SpacedRepetition.initializeNewProblem(record, today);
        registry.add(record);
        ProblemScaffolder.scaffold(projectRoot, record);
        registry.writeMetadataYaml(record);
        registry.save();
        regenerate();
    }

    public StatsCalculator.Stats stats() {
        return StatsCalculator.compute(registry.getProblems(), today);
    }

    public void recordReview(String problemId, ReviewGrade grade) throws Exception {
        ProblemRecord record = registry.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));
        SpacedRepetition.applyReview(record, grade, today);
        registry.writeMetadataYaml(record);
        registry.save();
        regenerate();
    }

    public void regenerate() throws Exception {
        List<ProblemRecord> problems = registry.getProblems();
        StatsCalculator.Stats stats = StatsCalculator.compute(problems, today);
        ReadmeGenerator.generate(projectRoot, stats, problems);
    }

    /**
     * Full publish step after solving: sync metadata.yml → registry, then stats + charts + README.
     */
    public StatsCalculator.Stats finishSubmit() throws Exception {
        registry.syncAllFromMetadata();
        regenerate();
        return stats();
    }

    public ProblemRegistry getRegistry() {
        return registry;
    }
}
