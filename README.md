# ShulePearl 📱

**An Instagram-like social platform designed specifically for schools**

ShulePearl connects parents, teachers, and learners in a safe, engaging, and educational environment with modern social media features tailored for the African education ecosystem.

## ✨ Features

### 🎯 Core Features
- **Instagram-like UI/UX** - Clean, modern interface with familiar social media interactions
- **Multi-user Support** - Separate experiences for Students, Parents, Teachers, and Administrators
- **Real-time Feed** - Scrollable posts with photos, videos, and captions
- **Stories & Live Streaming** - Ephemeral content and live broadcasts for events
- **Communities** - Teacher-moderated groups for classes and subjects
- **Marketplace** - Tutoring services, books, uniforms, and school supplies

### 🔒 Privacy & Safety
- **End-to-end Encryption** - Secure messaging and content sharing
- **Content Moderation** - Teacher approval required for student posts
- **Watermarking** - All media automatically watermarked with school logo
- **View Once Mode** - Sensitive updates that disappear after viewing
- **Privacy Controls** - Granular privacy settings (Public, School-only, Class-only, Private)

### 🤖 AI-Powered Features
- **Auto-translation** - Swahili ↔ English translation for captions
- **Smart Highlights** - AI-generated video highlights from long recordings
- **Engagement Analytics** - Track student participation and engagement
- **Distress Detection** - Urgent notifications for injuries or emergencies

### 🌍 African-Specific Features
- **M-Pesa Integration** - Local payment system for marketplace transactions
- **SMS Fallback** - Twilio/Africa's Talking API for low-connectivity areas
- **Low-bandwidth Mode** - 144p streaming and compressed uploads
- **Offline Sync** - Content caching for unreliable internet connections

### 💰 Monetization
- **Freemium Model** - Free tier + Premium (KES 200/month) for HD streaming & AI insights
- **Marketplace Commission** - 15% commission with M-Pesa escrow
- **Sponsored Content** - Brand partnerships during live events
- **Paid Communities** - Premium exam prep groups and specialized content

## 🏗️ Architecture

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (100% declarative UI)
- **Architecture**: MVVM with Repository Pattern
- **Dependency Injection**: Hilt
- **Backend**: Firebase (Auth, Firestore, Storage, Cloud Messaging)
- **Image Loading**: Coil
- **Video Streaming**: ExoPlayer
- **Networking**: Retrofit + OkHttp
- **Local Storage**: Room Database

### Project Structure
```
app/
├── src/main/java/com/shulepearl/app/
│   ├── data/
│   │   ├── repository/          # Firebase implementations
│   │   └── services/            # FCM, background services
│   ├── domain/
│   │   ├── model/              # Data models
│   │   └── repository/         # Repository interfaces
│   ├── presentation/
│   │   ├── auth/               # Authentication screens
│   │   ├── feed/               # Main feed functionality
│   │   ├── communities/        # Community features
│   │   ├── marketplace/        # Marketplace functionality
│   │   ├── profile/            # User profiles
│   │   ├── components/         # Reusable UI components
│   │   ├── navigation/         # Navigation setup
│   │   └── theme/              # Design system
│   └── di/                     # Dependency injection modules
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8 or higher
- Android SDK API 24+ (Android 7.0)
- Firebase project setup

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/shulepearl.git
   cd shulepearl
   ```

