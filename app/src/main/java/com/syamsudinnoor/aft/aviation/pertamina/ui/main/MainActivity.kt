    package com.syamsudinnoor.aft.aviation.pertamina.ui.main

import com.syamsudinnoor.aft.aviation.pertamina.utility.setupPmathWindow
import com.syamsudinnoor.aft.aviation.pertamina.utility.PmathDialog

    import android.app.Dialog
    import android.view.View
    import com.syamsudinnoor.aft.aviation.pertamina.ui.density.quality_control.activity_holder.BridgerQualityControlActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.density.volume_control.activity_holder.VolumeControlActivity
    import android.content.Intent
    import android.os.Bundle
    import android.view.Menu
    import android.view.MenuItem
    import android.view.Window
    import android.widget.Button
    import android.widget.TextView
    import android.widget.Toast
    import androidx.activity.viewModels
    import androidx.appcompat.app.AppCompatActivity
    import androidx.appcompat.widget.SearchView
    import androidx.core.content.ContextCompat
    import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

    import androidx.core.view.ViewCompat
    import androidx.core.view.WindowCompat
    import androidx.core.view.WindowInsetsCompat
    import androidx.recyclerview.widget.GridLayoutManager
    import com.syamsudinnoor.aft.aviation.pertamina.R
    import com.syamsudinnoor.aft.aviation.pertamina.adapter.MainAdapter
    import com.syamsudinnoor.aft.aviation.pertamina.adapter.ItemMenu
    import com.syamsudinnoor.aft.aviation.pertamina.utility.UtilityMenus
    import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.SnoorRoomDatabase
    import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.options.*
    import com.syamsudinnoor.aft.aviation.pertamina.databinding.ActivityMainBinding
    import com.syamsudinnoor.aft.aviation.pertamina.ui.aircraft.AircraftActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.density.DensityActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.dipping_tank.DippingTankActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.activity.ToppingUpActivity
    import androidx.lifecycle.lifecycleScope
    import com.syamsudinnoor.aft.aviation.pertamina.ui.calculator.CalculatorActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.converter.ConverterActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.flashlight.FlashLightActivity
    import com.syamsudinnoor.aft.aviation.pertamina.ui.main.viewmodel.MainLoginViewModel
    import com.syamsudinnoor.aft.aviation.pertamina.ui.stopwatch.StopWatchActivity
    import com.syamsudinnoor.aft.aviation.pertamina.utility.openWhatsApp
    import com.syamsudinnoor.aft.aviation.pertamina.utility.settingDialogGlobal
    import kotlinx.coroutines.launch
    import androidx.core.view.size
    import androidx.core.view.get
    import com.itextpdf.kernel.colors.Color
    import com.syamsudinnoor.aft.aviation.pertamina.ui.stadis.StadisActivity
