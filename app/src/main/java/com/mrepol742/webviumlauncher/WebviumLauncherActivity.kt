package com.mrepol742.webviumlauncher

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.SearchView
import androidx.activity.ComponentActivity
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class WebviumLauncherActivity : ComponentActivity() {

    private lateinit var appDrawerRecyclerView: RecyclerView
    private lateinit var appDrawerSearchView: SearchView
    private lateinit var homeRecyclerView: RecyclerView
    private lateinit var adapter: AppAdapter

    private val allApps = mutableListOf<AppInfo>()
    private val filteredApps = mutableListOf<AppInfo>()
    private val homeShortcuts = mutableListOf<AppInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* enableEdgeToEdge();*/
        setContentView(R.layout.activity_webvium_launcher)

        appDrawerRecyclerView = findViewById(R.id.appDrawerRecyclerView)
        appDrawerSearchView = findViewById(R.id.appDrawerSearchView)
        homeRecyclerView = findViewById(R.id.homeRecyclerView)

        initHome();
        initAppDrawer();
        initSearch()
        loadApps()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initHome() {
        homeRecyclerView.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        homeRecyclerView.layoutManager = GridLayoutManager(this, 4)

        homeRecyclerView.adapter = AppAdapter(filteredApps) { app ->
            startActivity(app.launchIntent)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initAppDrawer() {
        val blurLayer = findViewById<View>(R.id.blurLayer)
        val appDrawer = findViewById<View>(R.id.appDrawer)
        val motionLayout = findViewById<MotionLayout>(R.id.motionLayout)
        if (BuildConfig.DEBUG) motionLayout.setDebugMode(MotionLayout.DEBUG_SHOW_PROGRESS)

        appDrawerRecyclerView.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        appDrawerRecyclerView.layoutManager = GridLayoutManager(this, 4)
        /*ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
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
        }*/

        adapter = AppAdapter(filteredApps) { app ->
            if (appDrawer.alpha == 1f) {
                startActivity(app.launchIntent)
            }
        }

        appDrawerRecyclerView.adapter = adapter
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

    private fun initSearch() {
        appDrawerSearchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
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