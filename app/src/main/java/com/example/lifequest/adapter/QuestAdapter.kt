package com.example.lifequest.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lifequest.R
import com.example.lifequest.logic.RecurrenceCalculator
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestType
import com.example.lifequest.view.QuestArtwork
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


class QuestAdapter(

    private val onCompleted: (Quest, Boolean) -> Unit,

    private val onEdit: (Quest) -> Unit,

    private val onDelete: (Quest) -> Unit

) : RecyclerView.Adapter<QuestAdapter.QuestViewHolder>() {

    private var quests: List<Quest> = emptyList()

    class QuestViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val symbol: TextView =
            view.findViewById(R.id.textQuestSymbol)

        val title: TextView =
            view.findViewById(R.id.textQuestTitle)

        val category: TextView =
            view.findViewById(R.id.textQuestCategory)

        val description: TextView =
            view.findViewById(R.id.textQuestDescription)

        val deadline: TextView =
            view.findViewById(R.id.textQuestDeadline)

        val recurrence: TextView =
            view.findViewById(R.id.textQuestRecurrence)

        val difficulty: TextView =
            view.findViewById(R.id.textQuestDifficulty)

        val xp: TextView =
            view.findViewById(R.id.textQuestXp)

        val gold: TextView =
            view.findViewById(R.id.textQuestGold)

        val completed: CheckBox =
            view.findViewById(R.id.checkQuestCompleted)

        val edit: Button =
            view.findViewById(R.id.buttonEditQuest)

        val delete: Button =
            view.findViewById(R.id.buttonDeleteQuest)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): QuestViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quest, parent, false)

        return QuestViewHolder(view)
    }

    override fun getItemCount(): Int {
        return quests.size
    }

    override fun onBindViewHolder(
        holder: QuestViewHolder,
        position: Int
    ) {

        val quest = quests[position]

        val context = holder.itemView.context

        holder.itemView.setBackgroundResource(
            QuestArtwork.getQuestBackground(
                quest.isCompleted
            )
        )

        holder.symbol.text = quest.category.symbol

        holder.title.text = quest.title

        holder.category.text =
            "${quest.type.displayName} · " +
                    quest.category.displayName

        holder.category.setBackgroundResource(
            R.drawable.bg_quest_type
        )

        holder.category.setTextColor(
            ContextCompat.getColor(
                context,
                R.color.primary_gold
            )
        )

        val categoryDensity =
            context.resources.displayMetrics.density

        holder.category.setPadding(
            (10 * categoryDensity).toInt(),
            (4 * categoryDensity).toInt(),
            (10 * categoryDensity).toInt(),
            (4 * categoryDensity).toInt()
        )

        holder.description.text = quest.description

        holder.description.visibility =
            if (quest.description.isBlank()) View.GONE
            else View.VISIBLE

        val deadline = quest.deadline

        if (deadline != null) {

            val formatter = DateTimeFormatter.ofPattern(
                "MMM d, yyyy",
                Locale.ENGLISH
            )

            val formattedDate =
                LocalDate.parse(deadline).format(formatter)

            holder.deadline.visibility = View.VISIBLE

            holder.deadline.text =
                if (quest.isOverdue()) {
                    "Overdue: $formattedDate"
                } else {
                    "Due: $formattedDate"
                }

            holder.deadline.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (quest.isOverdue()) R.color.health_red
                    else R.color.text_secondary
                )
            )

        } else {

            holder.deadline.visibility = View.GONE
        }

        val nextReset =
            RecurrenceCalculator.getNextReset(
                quest.type
            )

        if (nextReset != null) {

            val formatter =
                DateTimeFormatter.ofPattern(
                    "EEE, MMM d",
                    Locale.ENGLISH
                )

            holder.recurrence.visibility =
                View.VISIBLE

            holder.recurrence.text =
                "🔄 Resets: " +
                        nextReset.format(formatter) +
                        " at 00:00"

        } else {

            holder.recurrence.visibility =
                View.GONE
        }

        holder.difficulty.text =
            quest.difficulty.displayName

        holder.difficulty.text =
            quest.difficulty.displayName

        holder.difficulty.setBackgroundResource(
            QuestArtwork.getDifficultyBackground(
                quest.difficulty
            )
        )

        holder.difficulty.setTextColor(
            QuestArtwork.getDifficultyColor(
                quest.difficulty
            )
        )

        val density = context.resources.displayMetrics.density

        holder.difficulty.setPadding(
            (10 * density).toInt(),
            (4 * density).toInt(),
            (10 * density).toInt(),
            (4 * density).toInt()
        )

        if (quest.rewardClaimed) {

            holder.xp.text = when (quest.type) {

                QuestType.DAILY ->
                    "✓ Claimed today"

                QuestType.WEEKLY ->
                    "✓ Claimed this week"

                else ->
                    "✓ Reward claimed"
            }

            holder.gold.visibility = View.GONE

            holder.xp.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.success_green
                )
            )

        } else {

            holder.xp.text = "+${quest.xpReward} XP"

            holder.gold.text = "+${quest.goldReward} Gold"

            holder.gold.visibility = View.VISIBLE

            holder.xp.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.xp_purple
                )
            )
        }

        holder.completed.setOnCheckedChangeListener(null)

        holder.completed.isChecked = quest.isCompleted

        holder.title.paintFlags =
            if (quest.isCompleted) {

                holder.title.paintFlags or
                        Paint.STRIKE_THRU_TEXT_FLAG

            } else {

                holder.title.paintFlags and
                        Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

        holder.completed.contentDescription =
            if (quest.isCompleted)
                "Mark ${quest.title} incomplete"
            else
                "Mark ${quest.title} complete"

        holder.completed.setOnCheckedChangeListener {
                _, isChecked ->

            onCompleted(quest, isChecked)
        }

        holder.edit.setOnClickListener {
            onEdit(quest)
        }

        holder.delete.setOnClickListener {
            onDelete(quest)
        }
    }

    fun updateQuests(newQuests: List<Quest>) {

        quests = newQuests.toList()

        notifyDataSetChanged()
    }
}