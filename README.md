**CodeCraftHub Learning Management System**

A simple REST API for tracking your learning courses, built with Java and Spring Boot 4.2.0.

Features:
  
    Complete CRUD operations for course management
    
    JSON file-based storage (no database needed)
    
    RESTful API design
    
    Proper error handling

Installation
  
    Clone or download the project
    
    Install Java JDK 21 
    
    Install Maven (if not already installed)

Running the Application:
  Open the application in Visual Studio Code and run it as a Java application; the server will start on port 8080.

  Once the server is started, verify it in a browser with the URL:
  **http://localhost:8080/api/courses**

API Endpoints:
1. Add a Course
    POST /api/courses
  
      {
        "id": 1,
        "name": "Generative AI",
        "description": "AI in software development.",
        "target_date": "2027-03-25",
        "status": "In Progress",
        "created_at": "2026-12-22T10:30:00Z"
      }

3. Get All Courses
GET /api/courses

4. Get Specific Course
GET /api/courses/{id}

5. Update Course
PUT /api/courses/{id}

  6. Delete Course
DELETE /api/courses/{id}
