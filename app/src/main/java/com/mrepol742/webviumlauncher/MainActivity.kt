package com.mrepol742.webviumlauncher

import android.content.Intent
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.SearchView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mrepol742.webviumlauncher.ui.theme.WebviumLauncherTheme

class MainActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var adapter: AppAdapter

    private val allApps = mutableListOf<AppInfo>()
    private val filteredApps = mutableListOf<AppInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge();
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.root)
        val blurLayer = findViewById<View>(R.id.blurLayer)
        recyclerView = findViewById(R.id.recyclerView)
        searchView = findViewById(R.id.searchView)

        recyclerView.layoutManager = GridLayoutManager(this, 4)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())

            view.setPadding(
                view.paddingLeft,
                statusBarInsets.top,
                view.paddingRight,
                view.paddingBottom
            )

            insets
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            blurLayer.setRenderEffect(
                RenderEffect.createBlurEffect(
                    30f, // radius X
                    30f, // radius Y
                    Shader.TileMode.CLAMP
                )
            )
        }

        adapter = AppAdapter(filteredApps) { app ->
            startActivity(app.launchIntent)
        }

        recyclerView.adapter = adapter
        setupSearch()
        loadApps()
    }


    private fun loadApps() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfos = pm.queryIntentActivities(intent, 0)

        allApps.clear()
        for (info in resolveInfos) {
            val label = info.loadLabel(pm).toString()
            val packageName = info.activityInfo.packageName
            val icon = info.loadIcon(pm)
            val launchIntent = pm.getLaunchIntentForPackage(packageName) ?: continue


            allApps.add(AppInfo(label, packageName, icon, launchIntent))
        }

        allApps.sortBy { it.label.lowercase() }
        filteredApps.clear()
        filteredApps.addAll(allApps)
        adapter.notifyDataSetChanged()
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false


            override fun onQueryTextChange(newText: String?): Boolean {
                val q = newText.orEmpty().lowercase()
                filteredApps.clear()


                if (q.isEmpty()) {
                    filteredApps.addAll(allApps)
                } else {
                    filteredApps.addAll(allApps.filter {
                        it.label.lowercase().contains(q)
                    })
                }


                adapter.notifyDataSetChanged()
                return true
            }
        })
    }
}