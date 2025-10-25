# Présence App - Backend (Spring Boot)

## 📖 Description
Ce projet constitue la partie **backend** de l'application **Présence App**, un système de gestion de présence permettant aux administrateurs de suivre les sessions, les utilisateurs et les statistiques.

Le backend est développé avec **Spring Boot**, **MySQL** comme base de données, et expose des **API REST** consommées par le frontend (Next.js).

---

## ⚙️ Technologies utilisées
- Java 17+
- Spring Boot 3+
- Spring Data JPA
- Spring Security (JWT)
- MySQL
- Maven

---
## Configurations
- spring.datasource.url=jdbc:mysql://localhost:3306/votre_BD?useSSL=false&serverTimezone=UTC
- spring.datasource.username=Username
- spring.datasource.password=Password
- spring.jpa.hibernate.ddl-auto=update

## lancer Le projet
- mvn spring-boot:run

## 🚀 Installation et exécution

### 1️⃣ Cloner le projet
```bash
git clone https://github.com/TON_UTILISATEUR/presence-backend.git
cd presence-backend

