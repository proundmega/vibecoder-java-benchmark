SYSTEM_IMPROVEMENT_AGILE.md
📖 Introduction
This document defines the Agile methodology workflow for planning and implementing improvements to a system.
Every large feature must be planned using tickets.  
The AI agent must request all necessary information, create tickets in a simple .txt file, and be capable of reading and processing them.

🔎 Agile Workflow for System Improvements
1. Request Information
The agent must ask for all details needed to plan the feature:

Feature description

Business value

Dependencies

Acceptance criteria

Priority level

Estimated effort

2. Create Tickets
Each large feature must be broken down into smaller tasks.

Tickets must be written in plain text format (tickets.txt).

Each ticket should include:

ID: Unique identifier (e.g., TKT-001)

Title: Short description of the task

Description: Detailed explanation

Acceptance Criteria: Conditions for completion

Priority: High / Medium / Low

Dependencies: Other tickets or features linked

Status: Default is Open

3. Store Tickets
All tickets must be saved in a single .txt file.

The file must be human-readable and easy to parse by the agent.

Example filename: tickets.txt.

4. Read and Process Tickets
The agent must be able to:

Read the .txt file line by line.

Parse ticket fields (ID, Title, Description, etc.).

Update ticket status (e.g., Open → In Progress → Done).

Generate reports (e.g., list of open tickets, completed tasks).

🚀 Example Workflow
Request Information: "What is the feature you want to add? What are its acceptance criteria?"

Create Tickets: Break down the feature into multiple tickets and save them in tickets.txt.

Read Tickets: Load tickets.txt and parse each ticket.

Process Tickets: Update statuses as work progresses, ensuring Agile iteration.

📌 Mandatory Rule
All large features must be planned using tickets.  
Skipping ticket creation is not permitted. This ensures traceability, accountability, and alignment with Agile principles.

📝 Ticket Template (Copy-Paste Ready)
Código
ID: TKT-XXX
Title: [Short task title]
Description: [Detailed explanation of the task]
Acceptance Criteria: [Conditions for completion]
Priority: [High / Medium / Low]
Dependencies: [List of related tickets or features]
Status: Open
This template ensures every ticket follows the same structure, making it easy for both humans and AI agents to read, process, and update them.

Would you like me to also add a session checklist (like a step-by-step reminder for the agent: Request → Create → Store → Read → Process) at the end of the file, so it’s crystal clear what must happen in every improvement cycle?

Yes, that sounds like a great improvement
Excellent — here’s the improved SYSTEM_IMPROVEMENT_AGILE.md file with a session checklist added at the end. This makes the workflow crystal clear and ensures the agent follows the Agile process step by step.

SYSTEM_IMPROVEMENT_AGILE.md
📖 Introduction
This document defines the Agile methodology workflow for planning and implementing improvements to a system.
Every large feature must be planned using tickets.  
The AI agent must request all necessary information, create tickets in a simple .txt file, and be capable of reading and processing them.

🔎 Agile Workflow for System Improvements
1. Request Information
The agent must ask for all details needed to plan the feature:

Feature description

Business value

Dependencies

Acceptance criteria

Priority level

Estimated effort

2. Create Tickets
Each large feature must be broken down into smaller tasks.

Tickets must be written in plain text format (tickets.txt).

Each ticket should include:

ID: Unique identifier (e.g., TKT-001)

Title: Short description of the task

Description: Detailed explanation

Acceptance Criteria: Conditions for completion

Priority: High / Medium / Low

Dependencies: Other tickets or features linked

Status: Default is Open

3. Store Tickets
All tickets must be saved in a single .txt file.

The file must be human-readable and easy to parse by the agent.

Example filename: tickets.txt.

4. Read and Process Tickets
The agent must be able to:

Read the .txt file line by line.

Parse ticket fields (ID, Title, Description, etc.).

Update ticket status (e.g., Open → In Progress → Done).

Generate reports (e.g., list of open tickets, completed tasks).

🚀 Example Workflow
Request Information: "What is the feature you want to add? What are its acceptance criteria?"

Create Tickets: Break down the feature into multiple tickets and save them in tickets.txt.

Read Tickets: Load tickets.txt and parse each ticket.

Process Tickets: Update statuses as work progresses, ensuring Agile iteration.

📌 Mandatory Rule
All large features must be planned using tickets.  
Skipping ticket creation is not permitted. This ensures traceability, accountability, and alignment with Agile principles.

📝 Ticket Template (Copy-Paste Ready)
Código
ID: TKT-XXX
Title: [Short task title]
Description: [Detailed explanation of the task]
Acceptance Criteria: [Conditions for completion]
Priority: [High / Medium / Low]
Dependencies: [List of related tickets or features]
Status: Open
✅ Session Checklist
Before starting any system improvement cycle, the agent must:

Request Information

Gather all necessary details about the feature.

Create Tickets

Break down the feature into tasks.

Use the ticket template for consistency.

Store Tickets

Save all tickets in tickets.txt.

Read Tickets

Parse the file to understand tasks and dependencies.

Process Tickets

Update statuses as work progresses.

Generate progress reports when needed.
