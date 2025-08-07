package com.nerter.metronomeprogrammable.fragments

import android.R.attr.fragment
import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.RecyclerView
import com.nerter.metronomeprogrammable.ItemViewModel
import com.nerter.metronomeprogrammable.MainActivity
import com.nerter.metronomeprogrammable.R
import com.nerter.metronomeprogrammable.adapter.lightAdapter
import com.nerter.metronomeprogrammable.lightModel
import java.util.*
import kotlin.concurrent.timerTask
import kotlin.math.max
import kotlin.math.min


typealias BPM = Long

class MainFragment(
    private val context: MainActivity
) : Fragment() {
    private var tempoValue = 60L
    private var beatValue = 4L
    var tempoInputFieldValue = tempoValue
    var beatInputFieldValue = beatValue
    var inProgrammingMode = 0L
    var stepList = mutableListOf<String>("")
    var speedMultipliersList = mutableListOf<Float>(2F, 1.75F, 1.5F, 1.25F, 1F, 0.75F, 0.5F, 0.25F)

    private var dataPackage: MutableList<MutableList<MutableList<Long>>> = mutableListOf(mutableListOf(mutableListOf(tempoInputFieldValue, beatInputFieldValue, inProgrammingMode, 0, 4, 60, 1, 4), mutableListOf(60, 4, 4)), mutableListOf(mutableListOf(0)))

    private lateinit var stepDropDown: Spinner
    private lateinit var stepDropDownAdapter: stepDropDownAdapter
    var currentStepPosition = 1

    private lateinit var speedMultiplierDropDown: Spinner
    private lateinit var speedMultiplierDropDownAdapter: speedMultiplierAdapter

    private val viewModel: ItemViewModel by activityViewModels()
    private fun sendDataToViewModel(item: MutableList<MutableList<MutableList<Long>>>) {
        viewModel.setItem(item)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_main, container, false)
        val playButton: ImageButton = view.findViewById(R.id.playButton)
        val minusBeatButton: ImageButton = view.findViewById(R.id.minusBeatButton)
        val plusBeatButton: ImageButton = view.findViewById(R.id.plusBeatButton)
        val minusTempoButton: ImageButton = view.findViewById(R.id.minusTempoButton)
        val plusTempoButton: ImageButton = view.findViewById(R.id.plusTempoButton)
        val tempoInputField: EditText = view.findViewById(R.id.scriptNameInputField)
        val beatInputField: EditText = view.findViewById(R.id.beatInputField)

        val classicSwitchButton: ImageButton = view.findViewById(R.id.classicSwitchButton)
        val programmingSwitchButton: ImageButton = view.findViewById(R.id.addButton)
        val classicText: TextView = view.findViewById(R.id.classicText)
        val programmingText: TextView = view.findViewById(R.id.addText)

        val programmingPreview: ConstraintLayout = view.findViewById(R.id.programmingPreview)
        val stepValueText: TextView = view.findViewById(R.id.stepValueText)
        val measureValueText: TextView = view.findViewById(R.id.MeasureValueText)
        val countDownText: TextView = view.findViewById(R.id.countDown)

        val stopScriptButton: Button = view.findViewById(R.id.stopScriptButton)
        val restartScriptStepButton: Button = view.findViewById(R.id.restartScriptButton)
        stepDropDown = view.findViewById(R.id.stepDropDown)
        speedMultiplierDropDown = view.findViewById(R.id.speedMultiplierDropDown)

        val lightsRecyclerView = view.findViewById<RecyclerView>(R.id.lightRecyclerView)
        lightsRecyclerView.adapter = lightAdapter(lightsRecyclerView, Metronome.lightList, context)
        val lightAdapter = lightsRecyclerView.adapter as lightAdapter


        viewModel.selectedItem.observe(viewLifecycleOwner) { item ->
            tempoInputField.setText(item[0][0][0].toString())
            tempoValue = item[0][0][0]
            tempoInputFieldValue = item[0][0][0]

            beatInputField.setText(item[0][0][1].toString())
            beatValue = item[0][0][1]
            beatInputFieldValue = item[0][0][1]

            inProgrammingMode = item[0][0][2]

            if (inProgrammingMode == 1L) {
                setOnProgrammingMode(requireActivity(), classicSwitchButton, programmingSwitchButton, classicText, programmingText,
                    minusBeatButton, plusBeatButton, minusTempoButton, plusTempoButton,
                    beatInputField, tempoInputField, playButton, programmingPreview, measureValueText, stepValueText, countDownText, lightAdapter)
            }
            dataPackage = item

            updateStepList()
            updateStepAdapter()

            Metronome.updateLightList(lightAdapter, beatInputFieldValue, Activity(), -1)

            speedMultiplierDropDown.setSelection(dataPackage[0][0][7].toInt())
            Metronome.currentSpeedMultiplierPosition = dataPackage[0][0][7]
            Metronome.currentSpeedMultiplier = speedMultipliersList[Metronome.currentSpeedMultiplierPosition.toInt()]

        }

        setOnClassicMode(requireActivity(), classicSwitchButton, programmingSwitchButton, classicText, programmingText,
            minusBeatButton, plusBeatButton, minusTempoButton, plusTempoButton,
            beatInputField, tempoInputField, playButton, programmingPreview, measureValueText, stepValueText, countDownText, lightAdapter
        )

        playButton.setOnClickListener {
            if(inProgrammingMode == 0L){
                if (!Metronome.isPlayingMetronome){
                    Metronome.isPlayingMetronome = true
                    playButton.setImageResource(R.drawable.pause)
                    updateInputField(Metronome.maxBPM, Metronome.minBPM, tempoInputField)
                    tempoValue = tempoInputField.text.toString().toLong()
                    updateInputField(Metronome.maxBeat, Metronome.minBeat, beatInputField)
                    beatValue = beatInputField.text.toString().toLong()
                    Metronome.startClassic(tempoInputField, beatInputField, requireActivity(), measureValueText, lightAdapter)
                }
                else{
                    Metronome.isPlayingMetronome = false
                    playButton.setImageResource(R.drawable.play)
                    Metronome.stop()
                }
            }
            else{
                if (!Metronome.isPlayingMetronome){
                    Metronome.isPlayingMetronome = true
                    playButton.setImageResource(R.drawable.replay)
                    Metronome.resetCounts(1)
                    Metronome.playScript(requireActivity(), true, dataPackage, Metronome.dataNumberPerCard, tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
                }
                else{
                    Metronome.restartScript(requireActivity(), 1, dataPackage, Metronome.dataNumberPerCard, tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
                }
            }
        }
        minusBeatButton.setOnClickListener {
            if(beatInputField.text.isNotEmpty()){
                beatValue = beatInputField.text.toString().toLong() - 1
            }
            else{
                beatValue = Metronome.minBeat - 1
            }
            updateButtons("Beat", beatValue, minusBeatButton, plusBeatButton, beatInputField, true)
        }
        plusBeatButton.setOnClickListener {
            if(beatInputField.text.isNotEmpty()){
                beatValue = beatInputField.text.toString().toLong() + 1
            }
            else{
                beatValue = Metronome.minBeat + 1
            }
            updateButtons("Beat", beatValue, minusBeatButton, plusBeatButton, beatInputField, true)
        }
        minusTempoButton.setOnClickListener {
            if(tempoInputField.text.isNotEmpty()){
                tempoValue = tempoInputField.text.toString().toLong() - 10
            }
            else{
                tempoValue = Metronome.minBPM - 10
            }
            updateButtons("Tempo", tempoValue, minusTempoButton, plusTempoButton, tempoInputField, true)
        }
        plusTempoButton.setOnClickListener {
            if(tempoInputField.text.isNotEmpty()){
                tempoValue = tempoInputField.text.toString().toLong() + 10
            }
            else{
                tempoValue = Metronome.minBPM + 10
            }
            updateButtons("Tempo", tempoValue, minusTempoButton, plusTempoButton, tempoInputField, true)

        }

        tempoInputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
            override fun afterTextChanged(editable: Editable?) {
                if(inProgrammingMode == 0L){
                    val maxValue = Metronome.maxBPM
                    val minValue = Metronome.minBPM
                    if(tempoInputField.text.isNotEmpty()){
                        if (tempoInputField.text.toString().toLong() > maxValue){
                            tempoInputField.setText(maxValue.toString())
                            tempoInputField.setSelection(tempoInputField.text.length)
                            tempoInputFieldValue = maxValue
                        }
                        else if (tempoInputField.text.toString().toLong() < minValue){
                            tempoInputFieldValue = minValue
                        }
                        else{
                            tempoInputFieldValue = tempoInputField.text.toString().toLong()
                        }
                    }
                    else{
                        tempoInputFieldValue = minValue
                    }
                    updateButtons("Tempo", tempoInputFieldValue, minusTempoButton, plusTempoButton, tempoInputField, false)
                }

            }

        })

        beatInputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
            override fun afterTextChanged(editable: Editable?) {
                if(inProgrammingMode == 0L){
                    val maxValue = Metronome.maxBeat
                    val minValue = Metronome.minBeat
                    if(beatInputField.text.isNotEmpty()){
                        if (beatInputField.text.toString().toLong() > maxValue){
                            beatInputField.setText(maxValue.toString())
                            beatInputField.setSelection(beatInputField.text.length)
                            beatInputFieldValue = maxValue
                        }
                        else if (beatInputField.text.toString().toLong() < minValue){
                            beatInputFieldValue = minValue
                        }
                        else{
                            beatInputFieldValue = beatInputField.text.toString().toLong()
                        }
                    }
                    else{
                        beatInputFieldValue = minValue
                    }

                    updateButtons("Beat", beatInputFieldValue, minusBeatButton, plusBeatButton, beatInputField, false)

                    Metronome.updateLightList(lightAdapter, beatInputFieldValue, Activity(), Metronome.ticCountInMeasure)
                    if(Metronome.ticCountInMeasure >= beatInputFieldValue){
                        Metronome.ticCountInMeasure = 0L
                    }
                }
              
            }
        })

        classicSwitchButton.setOnClickListener{
            setOnClassicMode(requireActivity(), classicSwitchButton, programmingSwitchButton, classicText, programmingText,
                minusBeatButton, plusBeatButton, minusTempoButton, plusTempoButton,
                beatInputField, tempoInputField, playButton, programmingPreview, measureValueText, stepValueText, countDownText, lightAdapter)
        }

        programmingSwitchButton.setOnClickListener{
            setOnProgrammingMode(requireActivity(), classicSwitchButton, programmingSwitchButton, classicText, programmingText,
                minusBeatButton, plusBeatButton, minusTempoButton, plusTempoButton,
                beatInputField, tempoInputField, playButton, programmingPreview, measureValueText, stepValueText, countDownText, lightAdapter)
        }

        stopScriptButton.setOnClickListener{
            Metronome.reset(requireActivity(), tempoInputField, beatInputField, playButton, measureValueText, stepValueText, countDownText, lightAdapter, dataPackage)
        }

        restartScriptStepButton.setOnClickListener{
            Metronome.restartScript(requireActivity(), currentStepPosition.toLong(), dataPackage, Metronome.dataNumberPerCard,
                                    tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
        }




        stepDropDown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                currentStepPosition = position + 1
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        updateSpeedMultiplierAdapter()

        speedMultiplierDropDown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedItem = parent?.getItemAtPosition(position).toString().toFloat()
                Metronome.currentSpeedMultiplier = selectedItem
                Metronome.currentSpeedMultiplierPosition = position.toLong()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        return view
    }

    fun updateButtons(buttonType: String, value: Long, minusButton: ImageButton, plusButton: ImageButton,
                      fieldValue: EditText, updatingText: Boolean){
        var maxValue: Long = 0
        var minValue: Long = 0
        if(buttonType == "Tempo"){
            maxValue = Metronome.maxBPM - 10
            minValue = Metronome.minBPM + 10
        }
        if(buttonType == "Beat"){
            maxValue = Metronome.maxBeat - 1
            minValue = Metronome.minBeat + 1
        }
        if(updatingText){
            fieldValue.setText(value.toInt().toString())
            fieldValue.setSelection(fieldValue.text.length)

        }
        when{
            value > maxValue -> {
                disablePlusButton(plusButton)
                enableMinusButton(minusButton)
            }
            value in minValue..maxValue -> {
                enablePlusButton(plusButton)
                enableMinusButton(minusButton)
            }
            value < maxValue -> {
                disableMinusButton(minusButton)
                enablePlusButton(plusButton)
            }
        }

        Metronome.canUpdate = true
    }
    private fun disablePlusButton(plusButton: ImageButton){
        plusButton.isEnabled = false
        plusButton.setImageResource(R.drawable.dark_plus_button)
    }
    private fun disableMinusButton(minusButton: ImageButton){
        minusButton.isEnabled = false
        minusButton.setImageResource(R.drawable.dark_minus_button)
    }
    private fun enablePlusButton(plusButton: ImageButton){
        plusButton.isEnabled = true
        plusButton.setImageResource(R.drawable.plus_button)
    }
    private fun enableMinusButton(minusButton: ImageButton){
        minusButton.isEnabled = true
        minusButton.setImageResource(R.drawable.minus_button)
    }

    private fun updateInputField(maxValue: Long, minValue: Long, inputField: EditText){
        if (inputField.text.toString().isNotEmpty()) {
            val enteredNumber = inputField.text.toString().toDoubleOrNull()

            if (enteredNumber != null){
                if(enteredNumber > maxValue) {
                    inputField.setText(maxValue.toString())
                }
                if(enteredNumber < minValue) {
                    inputField.setText(minValue.toString())
                }
            }
        }
        else{
            inputField.setText(minValue.toString())
        }
    }

    private fun setOnClassicMode(activity: Activity, classicSwitchButton: ImageButton, programmingSwitchButton:ImageButton, classicText:TextView, programmingText:TextView,
                                 minusBeatButton: ImageButton, plusBeatButton: ImageButton, minusTempoButton: ImageButton, plusTempoButton: ImageButton,
                                 beatInputField: EditText, tempoInputField: EditText, playButton: ImageButton, programmingPreview: ConstraintLayout, measureValueText: TextView,
                                 stepValueText: TextView, countDownText: TextView, lightAdapter: lightAdapter){

        classicSwitchButton.setImageResource(R.drawable.left_switch_button_activated)
        programmingSwitchButton.setImageResource(R.drawable.right_switch_button_unactivated)

        classicText.setTextColor(resources.getColor(R.color.b, null))
        programmingText.setTextColor(resources.getColor(R.color.whiteMainColor, null))
        inProgrammingMode = 0L
        enableMinusButton(minusBeatButton); enablePlusButton(plusBeatButton); enableMinusButton(minusTempoButton); enablePlusButton(plusTempoButton)
        beatInputField.isEnabled = true; tempoInputField.isEnabled = true
        Metronome.reset(activity, tempoInputField, beatInputField, playButton, measureValueText , stepValueText, countDownText, lightAdapter, dataPackage)

        programmingPreview.visibility = View.GONE

        Metronome.updateLightList(lightAdapter, beatInputFieldValue, activity, -1)


    }

    private fun setOnProgrammingMode(activity: Activity, classicSwitchButton: ImageButton, programmingSwitchButton:ImageButton, classicText:TextView, programmingText:TextView,
                                     minusBeatButton: ImageButton, plusBeatButton: ImageButton, minusTempoButton: ImageButton, plusTempoButton: ImageButton,
                                     beatInputField: EditText, tempoInputField: EditText, playButton: ImageButton, programmingPreview: ConstraintLayout,
                                     measureValueText: TextView, stepValueText: TextView, countDownText: TextView, lightAdapter: lightAdapter){

        classicSwitchButton.setImageResource(R.drawable.left_switch_button_unactivated)
        programmingSwitchButton.setImageResource(R.drawable.right_switch_button_activated)

        classicText.setTextColor(resources.getColor(R.color.whiteMainColor, null))
        programmingText.setTextColor(resources.getColor(R.color.b, null))
        inProgrammingMode = 1L

        disableMinusButton(minusBeatButton); disablePlusButton(plusBeatButton); disableMinusButton(minusTempoButton); disablePlusButton(plusTempoButton)
        beatInputField.isEnabled = false; tempoInputField.isEnabled = false
        Metronome.reset(activity, tempoInputField, beatInputField, playButton, measureValueText, stepValueText, countDownText, lightAdapter, dataPackage)

        programmingPreview.visibility = View.VISIBLE
        countDownText.visibility = View.GONE

        Metronome.updateLightList(lightAdapter, beatInputFieldValue, activity, -1)

        dataPackage[0][0][0] = tempoInputFieldValue
        dataPackage[0][0][1] = beatInputFieldValue

        speedMultiplierDropDown.setSelection(dataPackage[0][0][7].toInt())


    }

    override fun onPause() {
        super.onPause()
        Metronome.stop()
        Metronome.ticCountInMeasure = 0
        updateValues()
        sendDataToViewModel(dataPackage)
    }
    private fun updateValues(){
        tempoInputFieldValue = min(Metronome.maxBPM, tempoInputFieldValue)
        tempoInputFieldValue = max(Metronome.minBPM, tempoInputFieldValue)
        beatInputFieldValue = min(Metronome.maxBeat, beatInputFieldValue)
        beatInputFieldValue = max(Metronome.minBeat, beatInputFieldValue)

        dataPackage[0][0][0] = tempoInputFieldValue
        dataPackage[0][0][1] = beatInputFieldValue
        dataPackage[0][0][2] = inProgrammingMode
        dataPackage[0][0][7] = Metronome.currentSpeedMultiplierPosition

    }
    private fun updateStepList() {

        stepList.clear()
        for (i in 0..<dataPackage[0][dataPackage[0][0][6].toInt()].size / Metronome.dataNumberPerCard) {
            stepList.add("Étape ${i + 1}")
        }


    }
    fun updateStepAdapter(){
        stepDropDownAdapter = stepDropDownAdapter(requireActivity(), stepList, resources.getColor(R.color.whiteMainColor, null), resources.getColor(R.color.b, null))
        stepDropDown.adapter = stepDropDownAdapter
    }

    fun updateSpeedMultiplierAdapter(){
        speedMultiplierDropDownAdapter = speedMultiplierAdapter(requireActivity(), speedMultipliersList, resources.getColor(R.color.whiteMainColor, null), resources.getColor(R.color.b, null))
        speedMultiplierDropDown.adapter = speedMultiplierDropDownAdapter
    }

    object Metronome {


        const val minBPM: BPM = 40L
        const val maxBPM: BPM = 250L
        const val minBeat = 2L
        const val maxBeat = 8L
        private const val MILLISECONDS_IN_SECOND: Int = 1000
        private const val SECONDS_IN_MINUTE: Int = 60
        private const val highSoundOne = ToneGenerator.TONE_CDMA_HIGH_PBX_S_X4
        private const val lowSoundOne = ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE
        private const val countDownSoundOne = ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK

        const val dataNumberPerCard = 3L

        private var countDownTicCount = 0L
        var ticCountInMeasure = 0L
        var measureCountInStep = 0L

        private var stepNumber = 1L

        private var METRONOME_TONE = ToneGenerator.TONE_CDMA_MED_SSL
        private var metronome: Timer
        var canUpdate = true
        var isPlayingMetronome = false
        var continueScript = true

        var lightList: ArrayList<lightModel> = arrayListOf<lightModel>()

        var currentSpeedMultiplier = 1F
        var currentSpeedMultiplierPosition = 4L


        init {
            metronome = Timer("metronome", true)
        }

        private fun createNewTimer() {

            this.metronome = Timer("metronome", true)

        }

        private fun calculateSleepDuration(bpm: BPM): Long {
            return (MILLISECONDS_IN_SECOND * (SECONDS_IN_MINUTE / bpm.toDouble())).toLong()
        }

        fun startClassic(tempoInputField: EditText, beatInputField: EditText, activity: Activity, measureValueText: TextView, lightAdapter: lightAdapter){

            var tempoValue: Long
            var beatValue: Long

            if(tempoInputField.text.isNotEmpty()){
                if(tempoInputField.text.toString().toLong() < minBPM){
                    tempoValue = minBPM
                }
                else{
                    tempoValue = tempoInputField.text.toString().toLong()
                }
            }
            else{
                tempoValue = minBPM
            }

            if(beatInputField.text.isNotEmpty()){

                if(beatInputField.text.toString().toLong() < minBeat){
                    beatValue = minBeat
                }
                else{
                    beatValue = beatInputField.text.toString().toLong()
                }
            }
            else{
                beatValue = minBeat
            }

            this.metronome.schedule(
                timerTask {
                    if(canUpdate){
                        canUpdate = false
                        updateClassic(tempoInputField, beatInputField, activity, measureValueText, lightAdapter)
                        Log.d("a","a")
                    }
                    else{
                        playSound(activity, beatValue, highSoundOne, lowSoundOne,false, measureValueText, 0L, lightAdapter)
                    }
                },
                0L, calculateSleepDuration(tempoValue)
            )

        }

        fun stop(): Boolean {

            this.metronome.cancel()
            createNewTimer()
            return true
        }


        private fun updateClassic(tempoInputField: EditText, beatInputField: EditText, activity: Activity, measureValueText: TextView, lightAdapter: lightAdapter){
            stop()
            startClassic(tempoInputField, beatInputField, activity, measureValueText, lightAdapter)
        }
        fun resetCounts(stepCount: Long){
            countDownTicCount = 0L
            ticCountInMeasure = 0
            measureCountInStep = 0L
            stepNumber = stepCount
        }

        fun reset(activity: Activity, tempoInputField: EditText, beatInputField: EditText, playButton: ImageButton,
                  measureValueText: TextView, stepValueText: TextView, countDownText: TextView, lightAdapter: lightAdapter, dataPackage: MutableList<MutableList<MutableList<Long>>>){
            stop()
            ticCountInMeasure = 0
            measureCountInStep = 0L
            stepNumber = 1L

            isPlayingMetronome = false
            playButton.setImageResource(R.drawable.play)
            continueScript = false

            updateLightList(lightAdapter, dataPackage[0][0][1], activity, -1)

            activity.runOnUiThread {

                tempoInputField.setText(dataPackage[0][0][0].toString())
                beatInputField.setText(dataPackage[0][0][1].toString())

                measureValueText.text = "0/0"
                stepValueText.text = "0/0"
                countDownText.visibility = View.GONE

            }

        }

        fun restartScript(activity: Activity, step: Long, dataPackage: MutableList<MutableList<MutableList<Long>>>, dataNumberPerCard: Long,
                          tempoInputField: EditText, beatInputField: EditText, playButton: ImageButton, stepValueText:TextView, measureValueText:TextView,
                          countDownText: TextView, lightAdapter: lightAdapter){
            stop()
            resetCounts(step)
            isPlayingMetronome = true
            playButton.setImageResource(R.drawable.replay)
            playScript(activity,true, dataPackage, dataNumberPerCard,
            tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
        }

        fun playScript(activity: Activity, startWithCountDown: Boolean, dataPackage: MutableList<MutableList<MutableList<Long>>>, dataNumberPerCard: Long,
                       tempoInputField: EditText, beatInputField: EditText, playButton: ImageButton, stepValueText: TextView, measureValueText: TextView,
                       countDownText: TextView, lightAdapter: lightAdapter): Boolean {

            continueScript = true
            val currentScriptPosition = dataPackage[0][0][6].toInt()
            val scriptSize = dataPackage[0][currentScriptPosition].size
            val loopCheckBoxBool = dataPackage[0][0][3]
            val countDownDuration = dataPackage[0][0][4]

            if(!startWithCountDown){
                activity.runOnUiThread {
                    val newStepText = "${stepNumber}/${scriptSize / dataNumberPerCard}"
                    stepValueText.text = newStepText
                }
            }
            else{
                val CountDownText = "Compte à Rebours"
                stepValueText.text = CountDownText
            }

            // si on arrive au dernier terme
            if(dataNumberPerCard * (stepNumber - 1) + 2 > scriptSize - 1){
                stepNumber = 1L

                //si loop est false
                if(loopCheckBoxBool == 0L){
                    reset(activity, tempoInputField, beatInputField, playButton, measureValueText, stepValueText, countDownText, lightAdapter, dataPackage)
                }
            }


            if(continueScript){
                var tempoValue: Long
                val beatValue: Long
                val measureNumber: Long

                if (!startWithCountDown || countDownTicCount > countDownDuration){
                    tempoValue = dataPackage[0][currentScriptPosition][(dataNumberPerCard * (stepNumber - 1)).toInt()]
                    beatValue = dataPackage[0][currentScriptPosition][(dataNumberPerCard * (stepNumber - 1)+ 1).toInt()]
                    measureNumber = dataPackage[0][currentScriptPosition][(dataNumberPerCard * (stepNumber - 1)+ 2).toInt()]


                }
                else{
                    tempoValue = dataPackage[0][0][5]
                    beatValue = 4
                    measureNumber = countDownDuration

                }
                tempoValue = (tempoValue * currentSpeedMultiplier).toLong()
                activity.runOnUiThread {
                    tempoInputField.setText(tempoValue.toString())
                    beatInputField.setText(beatValue.toString())
                }



                this.metronome.schedule(
                    timerTask {
                        //metronome
                        if (!startWithCountDown || countDownTicCount > countDownDuration){
                            if(measureCountInStep >= measureNumber){
                                measureCountInStep = 0
                                stepNumber ++
                                stop()
                                playScript(activity,false, dataPackage, dataNumberPerCard, tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
                            }
                            else{
                                playSound(activity, beatValue, highSoundOne, lowSoundOne,true, measureValueText, measureNumber, lightAdapter)
                            }
                        }
                        //countdown
                        else{

                            if(countDownTicCount >= countDownDuration){
                                activity.runOnUiThread {
                                    countDownText.visibility = View.GONE
                                }
                                stop()
                                measureCountInStep = 0L
                                playScript(activity,false, dataPackage, dataNumberPerCard, tempoInputField, beatInputField, playButton, stepValueText, measureValueText, countDownText, lightAdapter)
                            }
                            else{
                                countDownTicCount ++
                                activity.runOnUiThread {
                                    countDownText.visibility = View.VISIBLE
                                    val countDownValueText = (countDownDuration - countDownTicCount + 1L).toString()
                                    countDownText.text = countDownValueText
                                }
                                playSound(activity, countDownDuration, countDownSoundOne, countDownSoundOne,true, measureValueText, 1, lightAdapter)
                            }
                        }

                    },
                    0L, calculateSleepDuration(tempoValue)
                )

            }
            return true
        }


        private fun playSound(activity: Activity, beatValue: Long, highSound: Int, lowSound: Int, doChangeText: Boolean,
                              measureValueText: TextView, countDownDuration: Long, lightAdapter: lightAdapter) {
            ticCountInMeasure ++


            if(ticCountInMeasure == 1L){
                updateLightList(lightAdapter, beatValue, activity, ticCountInMeasure)
                updateLightState(lightAdapter, (ticCountInMeasure - 1).toInt(), lightList, activity)
                METRONOME_TONE = highSound
                if (doChangeText){
                    activity.runOnUiThread {
                        val newMeasureValueText = "${measureCountInStep +1}/$countDownDuration"
                        measureValueText.text = newMeasureValueText
                    }
                }
            }
            else{
                updateLightState(lightAdapter, (ticCountInMeasure - 1).toInt(), lightList, activity)
                METRONOME_TONE = lowSound
            }

            if(ticCountInMeasure >= beatValue){
                ticCountInMeasure = 0L
                measureCountInStep++
            }
            val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
            toneGenerator.startTone(METRONOME_TONE, 10)//10
            toneGenerator.release()


        }

        fun updateLightList(adapter: lightAdapter, newLightNumber:Long, activity: Activity, lightToLightUp: Long) {
            activity.runOnUiThread {
                lightList.clear()

                for (i in 0..<newLightNumber) {

                    if (i == lightToLightUp -1) {
                        lightList.add(lightModel(true))
                    }
                    else{
                        lightList.add(lightModel(false))
                    }
                }
                adapter.notifyDataSetChanged()


            }
        }
        fun updateLightState(adapter: lightAdapter, currentLightIndex: Int, currentLightList: MutableList<lightModel>, activity: Activity) {
            activity.runOnUiThread {
                val previousLightIndex: Int

                if(currentLightIndex == 0){
                    previousLightIndex = (currentLightList.size - 1)
                }
                else{
                    previousLightIndex = currentLightIndex - 1
                }

                currentLightList[currentLightIndex].isLit = true
                currentLightList[previousLightIndex].isLit = false
                adapter.notifyItemChanged(currentLightIndex)
                adapter.notifyItemChanged(previousLightIndex)

            }
        }
    }
}
class stepDropDownAdapter(
    context: Context,
    private val items: List<String>,
    private val textColor: Int,
    private val selectedTextColor: Int
) : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, items) {

    //spinner list
    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent) as TextView
        view.setTextColor(selectedTextColor)
        view.height = 70
        view.setPadding(10, 12, 0, 0)
        view.textSize = 16f
        return view
    }
    //spinner preview
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent) as TextView
        view.setTextColor(textColor)
        view.textSize = 14f
        view.setPadding(16, 0, 0, 4)
        return view
    }
}

class speedMultiplierAdapter(
    context: Context,
    private val items: List<Float>,
    private val textColor: Int,
    private val selectedTextColor: Int
) : ArrayAdapter<Float>(context, android.R.layout.simple_spinner_item, items) {

    //spinner list
    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent) as TextView
        view.setTextColor(selectedTextColor)
        view.height = 70
        view.setPadding(10, 12, 0, 0)
        view.textSize = 16f
        return view
    }
    //spinner preview
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent) as TextView
        view.setTextColor(textColor)
        view.textSize = 14f
        view.setPadding(16, 0, 0, 4)
        return view
    }
}

