package com.urik.keyboard.settings

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.urik.keyboard.R
import java.io.IOException

class OssLicensesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val rootLayout = createLayout()
        setContentView(rootLayout)

        val toolbar = rootLayout.findViewById<MaterialToolbar>(R.id.oss_licenses_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = getString(R.string.licenses_title)
        }

        val textView = rootLayout.findViewById<TextView>(R.id.oss_licenses_text)
        textView.text = buildLicensesText()

        applyWindowInsets(rootLayout)
    }

    private fun createLayout(): LinearLayout = LinearLayout(this).apply {
        id = View.generateViewId()
        orientation = LinearLayout.VERTICAL
        layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )

        val toolbar =
            MaterialToolbar(context).apply {
                id = R.id.oss_licenses_toolbar
                layoutParams =
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        resources.getDimensionPixelSize(
                            androidx.appcompat.R.dimen.abc_action_bar_default_height_material
                        )
                    )
            }
        addView(toolbar)

        val scrollView =
            ScrollView(context).apply {
                layoutParams =
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    )

                val textView =
                    TextView(context).apply {
                        id = R.id.oss_licenses_text
                        textSize = 14f
                        setTextIsSelectable(true)
                    }
                addView(textView)
            }
        addView(scrollView)
    }

    private fun applyWindowInsets(rootLayout: LinearLayout) {
        val scrollView = rootLayout.getChildAt(1) as ScrollView
        val textView = scrollView.getChildAt(0) as TextView

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val basePadding = (BASE_PADDING_DP * resources.displayMetrics.density).toInt()

            v.setPadding(insets.left, insets.top, insets.right, 0)
            textView.setPadding(
                basePadding,
                basePadding,
                basePadding,
                basePadding + insets.bottom
            )
            windowInsets
        }
    }

    private fun buildLicensesText(): String = LegalNotices.build { name ->
        try {
            assets.open("${LegalNotices.ASSET_DIR}/$name").bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            null
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        android.R.id.home -> {
            finish()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        private const val BASE_PADDING_DP = 16
    }
}
