# Smart Job Recommendation System #

A graph-based job recommendation application built using Java, Spring Boot, and CognoDB.

The application helps users find suitable jobs based on their skills. It uses graph relationships between users, skills, jobs, and companies to identify matching opportunities.



## Overview ##

The main idea of this project is simple:

A user has skills, and a job requires skills.

The application connects these relationships in a graph and uses them to find relevant jobs.

For example, if a user has:

- Java
- Spring Boot
- Neo4j

and a job requires the same skills, the application identifies the job as a strong match and calculates a match score.

The UI displays the recommended job along with its company, location, required skills, matched skills, and match score.
## Technology Stack

**Java 17**  
Backend development

**Spring Boot 4.1.0**  
Application framework

**Spring Web MVC**  
REST API

**Thymeleaf**  
Web page rendering

**HTML**  
UI structure

**CSS**  
UI styling

**JavaScript**  
Search and API interaction

**Neo4j Java Driver**  
Database connectivity

**CognoDB**  
Managed graph database

**openCypher**  
Graph queries

**Maven**  
Build and dependency management


## Why a Graph Database?

This use case is mainly about relationships.

The important relationships in the application are:

User → Skill

Job → Skill

Job → Company

A user can have many skills, and a job can require many skills. The same skill can also be connected to many users and many jobs.

A graph database represents these connections directly.

For example:

    User
      |
      | HAS_SKILL
      v
    Skill
      ^
      |
      | REQUIRES_SKILL
      |
     Job
      |
      | OFFERED_BY
      v
    Company

This makes it natural to ask questions such as:

"Which jobs require skills that this user has?"

That relationship-based query is the main reason a graph database is a good fit for this application.

---

## Data Model ##

The application uses four main node types.

### User

Represents a job seeker.

Example:

    (:User {name: "Kalyan"})

### Skill

Represents a technical skill.

Example:

    (:Skill {name: "Java"})

### Job

Represents a job opportunity.

Example:

    (:Job {
        title: "Java Backend Developer",
        location: "Hyderabad"
    })

### Company

Represents a company offering a job.

Example:

    (:Company {name: "Tech Company"})

### Relationships

The graph uses three main relationship types:

    (:User)-[:HAS_SKILL]->(:Skill)

    (:Job)-[:REQUIRES_SKILL]->(:Skill)

    (:Job)-[:OFFERED_BY]->(:Company)



## Example Graph

The sample data contains a user named Kalyan with Java, Spring Boot, and Neo4j skills.

The job "Java Backend Developer" requires those skills and is offered by "Tech Company".

The graph can be viewed conceptually as:

    Kalyan
      |
      +---- HAS_SKILL ----> Java
      |
      +---- HAS_SKILL ----> Spring Boot
      |
      +---- HAS_SKILL ----> Neo4j

    Java
      |
      +---- REQUIRES_SKILL ----> Java Backend Developer

    Spring Boot
      |
      +---- REQUIRES_SKILL ----> Java Backend Developer

    Neo4j
      |
      +---- REQUIRES_SKILL ----> Java Backend Developer

    Java Backend Developer
      |
      +---- OFFERED_BY ----> Tech Company



## How Recommendation Works

The recommendation flow is:

1. The user enters a skill in the web interface.
2. The frontend sends the skill to the recommendation API.
3. The controller receives the request.
4. `GraphService` executes a Cypher query.
5. CognoDB returns the matching jobs and required skills.
6. The application compares the requested skill with the required skills.
7. A match score is calculated.
8. The UI displays the recommended jobs.

The application also supports multiple skills in the UI and displays the matched skills for the recommendation.


## Match Score

The match score is calculated from the number of matched skills compared with the total required skills.

The basic calculation is:

    Match Score =
    Matched Skills / Required Skills × 100

For example, if a job requires:

    Java
    Spring Boot
    Neo4j

and all three skills match:

    3 / 3 × 100 = 100%

The UI displays:

    Match Score: 100%

---

## Main Cypher Query

The application finds jobs and their associated companies and required skills using Cypher.

    MATCH (j:Job)-[:OFFERED_BY]->(c:Company)
    MATCH (j)-[:REQUIRES_SKILL]->(required:Skill)

    WITH j, c,
         collect(DISTINCT toLower(required.name)) AS requiredSkills

    WHERE any(s IN requiredSkills
              WHERE s CONTAINS toLower($skill))

    RETURN j.title AS title,
           j.location AS location,
           c.name AS company,
           requiredSkills

    LIMIT 20

The `$skill` value is passed as a query parameter.

This keeps user input separate from the Cypher query instead of constructing Cypher using string concatenation.



## Multi-Hop Graph Query

The project also demonstrates graph traversal across multiple relationships.

    MATCH (u:User)-[:HAS_SKILL]->(s:Skill)
    MATCH (j:Job)-[:REQUIRES_SKILL]->(s)
    MATCH (j)-[:OFFERED_BY]->(c:Company)

    RETURN u.name AS user,
           s.name AS skill,
           j.title AS job,
           c.name AS company

This query connects:

    User
      ↓
    Skill
      ↑
    Job
      ↓
    Company

For the sample data, it can produce results such as:

| User   |  Skill      |    Job                  |  Company     |
|        |             |                         |              |
| Kalyan | Java        | Java Backend Developer  | Tech Company |
| Kalyan | Spring Boot | Java Backend Developer  | Tech Company |
| Kalyan | Neo4j       | Java Backend Developer  | Tech Company |

This demonstrates how the application uses relationships rather than treating the data as unrelated records.



