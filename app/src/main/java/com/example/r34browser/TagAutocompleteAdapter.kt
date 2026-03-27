package com.example.r34browser

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView

class TagAutocompleteAdapter(context: Context, private val resource: Int) :
    ArrayAdapter<TagSuggestion>(context, resource) {

    private val items = mutableListOf<TagSuggestion>()

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): TagSuggestion? = items.getOrNull(position)

    fun updateData(newItems: List<TagSuggestion>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(resource, parent, false)

        val tagNameText = view.findViewById<TextView>(R.id.tagNameText)
        val tagCountText = view.findViewById<TextView>(R.id.tagCountText)

        getItem(position)?.let { suggestion ->
            tagNameText.text = suggestion.name
            tagCountText.text = String.format("%,d", suggestion.count)
        }

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()
                results.values = items
                results.count = items.size
                return results
            }
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                if (results != null && results.count > 0) {
                    notifyDataSetChanged()
                } else {
                    notifyDataSetInvalidated()
                }
            }
            override fun convertResultToString(resultValue: Any?): CharSequence {
                return (resultValue as? TagSuggestion)?.name ?: ""
            }
        }
    }
}