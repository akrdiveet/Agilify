# Agilify — Agile Sprint Management Tool
Agilify is a lightweight Agile/Scrum project management tool built in Java with SQLite.
It helps manage user roles, sprints, and backlog items while following Scrum principles.

# Tech Stack
Language: Java (JDK 17 +)
Database: SQLite (app.db)
JDBC Driver: org.xerial:sqlite-jdbc
IDE: Eclipse (with EGit for Git integration)

# Database Initialization
The database and default users are created automatically when the app starts.
This happens through the DBInitializer class:
DBInitializer.initializeDB();
This will:
Create a local SQLite database file app.db
Create a Users table (if it doesn’t exist)
Insert default user accounts for testing

# Default User Credentials
First Name	Last Name	   Username	   Password 	Role
John	     Smith	       johnsmith   Stake123	    Stakeholder
Cody	   Williams	     codywilliams  Product123	Product Owner
Hayley	     Jones	      hayleyjones  Dev123	    Developer
Sarah	     Lee	       sarahlee	   Scrum123     Scrum Master
⚠️ Note: These credentials are only for local testing and documentation purposes.
In production, passwords should be securely hashed (e.g. BCrypt) and changed before deployment.

# Defined Roles and Responsibilities
Role	        Description
Stakeholder    	Represents client or business interest, provides feedback, defines project vision.
Product Owner	Manages the product backlog, prioritizes user stories, ensures business value.
Scrum Master	Facilitates scrum ceremonies, removes blockers, ensures scrum process adherence.
Developer	    Implements functionality, fixes bugs, and delivers sprint goals.

# User Guide
in your IDE, run main.java as the entry point to the system. A login popup will be displayed and you can use any of the credentials mentioned above to simulate the system for  a specific role.
Based on the current system capabilities, you will be able to login and:
- view/search/create/edit storming sessions for stakeholders and POs.
- view/search storming sessions for Scrum Master and Devs
- view/edit/add and edit and delete comments on user stories for Scrum Master and Devs
- view/create/edit/add and edit and delete comments on user stories  for POs


