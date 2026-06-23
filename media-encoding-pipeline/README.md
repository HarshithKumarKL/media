# Media Encoding Pipeline

A compact, cloud-style **media encoding pipeline** in Java that mirrors how a
streaming platform turns a source video into adaptive-bitrate renditions and
publishes their metadata to a catalog. It demonstrates the four concerns a real
encoding-pipeline team owns: **workflow orchestration, metadata publishing,
task prioritization, and catalog management**.

## What it does
- **Workflow orchestration** — an ordered, fail-fast pipeline (`ingest → probe →
  transcode → publish-metadata`) with per-step timing and job status transitions
  (`PENDING → RUNNING → COMPLETED/FAILED`).
- **Real transcoding** — `FfmpegTranscoder` shells out to **ffmpeg** to generate
  an ABR ladder (240p/360p/480p/720p, H.264/MP4); `MediaProbe` uses **ffprobe**
  to extract media metadata (resolution, codec, duration, bitrate).
- **Task prioritization** — `InMemoryPriorityTaskQueue` schedules jobs HIGH →
  NORMAL → LOW, FIFO within a level.
- **Catalog management & metadata publishing** — `PublishMetadataStep` builds a
  `CatalogRecord` (source + renditions + probe metadata) and publishes it via the
  `MetadataPublisher` interface into an in-memory catalog.
- **Cloud-ready abstractions** — `AssetStore` models object storage (S3); the
  `LocalAssetStore` is a drop-in for local dev. Swap in an S3 implementation
  without touching pipeline logic.

## Design
Every collaborator is behind an interface (`Transcoder`, `AssetStore`,
`TaskQueue`, `MetadataPublisher`, `PipelineStep`) and injected via
`PipelineContext` — dependency inversion that keeps the orchestrator and steps
testable and the storage/encoding backends swappable. This is the OO-design and
large-scale-distributed-systems shape the role centers on.

## Run it
Requires **JDK 21** and **ffmpeg/ffprobe** on PATH.

```bash
# With Gradle (recommended)
gradle run                       # generates a sample clip and encodes it
gradle run --args="/path/clip.mp4"
gradle test                      # JUnit 5 suite

# First time, to add the wrapper:  gradle wrapper   (then use ./gradlew)
```

Sample output (one job, four renditions, published to catalog):
```
Processing task-job-1 [HIGH] -> job-1
  status   : COMPLETED
  source   : 1280x720 h264 3.00s 111kbps
  renditions: 4
     - 240p (240p/400kbps/libx264)
     - 360p (360p/800kbps/libx264)
     - 480p (480p/1200kbps/libx264)
     - 720p (720p/2500kbps/libx264)
  catalog  : published 4 renditions
```

## Layout
```
src/main/java/com/harshith/encoding/
  core/      MediaAsset, Rendition, RenditionLadder, MediaMetadata, EncodingJob, JobStatus
  encoding/  Transcoder, FfmpegTranscoder, NoOpTranscoder, MediaProbe
  storage/   AssetStore, LocalAssetStore            (S3-style abstraction)
  queue/     Task, TaskQueue, InMemoryPriorityTaskQueue, Priority
  catalog/   MetadataPublisher, InMemoryCatalog, CatalogRecord
  pipeline/  WorkflowOrchestrator, PipelineStep, PipelineContext, steps/
  Main.java
src/test/java/...   JUnit 5 suite
tools/Verify.java   dependency-free smoke test (runs without Maven Central)
```

## Interview talking points
- **Orchestration tradeoff:** steps are fail-fast and independently timed, so a
  slow or failing stage is isolated and observable — the basis for retries,
  prioritization, and SLA tracking on a real pipeline.
- **Swappability:** `LocalAssetStore` → S3, `NoOpTranscoder` → `FfmpegTranscoder`,
  in-memory catalog → a published metadata topic — all without changing the
  orchestrator. That separation is what lets such systems scale.
- **Next steps:** parallelize rendition transcoding across workers; back the queue
  with SQS and the catalog with a real datastore; add per-rendition retries and a
  dead-letter path; emit metadata to a message bus for the surrounding ecosystem.

## Production swaps (intentional shortcuts)
- Queue and catalog are in-memory — back them with SQS / a datastore.
- Pipeline runs renditions sequentially — fan out across a worker pool.
- `Main` generates a sample clip when no input is given — point it at real media.
