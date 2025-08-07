package com.nerter.metronomeprogrammable.adapter

import android.content.Context
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.nerter.metronomeprogrammable.R
import com.nerter.metronomeprogrammable.lightModel
import android.widget.LinearLayout
import com.nerter.metronomeprogrammable.MainActivity

class lightAdapter(
    private val recyclerView: RecyclerView,
    private val lightList: MutableList<lightModel>,
    val context: MainActivity,
) : RecyclerView.Adapter<lightAdapter.ViewHolder>(){

    init{
        setHasStableIds(true)
        recyclerView.itemAnimator = null

    }

    override fun getItemId(position: Int): Long {
        return lightList.indexOf(lightList[position]).toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return lightList.indexOf(lightList[position])
    }


    class ViewHolder(view: View): RecyclerView.ViewHolder(view){
        val lightImage: ImageView = view.findViewById(R.id.lightImage)
        val lightLayout: ConstraintLayout = view.findViewById(R.id.layout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_lights, parent, false)

        return lightAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentLight = lightList[position]

        if(position == 0){

            if(currentLight.isLit){
                holder.lightImage.setImageResource(R.drawable.green_circle_full)
            }
            else{
                holder.lightImage.setImageResource(R.drawable.green_circle_border)
            }
        }
        else{

            if(currentLight.isLit){
                holder.lightImage.setImageResource(R.drawable.white_circle_full)

            }
            else{
                holder.lightImage.setImageResource(R.drawable.white_circle_border)
            }
        }

        val displayMetrics = context.resources.displayMetrics
        val width = displayMetrics.widthPixels
        val layoutParams = holder.lightLayout.layoutParams
        layoutParams.width = (dpToPixels(context, 320f).toInt() / lightList.size)
        holder.lightLayout.layoutParams = layoutParams



    }

    override fun getItemCount(): Int = lightList.size

    fun dpToPixels(context: Context, dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        )
    }

}

