package com.kdt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

/**
 * Basic adapter, expect it uses the what is passed by the code, no the resources
 */
class SimpleArrayAdapter<T>(objects: List<T>?) : BaseAdapter() {
    private var mObjects: List<T> = emptyList()

    init {
        setObjects(objects)
    }

    fun setObjects(objects: List<T>?) {
        if (objects == null) {
            if (mObjects !== emptyList<T>()) {
                mObjects = emptyList()
                notifyDataSetChanged()
            }
        } else {
            if (objects !== mObjects) {
                mObjects = objects
                notifyDataSetChanged()
            }
        }
    }

    override fun getCount(): Int = mObjects.size

    override fun getItem(position: Int): T = mObjects[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)

        val v = view as TextView
        v.text = mObjects[position].toString()
        return v
    }
}
