# Wipro TalentNext — Full Stack Lab Practice & Capstone

Complete repository of **Days 01–32** Full-Stack labs (Spring Boot, Microservices, Kafka, React, TypeScript, Angular 19) plus the **Capstone Project: Online Bus Ticket Reservation System**.

## Completed Labs Index

| Module | Topic | Key Tech | Port(s) | Screenshots |
|---|---|---|---|---|
| [Day-01-Spring-REST](Lab_Practice_Exercises/Day-01-Spring-REST/Day-01-Spring-REST) | Spring REST API Fundamentals | Spring Boot, REST CRUD, Postman | `8090` | 6 |
| [Day-02-Spring-Data-JPA](Lab_Practice_Exercises/Day-02-Spring-Data-JPA) | Spring Data JPA & MySQL | `JpaRepository`, Custom Finders, MySQL | `8091` | 8 |
| [Day-03-JPA-Advanced](Lab_Practice_Exercises/Day-03-JPA-Advanced) | JPA Advanced Operations | Pagination, Sorting, `1:1` / `1:N` / `M:N`, JPQL | `8092` | 9 |
| [Day-04-Exception-Handling](Lab_Practice_Exercises/Day-04-Exception-Handling) | Exception Handling & Validation | `@ControllerAdvice`, Custom Exceptions, `@Valid` | `8093` | 3 |
| [Day-05-Spring-Testing](Lab_Practice_Exercises/Day-05-Spring-Testing) | Spring Testing & Mocking | JUnit 5, Mockito, `MockMvc` (13/13 pass) | `8094` | 6 |
| [Day-06-OpenAPI-Swagger](Lab_Practice_Exercises/Day-06-OpenAPI-Swagger) | API Documentation (OpenAPI) | Springdoc OpenAPI 2.5, Swagger UI | `8095` | 12 |
| [Day-07-Monolithic-Student-App](Lab_Practice_Exercises/Day-07-Monolithic-Student-App) | Monolithic Student App | Spring Boot Monolith (Dept, Course, Student, Marks) | `8096` | 6 |
| [Day-08-Microservices](Lab_Practice_Exercises/Day-08-Microservices) | Convert Monolith to Microservices | 3 Services, Separate MySQL DBs, Postman | `8081` `8082` `8083` | 9 |
| [Day-09-Eureka-OpenFeign](Lab_Practice_Exercises/Day-09-Eureka-OpenFeign) | Eureka, OpenFeign & LoadBalancer | Netflix OSS, `@EnableEurekaServer`, OpenFeign | `8761` `8181–8183` | 2 |
| [Day-10-Spring-Cloud-Gateway](Lab_Practice_Exercises/Day-10-Spring-Cloud-Gateway) | Spring Cloud Gateway | API Gateway, Eureka `lb://` Routing | `8088` | 5 |
| [Day-11-Resilience4J-CircuitBreaker](Lab_Practice_Exercises/Day-11-Resilience4J-CircuitBreaker) | Circuit Breaker (Resilience4J) | Resilience4J, Fallback, Actuator States | `8281` `8282` | 4 |
| [Day-12-Apache-Kafka](Lab_Practice_Exercises/Day-12-Apache-Kafka) | Event-Driven Microservices (Kafka) | Apache Kafka, Zookeeper, Docker Compose | `8381` `8382` `9092` | 0 |
| [Day-13-GenAI-Backend-Evaluation](Lab_Practice_Exercises/Day-13-GenAI-Backend-Evaluation) | GenAI & Backend Evaluation | Test Cases, Debugging, SQL, Code Review | — | 0 |
| [Day-14-to-23-React-JS](Lab_Practice_Exercises/Day-14-to-23-React-JS) | React JS & Node.js Combined Labs | React, Vite, Node.js HTTP/JSON Servers | `5174` `3001` `3002` | 9 |
| [Day-15-React-Components](Lab_Practice_Exercises/Day-15-React-Components) | React Components & JSX | Functional Components, Composition, `StudentCard` | `5175` | 5 |
| [Day-16-React-Props-State](Lab_Practice_Exercises/Day-16-React-Props-State) | React Props & State | `useState`, Counter, Marks Calculator, Search | `5176` | 5 |
| [Day-17-React-Events-Refs-Lifecycle](Lab_Practice_Exercises/Day-17-React-Events-Refs-Lifecycle) | React Events, Refs & Lifecycle | `useRef`, Class Lifecycle, `useEffect` Cleanup | `5177` | 8 |
| [Day-18-React-Forms](Lab_Practice_Exercises/Day-18-React-Forms) | Composable Components & Forms | Controlled/Uncontrolled Forms, Validation | `5178` | 5 |
| [Day-19-React-HOC-RenderProps](Lab_Practice_Exercises/Day-19-React-HOC-RenderProps) | HOC & Render Props | `withLogger` HOC, Render Props Pattern | `5179` | 6 |
| [Day-20-React-Context-Router](Lab_Practice_Exercises/Day-20-React-Context-Router) | Context API & React Router | `AuthContext`, `ThemeContext`, `ProtectedRoute` | `5180` | 8 |
| [Day-21-Routing-And-NodeJS](Lab_Practice_Exercises/Day-21-Routing-And-NodeJS) | Routing Transitions & Node.js | Nested/Dynamic Routes, Streams, Buffers, HTTP | `5181` `3011` `3012` | 11 |
| [Day-22-React-Backend-Integration](Lab_Practice_Exercises/Day-22-React-Backend-Integration) | React Backend Integration | `fetch()` CRUD, Vite Proxy → Spring REST | `5182` `8090` | 7 |
| [Day-23-TypeScript-Fundamentals](Lab_Practice_Exercises/Day-23-TypeScript-Fundamentals) | TypeScript Fundamentals | Types, Classes, Inheritance, Interfaces | — | 4 |
| [Day-24-Angular-CLI](Lab_Practice_Exercises/Day-24-Angular-CLI) | Angular Overview & CLI | Angular 19 Standalone App, CLI Structure | `4200` | 6 |
| [Day-25-Angular-Data-Binding](Lab_Practice_Exercises/Day-25-Angular-Data-Binding) | Angular Components & Data Binding | Interpolation, Property, Event, `[(ngModel)]` | `4201` | 7 |
| [Day-26-Angular-Directives-Pipes](Lab_Practice_Exercises/Day-26-Angular-Directives-Pipes) | Angular Directives & Pipes | `@if`/`@for`/`@switch`, `ngClass`, Pipes | `4202` | 9 |
| [Day-27-Angular-Component-Communication](Lab_Practice_Exercises/Day-27-Angular-Component-Communication) | Component Communication | `@Input`, `@Output`, `EventEmitter`, Cards | `4203` | 10 |
| [Day-28-Angular-Lifecycle-Methods](Lab_Practice_Exercises/Day-28-Angular-Lifecycle-Methods) | Angular Lifecycle Methods | All 8 Hooks (`ngOnChanges` → `ngOnDestroy`) | `4204` | 12 |
| [Day-29-Angular-Services-DI](Lab_Practice_Exercises/Day-29-Angular-Services-DI) | Angular Services & DI | `@Injectable`, Signals, `inject()`, Shared State | `4205` | 7 |
| [Day-30-Angular-Routing-REST](Lab_Practice_Exercises/Day-30-Angular-Routing-REST) | Angular Routing & REST Integration | Router, `HttpClient`, Proxy → Spring Data JPA | `4206` `8091` | 7 |
| [Day-31-Angular-Forms](Lab_Practice_Exercises/Day-31-Angular-Forms) | Angular Forms | Template-Driven & Reactive Forms, Custom Validator | `4207` | 6 |
| [Day-32-Angular-Material-Dashboard](Lab_Practice_Exercises/Day-32-Angular-Material-Dashboard) | Angular Material Dashboard | `MatTable`, `MatDialog`, `MatPaginator`, KPIs | `4208` `8091` | 8 |

