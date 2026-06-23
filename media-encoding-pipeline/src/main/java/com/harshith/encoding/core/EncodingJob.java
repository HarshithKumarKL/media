package com.harshith.encoding.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The unit of work flowing through the orchestrated pipeline. */
public final class EncodingJob {
    private final String jobId;
    private final String sourceUri;          // where the original media lives
    private volatile JobStatus status = JobStatus.PENDING;
    private MediaMetadata metadata;
    private MediaAsset sourceAsset;
    private final List<MediaAsset> outputs = new ArrayList<>();
    private final Map<String, Long> stepDurationsMs = new LinkedHashMap<>();
    private String error;

    public EncodingJob(String jobId, String sourceUri) {
        this.jobId = jobId;
        this.sourceUri = sourceUri;
    }

    public String jobId() { return jobId; }
    public String sourceUri() { return sourceUri; }
    public JobStatus status() { return status; }
    public void status(JobStatus s) { this.status = s; }
    public MediaMetadata metadata() { return metadata; }
    public void metadata(MediaMetadata m) { this.metadata = m; }
    public MediaAsset sourceAsset() { return sourceAsset; }
    public void sourceAsset(MediaAsset a) { this.sourceAsset = a; }
    public List<MediaAsset> outputs() { return outputs; }
    public void addOutput(MediaAsset a) { outputs.add(a); }
    public Map<String, Long> stepDurationsMs() { return stepDurationsMs; }
    public void recordStep(String name, long ms) { stepDurationsMs.put(name, ms); }
    public String error() { return error; }
    public void error(String e) { this.error = e; }

    @Override public String toString() {
        return "Job " + jobId + " [" + status + "] outputs=" + outputs.size();
    }
}
