package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model;

import java.util.List;

public record BatchIngestionResult(int accepted, int rejected, List<ReadingError> errors) {}
