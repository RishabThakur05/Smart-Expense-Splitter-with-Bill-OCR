# Smart Expense Splitter

A full-stack web application that helps users split expenses with friends and family using OCR (Optical Character Recognition) technology to automatically extract bill information from images.

## 🚀 Features

### Core Functionality
- **OCR Bill Processing**: Upload bill images and automatically extract expense details
- **Smart Expense Splitting**: Automatically split expenses equally among group members
- **Group Management**: Create and manage expense groups with friends and family
- **Real-time Tracking**: Track who owes what and mark payments as received
- **User Authentication**: Secure JWT-based authentication system

### Technical Features
- **Backend**: Spring Boot with JPA/Hibernate
- **Frontend**: React with TypeScript and Tailwind CSS
- **Database**: MySQL with automatic schema generation
- **OCR Engine**: Tesseract OCR for text extraction
- **Security**: Spring Security with JWT tokens
- **File Upload**: Support for image files (PNG, JPG, JPEG)

## 🏗️ Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Backend       │    │   Database      │
│   (React)       │◄──►│   (Spring Boot) │◄──►│   (MySQL)       │
│                 │    │                 │    │                 │
│ • User Interface│    │ • REST APIs     │    │ • Users         │
│ • OCR Results   │    │ • OCR Service   │    │ • Groups        │
│ • Group Mgmt    │    │ • Business Logic│    │ • Expenses      │
│ • Expense View  │    │ • Security      │    │ • Expense Items │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security**
- **Spring Data JPA**
- **MySQL 8.0**
- **Tesseract OCR**
- **JWT Authentication**

### Frontend
- **React 18**
- **TypeScript**
- **Tailwind CSS**
- **React Router DOM**
- **Lucide React Icons**
- **React Hot Toast**

## 📋 Prerequisites

Before running this application, make sure you have the following installed:

- **Java 17** or higher
- **Maven 3.6+**
- **Node.js 16+** and **npm**
- **MySQL 8.0+**
- **Tesseract OCR**

### Installing Tesseract OCR

#### Windows
1. Download Tesseract from: https://github.com/UB-Mannheim/tesseract/wiki
2. Install to `C:\Program Files\Tesseract-OCR\`
3. Add to PATH environment variable

#### macOS
```bash
brew install tesseract
```

#### Ubuntu/Debian
```bash
sudo apt-get install tesseract-ocr
```

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd smart-expense-splitter
```

### 2. Backend Setup

#### Database Configuration
1. Create a MySQL database:
```sql
CREATE DATABASE expense_splitter;
```

2. Update `backend/src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. Update Tesseract path in `application.properties`:
```properties
tesseract.data.path=C:/Program Files/Tesseract-OCR/tessdata
```

#### Run the Backend
```bash
cd backend
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

#### Install Dependencies
```bash
cd frontend
npm install
```

#### Run the Frontend
```bash
npm start
```

The frontend will start on `http://localhost:3000`

## 📱 Usage Guide

### 1. User Registration & Login
- Navigate to `/register` to create a new account
- Use `/login` to sign in with existing credentials
- JWT tokens are automatically managed

### 2. Creating Groups
- Go to the Groups page
- Click "Create Group" to add a new expense group
- Add members by username

### 3. Uploading Bills
- Navigate to the Upload Bill page
- Select an image file (PNG, JPG, JPEG)
- Choose a group and add title/description
- Click "Process Bill" to extract information using OCR
- Review and confirm the extracted data

### 4. Managing Expenses
- View all expenses on the Expenses page
- Filter by group
- Mark payments as received
- Track who owes what

## 🔧 Configuration

### Backend Configuration

#### Application Properties
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/expense_splitter
spring.datasource.username=root
spring.datasource.password=password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Tesseract OCR
tesseract.data.path=C:/Program Files/Tesseract-OCR/tessdata
tesseract.language=eng

# Server
server.port=8080
```

#### Security Configuration
- JWT tokens expire after 24 hours
- CORS enabled for `http://localhost:3000`
- Public endpoints: `/users/register`, `/users/login`, `/bills/upload`, `/bills/process`

### Frontend Configuration

#### Environment Variables
Create `.env` file in the frontend directory:
```env
REACT_APP_API_URL=http://localhost:8080
```

## 🗄️ Database Schema

### Core Entities

#### Users
- Basic user information (username, email, password)
- Profile details (first name, last name, profile picture)
- Relationships with groups and expenses

#### Groups
- Group information (name, description)
- Members (many-to-many with users)
- Created by relationship

#### Expenses
- Expense details (title, description, total amount)
- OCR extracted text and image path
- Relationships with groups and users

#### Expense Items
- Individual items from bills
- Price, quantity, and total calculations
- OCR line number tracking

#### Expense Shares
- How expenses are split among group members
- Payment status tracking
- Amount and percentage calculations

## 🔒 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Encryption**: BCrypt password hashing
- **CORS Protection**: Configured for development and production
- **Input Validation**: Server-side validation for all inputs
- **SQL Injection Protection**: JPA/Hibernate parameterized queries

## 📊 API Endpoints

### Authentication
- `POST /users/register` - User registration
- `POST /users/login` - User authentication
- `GET /users/profile` - Get user profile
- `PUT /users/profile` - Update user profile

### Groups
- `POST /groups` - Create new group
- `GET /groups` - Get user's groups
- `GET /groups/{id}` - Get group details
- `PUT /groups/{id}` - Update group
- `DELETE /groups/{id}` - Delete group
- `POST /groups/{id}/members` - Add member
- `DELETE /groups/{id}/members/{memberId}` - Remove member

### Bills/Expenses
- `POST /bills/upload` - Upload and process bill image
- `POST /bills/process` - Process OCR text manually
- `GET /bills/{id}` - Get expense details
- `GET /bills/group/{groupId}` - Get group expenses
- `POST /bills/{id}/split` - Split expense among members
- `POST /bills/{id}/mark-paid` - Mark payment as received

## 🧪 Testing

### Backend Testing
```bash
cd backend
mvn test
```

### Frontend Testing
```bash
cd frontend
npm test
```

## 🚀 Deployment

### Backend Deployment
1. Build the JAR file:
```bash
cd backend
mvn clean package
```

2. Run the JAR:
```bash
java -jar target/smart-expense-splitter-1.0.0.jar
```

### Frontend Deployment
1. Build for production:
```bash
cd frontend
npm run build
```

2. Deploy the `build` folder to your web server

### Production Considerations
- Update database credentials
- Configure proper CORS origins
- Set up HTTPS
- Configure logging levels
- Set up monitoring and health checks

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

If you encounter any issues:

1. Check the logs for error messages
2. Verify all prerequisites are installed
3. Ensure database connection is working
4. Check Tesseract OCR installation
5. Open an issue with detailed error information

## 🔮 Future Enhancements

- **Mobile App**: React Native or Flutter mobile application
- **Advanced OCR**: Integration with cloud OCR services
- **Payment Integration**: Stripe/PayPal integration
- **Real-time Updates**: WebSocket support for live updates
- **Analytics Dashboard**: Expense tracking and reporting
- **Multi-language Support**: Internationalization
- **Export Features**: PDF/Excel export of expense reports
- **Recurring Expenses**: Support for subscription-based expenses

## 📞 Contact

For questions or support, please open an issue in the repository or contact the development team.

---

**Happy Expense Splitting! 💰✨**