import com.syamsudinnoor.aft.aviation.pertamina.ui.utility_settings.UtilityDataSettingsActivity

    class MainActivity : AppCompatActivity() {
        private lateinit var binding: ActivityMainBinding
        private lateinit var menuAdapter: MainAdapter
        private var homeMenus = arrayListOf<ItemMenu>()
        private var historyMenus = arrayListOf<ItemMenu>()
        private var selectedSection = R.id.nav_home
        private var searchQuery = ""
        private val mainViewModel: MainLoginViewModel by viewModels()

        override fun onCreate(savedInstanceState: Bundle?) {
            // 1. Install Splash Screen
            val splashScreen = installSplashScreen()
            super.onCreate(savedInstanceState)
            selectedSection = savedInstanceState?.getInt("PMATH_SECTION", R.id.nav_home) ?: R.id.nav_home
            searchQuery = savedInstanceState?.getString("PMATH_SEARCH").orEmpty()
            setupMainActivityUI()

            // 2. Tahan Splash Screen selama ViewModel melakukan pengecekan
            splashScreen.setKeepOnScreenCondition {
                mainViewModel.isLoading.value
            }
            var hasClick : Int = 0
            binding.heroTitle.setOnClickListener {
                hasClick ++
                if(hasClick == 5){
                    val settings : Intent = Intent(this@MainActivity, UtilityDataSettingsActivity::class.java)
                    startActivity(settings)
                    hasClick = 0
                }else if(hasClick >= 3){
                    Toast.makeText(this,"Click Lagi sebanyak ${5 - hasClick} untuk membuka menu", Toast.LENGTH_SHORT).show()
                }
            }

            // 3. Amati hasil pengecekan sesi
            lifecycleScope.launch {
                mainViewModel.isSessionValid.collect { isSessionValid ->
                    // Jika hasil sudah ada (bukan null awal)
                    if (isSessionValid != null) {
                        if (isSessionValid) {
                            // SESI VALID: Lanjutkan setup MainActivity
                            rvInitialize()
                        } else {
                            // SESI TIDAK VALID: Arahkan ke LoginActivity
                            navigateToLogin()
                        }
                    }
                }
            }
        }

        private fun setupMainActivityUI() {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
        setupPmathWindow(binding.root)

            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.isAppearanceLightStatusBars = false
            binding.topAppBar.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary))
            setSupportActionBar(binding.topAppBar)
        }

        private fun navigateToLogin() {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }


        private fun rvInitialize(){
            if (::menuAdapter.isInitialized) return
            menuAdapter = MainAdapter(arrayListOf())
            val options = UtilityOptionsRepository(SnoorRoomDatabase.getDatabase(this))
            options.observeChoices(UtilityGroups.MENU_MAIN).observe(this) {
                homeMenus = UtilityMenus.items(it)
                filteredList(searchQuery)
            }
            options.observeChoices(UtilityGroups.MENU_HISTORY).observe(this) {
                historyMenus = UtilityMenus.items(it)
                filteredList(searchQuery)
            }
            binding.rvHolder.adapter = menuAdapter
            menuAdapter.adapterPassItemCallback { itemMenu ->
                when(itemMenu.code){
                    UtilityMenus.HISTORY_QUALITY_CONTROL -> startActivity(Intent(this, BridgerQualityControlActivity::class.java).putExtra("DETAIL_INDEX", 1))
                    UtilityMenus.HISTORY_VOLUME_CONTROL -> startActivity(Intent(this, VolumeControlActivity::class.java).putExtra("DETAIL_INDEX", 1))
                    UtilityMenus.HISTORY_TOPPING_UP -> startActivity(Intent(this, ToppingUpActivity::class.java).putExtra("DETAIL_INDEX", 1))
                    UtilityMenus.RECEIVING_BRIDGER -> {
                        val intent = Intent(this, DensityActivity::class.java)
                        intent.putExtra(DensityActivity.APP_NAME, itemMenu.name)
                        startActivity(intent)
                    }
                    UtilityMenus.TOPPING_UP ->{
                        val intent = Intent(this,ToppingUpActivity::class.java)
                        intent.putExtra(ToppingUpActivity.APP_NAME, itemMenu.name)
                        startActivity(intent)
                    }
                    UtilityMenus.CHECK_STOCK -> {
                        val intent = Intent(this, DippingTankActivity::class.java)
                        intent.putExtra(DippingTankActivity.APP_NAME, itemMenu.name)
                        startActivity(intent)
                    }
                    UtilityMenus.AIRCRAFT_FUEL_REMAIN ->{
                        val intent = Intent(this, AircraftActivity::class.java)
                        intent.putExtra(AircraftActivity.APP_NAME, itemMenu.name)
                        startActivity(intent)
                    }

                    UtilityMenus.CALCULATOR ->{
                        val intent = Intent(this, CalculatorActivity::class.java)
                        startActivity(intent)
                    }
                    UtilityMenus.STOPWATCH ->{
                        val intent = Intent(this, StopWatchActivity::class.java)
                        startActivity(intent)
                    }
                    UtilityMenus.FLASHLIGHT -> {
                        val intent = Intent(this, FlashLightActivity::class.java)
                        startActivity(intent)
                    }
                    UtilityMenus.CONVERTER -> {
                        val intent = Intent(this, ConverterActivity::class.java)
                        startActivity(intent)
                    }
                    UtilityMenus.CONTACT_DEVELOPER -> openWhatsApp(this,"6285173005241","Halo Developer Saya Ingin Tambah Fitur Baru")

                    UtilityMenus.STADIS -> {
                        val intent = Intent(this, StadisActivity::class.java)
                        startActivity(intent)
                    }
                }

            }
            setSupportActionBar(binding.topAppBar)
            binding.rvHolder.setHasFixedSize(true)
            val columns = resources.getInteger(R.integer.pmath_menu_columns)
            binding.rvHolder.layoutManager = GridLayoutManager(this, columns).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int = when {
                        menuAdapter.isFeatured(position) -> columns
                        menuAdapter.usesFullRow(position) -> if (columns > 2) 2 else columns
                        else -> 1
                    }
                }
            }
            binding.mainNavigation.setOnItemSelectedListener { item ->
                selectedSection = item.itemId
                filteredList(searchQuery)
                true
            }
            binding.mainNavigation.selectedItemId = selectedSection
            filteredList(searchQuery)
        }

        private fun settingDialog(massage: String){
            val dialog = PmathDialog(this)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(false)
            dialog.setContentView(R.layout.costum_delete_quality_control)
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            val titleText : TextView = dialog.findViewById(R.id.txt_title)
            titleText.text = "Konfirmasi Keluar Aplikasi"
            val massageText  : TextView = dialog.findViewById(R.id.txt_massage)
            massageText.text = massage


            val yesButton : Button = dialog.findViewById(R.id.btn_yes)
            yesButton.setOnClickListener {
                val sharedPref = getSharedPreferences("app_prefs", MODE_PRIVATE)
                with(sharedPref.edit()) {
                    clear()
                    apply()
                }

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            val noButton : Button = dialog.findViewById(R.id.btn_no)
            noButton.setOnClickListener {
                dialog.dismiss()
            }
            dialog.show()
        }


        private fun getItemMenu(): ArrayList<ItemMenu> = ArrayList(homeMenus)

        override fun onCreateOptionsMenu(menu: Menu?): Boolean {
            menuInflater.inflate(R.menu.main_menu,menu)
            val searchMenu = menu?.findItem(R.id.search_item)
            val searchView = searchMenu?.let { item ->
                SearchView(androidx.appcompat.view.ContextThemeWrapper(
                    this, R.style.ThemeOverlay_Pmath_AppBar
                )).also { item.actionView = it }
            }
            searchView?.queryHint = resources.getString(R.string.search_hint)
            searchView?.isSubmitButtonEnabled = true
            val c = object : SearchView.OnQueryTextListener{
                override fun onQueryTextSubmit(query: String?): Boolean {
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    filteredList(newText)
                    return true
                }

            }
            searchView?.setOnQueryTextListener(c)
            if (searchQuery.isNotEmpty()) {
                searchMenu?.expandActionView()
                searchView?.setQuery(searchQuery, false)
                searchView?.clearFocus()
            }

            return true
        }

        override fun onOptionsItemSelected(item: MenuItem): Boolean {
            when(item.itemId){
                R.id.about_item -> startActivity(Intent(this, PrivacyPolicyActivity::class.java))
                R.id.logout_item -> {
                    settingDialogGlobal("Konfirmasi Keluar Aplikasi","Apakah Anda yakin keluar aplikasi",
                        this){
                        val sharedPref = getSharedPreferences("app_prefs", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            clear()
                            apply()
                        }

                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                        startActivity(intent)
                        finish()
                    }
                }
            }
            return super.onOptionsItemSelected(item)
        }

        private fun filteredList(newText: String?) {
            searchQuery = newText.orEmpty()
            if (!::menuAdapter.isInitialized) return
            val menus = when (selectedSection) {
                R.id.nav_history -> ArrayList(historyMenus)
                R.id.nav_tools -> ArrayList(getItemMenu().filter { it.code !in UtilityMenus.operational })
                else -> getItemMenu()
            }
            val filtered = ArrayList(menus.filter { it.name.contains(searchQuery, ignoreCase = true) })
            menuAdapter.setFilteredList(filtered)
            binding.homeEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            binding.homeSectionTitle.setText(when (selectedSection) {
                R.id.nav_history -> R.string.pmath_history_section
                R.id.nav_tools -> R.string.pmath_tools_section
                else -> R.string.pmath_home_section
            })
        }

        override fun onSaveInstanceState(outState: Bundle) {
            outState.putInt("PMATH_SECTION", selectedSection)
            outState.putString("PMATH_SEARCH", searchQuery)
            super.onSaveInstanceState(outState)
        }

    }
