package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.List;
import java.util.Map;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.GraphService;

@RestController
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/api/test")
    public String test() {
        return graphService.testQuery();
    }

    @GetMapping("/api/jobs")
    public List<Map<String, Object>> getJobs() {
        return graphService.getJobs();
    }
    @GetMapping("/api/recommendations")
    public List<Map<String, Object>> getRecommendations(
            @RequestParam String skill) {

        return graphService.getRecommendations(skill);
    }
    @GetMapping("/api/recommend")
    public List<Map<String, Object>> recommend(
            @RequestParam String skill) {

        return graphService.getRecommendedJobs(skill);
    }
}