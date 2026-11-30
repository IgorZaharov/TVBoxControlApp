package com.tvboxremote.app.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The IR emitter of the phone (ConsumerIrManager). Android has no public API to receive IR,
 * so the app only sends. A transmit blocks until the signal is out, so it runs off the main thread.
 */
class IrBlaster(context: Context) {
    private val manager = context.applicationContext.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val busy = AtomicBoolean(false)
    private var toggle = false

    /** True if the phone has an IR emitter. */
    val available: Boolean = runCatching { manager?.hasIrEmitter() == true }.getOrDefault(false)

    /**
     * Sends [code] once. A press that comes while the previous signal is still going out is dropped,
     * so a held button does not queue signals. [onResult] runs on a background thread with false on an error.
     */
    fun send(code: IrCode, onResult: (Boolean) -> Unit = {}) {
        val ir = manager
        if (ir == null || !available) { onResult(false); return }
        // Only RC5 uses the toggle bit. It changes on each RC5 press, so a press on another button between
        // two presses of the same RC5 key does not make the device see one held key.
        val rc5 = code is IrCode.Protocol && code.protocol == IrProtocol.RC5
        val signal = try {
            IrEncoder.encode(code, if (rc5) !toggle else toggle)
        } catch (e: RuntimeException) {
            Log.w(TAG, "IR code not valid", e)
            onResult(false)
            return
        }
        if (!busy.compareAndSet(false, true)) return
        if (rc5) toggle = !toggle
        scope.launch {
            val ok = try {
                ir.transmit(signal.frequency, signal.pattern)
                true
            } catch (e: Exception) {
                // For example a frequency that the emitter does not support, or a signal longer than 2 s.
                Log.w(TAG, "IR transmit failed", e)
                false
            } finally {
                busy.set(false)
            }
            onResult(ok)
        }
    }

    private companion object {
        const val TAG = "TVBoxRemote"
    }
}
