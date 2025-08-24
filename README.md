# Spring Security OAuth2 & JWT Demo

A Spring Boot REST API demonstrating authentication using both OAuth2 (e.g., Google) and JWT, with basic employee management.

## Features
- JWT authentication (login, signup)
- OAuth2 authentication (Google, etc.)
- CRUD operations for Employee resource
- In-memory employee data

## Prerequisites
- Java 17+
- Maven

## Setup
1. Clone the repository:
   ```
   git clone https://github.com/yourusername/spring-security-Oauth2-JWT-demo.git
   cd spring-security-Oauth2-JWT-demo
   ```
2. Build and run:
   ```
   mvn clean install
   mvn spring-boot:run
   ```
3. Configure OAuth2 providers in `src/main/resources/application.properties` (e.g., Google client ID/secret).

## Configuring OAuth2 Credentials

To enable OAuth2 login (Google, GitHub), you must set up your own client IDs and secrets:

1. **Google OAuth2**
   - Go to [Google Cloud Console](https://console.cloud.google.com/).
   - Create a new project (or select an existing one).
   - Navigate to "APIs & Services" > "Credentials".
   - Click "Create Credentials" > "OAuth client ID".
   - Set the application type to "Web application".
   - Add authorized redirect URIs (e.g., `http://localhost:8080/login/oauth2/code/google`).
   - Copy the client ID and secret, then update these lines in `src/main/resources/application.properties`:
     ```properties
     spring.security.oauth2.client.registration.google.client-id=your-google-client-id
     spring.security.oauth2.client.registration.google.client-secret=your-google-client-secret
     ```

2. **GitHub OAuth2**
   - Go to [GitHub Developer Settings](https://github.com/settings/developers).
   - Click "New OAuth App".
   - Set the callback URL (e.g., `http://localhost:8080/login/oauth2/code/github`).
   - Copy the client ID and secret, then update these lines in `src/main/resources/application.properties`:
     ```properties
     spring.security.oauth2.client.registration.github.client-id=your-github-client-id
     spring.security.oauth2.client.registration.github.client-secret=your-github-client-secret
     ```

**Note:** Never commit real client secrets to version control. Use environment variables or a secure secrets manager for production.

## API Endpoints
| Method | Endpoint                      | Description                |
|--------|-------------------------------|----------------------------|
| POST   | `/auth/login`                 | Login, get JWT token       |
| POST   | `/auth/signup`                | Register new user          |
| GET    | `/api/getEmployees`           | List all employees         |
| POST   | `/api/addEmployee`            | Add a new employee         |
| PUT    | `/api/updateRole`             | Update employee role       |
| DELETE | `/api/deleteEmployee/{id}`    | Delete employee by ID      |

## Example Employee JSON
```json
{
  "id": 4,
  "name": "David",
  "role": "Designer"
}
```

## Example User JSON (for login/signup)
```json
{
  "username": "user1",
  "password": "pass123"
}
```

## OAuth2 Login
- Visit `http://localhost:8080/oauth2/authorization/google` in your browser to start the OAuth2 login flow.
- On success, you will be redirected and receive a JWT token (see your browser or application logs).

## Testing with cURL (Postman Import)

### 1. Signup
```
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"pass123"}'
```

### 2. Login
```
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"pass123"}'
```

> The login response will include a JWT token. Use this token for the following requests:

### 3. Get All Employees
```
curl -X GET http://localhost:8080/api/getEmployees \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### 4. Add Employee
```
curl -X POST http://localhost:8080/api/addEmployee \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{"id":4,"name":"David","role":"Designer"}'
```

### 5. Update Employee Role
```
curl -X PUT http://localhost:8080/api/updateRole \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{"id":2,"name":"Bob","role":"Lead Manager"}'
```

### 6. Delete Employee
```
curl -X DELETE http://localhost:8080/api/deleteEmployee/2 \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

## Notes
- Replace `<JWT_TOKEN>` with the token received from the login or OAuth2 endpoint.
- All employee data is stored in-memory and resets on application restart.
- You can import these cURL commands directly into Postman for testing.