# ChatApp Backend

ChatApp Backend is a Java web application for user management and real-time chat. It provides multipart HTTP endpoints for registration and profile images, and a WebSocket endpoint for chat messages, friend lists, user profiles, presence, and unread/read status.

## Features

- Register users with a name, country code, contact number, and profile image
- Update profile images
- Create and maintain one-to-one friend/contact relationships
- Send and receive real-time chat messages
- Load chat history and chat summaries
- Track `SEND`, `DELIVERED`, and `READ` message states
- Track `ONLINE` and `OFFLINE` user presence
- Upload and serve profile images
- JSON communication through HTTP and WebSocket

## Technology Stack

- Java 8
- Java EE / Jakarta-era Servlet and WebSocket APIs
- GlassFish 5 / Java EE 8
- Hibernate 4.3.1
- MySQL 8
- Gson 2.10.1
- Apache Ant / NetBeans

## Project Structure

```text
ChatApp/
|-- src/java/
|   |-- controller/       HTTP servlet endpoints
|   |-- dto/              JSON response DTOs
|   |-- entity/           Hibernate entities
|   |-- socket/           WebSocket and application services
|   |-- util/             Hibernate session factory
|   `-- hibernate.cfg.xml Database configuration
|-- web/
|   `-- profile-images/   Stored profile images
|-- lib/                  Bundled project libraries
|-- nbproject/            NetBeans/Ant project configuration
|-- build.xml             Ant build entry point
|-- dist/ChatApp.war      Built WAR artifact
`-- README.md
```

## Prerequisites

Install and configure:

- JDK 8
- Apache NetBeans IDE with Java Web support
- GlassFish 5.0 or compatible Java EE 8 application server
- MySQL 8.0 or compatible MySQL Server
- Apache Ant (or use NetBeans' built-in Ant)

## Database Setup

1. Create a MySQL database:

```sql
CREATE DATABASE chat_app;
```

2. Update `src/java/hibernate.cfg.xml` with the database URL, username, and password.

```xml
<property name="hibernate.connection.url">
  jdbc:mysql://localhost:3306/chat_app?useSSL=false&amp;allowPublicKeyRetrieval=true
</property>
<property name="hibernate.connection.username">YOUR_MYSQL_USERNAME</property>
<property name="hibernate.connection.password">YOUR_MYSQL_PASSWORD</property>
```

3. Optionally enable Hibernate schema creation/update while developing:

```xml
<property name="hibernate.hbm2ddl.auto">update</property>
```

The application maps the `users`, `chat`, and `friend_list` entities. Do not enable automatic schema changes in production.

> Security: Never commit real database passwords. If the repository contains credentials that have already been used, rotate them before deployment.

## Running the Project

### NetBeans

1. Open the `ChatApp` folder as a NetBeans project.
2. Add GlassFish 5.0 as a NetBeans server.
3. Verify JDK 8 and the project libraries.
4. Start MySQL.
5. Run or deploy the project.

The default local application URL is:

```text
http://localhost:8080/ChatApp
```

### Ant

From the project root:

```powershell
ant clean
ant dist
```

Deploy `dist/ChatApp.war` to GlassFish. NetBeans or Ant may also build directly into the `build/` directory.

## HTTP API

Both endpoints return JSON.

### Register User

```http
POST /ChatApp/UserController
Content-Type: multipart/form-data
```

| Field | Type | Required | Description |
|---|---|---:|---|
| `firstName` | text | Yes | First name |
| `lastName` | text | Yes | Last name |
| `countryCode` | text | Yes | Country calling code |
| `contactNo` | text | Yes | User contact number |
| `profileImage` | file | Yes | Profile image |

Example success response:

```json
{
  "status": true,
  "userId": 1,
  "user": {
    "id": 1,
    "firstName": "Sahan",
    "lastName": "Kaushalya",
    "countryCode": "+94",
    "contactNo": "0770000000"
  }
}
```

Example validation response:

```json
{
  "status": false,
  "message": "First Name is required"
}
```

### Update Profile Image

```http
POST /ChatApp/ProfileController
Content-Type: multipart/form-data
```

| Field | Type | Required | Description |
|---|---|---:|---|
| `userId` | text | Yes | Existing user ID |
| `profileImage` | file | Yes | Replacement profile image |

Success response:

```json
{
  "status": true,
  "message": "Profile image update successfully"
}
```

Profile images are stored as `profile-images/<userId>/profile1.png`.

## WebSocket API

Connect with the user ID as a query parameter:

```text
ws://localhost:8080/ChatApp/chat?userId=1
```

Messages are sent and received as JSON objects.

### Keep Alive

Request:

```json
{"type":"PING"}
```

Response:

```json
{"type":"PONG"}
```

### Supported Message Types

| Type | Purpose | Required fields |
|---|---|---|
| `send_chat` | Persist and deliver a chat | `fromId`, `toId`, `message` |
| `send_message` | Start/send a conversation message | `toUserId`, `message` |
| `get_chat_list` | Get chat summaries | None |
| `get_single_chat` | Get history with a friend | `friendId` |
| `get_friend_data` | Get a friend's profile | `friendId` |
| `get_all_users` | Get active friend users | None |
| `save_new_contact` | Add or update a contact | `user` |
| `set_user_profile` | Get the current user's profile | None |

Example:

```json
{
  "type": "send_message",
  "toUserId": 2,
  "message": "Hello!"
}
```

Add a contact:

```json
{
  "type": "save_new_contact",
  "user": {
    "firstName": "Nimal",
    "lastName": "Perera",
    "countryCode": "+94",
    "contactNo": "0710000000"
  }
}
```

The server sends typed envelopes such as `friend_list`, `single_chat`, `new_message`, `chat`, `all_users`, `friend_data`, `user_profile`, and `new_contact_response_text`.

## Configuration Notes

- `src/java/hibernate.cfg.xml` configures the MySQL database and Hibernate mappings.
- `src/java/socket/ChatService.URL` contains the public proxy URL used to build profile image links. Replace it for another host or deployment.
- `ProfileService` checks profile files against `http://localhost:8080/ChatApp/profile-images/...`. Update it when the local server host or application context changes.
- Profile uploads require multipart servlet support and write to the deployed web source's `profile-images` directory.

## Production Checklist

- Use environment-managed database credentials instead of source-controlled passwords.
- Replace the fixed ngrok/local URLs with deployment environment variables or configuration.
- Disable Hibernate SQL output and use HTTPS/WSS.
- Use HTTPS for HTTP endpoints and encrypt or proxy database traffic as required.
- Add authentication and authorization to protect HTTP and WebSocket operations.
- Add input validation, file type/size validation, and rate limiting.
- Do not expose internal user/contact data in unauthenticated responses.

## License

This project is licensed under the [MIT License](LICENSE.txt).
