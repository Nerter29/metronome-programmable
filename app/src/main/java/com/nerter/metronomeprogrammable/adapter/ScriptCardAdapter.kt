package com.nerter.metronomeprogrammable.adapter

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nerter.metronomeprogrammable.MainActivity
import com.nerter.metronomeprogrammable.R
import com.nerter.metronomeprogrammable.scriptCardModel


class ScriptCardAdapter(
    private val recyclerView: RecyclerView,
    val context: MainActivity,
    private val scriptCardList: MutableList<scriptCardModel>
) : RecyclerView.Adapter<ScriptCardAdapter.ViewHolder>(){

    init{
        setHasStableIds(true)
    }

    val maxBPM = 250L
    val minBPM = 40L
    val maxBeat = 8L
    val minBeat = 2L
    val maxMeasureNumber = 10000L
    val minMeasureNumber = 1L


    override fun getItemId(position: Int): Long {
        return scriptCardList.indexOf(scriptCardList[position]).toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return scriptCardList.indexOf(scriptCardList[position])
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val stepText: TextView = view.findViewById(R.id.step_text)
        val tempoInputField: EditText = view.findViewById(R.id.tempoInputField)
        val beatInputField: EditText = view.findViewById(R.id.beatInputField)
        val measureNumberInputField: EditText = view.findViewById(R.id.measureNumberInputField)

        val binButton: ImageButton = view.findViewById(R.id.binButton)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_script_cards, parent, false)
        return ViewHolder(view)

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentScriptCard = scriptCardList[position]
        //holder.setIsRecyclable(false)
        currentScriptCard.stepNumber = (position + 1).toLong()
        holder.stepText.text = "Étape ${scriptCardList.indexOf(currentScriptCard) + 1}"
        holder.tempoInputField.setText(currentScriptCard.tempoValue.toString())
        holder.beatInputField.setText(currentScriptCard.beatValue.toString())
        holder.measureNumberInputField.setText(currentScriptCard.measureNumber.toString())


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

                    if(type == "Tempo"){
                        currentScriptCard.tempoValue = value
                    }
                    if(type == "Beat"){
                        currentScriptCard.beatValue = value
                    }
                    if(type == "MeasureNumber"){
                        currentScriptCard.measureNumber = value
                    }
                }

            })
        }

        setInputFieldListener("Tempo", holder.tempoInputField, maxBPM, minBPM)
        setInputFieldListener("Beat", holder.beatInputField, maxBeat, minBeat)
        setInputFieldListener("MeasureNumber", holder.measureNumberInputField, maxMeasureNumber, minMeasureNumber)

        holder.binButton.setOnClickListener{
            if(scriptCardList.size > 1&& position < scriptCardList.size){
                scriptCardList.removeAt(position)
                recyclerView.itemAnimator = null
                notifyItemRemoved(position)
            }
        }


    }

    override fun getItemCount(): Int = scriptCardList.size
}




