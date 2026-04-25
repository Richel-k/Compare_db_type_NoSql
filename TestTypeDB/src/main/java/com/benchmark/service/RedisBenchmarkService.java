package com.benchmark.service;

import com.benchmark.model.BenchmarkResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisBenchmarkService {

    private final StringRedisTemplate redis;

    public RedisBenchmarkService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public BenchmarkResult benchmarkCreate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                redis.opsForValue().set("key:" + i, "value_" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("CREATE", "Redis", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("CREATE", "Redis", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkRead(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                redis.opsForValue().get("key:" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("READ", "Redis", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("READ", "Redis", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkUpdate(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                redis.opsForValue().set("key:" + i, "updated_value_" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("UPDATE", "Redis", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("UPDATE", "Redis", -1, iterations, "ERROR: " + e.getMessage());
        }
    }

    public BenchmarkResult benchmarkDelete(int iterations) {
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < iterations; i++) {
                redis.delete("key:" + i);
            }
            long duration = System.currentTimeMillis() - start;
            return new BenchmarkResult("DELETE", "Redis", duration, iterations, "SUCCESS");
        } catch (Exception e) {
            return new BenchmarkResult("DELETE", "Redis", -1, iterations, "ERROR: " + e.getMessage());
        }
    }
}