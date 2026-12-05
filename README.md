# 📚 JavaBook

Library management system built with **Java**.

JavaBook is an academic project by two students in the Analysis and Systems Development program at the Federal Institute of São Paulo (IFSP). The project explores how a library tracks its collection, lends books, and manages a waiting list.

**Current stage:** project setup. The collaboration workflow and requirements are documented. Catalog modeling comes next.

## 🚀 Planned Features

- **Accounts and access.** Register and sign in, update a profile, view borrowing history, and manage access permissions.
- **Catalog and inventory.** Register books, track individual physical copies, and search by title.
- **Loans and reservations.** Request a loan, join a waiting list, renew an eligible loan, and record returns.
- **Library operations.** Calculate late fees, send notifications, and report on borrowing activity.

## 📐 Design & Learning

We will start with one distinction: a book has a title and an author, while each physical copy has its own availability. The entity-relationship diagram will show how the database stores that distinction. The class diagram will show how Java represents it. We will draw both before implementing the catalog and add short [learning guides](docs/guides/README.md) as new concepts come up.

## 🛠️ Technology

| Technology | Role |
| --- | --- |
| **Java** | Application and library rules |
| **Spring Boot** | Building the REST API and wiring the application together |
| **JPA and Hibernate** | Mapping Java entities to a relational database |
| **Postman** | Sending requests and demonstrating the application |

The database engine and login approach are open decisions.

## 📂 Repository Guide

The academic documentation is written in Brazilian Portuguese.

| Document | What you will find |
| --- | --- |
| [Requirements](docs/requirements.md) | The assignment requirements, from RF01 to RF13 |
| [Task list](docs/tasks.md) | A checklist for tracking the students' work |
| [Project decisions](docs/decisions.md) | Agreements and ideas still under discussion |
| [Diagrams](docs/diagrams/) | The entity-relationship and class diagrams, drawn in Mermaid |
| [Learning guides](docs/guides/README.md) | An index and a format for documenting what we learn |

## 🤖 AI-Assisted Development

Codex and Claude Code follow the same [repository instructions](AGENTS.md). For each change, an agent proposes a small plan in Portuguese and waits for approval. After carrying out the approved step, it explains the change, reports what it verified, and suggests an English commit message. The students review the work and make all commits. The [collaboration guide](agents/README.md) explains how to use this workflow across both tools.
