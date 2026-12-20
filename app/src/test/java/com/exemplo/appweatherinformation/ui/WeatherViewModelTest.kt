
package com.exemplo.appweatherinformation.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.exemplo.appweatherinformation.data.model.RemoteWeather
import com.exemplo.appweatherinformation.data.model.RemoteWeatherCondition
import com.exemplo.appweatherinformation.data.model.RemoteWeatherDescription
import com.exemplo.appweatherinformation.data.model.Wind
import com.exemplo.appweatherinformation.data.source.remote.retrofit.WeatherApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun kelvin273_15ConvertsToZeroCelsius() {
        val viewModel = WeatherViewModel(FakeWeatherApiService(Response.success(createRemoteWeather())))

        val result = viewModel.convertKelvinToCelsius(273.15)

        assertEquals(0.0, result, 0.000001)
    }

    @Test
    fun kelvin293_15ConvertsTo20Celsius() {
        val viewModel = WeatherViewModel(FakeWeatherApiService(Response.success(createRemoteWeather())))

        val result = viewModel.convertKelvinToCelsius(293.15)

        assertEquals(20.0, result, 0.000001)
    }

    @Test
    fun kelvin300ConvertsTo26_85Celsius() {
        val viewModel = WeatherViewModel(FakeWeatherApiService(Response.success(createRemoteWeather())))

        val result = viewModel.convertKelvinToCelsius(300.0)

        assertEquals(26.85, result, 0.000001)
    }

    @Test
    fun getWeather_whenApiReturnsSuccess_updatesWeatherDataAndSearchState() =
        runTest(mainDispatcherRule.testDispatcher) {

            val expectedWeather = createRemoteWeather()
            val fakeApiService = FakeWeatherApiService(
                Response.success(expectedWeather)
            )
            val viewModel = WeatherViewModel(fakeApiService)

            viewModel.getWeather("Anapolis")

            advanceUntilIdle()

            assertEquals(expectedWeather, viewModel.weatherData.value)
            assertEquals(true, viewModel.dataSearchState.value)
            assertEquals("Anapolis", fakeApiService.requestedLocation)
        }

    @Test
    fun getWeather_whenApiReturnsSuccessWithEmptyBody_clearsWeatherDataAndUpdatesSearchState() =
        runTest(mainDispatcherRule.testDispatcher) {

            val fakeApiService = FakeWeatherApiService(
                Response.success<RemoteWeather>(null)
            )
            val viewModel = WeatherViewModel(fakeApiService)

            viewModel.getWeather("Anapolis")

            advanceUntilIdle()

            assertNull(viewModel.weatherData.value)
            assertEquals(false, viewModel.dataSearchState.value)
            assertEquals("Anapolis", fakeApiService.requestedLocation)
        }

    @Test
    fun getWeather_whenApiReturnsError_clearsWeatherDataAndUpdatesSearchState() =
        runTest(mainDispatcherRule.testDispatcher) {

            val errorBody = "Not Found".toResponseBody(
                "text/plain".toMediaType()
            )

            val fakeApiService = FakeWeatherApiService(
                Response.error<RemoteWeather>(404, errorBody)
            )
            val viewModel = WeatherViewModel(fakeApiService)

            viewModel.getWeather("CidadeInexistente")

            advanceUntilIdle()

            assertNull(viewModel.weatherData.value)
            assertEquals(false, viewModel.dataSearchState.value)
            assertEquals("CidadeInexistente", fakeApiService.requestedLocation)
        }

    @Test
    fun getWeather_whenNetworkFails_clearsWeatherDataAndUpdatesSearchState() =
        runTest(mainDispatcherRule.testDispatcher) {

            val fakeApiService = FailingWeatherApiService()
            val viewModel = WeatherViewModel(fakeApiService)

            viewModel.getWeather("Anapolis")

            advanceUntilIdle()

            assertNull(viewModel.weatherData.value)
            assertEquals(false, viewModel.dataSearchState.value)
            assertEquals("Anapolis", fakeApiService.requestedLocation)
        }
}

private class FakeWeatherApiService(
    private val response: Response<RemoteWeather>
) : WeatherApiService {

    var requestedLocation: String? = null

    override suspend fun getSpecificWeather(
        location: String
    ): Response<RemoteWeather> {
        requestedLocation = location
        return response
    }
}

private class FailingWeatherApiService : WeatherApiService {

    var requestedLocation: String? = null

    override suspend fun getSpecificWeather(
        location: String
    ): Response<RemoteWeather> {

        requestedLocation = location

        throw IOException("No internet connection")
    }
}

private fun createRemoteWeather() = RemoteWeather(
    uId = 1,
    cityId = 123,
    name = "Anapolis",
    wind = Wind(
        speed = 2.5,
        deg = 180
    ),
    time = 1700000000,
    timezone = 0,
    weatherDescriptions = listOf(
        RemoteWeatherDescription(
            id = 800L,
            main = "Clear",
            description = "clear sky",
            icon = "01d"
        )
    ),
    weatherCondition = RemoteWeatherCondition(
        temp = 293.15,
        feels_like = 292.15,
        temp_min = 291.15,
        temp_max = 295.15,
        pressure = 1013.0,
        humidity = 60.0
    )
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
