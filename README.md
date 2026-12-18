# Jugaadly – Don't Waste It. Jugaad It.

**A B2B Reusable Surplus Material Marketplace**

Jugaadly is a digital marketplace that connects businesses and organizations that have reusable surplus materials with others who can put those materials to productive use.

Small manufacturers, repair businesses, event organizers, and community organizations often have unused materials, offcuts, packaging, fixtures, and equipment. Instead of allowing these resources to go to waste, Jugaadly provides a platform to list, discover, request, and reuse them.

Our goal is to encourage resource sharing, reduce industrial waste, promote sustainable practices, and support a circular economy.

---

## 1. Problem Statement

Many businesses generate reusable surplus materials that remain unused or are discarded due to the lack of an accessible platform to connect them with potential users.

At the same time, other businesses spend money purchasing materials that could have been obtained from nearby organizations.

Jugaadly addresses this gap by providing a centralized B2B platform for discovering and exchanging reusable resources.

## 2. Objectives

- Connect organizations that have surplus materials with businesses that need them.
- Reduce industrial and commercial material waste.
- Encourage resource reuse and sustainable business practices.
- Provide category-based material discovery and filtering.
- Enable communication between buyers and suppliers.
- Build a trusted marketplace through verified exchanges and reviews.

## 3. Key Features

### User Management
- User registration and login.
- Organization and business profiles.
- Role-based access for marketplace participants.
- Profile management.

### Material Marketplace
- Create and manage material listings.
- Upload material images.
- Add descriptions, quantities, prices, and locations.
- Browse available materials.
- Search and filter listings by category and other attributes.

### Industry Categories
The platform is designed to support multiple industries, including:

- Manufacturing and Industrial Materials
- Construction and Building Materials
- Automotive and Repair
- Packaging and Logistics
- Electrical and Electronics
- Furniture and Woodworking
- Textiles and Garments
- Events and Exhibition Materials
- Agriculture and Food Processing
- Office and Commercial Equipment

### Request Management
- Send requests for available materials.
- Manage incoming and outgoing requests.
- Track request status.
- Support communication between participating organizations.

### Messaging
- Exchange messages between users.
- Store conversation history.
- Associate conversations with material requests.

### Reviews and Feedback
- Submit reviews after completed and verified exchanges.
- Maintain ratings and feedback.
- Support multiple review images through image metadata storage.

### Dashboard
- View personal listings.
- Track material requests.
- Manage marketplace activities.
- Access profile and account information.

## 4. Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | HTML, CSS, JavaScript / project frontend framework |
| Backend | Java 21, Spring Boot 3.x |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Validation | Jakarta Bean Validation |
| Real-time Communication | WebSocket, STOMP |
| Database Design | MySQL Workbench |
| Development Tools | Visual Studio Code, IntelliJ IDEA, Git, GitHub |

## 5. Database Design

Jugaadly uses a normalized relational MySQL database to maintain structured and consistent information.

The database is designed to support:

- User and organization information.
- Industry and material categories.
- Material listings and listing images.
- Material requests and request tracking.
- Conversations and chat messages.
- Reviews and review images.
- User interactions and marketplace activities.

The database design separates related entities into appropriate tables and uses primary keys, foreign keys, and constraints to maintain data integrity.

## 6. Project Architecture

The application follows a modular architecture:

**Frontend**
- User interface and navigation.
- Marketplace listings and search.
- Forms and user interactions.
- Display of database-backed information through backend APIs.

**Backend**
- REST API development.
- Business logic and request processing.
- Authentication and authorization.
- Database operations.
- Messaging and communication.

**Database**
- Persistent storage of users, organizations, listings, requests, messages, and reviews.

## 7. Project Structure

```text
Jugaadly/
│
├── frontend/
│   ├── public/
│   ├── src/
│   └── package.json
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   └── pom.xml
│
├── database/
│   └── SQL scripts
│
├── README.md
└── .gitignore
```

## 8. Getting Started

### Prerequisites

- Git
- MySQL Server
- MySQL Workbench
- Java 21
- Maven
- Node.js and npm (if using a Node-based frontend)

### Clone the Repository

```bash
git clone https://github.com/tulasikommuri-13/Jugaadly.git
```

```bash
cd Jugaadly
```

### Database Setup

1. Open MySQL Workbench.
2. Connect to your MySQL server.
3. Execute the SQL scripts available in the `database/` directory in the appropriate order.
4. Verify that the `jugaadly` database and its tables have been created.

### Frontend Setup

Navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server using the command configured in the frontend's `package.json`.

### Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Configure your MySQL database connection in `application.properties`.

Build and run the Spring Boot application:

```bash
mvn spring-boot:run
```

*Note: Frontend and backend integration, API availability, and individual setup commands depend on the current implementation.*

## 9. Future Enhancements

- Location-based material discovery.
- Smart material recommendations.
- Advanced search and filtering.
- Real-time notifications.
- Analytics dashboard for material reuse.
- Improved verification and trust mechanisms.
- AI-assisted material categorization.

## 10. Project Vision

Jugaadly aims to transform unused business resources into valuable opportunities by connecting organizations through a collaborative reuse ecosystem.

**Don't Waste It. Jugaad It.**

---

**Repository:** [Jugaadly – GitHub](https://github.com/tulasikommuri-13/Jugaadly)

