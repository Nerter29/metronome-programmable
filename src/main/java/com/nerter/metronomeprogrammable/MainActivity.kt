package com.nerter.metronomeprogrammable

// dataPackage = [[[mainTempo(0, 0, 0), mainBeat(0, 0, 1), inProgrammingMode(0, 0, 2), inLoopMode(0, 0, 3), countDownBeat(0, 0, 4), countDownTempo(0, 0, 5), currentScriptPosition(0, 0, 6), currentSpeedMultiplierPosition(0, 0, 7)],
// [script 1(0, 1)], [script 2(0, 2)], [...]], [[bit1 Script1], [bit2 Script1], [...]], [[bit1 Script2], [bit2 Script2], [...]], [...]]

import android.app.Application
import android.content.Context
import android.content.SharedPreferences.Editor
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity;
import com.nerter.metronomeprogrammable.fragments.MainFragment
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nerter.metronomeprogrammable.fragments.ProgrammingFragment
import androidx.activity.viewModels
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

import kotlinx.coroutines.launch


class ItemViewModel : ViewModel() {
    private val mutableSelectedItem = MutableLiveData<MutableList<MutableList<MutableList<Long>>>>()
    val selectedItem: LiveData<MutableList<MutableList<MutableList<Long>>>> get() = mutableSelectedItem

    fun setItem(item: MutableList<MutableList<MutableList<Long>>>) {
        mutableSelectedItem.value = item
    }
}

class MainActivity : AppCompatActivity() {

    private val viewModel: ItemViewModel by viewModels()


    var dataPackage: MutableList<MutableList<MutableList<Long>>> = mutableListOf(mutableListOf(mutableListOf(60, 4, 0, 0, 4, 60, 1, 4), mutableListOf(60, 4, 4)))
    var jsonStringDataPackage: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSplashOnScreen = true
        val delay = 3000L

        splashScreen.setKeepOnScreenCondition{keepSplashOnScreen}
        Handler(Looper.getMainLooper()).postDelayed({ keepSplashOnScreen = false }, delay)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel.selectedItem.observe(this, Observer { item ->
            dataPackage = item
        })

        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        /*
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
         */

        jsonStringDataPackage = sharedPreferences.getString("dataPackage",
            listToJsonString(mutableListOf(mutableListOf(mutableListOf(60, 4, 4, 0, 0, 60, 1, 4), mutableListOf(60, 4, 4)))))
            .toString()
        dataPackage = jsonStringToList(jsonStringDataPackage)
        sendDataToViewModel(dataPackage)

        loadFragment(MainFragment(this))
        val navigationView = findViewById<BottomNavigationView>(R.id.navigation_view)
        navigationView.setOnItemSelectedListener{
            when(it.itemId){
                R.id.main_page -> {
                    loadFragment(MainFragment(this))
                    return@setOnItemSelectedListener true
                }
                R.id.programming_page -> {
                    loadFragment(ProgrammingFragment(this))
                    return@setOnItemSelectedListener true
                }
                else -> false
            }
        }

    }
    private fun loadFragment(fragment: Fragment){
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_container, fragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }

    override fun onStop() {
        super.onStop()
        val editor = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE).edit()
        editor.putString("dataPackage", listToJsonString(dataPackage))
        editor.apply()
    }

    private fun sendDataToViewModel(item: MutableList<MutableList<MutableList<Long>>>) {
        viewModel.setItem(item)
    }

    fun listToJsonString(list: MutableList<MutableList<MutableList<Long>>>): String {
        return Gson().toJson(list)
    }

    fun jsonStringToList(jsonString: String): MutableList<MutableList<MutableList<Long>>> {
        val listType = object : TypeToken<MutableList<MutableList<MutableList<Long>>>>() {}.type
        return Gson().fromJson(jsonString, listType)
    }
}

