# Android Step Counter App

A sophisticated Android application that uses device sensors to track walking steps with real-time visualization and goal-setting functionality.

## Features

### 🚶‍♂️ Step Detection
- **Advanced Algorithm**: Uses linear accelerometer sensor with peak detection
- **Real-time Tracking**: Continuous step counting with background service
- **Accurate Detection**: Sophisticated filtering to minimize false positives

### 📊 Data Visualization
- **Live Charts**: Real-time bar chart showing steps per minute
- **Progress Tracking**: Visual progress bar for goal achievement
- **Sensor Display**: Live X, Y, Z acceleration values

### 🎯 Goal Management
- **Custom Goals**: Set personalized daily step targets
- **Progress Monitoring**: Track progress with visual indicators
- **Smart Notifications**: Alerts for goal achievement and recommendations

### 🔔 Notification System
- **Achievement Alerts**: Notifications when reaching step goals
- **Warning System**: Suggests goal adjustments when exceeding 5x target
- **Background Updates**: Continues tracking even when app is closed

## Screenshots

### Main Interface
- Real-time step counter with goal progress
- Live acceleration data display
- Interactive bar chart showing steps over time
- Start/Stop recording controls

### Goal Setting
- Simple interface to set step targets
- Immediate goal activation and tracking

## Technical Details

### Architecture
- **MVVM Pattern**: Clean separation of concerns
- **Background Service**: Continuous sensor monitoring
- **Broadcast Communication**: Real-time data updates between components
- **State Persistence**: Maintains data across app lifecycle events

### Sensor Technology
- **Linear Accelerometer**: Measures acceleration excluding gravity
- **Peak Detection Algorithm**: Identifies step patterns in acceleration data
- **Threshold Filtering**: Configurable sensitivity for different walking styles

### Dependencies
```gradle
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'  // Charts
implementation 'com.opencsv:opencsv:5.6'                   // CSV export
implementation 'androidx.appcompat:appcompat:1.6.1'        // Android support
implementation 'com.google.android.material:material:1.9.0' // Material Design
```

## Requirements

- **Android 7.0** (API level 24) or higher
- **Linear Accelerometer** sensor support
- **Storage Permission** for data export (optional)
- **Notification Permission** for goal alerts

## Installation

### From Source
1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/step-tracker-android.git
   cd android-step-counter
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Build and Run**
   - Connect an Android device or start an emulator
   - Click "Run" or press `Ctrl+R` (Windows/Linux) / `Cmd+R` (Mac)

### APK Installation
1. Download the latest APK from [Releases](../../releases)
2. Enable "Install from Unknown Sources" in device settings
3. Install the APK file

## Usage

### Getting Started
1. **Launch the app** - Opens with goal setting screen
2. **Set your step goal** - Enter desired daily steps target
3. **Start recording** - Tap "Start Recording" to begin step tracking
4. **Monitor progress** - Watch real-time updates and chart visualization

### Features Guide
- **Recording Control**: Green button starts tracking, red button stops
- **Goal Management**: Use "Reset Goal" to modify your target
- **Data Visualization**: Bar chart updates every minute with step count
- **Background Tracking**: App continues counting steps when minimized

### Notifications
- **Goal Achievement**: Celebrates when you reach your target
- **Overachievement Warning**: Suggests increasing goal when you exceed 5x target

## Algorithm Details

### Step Detection Process
1. **Sensor Reading**: Continuous linear accelerometer monitoring
2. **Magnitude Calculation**: `√(x² + y² + z²)` for total acceleration
3. **Peak Detection**: Identifies local maxima in acceleration patterns
4. **Threshold Validation**: Filters peaks above configurable thresholds
5. **Step Counting**: Increments counter for validated step patterns

### Configurable Parameters
```java
private static final double accSignificantThres = 0.1;  // Minimum peak significance
private static final double accStepThres = 1.5;         // Step validation threshold
```

## Development

### Project Structure
```
app/src/main/java/com/example/assignment2/
├── MainActivity.java           # Main UI controller
├── GoalActivity.java          # Goal setting interface
├── SensorUpdateService.java   # Background sensor service
├── SensorData.java           # Sensor data model
└── AccuracyData.java         # Sensor accuracy model
```

### Key Classes
- **MainActivity**: Handles UI updates, chart management, and user interactions
- **SensorUpdateService**: Background service for continuous sensor monitoring
- **SensorData/AccuracyData**: Parcelable classes for inter-component communication

### Building
```bash
./gradlew assembleDebug      # Debug build
./gradlew assembleRelease    # Release build
./gradlew test              # Run unit tests
```

## Contributing

1. **Fork the repository**
2. **Create a feature branch** (`git checkout -b feature/amazing-feature`)
3. **Commit your changes** (`git commit -m 'Add amazing feature'`)
4. **Push to the branch** (`git push origin feature/amazing-feature`)
5. **Open a Pull Request**

### Development Guidelines
- Follow Android development best practices
- Maintain backward compatibility with API level 24+
- Add unit tests for new functionality
- Update documentation for significant changes

## Troubleshooting

### Common Issues
- **No step detection**: Ensure device has linear accelerometer sensor
- **Inaccurate counting**: Adjust threshold values for your walking style
- **Background stopping**: Check battery optimization settings
- **Notifications not showing**: Verify notification permissions

### Performance Tips
- **Battery Optimization**: App uses efficient sensor sampling rates
- **Memory Management**: Automatic cleanup of chart data over time
- **Sensor Accuracy**: Wait for "High Accuracy" status for best results

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- **MPAndroidChart** library for excellent charting capabilities
- **Android Sensor Framework** for robust sensor access
- **Material Design** guidelines for UI/UX inspiration

## Version History

- **v1.0.0** - Initial release with core step counting functionality
- Features: Step detection, goal setting, real-time charts, notifications

## Support

For questions, issues, or contributions:
- **Issues**: [GitHub Issues](../../issues)
- **Discussions**: [GitHub Discussions](../../discussions)
- **Email**: [contact@yourname.com](mailto:contact@yourname.com)

---

**Made with ❤️ for fitness enthusiasts and Android developers**
