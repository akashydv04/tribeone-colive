# TribeOne Colive API - Postman Collection

This directory contains a comprehensive Postman collection for testing the TribeOne Colive API.

## Files Included

- `TribeOne-Colive-API.postman_collection.json` - Main Postman collection with all API endpoints
- `TribeOne-Colive-API.postman_environment.json` - Environment variables for the collection
- `api-docs.json` - OpenAPI specification (generated from the application)

## How to Import and Use

### 1. Import the Collection

1. Open Postman
2. Click "Import" button
3. Select `TribeOne-Colive-API.postman_collection.json`
4. The collection will be imported with all endpoints organized by categories

### 2. Import the Environment

1. In Postman, go to "Environments" tab
2. Click "Import"
3. Select `TribeOne-Colive-API.postman_environment.json`
4. Select the imported environment from the dropdown in the top-right corner

### 3. Start the Application

Make sure your Spring Boot application is running:
```bash
mvn spring-boot:run
```

The application should be accessible at `http://localhost:8005`

## Collection Structure

The collection is organized into the following folders:

### 🔐 Authentication
- **Register User** - Create a new user account
- **Login User** - Authenticate and get access token (automatically saves tokens)
- **Refresh Token** - Refresh access token using refresh token
- **Forgot Password** - Request password reset
- **Reset Password** - Reset password using token

### 👥 User Management
- **Get All Users** - Retrieve all users (requires authentication)
- **Get User by ID** - Get specific user details
- **Update User** - Update user information
- **Delete User** - Delete user account

### 🏦 Banking
- **Add Bank Account** - Add bank account details
- **Get Bank Details** - Retrieve user's bank information

### 🏠 Tenant Management
- **Create Tenant Profile** - Create tenant-specific profile
- **Get Tenant Profile** - Retrieve tenant information
- **Update Tenant Profile** - Update tenant details

### 🔧 Service Requests
- **Create Service Request** - Submit maintenance/service requests
- **Get All Service Requests** - List all service requests
- **Get Service Request by ID** - Get specific request details

### 👨‍💼 Admin & Manager
- **Admin Dashboard** - Access admin-specific endpoints
- **Manager Dashboard** - Access manager-specific endpoints

### ❤️ Health Check
- **Application Health** - Check application status
- **Application Info** - Get application information

## Environment Variables

The environment includes these pre-configured variables:

- `baseUrl` - API base URL (http://localhost:8005)
- `accessToken` - JWT access token (auto-populated after login)
- `refreshToken` - JWT refresh token (auto-populated after login)
- `userId` - Sample user ID for testing
- `requestId` - Sample request ID for testing
- `testEmail` - Default test email
- `testPassword` - Default test password

## Authentication Flow

1. **Register a User**: Use the "Register User" endpoint to create a new account
2. **Login**: Use the "Login User" endpoint with your credentials
   - The collection automatically extracts and saves the `accessToken` and `refreshToken`
3. **Use Protected Endpoints**: All other endpoints will automatically use the saved token
4. **Refresh Token**: When the access token expires, use "Refresh Token" endpoint

## Testing Workflow

### Quick Start Testing

1. **Health Check**: Start with "Application Health" to ensure the API is running
2. **Register**: Create a new user account
3. **Login**: Authenticate to get tokens
4. **Test Endpoints**: Try various endpoints like "Get All Users" or "Create Tenant Profile"

### Sample Test Data

The collection includes realistic sample data for all endpoints:

- User registration with proper validation
- Bank account details with IFSC codes
- Tenant profiles with occupation and income information
- Service requests with categories and priorities

## Features

### Automatic Token Management
- Login automatically saves access and refresh tokens
- All protected endpoints use the saved token
- Refresh token endpoint updates the access token

### Pre-request Scripts
- Logs request URLs for debugging
- Validates environment setup

### Test Scripts
- Automatic validation that responses aren't 500 errors
- Token extraction and storage
- Response validation

### Organized Structure
- Endpoints grouped by functionality
- Descriptive names and documentation
- Realistic sample data

## Troubleshooting

### Common Issues

1. **401 Unauthorized**
   - Make sure you've logged in and the access token is saved
   - Check if the token has expired and use refresh token

2. **Connection Refused**
   - Ensure the Spring Boot application is running on port 8005
   - Check the `baseUrl` environment variable

3. **404 Not Found**
   - Verify the endpoint URLs match your application's routing
   - Check if the endpoint requires specific user roles

### Environment Setup

Make sure to:
1. Select the correct environment in Postman
2. Verify the `baseUrl` points to your running application
3. Update user IDs and other variables as needed for your test data

## API Documentation

For detailed API documentation, you can also access:
- **Swagger UI**: http://localhost:8005/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8005/v3/api-docs

## Support

If you encounter any issues:
1. Check the application logs for errors
2. Verify all environment variables are set correctly
3. Ensure you're using the latest version of the collection
4. Test individual endpoints in the Swagger UI first

---

**Happy Testing! 🚀**