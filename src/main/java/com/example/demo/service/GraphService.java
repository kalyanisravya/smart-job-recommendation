package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;

@Service
public class GraphService {

    private final Driver driver;

    public GraphService(Driver driver) {
        this.driver = driver;
    }

    public String testQuery() {

        try (Session session = driver.session()) {

            var result = session.run(
                "RETURN 'Graph Service Working!' AS message"
            );

            return result.single()
                    .get("message")
                    .asString();
        }
    }
    public List<Map<String, Object>> getJobs() {

        try (Session session = driver.session()) {

            var result = session.run(
                """
                MATCH (j:Job)-[:OFFERED_BY]->(c:Company)
                RETURN j.title AS title,
                       j.location AS location,
                       c.name AS company
                """
            );

            List<Map<String, Object>> jobs = new ArrayList<>();

            result.list(record -> {
                Map<String, Object> job = new java.util.HashMap<>();

                job.put("title", record.get("title").asString());
                job.put("location", record.get("location").asString());
                job.put("company", record.get("company").asString());

                return job;
            }).forEach(jobs::add);

            return jobs;
        }
    }
    public List<Map<String, Object>> getRecommendations(String skill) {

        try (Session session = driver.session()) {

            var result = session.run(
                """
                MATCH (j:Job)
                WHERE toLower(j.title) CONTAINS toLower($skill)
                   OR toLower(j.description) CONTAINS toLower($skill)
                RETURN j
                LIMIT 20
                """,
                Map.of("skill", skill)
            );

            return result.list(record -> record.get("j").asMap());
        }
    }
    public List<Map<String, Object>> getRecommendedJobs(String skill) {

        try (Session session = driver.session()) {

            var result = session.run(
                """
                MATCH (j:Job)-[:OFFERED_BY]->(c:Company)
                MATCH (j)-[:REQUIRES_SKILL]->(required:Skill)

                WITH j, c,
                     collect(DISTINCT toLower(required.name)) AS requiredSkills

                WITH j, c, requiredSkills,
                     [s IN requiredSkills
                      WHERE s CONTAINS toLower($skill)
                         OR toLower($skill) CONTAINS s] AS matchedSkills

                WHERE size(matchedSkills) > 0

                RETURN j.title AS title,
                       j.location AS location,
                       c.name AS company,
                       requiredSkills,
                       matchedSkills
                """,
                Map.of("skill", skill.trim())
            );

            List<Map<String, Object>> jobs = new ArrayList<>();

            result.list(record -> {

                Map<String, Object> job = new java.util.HashMap<>();

                job.put("title", record.get("title").asString());
                job.put("location", record.get("location").asString());
                job.put("company", record.get("company").asString());

                List<String> requiredSkills =
                        record.get("requiredSkills")
                              .asList(value -> value.asString());

                List<String> matchedSkills =
                        record.get("matchedSkills")
                              .asList(value -> value.asString());

                int matchScore = requiredSkills.isEmpty()
                        ? 0
                        : (int) ((matchedSkills.size() * 100.0)
                                / requiredSkills.size());

                job.put("requiredSkills", requiredSkills);
                job.put("matchedSkills", matchedSkills);
                job.put("matchScore", matchScore);

                return job;

            }).forEach(jobs::add);

            return jobs;
        }
    }
    public List<Map<String, Object>> getRecommendationsForUser(String userName) {

        try (Session session = driver.session()) {

            var result = session.run(
                """
                MATCH (u:User {name: $userName})-[:HAS_SKILL]->(userSkill:Skill)

                WITH u, collect(DISTINCT toLower(userSkill.name)) AS userSkills

                MATCH (j:Job)-[:OFFERED_BY]->(c:Company)
                MATCH (j)-[:REQUIRES_SKILL]->(required:Skill)

                WITH j, c, userSkills,
                     collect(DISTINCT toLower(required.name)) AS requiredSkills

                WITH j, c, userSkills, requiredSkills,
                     [skill IN requiredSkills
                      WHERE skill IN userSkills] AS matchedSkills

                RETURN j.title AS title,
                       j.location AS location,
                       c.name AS company,
                       requiredSkills,
                       matchedSkills
                """,
                Map.of("userName", userName)
            );

            List<Map<String, Object>> jobs = new ArrayList<>();

            result.list(record -> {

                Map<String, Object> job = new java.util.HashMap<>();

                job.put("title", record.get("title").asString());
                job.put("location", record.get("location").asString());
                job.put("company", record.get("company").asString());

                List<String> requiredSkills =
                        record.get("requiredSkills")
                              .asList(value -> value.asString());

                List<String> matchedSkills =
                        record.get("matchedSkills")
                              .asList(value -> value.asString());

                int matchScore = requiredSkills.isEmpty()
                        ? 0
                        : (int) ((matchedSkills.size() * 100.0)
                                / requiredSkills.size());

                job.put("requiredSkills", requiredSkills);
                job.put("matchedSkills", matchedSkills);
                job.put("matchScore", matchScore);

                return job;

            }).forEach(jobs::add);

            return jobs;
        }
    }
}