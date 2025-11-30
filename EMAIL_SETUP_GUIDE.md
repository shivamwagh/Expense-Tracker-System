# Email Report Setup Guide

## Overview

The Expense Tracker now supports sending monthly expense reports via email. Reports are automatically sent on the first
day of each month at 1:00 AM, and can also be triggered manually.

## Features Implemented

### 1. Automatic Monthly Reports

- **Schedule**: First day of every month at 1:00 AM
- **Content**: Beautiful HTML email with expense summary and category breakdown
- **Recipients**: All users with valid email addresses

### 2. Manual Report Generation

- **Endpoint**: `POST /api/reports/send-manual`
- **Authentication**: Requires valid JWT token
- **Content**: Current month's expense report

### 3. Admin Manual Reports

- **Endpoint**: `POST /api/reports/send-to-user/{username}`
- **Authentication**: Requires valid JWT token
- **Content**: Current month's report for specified user

## Setup Instructions

### 1. Email Configuration

Update your `application.properties` with your email credentials:

```properties
# Gmail Configuration (recommended)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password

# Custom SMTP (alternative)
# spring.mail.host=your-smtp-server.com
# spring.mail.port=587
# spring.mail.username=your-email@domain.com
# spring.mail.password=your-password

# Email Settings
app.mail.from=your-email@gmail.com
app.mail.enabled=true
```

### 2. Gmail Setup (if using Gmail)

1. Enable 2-Factor Authentication on your Google account
2. Generate an App Password:
    - Go to Google Account settings
    - Security → 2-Step Verification → App passwords
    - Generate password for "Mail"
    - Use this password in `spring.mail.password`

### 3. Environment Variables (Production)

For security, use environment variables in production:

```bash
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
export MAIL_FROM=your-email@gmail.com
export MAIL_ENABLED=true
```

## Files Added/Modified

### New Files:

1. **`EmailService.java`** - Core email functionality
2. **`ReportController.java`** - REST endpoints for manual reports
3. **`EMAIL_SETUP_GUIDE.md`** - This guide

### Modified Files:

1. **`pom.xml`** - Added `spring-boot-starter-mail` dependency
2. **`application.properties`** - Added email configuration
3. **`AppUser.java`** - Added email field
4. **`UserService.java`** - Added methods to register users with email
5. **`ReportScheduler.java`** - Integrated email functionality

## Email Template Features

The generated email includes:

- **Professional HTML styling** with CSS
- **Summary section** with total transactions and amount
- **Category breakdown** with individual transaction details
- **Responsive design** that works on mobile and desktop
- **Automatic timestamp** when the report was generated

## API Usage Examples

### 1. Register User with Email

```bash
# This would require updating AuthController to accept email
POST /api/auth/register
Content-Type: application/json
{
  "username": "john_doe",
  "password": "securepassword",
  "email": "john@example.com"
}
```

### 2. Send Manual Report to Authenticated User

```bash
POST /api/reports/send-manual
Authorization: Bearer your-jwt-token
```

### 3. Send Report to Specific User (Admin)

```bash
POST /api/reports/send-to-user/john_doe
Authorization: Bearer admin-jwt-token
```

## Database Migration

The `AppUser` entity now includes an `email` field. When you run the application, Hibernate will automatically add the
email column to your existing `users` table.

For existing users without emails, they won't receive reports until their email is added to the database.

## Testing

### 1. Enable Email for Testing

Set `app.mail.enabled=true` in your properties file.

### 2. Test Manual Report

1. Login to get JWT token
2. Call `POST /api/reports/send-manual` with token
3. Check your email for the report

### 3. Disable Email in Development

Set `app.mail.enabled=false` to disable email sending during development.

## Troubleshooting

### Common Issues:

1. **Authentication Failed**
    - Check username/password are correct
    - For Gmail, ensure you're using App Password, not regular password
    - Verify 2FA is enabled for Gmail

2. **No Email Received**
    - Check spam/junk folder
    - Verify user has email address in database
    - Check application logs for errors
    - Ensure `app.mail.enabled=true`

3. **Connection Timeout**
    - Verify SMTP host and port
    - Check firewall settings
    - Try different SMTP provider

### Log Messages to Watch:

- `"Email is disabled. Skipping email for user: {}"` - Email is disabled
- `"User {} has no email address. Skipping email."` - Missing email in database
- `"Monthly report sent successfully to: {}"` - Success
- `"Failed to send email to {}: {}"` - Email sending failed

## Customization

### 1. Change Email Template

Modify the `generateEmailContent()` method in `EmailService.java` to customize the email appearance.

### 2. Change Schedule

Modify the `@Scheduled` annotation in `ReportScheduler.java`:

- `"0 0 1 1 * ?"` - First day of month at 1:00 AM
- `"0 0 9 * * ?"` - Every day at 9:00 AM
- `"0 0 9 * * MON"` - Every Monday at 9:00 AM

### 3. Add More Report Types

Extend `EmailService` to support weekly reports, category-specific reports, etc.

## Security Considerations

1. **Never commit email credentials** to version control
2. **Use environment variables** in production
3. **Use App Passwords** instead of regular passwords for Gmail
4. **Validate email addresses** before storing in database
5. **Implement rate limiting** for manual report endpoints

## Future Enhancements

Potential improvements:

- PDF report attachments
- Weekly/quarterly reports
- Email templates selection
- Unsubscribe functionality
- Email preferences per user
- Report scheduling per user