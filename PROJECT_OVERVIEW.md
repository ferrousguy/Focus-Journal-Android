# Focus Journal - iOS SwiftUI Project Overview

This document provides a comprehensive overview of the Focus Journal iOS app built with SwiftUI and Adapty SDK integration. This overview is intended to help with creating an Android Jetpack Compose version of the project.

## Project Description

Focus Journal is a simple mood journaling app that demonstrates premium feature access control using the Adapty SDK. Users can log daily thoughts/moods and view their entry history, with the history feature being locked behind a premium subscription paywall.

## Core Functionality

### 1. Journal Entry Creation
- **Purpose**: Users can create and save daily journal entries about their focus
- **UI Elements**: Text field for input, save button
- **Behavior**: Entries are automatically timestamped and stored locally
- **Location**: `HomeView.swift:27-39, 102-106`

### 2. Premium Access Control
- **Purpose**: Restricts history viewing to premium subscribers
- **Logic**: Check user's subscription status before showing history vs. paywall
- **Integration**: Uses Adapty SDK to determine premium access
- **Location**: `HomeView.swift:43-52`, `ProfileManager.swift:15-24`

### 3. Paywall Integration
- **Purpose**: Show subscription purchase interface for non-premium users
- **Features**: Purchase, restore, error handling
- **SDK**: Uses AdaptyUI for paywall presentation
- **Location**: `HomeView.swift:59-89, 90-99`

### 4. History Viewing (Premium Feature)
- **Purpose**: Display chronological list of all journal entries
- **Access**: Only available to premium subscribers
- **UI**: Navigation sheet with list view
- **Location**: `HistoryView.swift`

## Architecture Overview

### App Structure
```
Focus_JournalApp (App Entry Point)
├── Adapty SDK Initialization
├── ProfileManager Environment Object
└── ContentView (Navigation Container)
    └── HomeView (Main Interface)
        ├── Journal Entry Input
        ├── History Button (Premium Gate)
        ├── Paywall Sheet (Non-Premium)
        └── History Sheet (Premium)
```

### Key Components

#### 1. App Entry Point (`Focus_JournalApp.swift`)
- Initializes Adapty SDK with API key
- Sets up ProfileManager as environment object
- Refreshes user profile on app launch
- **Key SDK Calls**:
  - `Adapty.activate()` - SDK initialization
  - `AdaptyUI.activate()` - UI components initialization

#### 2. Profile Manager (`ProfileManager.swift`)
- **Purpose**: Centralized subscription and data management
- **Key Properties**:
  - `customerProfile: AdaptyProfile?` - User's subscription data
  - `isPremium: Bool` - Computed premium status
  - `entries: [JournalEntry]` - Local journal entries storage
- **Key Methods**:
  - `refreshProfile()` - Fetches latest profile from Adapty
  - `subscriptionPurchased(with:)` - Updates profile after purchase
  - `addEntry(_:)` - Adds new journal entry

#### 3. Data Model (`JournalEntry.swift`)
- Simple data structure for journal entries
- Properties: `id` (UUID), `date` (Date), `entry` (String)
- Conforms to `Identifiable` and `Equatable`

#### 4. UI Components

**HomeView** - Main interface with:
- Text input field for journal entries
- Save button functionality
- Premium-gated history access button
- Paywall integration with callbacks
- Automatic paywall configuration loading

**HistoryView** - Premium feature displaying:
- List of all journal entries
- Date/time stamps
- Entry content

**ContentView** - Simple navigation wrapper

#### 5. Utilities (`View+.swift`)
- Custom SwiftUI view modifier `iflet` for conditional view building
- Used for conditional paywall presentation

## Adapty SDK Integration Details

### Configuration Constants (`AppConstants.swift`)
```swift
struct AppConstants {
  struct Adapty {
    static let apiKey = "API key goes here"
    static let accessLevelID = "premium"
    static let placementID = "on_show_history"
  }
}
```

### SDK Initialization Flow
1. App launch triggers Adapty SDK activation
2. AdaptyUI activation for paywall components
3. Profile refresh to get current subscription status
4. Paywall configuration loading for non-premium users

### Premium Status Determination
The app checks three conditions for premium access:
- `accessLevel.isActive` - Active subscription
- `accessLevel.isInGracePeriod` - Grace period access
- `accessLevel.isLifetime` - Lifetime purchase

### Paywall Integration
- **Placement**: "on_show_history" - triggers when user tries to view history
- **Purchase Callbacks**: Updates profile manager on successful purchase
- **Restore Callbacks**: Handles subscription restoration
- **Error Handling**: TODO items for user-facing error presentation

## User Flow

### Non-Premium User Journey
1. Launch app → Profile refreshes → Premium status: false
2. Create journal entries freely
3. Tap "View History" → Paywall appears
4. Complete purchase → Profile updates → History unlocked

### Premium User Journey
1. Launch app → Profile refreshes → Premium status: true
2. Create journal entries freely
3. Tap "View History" → History view opens directly

## Technical Requirements for Android Version

### Dependencies Needed
- Adapty Android SDK
- AdaptyUI Android (if available) or custom paywall implementation
- Local data storage solution (Room database recommended)
- Date/time formatting utilities

### Key Android Equivalents
- `@Observable` → `ViewModel` with `StateFlow`/`LiveData`
- SwiftUI `@Environment` → Hilt dependency injection or manual DI
- SwiftUI sheets → Navigation Component or Dialog fragments
- Local array storage → Room database with repository pattern

### API Integration Points
1. SDK initialization in Application class
2. Profile refresh on app launch
3. Premium status checking before feature access
4. Paywall presentation and purchase handling
5. Subscription restoration

### UI Components to Implement
1. **Main Screen**: Text input, save button, history access button
2. **Paywall Screen**: Purchase interface (custom or SDK-provided)
3. **History Screen**: List of journal entries with dates
4. **Navigation**: Bottom tabs or single-activity navigation

### Data Persistence
The iOS version uses in-memory storage. For Android, consider:
- Room database for journal entries
- SharedPreferences for simple settings
- Adapty SDK handles subscription data persistence

## Environment Setup Requirements
- Adapty account with configured products and placements
- API key from Adapty dashboard
- Access level ID: "premium"
- Placement ID: "on_show_history"
- Paywall configuration in Adapty dashboard

## Testing Considerations
- Test both premium and non-premium user flows
- Verify purchase and restore functionality
- Test offline/online state handling
- Validate proper error handling for network issues
- Test subscription status changes and profile updates

This overview should provide sufficient detail to recreate the Focus Journal functionality in Android with Jetpack Compose while maintaining the same user experience and business logic.