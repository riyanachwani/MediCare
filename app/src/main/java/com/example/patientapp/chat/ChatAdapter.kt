package com.example.patientapp.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.data.ChatMessage
import com.example.patientapp.data.DeliveryStatus
import com.example.patientapp.data.Sender
import java.util.Date

/** Shows the user's messages on the right in sapphire and replies on the left in white bubbles. */
class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.MessageViewHolder>(DIFF) {

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).sender == Sender.USER) TYPE_OUTGOING else TYPE_INCOMING

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layout = if (viewType == TYPE_OUTGOING) R.layout.item_chat_outgoing else R.layout.item_chat_incoming
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val text: TextView = view.findViewById(R.id.message_text)
        private val meta: TextView = view.findViewById(R.id.message_meta)

        fun bind(message: ChatMessage) {
            text.text = message.text
            val time = android.text.format.DateFormat.getTimeFormat(itemView.context)
                .format(Date(message.timestampMs))
            meta.text = if (message.status == DeliveryStatus.FAILED) {
                itemView.context.getString(R.string.chat_not_sent, time)
            } else {
                time
            }
        }
    }

    companion object {
        private const val TYPE_OUTGOING = 1
        private const val TYPE_INCOMING = 2

        private val DIFF = object : DiffUtil.ItemCallback<ChatMessage>() {
            override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem
        }
    }
}
