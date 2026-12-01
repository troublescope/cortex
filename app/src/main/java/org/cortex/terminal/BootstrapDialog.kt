package org.cortex.terminal

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.graphics.ColorUtils
import org.cortex.terminal.view.Chrome

/**
 * What the first start shows while Ubuntu is unpacked: the mark and name of the app, what is going on
 * and a bar with the share of the archive done so far, in the colors of the terminal's scheme. The bar
 * just moves until the first figure arrives (and for an archive of unknown size).
 */
class BootstrapDialog(activity: Activity) {

    private val view: View = activity.layoutInflater.inflate(R.layout.dialog_bootstrap, null)
    private val messageView: TextView = view.findViewById(R.id.bootstrapMessage)
    private val bar: ProgressBar = view.findViewById(R.id.bootstrapBar)
    private val percent: TextView = view.findViewById(R.id.bootstrapPercent)
    private val dialog: AlertDialog

    init {
        val p = Chrome.palette
        val density = activity.resources.displayMetrics.density
        view.background = Chrome.rounded(p.bar, 24 * density, p.outline, density.toInt().coerceAtLeast(1))
        view.findViewById<TextView>(R.id.bootstrapTitle).setTextColor(p.text)
        messageView.setTextColor(p.textDim)
        percent.setTextColor(p.textDim)
        bar.progressTintList = ColorStateList.valueOf(p.accent)
        bar.progressBackgroundTintList = ColorStateList.valueOf(p.raisedHigh)
        bar.indeterminateTintList = ColorStateList.valueOf(p.accent)

        dialog = AlertDialog.Builder(activity)
            .setView(view)
            .setCancelable(false)
            .create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    var message: CharSequence
        get() = messageView.text
        set(value) {
            messageView.text = value
        }

    var isIndeterminate: Boolean
        get() = bar.isIndeterminate
        set(value) {
            bar.isIndeterminate = value
            percent.visibility = if (value) View.INVISIBLE else View.VISIBLE
        }

    var progress: Int
        get() = bar.progress
        set(value) {
            bar.progress = value
            percent.text = "$value%"
        }

    val isShowing: Boolean get() = dialog.isShowing

    fun show() = dialog.show()

    fun dismiss() = dialog.dismiss()
}

/**
 * Styled connection/download error card shown when the first-run bootstrap download fails,
 * matching [BootstrapDialog] and [Chrome.palette].
 */
class BootstrapErrorDialog(
    activity: Activity,
    title: CharSequence,
    message: CharSequence,
    onRetry: () -> Unit,
    onClose: () -> Unit
) {
    private val dialog: AlertDialog

    init {
        val p = Chrome.palette
        val density = activity.resources.displayMetrics.density
        val hairline = density.toInt().coerceAtLeast(1)
        val view = activity.layoutInflater.inflate(R.layout.dialog_bootstrap_error, null)

        view.background = Chrome.rounded(p.bar, 24 * density, p.outline, hairline)
        view.findViewById<View>(R.id.bootstrapErrorIconBg).background =
            Chrome.rounded(p.raisedHigh, 24 * density)
        view.findViewById<ImageView>(R.id.bootstrapErrorIcon).imageTintList =
            ColorStateList.valueOf(p.accent)

        view.findViewById<TextView>(R.id.bootstrapErrorTitle).apply {
            text = title
            setTextColor(p.text)
        }
        view.findViewById<TextView>(R.id.bootstrapErrorMessage).apply {
            text = message
            setTextColor(p.textDim)
        }

        val closeBtn = view.findViewById<TextView>(R.id.bootstrapErrorClose)
        closeBtn.background = Chrome.rounded(p.raisedHigh, 14 * density, p.outline, hairline)
        closeBtn.setTextColor(p.textDim)

        val retryBtn = view.findViewById<TextView>(R.id.bootstrapErrorRetry)
        retryBtn.background = Chrome.rounded(p.accent, 14 * density)
        val onAccent = if (ColorUtils.calculateLuminance(p.accent) > 0.45) Color.BLACK else Color.WHITE
        retryBtn.setTextColor(onAccent)

        dialog = AlertDialog.Builder(activity)
            .setView(view)
            .setCancelable(false)
            .create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setBackgroundDrawable(
            InsetDrawable(ColorDrawable(Color.TRANSPARENT), (16 * density).toInt())
        )

        closeBtn.setOnClickListener {
            dialog.dismiss()
            onClose()
        }
        retryBtn.setOnClickListener {
            dialog.dismiss()
            onRetry()
        }
    }

    fun show() = dialog.show()
}
