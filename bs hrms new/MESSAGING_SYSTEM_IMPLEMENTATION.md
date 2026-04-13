# Messaging System Implementation

## Overview
A comprehensive messaging system has been implemented that allows admins to send messages to individual employees, multiple employees, or all employees at once. Employees receive these messages in their "Today's Task" screen and can click to view full message details.

## Features Implemented

### 1. **Admin Side - Send Messages**
   - **Location**: Admin.js
   - **Features**:
     - **Three send modes**:
       - **One**: Send to a single employee (dropdown selection or type name)
       - **Multiple**: Select multiple employees from a checklist
       - **All**: Send to all active employees
     - Real-time employee list search and filtering
     - Message composition with multiline support
     - Loading state during sending
     - Success/error alerts

### 2. **Backend - Message Service**
   - **Files Modified**:
     - `SendMessageRequest.java` - Updated DTO to support multiple recipients and bulk sends
     - `MessageService.java` - Enhanced with multi-recipient logic
   
   - **Capabilities**:
     - Send to single employee
     - Send to multiple specific employees
     - Send to all employees ("broadcast mode")
     - Automatic notification creation for recipients
     - Message persistence in database

### 3. **Employee Side - Receive & View Messages**
   - **Location**: Taskscreen.js
   - **Features**:
     - Messages section displays at top of task screen
     - Shows up to 3 latest messages with:
       - Message preview (truncated)
       - Date and time
       - Admin badge icon
     - "View all messages" button for additional messages
     - Click any message to view full details
     - Automatic message refresh every 30 seconds

### 4. **Message Detail Modal**
   - Full message content display
   - Sender information (Admin)
   - Date and time metadata
   - Clean, readable layout
   - Close button to dismiss

## Technical Architecture

### Frontend Components

#### Admin.js
```javascript
// New state properties:
- sendMode: "single" | "multiple" | "all"
- selectedEmployees: Array<string>
- sending: boolean
- sendToAll: boolean
```

#### Taskscreen.js
```javascript
// New components:
- MessageCard: Displays individual message preview
- MessageDetailModal: Shows full message details

// New state:
- messages: Message[]
- selectedMessage: Message | null

// New methods:
- loadMessages(): Fetch messages for current employee
- Automatic refresh every 30 seconds
```

### Backend Endpoint
```
POST /api/messages/send
Request Body:
{
  "message": "string",
  "employeeId": "string?" (for single),
  "employeeIds": "string[]?" (for multiple),
  "sendToAll": boolean?
}
```

## Message Flow

### Sending Message (Admin)
1. Admin clicks "Message to Individual" button
2. Admin selects send mode (One/Multiple/All)
3. Admin selects recipient(s) or confirms all
4. Admin types message
5. Admin clicks "Send Message"
6. Backend creates AdminMessage records for each recipient
7. Backend creates notifications for each recipient
8. Success alert shown to admin

### Receiving Message (Employee)
1. MessageService sends message to employee
2. NotificationService creates notification record
3. Employee sees message in Taskscreen when they open it
4. Message appears in messages section at top
5. Employee can click to view full details
6. Message details modal shows full information

## Database Changes

### AdminMessage Table
```sql
id (Long) - Primary key
employee_id (Long) - Foreign key to Employee
message_text (TEXT) - Message content
created_at (TIMESTAMP) - Creation time
is_read (BOOLEAN) - Read status (default: false)
```

## UI/UX Improvements

### Admin Screen
- Mode toggle with 3 options (One/Multiple/All)
- Conditional rendering based on selected mode
- Multi-select checkbox list for multiple mode
- Visual confirmation for "Send to All" with count
- Real-time button state (enabled only when valid)

### Task Screen
- Dedicated messages section
- Message preview cards with:
  - Mailbox icon 📬
  - Message title and preview
  - Timestamp
  - Arrow indicator for clickability
- Non-intrusive placement above task summary
- Message detail modal on tap

## API Integration

### Frontend APIs
```javascript
messageApi.sendMessage(payload) // POST /api/messages/send
messageApi.getUserMessages(employeeId) // GET /api/messages/employee/{id}
messageApi.markMessageAsRead(messageId) // PUT /api/messages/{id}/read
```

### Automatic Features
- Messages refresh every 30 seconds
- Handles errors gracefully
- Empty states handled
- Loading indicators provided

## Usage Instructions

### For Admins:
1. Go to Admin Dashboard
2. Click "Message to Individual" button
3. Choose send mode:
   - **One**: Select employee from dropdown or type name
   - **Multiple**: Check multiple employees from list
   - **All**: Confirm to send to all employees
4. Type your message
5. Click "Send Message"
6. Receive confirmation alert

### For Employees:
1. Open your task/dashboard screen
2. Look at "Admin Messages" section at top
3. View up to 3 latest messages
4. Click any message to see full details
5. Messages automatically refresh every 30 seconds

## Error Handling
- Missing employees error handling
- Invalid message validation
- Network error alerts
- Loading states with timeout
- Graceful fallbacks

## Future Enhancements
- Message read status tracking in DB
- Delete messages functionality
- Search/filter messages
- Reply to messages
- Message scheduling
- Rich text formatting
- File attachments
- Message groups/categories

## Files Modified
1. `hrms/src/main/java/.../dto/SendMessageRequest.java` - Enhanced DTO
2. `hrms/src/main/java/.../service/MessageService.java` - Multi-recipient logic
3. `Nhrms/adminscreens/Admin.js` - Complete UI for sending messages
4. `Nhrms/userscreens/Taskscreen.js` - Message display components
5. `Nhrms/api/messageApi.js` - API methods

## Testing Recommendations
1. Test single message sending
2. Test multiple recipients selection
3. Test "Send to All" functionality
4. Test message visibility in employee screen
5. Test message detail modal
6. Test error cases (missing employees, invalid messages)
7. Test auto-refresh functionality
