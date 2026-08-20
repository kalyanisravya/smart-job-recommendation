// Clear existing demo data
MATCH (n)
DETACH DELETE n;

// Users
CREATE (u:User {
    name: 'Kalyan'
});

// Skills
CREATE (java:Skill {name: 'Java'}),
       (spring:Skill {name: 'Spring Boot'}),
       (neo4j:Skill {name: 'Neo4j'}),
       (sql:Skill {name: 'SQL'}),
       (python:Skill {name: 'Python'}),
       (react:Skill {name: 'React'});

// User skills
MATCH (u:User {name: 'Kalyan'}),
      (java:Skill {name: 'Java'}),
      (spring:Skill {name: 'Spring Boot'}),
      (neo4j:Skill {name: 'Neo4j'})
CREATE (u)-[:HAS_SKILL]->(java),
       (u)-[:HAS_SKILL]->(spring),
       (u)-[:HAS_SKILL]->(neo4j);

// Companies
CREATE (tech:Company {name: 'Tech Company'}),
       (data:Company {name: 'Data Solutions'}),
       (web:Company {name: 'Web Innovations'});

// Jobs
CREATE (backend:Job {
    title: 'Java Backend Developer',
    description: 'Build backend applications using Java, Spring Boot and Neo4j',
    location: 'Hyderabad'
}),
(dataJob:Job {
    title: 'Data Engineer',
    description: 'Build data pipelines using Python and SQL',
    location: 'Bangalore'
}),
(frontend:Job {
    title: 'Frontend Developer',
    description: 'Build modern web applications using React',
    location: 'Hyderabad'
});

// Job → Company
CREATE (backend)-[:OFFERED_BY]->(tech),
       (dataJob)-[:OFFERED_BY]->(data),
       (frontend)-[:OFFERED_BY]->(web);

// Job → Required Skills
MATCH (backend:Job {title: 'Java Backend Developer'}),
      (java:Skill {name: 'Java'}),
      (spring:Skill {name: 'Spring Boot'}),
      (neo4j:Skill {name: 'Neo4j'})
CREATE (backend)-[:REQUIRES_SKILL]->(java),
       (backend)-[:REQUIRES_SKILL]->(spring),
       (backend)-[:REQUIRES_SKILL]->(neo4j);

MATCH (dataJob:Job {title: 'Data Engineer'}),
      (python:Skill {name: 'Python'}),
      (sql:Skill {name: 'SQL'})
CREATE (dataJob)-[:REQUIRES_SKILL]->(python),
       (dataJob)-[:REQUIRES_SKILL]->(sql);

MATCH (frontend:Job {title: 'Frontend Developer'}),
      (react:Skill {name: 'React'})
CREATE (frontend)-[:REQUIRES_SKILL]->(react);