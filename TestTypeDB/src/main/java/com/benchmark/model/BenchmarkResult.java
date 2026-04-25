package com.benchmark.model;

public class BenchmarkResult {
    private String operation; // CREATE, READ, UPDATE, DELETE
    private String database; // Redis, MongoDB
    private long durationMs; // durée en millisecondes
    private int iterations; // nombre d'opérations testées
    private String status; // SUCCESS / ERROR

    // Constructeur
    public BenchmarkResult(String operation, String database,
            long durationMs, int iterations, String status) {
        this.operation = operation;
        this.database = database;
        this.durationMs = durationMs;
        this.iterations = iterations;
        this.status = status;
    }

    // Getters
    public String getOperation() {
        return operation;
    }

    public String getDatabase() {
        return database;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public int getIterations() {
        return iterations;
    }

    public String getStatus() {
        return status;
    }
}