## User-Based Recommendation

The service also contains logic for recommending jobs based on the skills stored for a particular user.

The query starts from the user:

    MATCH (u:User {name: $userName})-[:HAS_SKILL]->(userSkill:Skill)

It collects the user's skills and then compares them with the skills required by available jobs.

The query returns:

- Job title
- Location
- Company
- Required skills
- Matched skills

This allows the application to calculate a match score for the user.



## REST API

### Recommendation API

    GET /api/recommend?skill=Java

Example:

    http://localhost:8082/api/recommend?skill=Java

The `skill` parameter is required.

The API returns JSON containing the recommended jobs.

Example response:

    [
      {
        "title": "Java Backend Developer",
        "location": "Hyderabad",
        "company": "Tech Company",
        "requiredSkills": [
          "java",
          "spring boot",
          "neo4j"
        ],
        "matchedSkills": [
          "java",
          "spring boot",
          "neo4j"
        ],
        "matchScore": 100
      }
    ]



## User Interface

The application provides a simple responsive interface.

The user can:

- Enter one or more skills
- Click Search
- View recommended jobs
- View company and location
- View match score
- View required skills
- View matched skills

The UI also includes:

- Loading state
- Empty state
- Error state
- Responsive layout
- Enter-key search

Example:

    Smart Job Recommendation System

    Find the best jobs based on your skills

    Find Recommended Jobs

    [ Java, Spring Boot, Neo4j ] [ Search ]

    Recommended Jobs

    Java Backend Developer

    Company: Tech Company
    Location: Hyderabad

    Match Score: 100%

    Required Skills:
    Java
    Spring Boot
    Neo4j

    Matched Skills:
    Java
    Spring Boot
    Neo4j




## Project Structure

```text
smart-job-recommendation/
|
+-- src/
|   +-- main/
|       +-- java/
|       |   +-- com.example.demo/
|       |       +-- config/
|       |       +-- controller/
|       |       +-- service/
|       |       +-- SmartJobRecommendationApplication.java
|       |
|       +-- resources/
|           +-- templates/
|           |   +-- index.html
|           |
|           +-- application.properties
|
+-- screenshots/
|   +-- home-page.png
|   +-- recommendation-result.png
|
+-- seed.cypher
+-- pom.xml
+-- README.md
+-- .gitignore
```



## CognoDB Configuration

The application uses the official Neo4j Java Driver to connect to CognoDB over Bolt.

The connection details are loaded from environment variables.

`application.properties`:

    server.port=8082

    spring.application.name=smart-job-recommendation

    cognodb.uri=${COGNODB_URI}
    cognodb.username=${COGNODB_USERNAME}
    cognodb.password=${COGNODB_PASSWORD}

Required environment variables:

    COGNODB_URI
    COGNODB_USERNAME
    COGNODB_PASSWORD

Database credentials are not hard-coded in the application.



## Seed Data

The repository contains:

    seed.cypher

The seed file is used to create the sample graph data.

The sample graph contains:

- Users
- Skills
- Jobs
- Companies
- HAS_SKILL relationships
- REQUIRES_SKILL relationships
- OFFERED_BY relationships

If the CognoDB console reports that multiple statements are not supported in one request, the Cypher statements should be executed individually.



## Running the Application

### 1. Configure CognoDB

Create a CognoDB instance and obtain the Bolt URI, username, and password.

### 2. Configure Environment Variables

Set:

    COGNODB_URI
    COGNODB_USERNAME
    COGNODB_PASSWORD

### 3. Load Seed Data

Run the statements from:

    seed.cypher

against the CognoDB instance.

### 4. Start the Application

Using Maven:

    mvn spring-boot:run

On Windows:

    mvnw.cmd spring-boot:run

### 5. Open the Application

    http://localhost:8082



## Error Handling

The application handles common user and API errors.

### Empty Search

If the user does not enter a skill, the UI asks the user to enter a skill.

### No Matching Jobs

If there are no matching jobs, the UI displays:

    No matching jobs found.

### API or Database Error

If the recommendation request fails, the UI displays an error message instead of leaving the user without feedback.



## Screenshots


### Home Page

[Home Page](screenshots/Home-page.png)

### Recommendation Result

[Recommendation Result](screenshots/recommendation-result.png) 


## Demo Video

[Watch the Demo](https://drive.google.com/file/d/1egtK4eGZVQjttunh_dRSfunGm6ICZ9UP/view?usp=drive_link)

## Hosted Demo

https://smart-job-recommendation.onrender.com


## Assignment Requirements

The project demonstrates the main requirements of the assignment.

**Graph database**  
CognoDB

**Graph driver**  
Official Neo4j Java Driver

**Graph model**  
User, Skill, Job, Company

**Typed relationships**  
HAS_SKILL, REQUIRES_SKILL, OFFERED_BY

**Seed data**  
`seed.cypher`

**Parameterized Cypher**  
`$skill`, `$userName`

**Multi-hop traversal**  
User → Skill → Job → Company

**Web application**  
Spring Boot + HTML/CSS/JavaScript

**Error handling**  
Loading, empty and error states

**Environment configuration**  
Environment variables



## Conclusion

The Smart Job Recommendation System demonstrates a practical use case for a graph database.

The application models the relationships between users, skills, jobs, and companies and uses those relationships to find relevant job opportunities.

The main value of the graph model is that the application can naturally traverse connections such as:

    User → Skill → Job → Company

This provides a foundation that can be extended to more advanced recommendation and career-related features.

---

## Author

**Kalyani Sravya**

Smart Job Recommendation System
