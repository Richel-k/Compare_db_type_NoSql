package com.benchmark.service;

import com.benchmark.model.BenchmarkResult;
import com.couchbase.client.java.Collection;
import com.couchbase.client.java.json.JsonObject;
import com.couchbase.client.java.kv.MutateInSpec;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CouchbaseBenchmarkService {

    private final Collection collection;

    public CouchbaseBenchmarkService(Collection couchbaseCollection) {
        this.collection = couchbaseCollection;
    }

    public BenchmarkResult benchmarkCreate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                JsonObject content = JsonObject.create()
                        .put("value", "data_" + i)
                        .put("index", i)
                        .put("source", "benchmark");
                collection.upsert("bench_doc_" + i, content);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("CREATE", "Couchbase", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("CREATE", "Couchbase", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkRead(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                collection.get("bench_doc_" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("READ", "Couchbase", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("READ", "Couchbase", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkUpdate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                collection.mutateIn(
                        "bench_doc_" + i,
                        List.of(MutateInSpec.upsert("value", "updated_" + i)));
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("UPDATE", "Couchbase", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("UPDATE", "Couchbase", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkDelete(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                collection.remove("bench_doc_" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("DELETE", "Couchbase", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("DELETE", "Couchbase", -1, iterations, "ERROR: " + e.getMessage());
        }
    }
}