# Agilify — Agile Sprint Management Tool

This is my personal copy of a five-person Arizona State University team project. I worked on user-story editing, comments, assignee handling, sprint charts, and the Jira export connection.

Agilify is a lightweight Agile RE management tool built in Java with SQLite.
It helps teams document ideas discussed during storming sessions between stakeholders and product managers, and later convert those ideas into user stories linked to their original sessions.
User stories can then be refined through collaborative comments and updates by developers, the Product Owner, and the Scrum Master. Once a user story becomes sprint-ready, it is eligible for export to Jira, where sprint execution and project tracking continue.
Agilify also provides visibility into the state of all user stories, along with key metrics and insights to support decision-making throughout the development process.

---

# Tech Stack
Language: Java (JDK 17 +)
Database: SQLite (app.db)
JDBC Driver: org.xerial:sqlite-jdbc
IDE: Eclipse (with EGit for Git integration)

---

# Database Initialization
The database and default users are created automatically when the app starts.
This happens through the DBInitializer class:
DBInitializer.initializeDB();
This will:
Create a local SQLite database file app.db
Create a necessary tables and columns upon app kickoff

---

# Default User Credentials

| First Name | Last Name | Username      | Password   | Role           |
|------------|-----------|----------------|------------|----------------|
| John       | Smith     | johnsmith      | Stake123   | Stakeholder    |
| Cody       | Williams  | codywilliams   | Product123 | Product Owner  |
| Hayley     | Jones     | hayleyjones    | Dev123     | Developer      |
| Sarah      | Lee       | sarahlee       | Scrum123   | Scrum Master   |

⚠️ Note: These credentials are only for local testing and documentation purposes.

---

# Defined Roles and Responsibilities

| Role          | Description |
|---------------|-------------|
| Stakeholder   | Represents client or business interest, provides feedback, defines project vision. |
| Product Owner | Manages the product backlog, prioritizes user stories, ensures business value. |
| Scrum Master  | Facilitates scrum ceremonies, removes blockers, ensures scrum process adherence. |
| Developer     | Implements functionality, fixes bugs, and delivers sprint goals. |

---

# User Guide
### OPTION1
use the runnable executable jar located in the root of our project called Agilify.jar to  run the app. The app will automatically handle creating the db in the same executable folder location if it doesnt exist, otherwise it will reference it.

### OPTION2
in your IDE import this project as a java project, run main.java as the entry point to the system. A login popup will be displayed and you can use any of the credentials mentioned above to simulate the system for  a specific role.


### OPTION3
From the root of the Agilify project (where pom.xml is located), run:
> mvn clean package
> java -jar target/agilify-1.0.0-jar-with-dependencies.jar

### Export to Jira popup credentials
#### Jira base URL
https://asu-team-ch.atlassian.net/
#### Jira project key
SCRUM
#### Jira email
Use your own Jira login email.
#### API Token
Create a Jira API token and enter it in the export dialog. Do not commit tokens to this repository.

---

# Notes:
Based on the current system capabilities, you will be able to login and:
- view/search/create/edit storming sessions for stakeholders and POs.
- view/search storming sessions for Scrum Master and Devs
- add a new user story and export user stories to jira for POs
- view/search/edit user stories and edit and delete comments on user stories for PO, Scrum Master and Devs
- view/create/edit/add and edit and delete comments on user stories  for POs
- view the grooming board charts

For export to jira, you can access using your asu SSO login our board on -> https://asu-team-ch.atlassian.net/ using your own asu email. 

You can also export to jira using your asu email and key if preferred instead of the values provided above but you will need to create your own token following the steps mentioned here: https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/


