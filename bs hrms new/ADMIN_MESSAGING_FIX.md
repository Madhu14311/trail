# Admin Messaging System - Database Fetch Fix

## Problem Fixed
The admin messaging feature wasn't properly fetching and displaying employee data from the database. Employee dropdown/selection lists were empty, preventing admins from selecting individual or multiple employees to send messages to.

## Root Cause
- Employee data wasn't properly mapped with their IDs (empId)
- Frontend was using employee names as IDs when sending messages instead of actual employee IDs (empId)
- No clear visibility of which employee ID was being used

## Solutions Implemented

### 1. **Enhanced Employee List Mapping**
Created a proper employee list structure that maps both names and IDs:

```javascript
const employeeList = employeeRecords
  .map((employee) => ({
    id: employee.empId || employee.employeeId || String(employee.id),  // Actual ID
    name: getEmployeeName(employee),  // Display name
    employee,  // Full employee object
  }))
  .filter((e) => e.id && e.name)  // Filter out invalid entries
  .sort((a, b) => a.name.localeCompare(b.name));  // Sort by name
```

### 2. **Improved ID Resolution in Message Sending**
Updated `handleSend()` to properly convert employee names to their actual IDs:

**For Single Mode:**
```javascript
const selectedEmp = employeeList.find((e) => e.name === recipient);
if (selectedEmp) {
  payload.employeeId = selectedEmp.id;  // Use actual ID, not name
}
```

**For Multiple Mode:**
```javascript
const selectedIds = selectedEmployees
  .map((name) => {
    const emp = employeeList.find((e) => e.name === name);
    return emp?.id;  // Convert names to IDs
  })
  .filter(Boolean);
payload.employeeIds = selectedIds;
```

### 3. **Enhanced UI Display**
Updated dropdown and multi-select lists to show both employee name AND ID:

**Dropdown Items Now Show:**
- Employee Name: John Doe
- Employee ID: (EMP001)

**Multi-Select Items Now Show:**
- ☐ John Doe (left-aligned)
- EMP001 (right-aligned)

### 4. **Debug Logging Added**
Added console logs to help diagnose data fetching issues:

```javascript
// Log fetched employees
console.log("Fetched employees data:", empData);

// Log processed employee list
console.log("Employee list for messaging:", employeeList);
```

## Files Modified

1. **Nhrms/adminscreens/Admin.js**
   - Enhanced employee list mapping logic
   - Updated handleSend() for proper ID resolution
   - Added debug logging
   - Updated dropdown and multi-select rendering
   - Added new styles for ID display

## What to Check

### 1. **Verify Employee Data is Fetching**
- Open browser Console (F12)
- Look for these logs:
  ```
  [api/config] BASE_URL resolved to...
  Fetched employees data: [...]  // Should show array of employees
  Employee list for messaging: [...]  // Should show mapped objects
  ```

### 2. **Check Employee Table Structure**
The backend `/api/users` endpoint should return employee objects with:
- `empId` - The employee ID (primary identifier for messaging)
- `employeeId` - Alternative ID field (if empId not present)
- `fullName` or `name` - Employee name
- `role` - Employee role (to filter out admins)
- `status` - Employee status (to filter active employees)

**Example expected data:**
```json
[
  {
    "id": 1,
    "empId": "EMP001",
    "fullName": "John Doe",
    "role": "EMPLOYEE",
    "status": "ACTIVE"
  },
  {
    "id": 2,
    "empId": "EMP002",
    "fullName": "Jane Smith",
    "role": "EMPLOYEE",
    "status": "ACTIVE"
  }
]
```

### 3. **Test Employee Selection**
1. Click "Message to Individual" button
2. Select "One" mode
3. Check if employee dropdown shows names like:
   - John Doe (EMP001)
   - Jane Smith (EMP002)
4. Select an employee
5. Type a message
6. Click "Send Message"
7. Check browser console for success/error

### 4. **Backend Validation**
When message is sent, the backend should:
- Receive the actual employee ID (not the name)
- Find the employee in the database
- Create AdminMessage record
- Create notification for the employee

## Troubleshooting

### Issue: Empty employee list in dropdown
**Solution:**
1. Check browser console for "Fetched employees data:" log
2. Verify the `/api/users` endpoint exists and returns data
3. Open Network tab (F12) and check the `/api/users` request:
   - Status should be 200
   - Response should contain employee array

### Issue: Employees not showing full names
**Solution:**
1. Verify employee table has `fullName` or `name` field
2. Check the `getEmployeeName()` function logic
3. For debugging: Add console.log in getEmployeeName() function

### Issue: Message shows "Failed to send message"
**Solution:**
1. Check browser console for error message
2. Verify the employee ID format matches backend expectations
3. Ensure the selected employee ID exists in the database
4. Check backend API logs for errors

### Issue: Too many console logs
**Solution:**
The debug logs can be removed after testing by removing these lines:
```javascript
console.log("Fetched employees data:", empData);
console.log("Employee list for messaging:", employeeList);
```

## API Integration Points

### Frontend Endpoints Used:
1. **Fetch Employees**: `GET ${BASE_URL}/api/users`
   - Returns: Array of employee objects
   - Used for: Population employee dropdown

2. **Send Message**: `POST ${BASE_URL}/api/messages/send`
   - Body: `{ employeeId | employeeIds, message, sendToAll }`
   - Returns: Success confirmation

### Backend Endpoints:
- `GET /api/users` - Must return active, non-admin employees with empId
- `POST /api/messages/send` - Accepts messages for single/multiple/all recipients

## Testing Checklist

- [ ] Console shows employee data being fetched
- [ ] Dropdown displays employee names with IDs
- [ ] Can select a single employee
- [ ] Can select multiple employees (checkboxes visible)
- [ ] Can select "Send to All" option
- [ ] Message sends successfully
- [ ] Backend receives correct employee IDs
- [ ] Message appears in employee's task screen

## Future Improvements

1. Add employee search/filter in dropdown
2. Show employee department/role in dropdown
3. Add ability to filter to specific departments
4. Add message templates
5. Schedule messages for later delivery
6. Show read/unread status for sent messages
