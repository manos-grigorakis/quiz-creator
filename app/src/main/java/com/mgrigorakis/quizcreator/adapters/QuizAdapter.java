package com.mgrigorakis.quizcreator.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.mgrigorakis.quizcreator.activities.QuizDetailActivity;
import com.mgrigorakis.quizcreator.models.Quiz;
import com.mgrigorakis.quizcreator.R;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.ViewHolder> {
    private final List<Quiz> localDataSet;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textAvatar;
        private final Chip chipCategory;
        private final TextView textViewTitle;
        private final TextView textViewDescription;

        private final TextView textQuestionsCount;
        private final TextView textEstimationCompletionTime;

        public ViewHolder(View view) {
            super(view);

            textAvatar = (TextView) view.findViewById(R.id.txtAvatar);
            chipCategory = (Chip) view.findViewById(R.id.chipCategory);
            textViewTitle = (TextView) view.findViewById(R.id.txtViewTitle);
            textViewDescription = (TextView) view.findViewById(R.id.txtViewDescription);
            textQuestionsCount = (TextView) view.findViewById(R.id.txtQuestionsCount);
            textEstimationCompletionTime = (TextView) view.findViewById(R.id.txtEstimationCompletionTime);
        }

        public TextView getTextAvatar() {
            return textAvatar;
        }

        public Chip getChipCategory() {
            return chipCategory;
        }

        public TextView getTextViewTitle() {
            return textViewTitle;
        }

        public TextView getTextViewDescription() {
            return textViewDescription;
        }

        public TextView getTextQuestionsCount() {
            return textQuestionsCount;
        }

        public TextView getTextEstimationCompletionTime() {
            return textEstimationCompletionTime;
        }
    }

    public QuizAdapter(List<Quiz> dataSet) {
        localDataSet = dataSet;
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quiz, parent, false);

        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = localDataSet.get(position);
        int estimationCompletionTimeInMinutes = quiz.getEstimatedCompletionTimeInSeconds() / 60;

        holder.getTextAvatar().setText(String.valueOf(quiz.getAvatarLetter()));
        holder.getChipCategory().setText(quiz.getCategory());
        holder.getTextViewTitle().setText(quiz.getTitle());
        holder.getTextViewDescription().setText(quiz.getDescription());
        holder.getTextQuestionsCount().setText(quiz.getQuestionsCount() + " question(s)");
        holder.getTextEstimationCompletionTime()
                .setText(estimationCompletionTimeInMinutes + " min");
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), QuizDetailActivity.class);
            intent.putExtra("quiz_id", quiz.getId());
            v.getContext().startActivity(intent);
        });
    }

    // Return the size of the dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return localDataSet.size();
    }
}
