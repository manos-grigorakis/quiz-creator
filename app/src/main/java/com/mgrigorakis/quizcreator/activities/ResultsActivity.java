package com.mgrigorakis.quizcreator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mgrigorakis.quizcreator.R;
import com.mgrigorakis.quizcreator.database.repository.QuizRepository;
import com.mgrigorakis.quizcreator.models.Answer;

import java.util.List;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_results);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int correct = getIntent().getIntExtra("correct", 0);
        int wrong = getIntent().getIntExtra("wrong", 0);
        int total = getIntent().getIntExtra("total", 0);
        long elapsedSeconds = getIntent().getLongExtra("elapsed_seconds", 0);
        String quizTitle = getIntent().getStringExtra("quiz_title");
        long quizId = getIntent().getLongExtra("quiz_id", -1);

        // Stats
        int pct = total > 0 ? (correct * 100) / total : 0;
        String time = String.format("%d:%02d", elapsedSeconds / 60, elapsedSeconds % 60);

        // Bind views
        ((TextView) findViewById(R.id.txtResultLabel)).setText(pct >= 70 ? "GREAT JOB!" : "KEEP TRYING!");
        ((TextView) findViewById(R.id.txtScore)).setText(String.valueOf(correct));
        ((TextView) findViewById(R.id.txtTotal)).setText("/" + total);
        ((TextView) findViewById(R.id.txtSubtitle)).setText("You scored " + pct + "% on " + quizTitle);
        ((TextView) findViewById(R.id.txtCorrect)).setText(String.valueOf(correct));
        ((TextView) findViewById(R.id.txtWrong)).setText(String.valueOf(wrong));
        ((TextView) findViewById(R.id.txtTime)).setText(time);

        // Review answers
        LinearLayout layoutReviewAnswers = findViewById(R.id.layoutReviewAnswers);
        QuizRepository quizRepository = new QuizRepository(this);
        quizRepository.getQuizWithQuestions(quizId, questions -> {
            int[] userAnswers = getIntent().getIntArrayExtra("user_answers");

            for (int i = 0; i < questions.size(); i++) {
                View item = getLayoutInflater().inflate(R.layout.item_review_answer, layoutReviewAnswers, false);

                MaterialCardView cardIcon = item.findViewById(R.id.cardIcon);
                TextView txtIcon = item.findViewById(R.id.txtIcon);
                TextView txtQuestion = item.findViewById(R.id.txtReviewQuestion);
                TextView txtAnswer = item.findViewById(R.id.txtReviewAnswer);

                Gson gson = new Gson();
                List<Answer> answers = gson.fromJson(questions.get(i).answersJson,
                        new TypeToken<List<Answer>>(){}.getType());

                boolean isCorrect = userAnswers[i] == questions.get(i).correctAnswerIndex;

                txtIcon.setText(isCorrect ? "✓" : "✕");
                cardIcon.setCardBackgroundColor(getColor(isCorrect ? R.color.secondary_container : R.color.error_container));
                txtIcon.setTextColor(getColor(isCorrect ? R.color.success : R.color.error));
                txtQuestion.setText(questions.get(i).title);
                txtAnswer.setText("Your answer: " + answers.get(userAnswers[i]).getText());

                layoutReviewAnswers.addView(item);
            }
        });

        // Buttons
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnShare).setOnClickListener(v -> {
                String shareText = "I just completed \"" + quizTitle + "\"!\n\n"
                        + "Correct: " + correct + "/" + total + " (" + pct + "%)\n"
                        + "Wrong: " + wrong + "\n"
                        + "Time: " + time + "\n\n"
                        + "Think you can beat my score?";

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, "Quiz Result - " + quizTitle);
                intent.putExtra(Intent.EXTRA_TEXT, shareText);
                startActivity(Intent.createChooser(intent, "Share your result"));
        });


        findViewById(R.id.btnBackToQuizzes).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            Intent intent = new Intent(this, TakeQuizActivity.class);
            intent.putExtra("quiz_id", quizId);
            intent.putExtra("quiz_title", quizTitle);
            startActivity(intent);
            finish();
        });
    }
}