package com.benchmark.service;

import com.benchmark.model.BenchmarkResult;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class MongoBenchmarkService {

    private final MongoTemplate mongo;
    private static final String COLLECTION = "benchmark";

    public MongoBenchmarkService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public BenchmarkResult benchmarkCreate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                Document doc = new Document("_id", "doc_" + i)
                        .append("value", "data_" + i)
                        .append("index", i);
                mongo.save(doc, COLLECTION);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("CREATE", "MongoDB", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("CREATE", "MongoDB", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkRead(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                Query q = new Query(Criteria.where("_id").is("doc_" + i));
                mongo.findOne(q, Document.class, COLLECTION);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("READ", "MongoDB", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("READ", "MongoDB", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkUpdate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                Query q = new Query(Criteria.where("_id").is("doc_" + i));
                Update u = new Update().set("value", "updated_" + i);
                mongo.updateFirst(q, u, COLLECTION);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("UPDATE", "MongoDB", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("UPDATE", "MongoDB", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkDelete(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                Query q = new Query(Criteria.where("_id").is("doc_" + i));
                mongo.remove(q, COLLECTION);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("DELETE", "MongoDB", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("DELETE", "MongoDB", -1, iterations, "ERROR: " + e.getMessage());
        }
    }
}