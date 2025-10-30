# Event Lottery System Android Application

A comprehensive Android application that implements a fair lottery system for event registration, designed to provide equal opportunities for people to participate in popular community events.

## Overview

This application addresses the problem of unfair event registration where people with time constraints, disabilities, or other limitations cannot compete with those who can constantly refresh web pages to secure spots. The lottery system ensures everyone has an equal chance to participate.

## Key Features

### 🎯 Core Functionality
- **Lottery System**: Fair random selection from waiting lists
- **QR Code Scanning**: Easy event discovery through promotional codes
- **Firebase Integration**: Real-time data synchronization and cloud storage
- **Multi-User Roles**: Entrant, Organizer, and Admin with different privileges
- **Image Upload**: Event poster management with Firebase Storage
- **Geolocation Verification**: Optional location-based registration verification

### 👥 User Roles

#### Entrant
- Join waiting lists for events
- Scan QR codes to discover events
- Receive lottery result notifications
- Accept/decline invitations
- Manage personal profile

#### Organizer
- Create and manage events
- Generate QR codes for promotion
- Conduct lotteries
- Export attendee lists
- Send notifications to participants

#### Administrator
- Manage all events and users
- Remove inappropriate content
- View system logs
- Manage user roles

## Technical Architecture

### Backend Services
- **Firebase Authentication**: Anonymous and email-based authentication
- **Firebase Firestore**: NoSQL database for all application data
- **Firebase Storage**: Image storage for event posters
- **Firebase Cloud Messaging**: Push notifications

### Data Models
- `User`: User profiles with roles and preferences
- `Event`: Event details, dates, and configuration
- `WaitingListEntry`: Participant entries with lottery status
- `Notification`: System notifications and messages
- `QRCodeData`: QR code generation and tracking

### Key Services
- `AuthService`: User authentication and profile management
- `DatabaseService`: Firebase Firestore operations
- `LotteryService`: Core lottery algorithm implementation
- `NotificationService`: Push notification management
- `QRCodeService`: QR code generation and scanning

## Project Structure

```
app/src/main/java/com/example/sample_lottery/
├── models/                 # Data models
│   ├── User.java
│   ├── Event.java
│   ├── WaitingListEntry.java
│   ├── Notification.java
│   └── QRCodeData.java
├── services/               # Business logic services
│   ├── AuthService.java
│   ├── DatabaseService.java
│   ├── LotteryService.java
│   ├── NotificationService.java
│   └── QRCodeService.java
├── ui/                    # User interface
│   ├── event/            # Event-related activities
│   ├── profile/          # User profile management
│   ├── admin/            # Administrative functions
│   └── scanner/          # QR code scanning
└── MainActivity.java     # Main dashboard
```

## User Stories Implemented

### Entrant Features
- ✅ Join/leave waiting lists for events
- ✅ View available events
- ✅ Scan QR codes for event discovery
- ✅ Manage personal profile
- ✅ Receive lottery notifications
- ✅ Accept/decline invitations
- ✅ View event history

### Organizer Features
- ✅ Create events with QR code generation
- ✅ Set registration periods
- ✅ View waiting list participants
- ✅ Conduct lotteries
- ✅ Upload event posters
- ✅ Send notifications
- ✅ Export attendee lists (pending)

### Admin Features
- ✅ Access admin panel
- ✅ Manage events and users
- ✅ View system logs
- ✅ Remove inappropriate content

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK API 24+
- Firebase project setup

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Sample_Lottery
   ```

2. **Firebase Setup**
   - Create a new Firebase project
   - Enable Authentication, Firestore, Storage, and Cloud Messaging
   - Download `google-services.json` and place it in `app/` directory
   - Update the Firebase configuration in the provided `google-services.json`

3. **Build and Run**
   ```bash
   ./gradlew build
   ./gradlew installDebug
   ```

### Firebase Configuration

The application requires the following Firebase services:

- **Authentication**: Anonymous and email authentication
- **Firestore**: Database for all application data
- **Storage**: Image storage for event posters
- **Cloud Messaging**: Push notifications

## Usage Scenarios

### Scenario 1: Event Discovery via QR Code
1. User visits community center
2. Scans QR code for swimming lessons
3. Views event details and registration status
4. Joins waiting list if registration is open
5. Receives lottery result notification
6. Accepts invitation if selected

### Scenario 2: Event Creation by Organizer
1. Organizer creates interpretive dance class
2. Sets event dates and registration period
3. Uploads event poster image
4. Publishes event with generated QR code
5. Monitors waiting list participants
6. Conducts lottery when registration closes
7. Exports final attendee list

### Scenario 3: Lottery Process
1. Registration period ends
2. Organizer initiates lottery
3. System randomly selects participants
4. Notifications sent to selected and non-selected users
5. Selected users can accept or decline
6. Replacement participants selected if needed

## Dependencies

### Core Android
- `androidx.appcompat:appcompat`
- `com.google.android.material:material`
- `androidx.constraintlayout:constraintlayout`

### Firebase
- `com.google.firebase:firebase-bom`
- `com.google.firebase:firebase-auth`
- `com.google.firebase:firebase-firestore`
- `com.google.firebase:firebase-storage`
- `com.google.firebase:firebase-messaging`

### QR Code Scanning
- `com.google.zxing:core`
- `com.journeyapps:zxing-android-embedded`

### Image Loading
- `com.github.bumptech.glide:glide`

### Location Services
- `com.google.android.gms:play-services-location`

## Permissions Required

- `CAMERA`: QR code scanning
- `ACCESS_FINE_LOCATION`: Optional geolocation verification
- `ACCESS_COARSE_LOCATION`: Optional geolocation verification
- `READ_EXTERNAL_STORAGE`: Image selection
- `WRITE_EXTERNAL_STORAGE`: Image storage
- `POST_NOTIFICATIONS`: Push notifications
- `INTERNET`: Firebase connectivity

## Future Enhancements

### Pending Features
- CSV export functionality for attendee lists
- Advanced filtering and search for events
- Event series management
- Payment integration
- Advanced analytics and reporting
- Multi-language support

### Potential Improvements
- Offline support with local caching
- Advanced notification preferences
- Social features and event sharing
- Integration with calendar apps
- Advanced lottery algorithms (weighted, priority-based)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please contact the development team or create an issue in the repository.

---

**Note**: This application is designed to be flexible and extensible, allowing developers to easily add new features or migrate to different platforms while maintaining the core lottery functionality.