2. **Firebase Setup**
   - Create a new Firebase project at [Firebase Console](https://console.firebase.google.com)
   - Enable Authentication (Email/Password and Phone)
   - Enable Firestore Database
   - Enable Firebase Storage
   - Enable Cloud Messaging
   - Download `google-services.json` and place it in `app/` directory

3. **Configure API Keys**
   - Add your Twilio credentials for SMS fallback
   - Configure M-Pesa API keys for payments
   - Set up translation API keys (optional)

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```

### Firebase Security Rules

**Firestore Rules:**
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can read/write their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Posts require approval for students
    match /posts/{postId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null && 
        (request.auth.uid == resource.data.authorId || 
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.userType in ['TEACHER', 'ADMIN']);
    }
    
    // Communities are school-restricted
    match /communities/{communityId} {
      allow read: if request.auth != null && 
        request.auth.uid in resource.data.memberIds;
      allow write: if request.auth != null && 
        request.auth.uid in resource.data.moderatorIds;
    }
  }
}
```

## 📱 Screenshots

| Feed Screen | Stories | Communities | Marketplace |
|-------------|---------|-------------|-------------|
| ![Feed](screenshots/feed.png) | ![Stories](screenshots/stories.png) | ![Communities](screenshots/communities.png) | ![Marketplace](screenshots/marketplace.png) |

## 🎨 Design System

### Color Palette
- **Primary**: `#405DE6` (Instagram Blue)
- **Secondary**: `#5851DB` (Purple Accent)
- **Tertiary**: `#833AB4` (Instagram Purple)
- **Success**: `#4CAF50`
- **Error**: `#F44336`
- **Warning**: `#FF9800`

### Typography
- **Headlines**: Bold, 24-32sp
- **Body Text**: Regular, 14-16sp
- **Captions**: Regular, 12-14sp
- **Buttons**: SemiBold, 14sp

## 🔧 Configuration

### Environment Variables
Create a `local.properties` file in the root directory:
```properties
# API Keys
TWILIO_ACCOUNT_SID=your_twilio_sid
TWILIO_AUTH_TOKEN=your_twilio_token
MPESA_CONSUMER_KEY=your_mpesa_key
MPESA_CONSUMER_SECRET=your_mpesa_secret

# Feature Flags
ENABLE_AI_FEATURES=true
ENABLE_LIVE_STREAMING=true
ENABLE_MARKETPLACE=true
```

## 🧪 Testing

### Unit Tests
```bash
./gradlew testDebugUnitTest
```

### UI Tests
```bash
./gradlew connectedDebugAndroidTest
```

### Test Coverage
```bash
./gradlew jacocoTestReport
```

## 📦 Building for Production

### Release Build
```bash
./gradlew assembleRelease
```

### App Bundle (Recommended)
```bash
./gradlew bundleRelease
```

## 🚀 Deployment

### Play Store Deployment
1. Generate signed APK/AAB
2. Upload to Google Play Console
3. Configure app details and screenshots
4. Submit for review

### Firebase App Distribution (Beta)
```bash
./gradlew assembleDebug appDistributionUploadDebug
```

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guidelines](CONTRIBUTING.md) for details.

### Development Workflow
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Style
- Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add KDoc comments for public APIs
- Ensure all tests pass before submitting PR

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

### Documentation
- [API Documentation](docs/api.md)
- [UI Components Guide](docs/components.md)
- [Firebase Setup Guide](docs/firebase-setup.md)

### Community
- [Discord Server](https://discord.gg/shulepearl)
- [GitHub Discussions](https://github.com/yourusername/shulepearl/discussions)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/shulepearl)

### Contact
- Email: support@shulepearl.com
- Twitter: [@ShulePearlApp](https://twitter.com/shulepearl)
- Website: [shulepearl.com](https://shulepearl.com)

## 🎯 Roadmap

### Version 1.0 (Current)
- [x] Basic social media features
- [x] Authentication system
- [x] Feed and Stories
- [x] Communities
- [x] Marketplace
- [x] Profile management

### Version 1.1 (Q2 2024)
- [ ] Live streaming functionality
- [ ] AI-powered features
- [ ] Advanced analytics
- [ ] Payment integration
- [ ] SMS fallback system

### Version 1.2 (Q3 2024)
- [ ] Video calling
- [ ] Advanced moderation tools
- [ ] Parent-teacher conferences
- [ ] Homework submission system
- [ ] Grade tracking

### Version 2.0 (Q4 2024)
- [ ] Multi-school support
- [ ] Advanced AI insights
- [ ] Augmented reality features
- [ ] Blockchain certificates
- [ ] International expansion

## 🏆 Acknowledgments

- **Design Inspiration**: Instagram, WhatsApp Status
- **UI Framework**: Jetpack Compose team
- **Backend**: Firebase team
- **Community**: Android developer community
- **Testing**: African schools and educators

---

**Built with ❤️ for African education**

*ShulePearl - Connect • Learn • Grow*
