package com.nerter.metronomeprogrammable.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Adapter
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.nerter.metronomeprogrammable.ItemViewModel
import com.nerter.metronomeprogrammable.MainActivity
import com.nerter.metronomeprogrammable.R
import com.nerter.metronomeprogrammable.adapter.ScriptCardAdapter
import com.nerter.metronomeprogrammable.scriptCardModel
import com.nerter.metronomeprogrammable.scriptPopup


interface PopupListener {
    fun onDataReceived(data: MutableList<MutableList<Long>>)
}

class ProgrammingFragment(
    private  val context: MainActivity
) : Fragment(), PopupListener {

    val maxMeasureNumber = 16L
    val minMeasureNumber = 2L
    val maxBPM = 250L
    val minBPM = 40L
    var isInLoopMode = 1L
    var timerMeasureNumber = 4L
    var timerTempoValue = 60L

    var previousScriptPosition = 0
    var currentScriptPosition = 0

    private var dataPackage: MutableList<MutableList<MutableList<Long>>>  = mutableListOf(mutableListOf(mutableListOf(0)), mutableListOf(mutableListOf(0)), mutableListOf(mutableListOf(0)))
    private var dataNumberPerCard = 3
    val scriptCardList = arrayListOf<scriptCardModel>()
    val scriptsList = mutableListOf("Script 1")

    private lateinit var scriptDropDown: Spinner
    private lateinit var scriptDropDownAdapter: scriptDropDownAdapter



    private val viewModel: ItemViewModel by activityViewModels()
    fun sendDataToViewModel(item: MutableList<MutableList<MutableList<Long>>>) {
        viewModel.setItem(item)
    }



    override fun onDataReceived(data: MutableList<MutableList<Long>>) {

        val scriptBoardRecyclerView = view?.findViewById<RecyclerView>(R.id.script_board_recycler_view)
        val scriptCardAdapter = scriptBoardRecyclerView?.adapter as ScriptCardAdapter

        scriptDropDown.setSelection(Adapter.NO_SELECTION);
        var hasToBeRemoved = data[0][0]

        //reconstitution du mot
        var bitsString = ""
        var nameBits = data
        nameBits.removeAt(0)

        for (i in 1..<nameBits.size){
            bitsString += nameBits[i][0]
        }

        //update bits in dataPackage
        makeSureThereIsEnoughLists()
        dataPackage[currentScriptPosition + 1] = nameBits

        //affiche les noms
        setScriptsName()

        //delete
        if (hasToBeRemoved == 1L && dataPackage[0].size > 2){
            scriptsList.removeAt(currentScriptPosition)
            dataPackage.removeAt(currentScriptPosition + 1)
            dataPackage[0].removeAt(currentScriptPosition + 1)

            currentScriptPosition = Math.max(0, currentScriptPosition - 1)
            previousScriptPosition = -1
            updateScriptAdapter()

            instantiateCardItems(scriptCardAdapter, currentScriptPosition)

        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_programming, container, false)

        val addCardButton: Button = view.findViewById(R.id.addButton)
        val resetScriptButton: Button = view.findViewById(R.id.deleteButton)

        val loopCheckBox: CheckBox = view.findViewById(R.id.loopCheckBox)
        val durationInputField: EditText = view.findViewById(R.id.durationInputField)
        val speedInputField: EditText = view.findViewById(R.id.speedInputField)

        val scriptBoardRecyclerView = view.findViewById<RecyclerView>(R.id.script_board_recycler_view)
        scriptBoardRecyclerView.adapter = ScriptCardAdapter(scriptBoardRecyclerView, context, scriptCardList)
        val scriptCardAdapter = scriptBoardRecyclerView.adapter as ScriptCardAdapter

        scriptDropDown = view.findViewById(R.id.scriptDropDown)
        val newScriptButton: ImageButton = view.findViewById(R.id.newScriptButton)
        val editScriptButton: ImageButton = view.findViewById(R.id.editButton)

        viewModel.selectedItem.observe(viewLifecycleOwner, androidx.lifecycle.Observer { item ->
            dataPackage = item


            currentScriptPosition = (dataPackage[0][0][6] - 1).toInt()

            previousScriptPosition = currentScriptPosition

            instantiateCardItems(scriptCardAdapter, currentScriptPosition + 1)

            scriptsList.clear()
            for (i in 0 ..<dataPackage[0].size - 1) {
                scriptsList.add("Script ${i + 1}")
            }
            scriptDropDown.setSelection(dataPackage[0][0][6].toInt() - 1)


            durationInputField.setText(dataPackage[0][0][4].toString())
            speedInputField.setText(dataPackage[0][0][5].toString())

            isInLoopMode = dataPackage[0][0][3]
            if (isInLoopMode == 1L){
                loopCheckBox.isChecked = true
            }
            else{
                loopCheckBox.isChecked = false
            }

            makeSureThereIsEnoughLists()
            setScriptsName()

        })

        addCardButton.setOnClickListener{
            scriptBoardRecyclerView.itemAnimator = DefaultItemAnimator()
            addItem(scriptCardAdapter, scriptCardList.size - 1)
        }

        resetScriptButton.setOnClickListener {
            scriptCardList.clear()
            scriptCardAdapter.notifyDataSetChanged()
            addItem(scriptCardAdapter, 0)

        }

        loopCheckBox.setOnCheckedChangeListener { buttonView, isChecked ->
            if (loopCheckBox.isChecked) {
                isInLoopMode = 1
            } else {
                isInLoopMode = 0
            }
        }

        setInputFieldListener("MeasureNumber", durationInputField, maxMeasureNumber, minMeasureNumber)
        setInputFieldListener("Tempo", speedInputField, maxBPM, minBPM)


        scriptDropDownAdapter = scriptDropDownAdapter(context, scriptsList, resources.getColor(R.color.whiteMainColor, null), resources.getColor(R.color.b, null))
        scriptDropDown.adapter = scriptDropDownAdapter


        newScriptButton.setOnClickListener{
            val index = scriptsList.size
            scriptsList.add("Script ${index + 1}")
            scriptDropDown.setSelection(index)
        }
        scriptDropDown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                currentScriptPosition = position
                if(previousScriptPosition >= 0){
                    updateDataPackage(previousScriptPosition + 1)

                }


                instantiateCardItems(scriptCardAdapter, currentScriptPosition + 1)

                previousScriptPosition = position
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        editScriptButton.setOnClickListener{
            scriptPopup(context, this, scriptsList[currentScriptPosition]).show()


        }

        return view
    }

    override fun onPause() {
        super.onPause()

        dataPackage[0][0] = mutableListOf(dataPackage[0][0][0], dataPackage[0][0][1], dataPackage[0][0][2], isInLoopMode, timerMeasureNumber, timerTempoValue, currentScriptPosition.toLong() + 1, dataPackage[0][0][7])
        updateDataPackage(previousScriptPosition + 1)
        sendDataToViewModel(dataPackage)
    }

    private fun updateDataPackage(position: Int){

        for (i in dataPackage[0].size - 1..<scriptsList.size) {
            dataPackage[0].add(mutableListOf(60, 4, 4))
        }
        dataPackage[0][position].clear()

        for (i in 0..<scriptCardList.size) {
            dataPackage[0][position].add(scriptCardList[i].tempoValue)
            dataPackage[0][position].add(scriptCardList[i].beatValue)
            dataPackage[0][position].add(scriptCardList[i].measureNumber)
        }

    }

    fun addItem(adapter: ScriptCardAdapter, position: Int) {
        scriptCardList.add(scriptCardModel(scriptCardList.size + 1L, 60, 4, 4))
        adapter.notifyItemInserted(position)
    }

    private fun instantiateCardItems(adapter: ScriptCardAdapter, scriptPosition: Int){
        scriptCardList.clear()
        for (i in 0..dataPackage[0][scriptPosition].size - dataNumberPerCard step dataNumberPerCard) {
            scriptCardList.add(scriptCardModel(0, dataPackage[0][scriptPosition][i], dataPackage[0][scriptPosition][i + 1], dataPackage[0][scriptPosition][i + 2]))
        }
        adapter.notifyDataSetChanged()
    }


    fun setInputFieldListener(type: String, inputField: EditText, maxValue: Long, minValue: Long){
        var value: Long
        inputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
            override fun afterTextChanged(editable: Editable?) {
                if(inputField.text.isNotEmpty()){
                    if (inputField.text.toString().toLong() > maxValue){
                        inputField.setText(maxValue.toString())
                        inputField.setSelection(inputField.text.length)

                        value = maxValue
                    }
                    else if (inputField.text.toString().toLong() < minValue){
                        value = minValue
                    }
                    else{
                        value = inputField.text.toString().toLong()
                    }
                }
                else{
                    value = minValue
                }

                if(type == "MeasureNumber"){
                    timerMeasureNumber = value
                }
                if(type == "Tempo"){
                    timerTempoValue = value
                }

            }
        })
    }

    fun setScriptsName(){

        for (i in dataPackage.size..scriptsList.size){
            dataPackage.add(mutableListOf(mutableListOf(0)))
        }
        for (i in 0..<scriptsList.size){

            var bits = ""
            for (j in 0..dataPackage[i + 1].size - 1){
                bits += dataPackage[i + 1][j][0]
            }

            if (dataPackage[i + 1].size >= 8){
                scriptsList[i] = bitsToString(bits)
            }
            updateScriptAdapter()

        }
    }
    fun updateScriptAdapter(){
        scriptDropDownAdapter = scriptDropDownAdapter(context, scriptsList, resources.getColor(R.color.whiteMainColor, null), resources.getColor(R.color.b, null))
        scriptDropDown.adapter = scriptDropDownAdapter
        scriptDropDown.setSelection(currentScriptPosition)
    }
    fun makeSureThereIsEnoughLists(){
        for (i in dataPackage.size..scriptsList.size){
            dataPackage.add(mutableListOf(mutableListOf(0)))
        }
    }

    fun bitsToString(bits: String): String {
        val result = StringBuilder()
        for (i in 0 until bits.length step 8) {
            val chunk = bits.substring(i, i + 8)
            val decimalValue = chunk.toInt(2)
            result.append(decimalValue.toChar())
        }
        return result.toString()
    }


}

class scriptDropDownAdapter(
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
