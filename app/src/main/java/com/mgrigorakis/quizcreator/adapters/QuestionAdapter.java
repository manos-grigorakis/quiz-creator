package com.mgrigorakis.quizcreator.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mgrigorakis.quizcreator.R;
import com.mgrigorakis.quizcreator.models.Question;

import java.util.List;

public class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.ViewHolder> {
    private final List<Question> localDataset;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewQuestionIndex;
        private final TextView textViewQuestion;
        private final RadioButton radioBtnQuestionOne;
        private final RadioButton radioBtnQuestionTwo;
        private final RadioButton radioBtnQuestionThree;
        private final RadioButton radioBtnQuestionFour;

        public ViewHolder(View view) {
            super(view);

            textViewQuestionIndex = (TextView) view.findViewById(R.id.txtViewQuestionIndex);
            textViewQuestion = (TextView) view.findViewById(R.id.txtViewQuestionText);
            radioBtnQuestionOne = (RadioButton) view.findViewById(R.id.radioBtnAnswerOne);
            radioBtnQuestionTwo = (RadioButton) view.findViewById(R.id.radioBtnAnswerTwo);
            radioBtnQuestionThree = (RadioButton) view.findViewById(R.id.radioBtnAnswerThree);
            radioBtnQuestionFour = (RadioButton) view.findViewById(R.id.radioBtnAnswerFour);
        }

        public TextView getTextViewQuestionIndex() {
            return textViewQuestionIndex;
        }

        public TextView getTextViewQuestion() {
            return textViewQuestion;
        }

        public RadioButton getRadioBtnQuestionOne() {
            return radioBtnQuestionOne;
        }

        public RadioButton getRadioBtnQuestionTwo() {
            return radioBtnQuestionTwo;
        }

        public RadioButton getRadioBtnQuestionThree() {
            return radioBtnQuestionThree;
        }

        public RadioButton getRadioBtnQuestionFour() {
            return radioBtnQuestionFour;
        }
    }

    public QuestionAdapter(List<Question> dataSet) {
        localDataset = dataSet;
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.question, parent, false);

        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question question = localDataset.get(position);

        String questionIndex = String.valueOf(position + 1);
        holder.textViewQuestionIndex.setText("Question " + questionIndex);
        holder.textViewQuestion.setText(question.getTitle());
        holder.radioBtnQuestionOne.setText(question.getAnswers().get(0).getText());
        holder.radioBtnQuestionTwo.setText(question.getAnswers().get(1).getText());
        holder.radioBtnQuestionThree.setText(question.getAnswers().get(2).getText());
        holder.radioBtnQuestionFour.setText(question.getAnswers().get(3).getText());

        RadioGroup radioGroup = holder.itemView.findViewById(R.id.radioGroup);
        // Restore choice is already exist
        radioGroup.clearCheck();
        switch (question.getCorrectAnswerIndex()) {
            case 0:
                radioGroup.check(R.id.radioBtnAnswerOne);
                break;
            case 1:
                radioGroup.check(R.id.radioBtnAnswerTwo);
                break;
            case 2:
                radioGroup.check(R.id.radioBtnAnswerThree);
                break;
            case 3:
                radioGroup.check(R.id.radioBtnAnswerFour);
                break;
        }

        // Save correct answer
        radioGroup.setOnCheckedChangeListener(((group, checkedId) -> {
            int correntIndex = 0;
            if (checkedId == R.id.radioBtnAnswerOne) correntIndex = 0;
            else if (checkedId == R.id.radioBtnAnswerTwo) correntIndex = 1;
            else if (checkedId == R.id.radioBtnAnswerThree) correntIndex = 2;
            else if (checkedId == R.id.radioBtnAnswerFour) correntIndex = 3;

            question.setCorrectAnswerIndex(correntIndex);
        }));

    }

    // Return the size of the dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return localDataset.size();
    }
}
