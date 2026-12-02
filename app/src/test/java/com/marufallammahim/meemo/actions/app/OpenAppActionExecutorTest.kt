package com.marufallammahim.meemo.actions.app

import com.marufallammahim.meemo.actions.ActionResult
import com.marufallammahim.meemo.actions.MeemoAction
import com.marufallammahim.meemo.apps.AppLaunchResult
import com.marufallammahim.meemo.apps.AppManager
import com.marufallammahim.meemo.core.error.MeemoError
import com.marufallammahim.meemo.core.error.RecoveryActionType
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenAppActionExecutorTest {

    private val appManager = mockk<AppManager>()
    private val executor = OpenAppActionExecutor(appManager)
    private val action = MeemoAction.OpenApplication(
        packageName = "com.example.maps",
        appLabel = "Maps"
    )

    @Test
    fun `reports success only after Android starts the app`() = runTest {
        every { appManager.launchPackage(action.packageName) } returns AppLaunchResult.Launched

        val result = executor.execute(action)

        assertTrue(result is ActionResult.Success)
        assertEquals(
            mapOf("packageName" to action.packageName),
            (result as ActionResult.Success).details
        )
    }

    @Test
    fun `reports an uninstalled app when no launch intent exists`() = runTest {
        every { appManager.launchPackage(action.packageName) } returns AppLaunchResult.NotFound

        val result = executor.execute(action)

        assertEquals(
            MeemoError.ApplicationNotFound(action.appLabel),
            (result as ActionResult.Failed).error
        )
    }

    @Test
    fun `reports a non-retryable failure when Android rejects the start request`() = runTest {
        every { appManager.launchPackage(action.packageName) } returns AppLaunchResult.Failed

        val result = executor.execute(action)
        val error = (result as ActionResult.Failed).error as MeemoError.ApplicationLaunchFailed

        assertEquals("ERR_APP_LAUNCH_FAILED", error.code)
        assertEquals(RecoveryActionType.NONE, error.recoveryAction)
        assertFalse(error.isRetryable)
    }
}
