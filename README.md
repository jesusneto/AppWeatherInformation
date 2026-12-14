# App Weather Information ⛅

App Weather Information is a native Android application developed with Kotlin that allows users to search for current weather conditions by city. It retrieves weather information from the [OpenWeather API](https://openweathermap.org/api) and displays the results through a simple user interface.

## Screenshots

<p align="center">   <img     src="./media/app_weather_information_2.png"     alt="Weather information displayed after a successful city search"     width="360"   /> </p>

## Technologies Used

- **[Kotlin](https://kotlinlang.org/):** Main programming language.
- **[Android SDK](https://developer.android.com/):** Android application development platform.
- **[Retrofit](https://square.github.io/retrofit/):** HTTP client used to communicate with REST APIs.
- **[Dagger Hilt](https://dagger.dev/hilt/):** Dependency injection.
- **[Android ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel):** Manages UI-related data.
- **[LiveData](https://developer.android.com/topic/libraries/architecture/livedata):** Observable data holder used to update the user interface.
- **[Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html):** Handles asynchronous operations without blocking the main thread.
- **[Gson](https://github.com/google/gson):** JSON serialization and deserialization.

## Architecture

The application currently follows the **Model-View-ViewModel (MVVM)** architectural pattern.

- **View:** Handles user interactions and displays weather information.
- **ViewModel:** Manages UI-related data and coordinates weather requests.
- **Model:** Represents the weather information retrieved from the API.

The application uses Retrofit for network communication and Hilt for dependency injection.

## Requirements

- Android Studio compatible with Android Gradle Plugin 8.7.3.
- JDK 17 or later (successfully tested with JDK 21).
- Android SDK Platform 34.
- An OpenWeather API key.
- Internet connection.

The project uses Gradle 8.9 through the included Gradle Wrapper.

The minimum supported Android version is API 24 (Android 7.0).

## Installation

### 1. Clone the repository

```bash
git clone https://github.com/jesusneto/AppWeatherInformation.git
```

### 2. Open the project

Open the cloned project directory in Android Studio and allow Gradle to synchronize its dependencies.

### 3. Configure the OpenWeather API key

Create an account at [OpenWeather](https://home.openweathermap.org/users/sign_up) and generate an API key.

In the project's root directory, locate `local.properties` and add the following property:

```properties
OPEN_WEATHER_API_KEY=YOUR_OPENWEATHER_API_KEY
```

Replace `YOUR_OPENWEATHER_API_KEY` with your actual API key.

Do not commit `local.properties` or expose your API key in source code or public repositories.

**Security note:** The current implementation makes requests directly from the Android application. The API key is incorporated into the application binary and can potentially be extracted. A backend intermediary is recommended for production applications.

### 4. Build the application

On Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

On macOS or Linux:

```bash
./gradlew :app:assembleDebug
```

You can also build and run the application directly through Android Studio using an emulator or compatible Android device.

## License

This project is licensed under the [MIT License](./LICENSE).