## Capstone Project

### [Online Bus Ticket Reservation System](online-bus-ticket-reservation%20-system/online-bus-ticket-reservation%20-system)

Full-stack **Online Bus Ticket Reservation System (Capstone Project #14)** built with **React JS (Vite)** and **Spring Boot 3.3.5** microservices on **Java 21** (`Eureka`, `API Gateway`, `JWT`, `RBAC`, `MySQL`, `Spring Data JPA`, `OpenFeign`, `Resilience4J`, `Apache Kafka`, `OpenAPI/Swagger`, `JUnit 5 + Mockito`).

| Component | Port | Responsibility |
|---|---|---|
| `frontend` | `5173` | React JS + Vite UI (Search, Seat Selection, Payment, E-Ticket) |
| `api-gateway` | `8080` | Spring Cloud Gateway + JWT Filter + CORS |
| `auth-service` | `8081` | Auth, JWT, BCrypt, RBAC, Kafka Producer |
| `passenger-service` | `8082` | Profiles, Addresses (`1:1`), Travellers (`1:N`), Preferences (`M:N`) |
| `bus-service` | `8083` | Operators, Buses, Amenities, Seat Layouts |
| `route-service` | `8084` | Routes, Stops, Schedules, Search, OpenFeign + Circuit Breaker |
| `booking-service` | `8085` | Seat Booking, PNR, E-Ticket, Refunds, Kafka |
| `payment-service` | `8086` | Payment Processing, Refunds, Kafka Producer |
| `notification-service` | `8087` | Kafka Consumer & Notification Log API |
| `eureka-server` | `8761` | Service Discovery Registry |

## Repository Structure

```text
Wipro_Capstone_Exercises/
├── Lab_Practice_Exercises/
│   ├── Day-01-Spring-REST/
│   ├── Day-02-Spring-Data-JPA/
│   ├── ...
│   └── Day-32-Angular-Material-Dashboard/
├── online-bus-ticket-reservation -system/
│   └── online-bus-ticket-reservation -system/
│       ├── backend/
│       ├── frontend/
│       ├── database/
│       ├── documentation/
│       ├── docker-compose.yml
│       └── README.md
├── .gitignore
└── README.md
```
