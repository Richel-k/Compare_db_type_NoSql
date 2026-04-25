package com.benchmark.controller;

import com.benchmark.model.BenchmarkResult;
import com.benchmark.service.MongoBenchmarkService;
import com.benchmark.service.RedisBenchmarkService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/benchmark")
@CrossOrigin(origins = "*")
public class BenchmarkController {

    private final RedisBenchmarkService redisService;
    private final MongoBenchmarkService mongoService;

    public BenchmarkController(RedisBenchmarkService redisService,
            MongoBenchmarkService mongoService) {
        this.redisService = redisService;
        this.mongoService = mongoService;
    }

    // Lance tous les tests d'un coup
    @GetMapping("/all")
    public List<BenchmarkResult> runAll(
            @RequestParam(defaultValue = "100") int iterations) {

        return List.of(
                // Redis
                redisService.benchmarkCreate(iterations),
                redisService.benchmarkRead(iterations),
                redisService.benchmarkUpdate(iterations),
                redisService.benchmarkDelete(iterations),
                // MongoDB
                mongoService.benchmarkCreate(iterations),
                mongoService.benchmarkRead(iterations),
                mongoService.benchmarkUpdate(iterations),
                mongoService.benchmarkDelete(iterations)
                );
    }

    // Routes individuelles
    @GetMapping("/redis/create")
    public BenchmarkResult redisCreate(@RequestParam(defaultValue = "100") int iterations) {
        return redisService.benchmarkCreate(iterations);
    }

    @GetMapping("/redis/read")
    public BenchmarkResult redisRead(@RequestParam(defaultValue = "100") int iterations) {
        return redisService.benchmarkRead(iterations);
    }

    @GetMapping("/redis/update")
    public BenchmarkResult redisUpdate(@RequestParam(defaultValue = "100") int iterations) {
        return redisService.benchmarkUpdate(iterations);
    }

    @GetMapping("/redis/delete")
    public BenchmarkResult redisDelete(@RequestParam(defaultValue = "100") int iterations) {
        return redisService.benchmarkDelete(iterations);
    }

    @GetMapping("/mongo/create")
    public BenchmarkResult mongoCreate(@RequestParam(defaultValue = "100") int iterations) {
        return mongoService.benchmarkCreate(iterations);
    }

    @GetMapping("/mongo/read")
    public BenchmarkResult mongoRead(@RequestParam(defaultValue = "100") int iterations) {
        return mongoService.benchmarkRead(iterations);
    }

    @GetMapping("/mongo/update")
    public BenchmarkResult mongoUpdate(@RequestParam(defaultValue = "100") int iterations) {
        return mongoService.benchmarkUpdate(iterations);
    }

    @GetMapping("/mongo/delete")
    public BenchmarkResult mongoDelete(@RequestParam(defaultValue = "100") int iterations) {
        return mongoService.benchmarkDelete(iterations);
    }
}