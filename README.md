# ConnectEdu – Smart Campus Engagement Platform

## Project Overview

ConnectEdu is a cloud-native campus engagement platform built using a microservices architecture. It enables colleges to manage student clubs, events, payments, discussions, notifications, and certificate generation through a centralized digital ecosystem.

The platform is designed to solve common challenges faced by educational institutions, including fragmented communication, manual event management, certificate distribution, and student engagement tracking.

Built with Java, Spring Boot, Kafka, AWS, and Flutter, ConnectEdu demonstrates scalable backend design, event-driven communication, secure authentication, and real-time collaboration capabilities.

## Problem Statement

Many colleges manage clubs, events, certificates, and student communication using multiple disconnected tools.

This leads to:
- Inefficient event management
- Manual certificate distribution
- Poor communication between clubs and students
- Lack of analytics and engagement tracking

ConnectEdu provides a unified platform to solve these challenges through automation and modern cloud-native architecture.

## Architecture Diagram

<img width="1536" height="1024" alt="Arch Diagram" src="https://github.com/user-attachments/assets/8a984ddb-a3a0-4234-a62e-814c9c1ffe74" />



## Key Features

### Authentication & Access Control
- JWT-based authentication
- Role-based authorization
- Secure API access

### Club Management
- Club creation and administration
- Membership management
- Announcements and updates

### Event Management
- Event registration workflow
- Participant tracking
- Analytics dashboard

### Real-Time Collaboration
- WebSocket-powered discussions
- File sharing support
- Event-based communication

### Certificate Automation
- Template-driven certificate generation
- Automated distribution
- AWS S3 storage integration

### Payments
- Razorpay integration
- Secure transaction processing
- Payment tracking

## Engineering Highlights

- Microservices Architecture
- Event-Driven Communication using Kafka
- Real-Time Messaging using WebSockets
- API Gateway Pattern
- Service Discovery using Eureka
- Database Per Service Pattern
- JWT Authentication & RBAC
- AWS S3 File Storage
- Certificate Generation Pipeline
- Distributed Notification System

## API Documentation

### User Service

POST /api/auth/register

POST /api/auth/login

GET /api/users/profile

### Event Service

POST /api/events

GET /api/events

POST /api/events/{id}/register

### Club Service

POST /api/clubs

GET /api/clubs


## Developer

Vaibhav Chougule

Backend Developer specializing in Java, Spring Boot, Microservices, AWS, and Distributed Systems.
