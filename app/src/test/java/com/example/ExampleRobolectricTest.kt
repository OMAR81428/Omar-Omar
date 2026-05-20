package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.ConnectionProtocol
import com.example.ui.viewmodel.ScreenState
import com.example.ui.viewmodel.SecureViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Secure Hub", appName)
  }

  @Test
  fun `calculator normal usage`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SecureViewModel(app)

    // Build formula: 4 x 5 = 20
    viewModel.onCalculatorKey("4")
    viewModel.onCalculatorKey("×")
    viewModel.onCalculatorKey("5")
    assertEquals("4×5", viewModel.calcDisplay)

    viewModel.onCalculatorKey("=")
    assertEquals("20", viewModel.calcResult)
  }

  @Test
  fun `secret backdoor triggers Control Room`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SecureViewModel(app)

    assertEquals(ScreenState.CALCULATOR, viewModel.currentScreen)

    // Type backdoor sequence: 121100
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("2")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("0")
    viewModel.onCalculatorKey("0")

    assertEquals(ScreenState.CONTROL_ROOM, viewModel.currentScreen)
  }

  @Test
  fun `secret backdoor triggers Security Settings`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SecureViewModel(app)

    assertEquals(ScreenState.CALCULATOR, viewModel.currentScreen)

    // Type security backdoor sequence: 111200
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("2")
    viewModel.onCalculatorKey("0")
    viewModel.onCalculatorKey("0")

    assertEquals(ScreenState.SECURITY_SETTINGS, viewModel.currentScreen)
  }

  @Test
  fun `emergency panic triggers reset to calculator`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SecureViewModel(app)

    // Force control room first
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("2")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("1")
    viewModel.onCalculatorKey("0")
    viewModel.onCalculatorKey("0")
    assertEquals(ScreenState.CONTROL_ROOM, viewModel.currentScreen)

    // Trigger emergency panic
    viewModel.triggerEmergency()
    assertEquals(ScreenState.CALCULATOR, viewModel.currentScreen)
    assertEquals("", viewModel.calcDisplay)
    assertEquals("", viewModel.calcResult)
  }

  @Test
  fun `changing network connection protocols`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SecureViewModel(app)

    // Default connection protocol
    assertEquals(ConnectionProtocol.CLOUD, viewModel.connectionProtocol)

    viewModel.setProtocol(ConnectionProtocol.LOCAL)
    assertEquals(ConnectionProtocol.LOCAL, viewModel.connectionProtocol)
  }
}
