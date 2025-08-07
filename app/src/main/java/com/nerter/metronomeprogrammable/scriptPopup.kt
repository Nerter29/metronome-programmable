package com.nerter.metronomeprogrammable

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import com.nerter.metronomeprogrammable.fragments.PopupListener


class scriptPopup(
    private  val context : MainActivity,
    val listener: PopupListener,
    val baseName: String
): Dialog(context) {
    // scriptEditDataPackage = [[hasToBeDeleted], [bit 1], [bit 2], [...]]
    private var scriptEditDataPackage: MutableList<MutableList<Long>>  = mutableListOf(mutableListOf(1))
    var scriptName = baseName
    var hasToBeDeleted = 0



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.script_popup)

        val crossButton: ImageButton = findViewById(R.id.crossIcon)
        val deleteScriptButton: Button = findViewById(R.id.deleteButton)
        val okButton: Button = findViewById(R.id.OKButton)
        val scriptNameInputField: EditText = findViewById(R.id.scriptNameInputField)

        var dialog = Dialog(context, android.R.style.Theme_Dialog)
        val v = window!!.decorView
        v.setBackgroundResource(android.R.color.transparent)


        scriptNameInputField.setText(baseName)

        crossButton.setOnClickListener{
            dismiss()
        }
        okButton.setOnClickListener{
            dismiss()
        }

        deleteScriptButton.setOnClickListener{
            hasToBeDeleted = 1
            dismiss()

        }
        scriptNameInputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
            override fun afterTextChanged(editable: Editable?) {
                if(scriptNameInputField.text.toString() == ""){
                    scriptName = baseName

                }
                else{
                    scriptName = scriptNameInputField.text.toString()

                    if (scriptNameInputField.text.length >= 21){
                        scriptNameInputField.setText(scriptNameInputField.text.substring(0, 20))
                        scriptNameInputField.setSelection(scriptNameInputField.text.length)
                    }
                }
            }
        })
    }

    override fun onStop() {
        super.onStop()

        updateDataPackage()
        Log.d("bbbb", scriptEditDataPackage.toString())
        sendDataToFragment(scriptEditDataPackage)
    }
    fun updateDataPackage(){
        scriptEditDataPackage = mutableListOf(mutableListOf(hasToBeDeleted.toLong()))
        for (i in 0 ..<stringToBits(scriptName).length) {
            scriptEditDataPackage += mutableListOf(stringToBits(scriptName)[i].toString().toLong())

        }
    }

    fun sendDataToFragment(data: MutableList<MutableList<Long>>) {
        listener.onDataReceived(data)
    }

    fun stringToBits(input: String): String {
        val stringBuilder = StringBuilder()
        for (char in input) {
            val binaryString = Integer.toBinaryString(char.toInt())
            val paddedBinaryString = binaryString.padStart(8, '0')
            stringBuilder.append(paddedBinaryString)
        }
        return stringBuilder.toString()
    }
}