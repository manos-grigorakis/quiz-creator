package com.mgrigorakis.quizcreator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mgrigorakis.quizcreator.R;
import com.mgrigorakis.quizcreator.database.repository.QuizRepository;

public class QuizDetailActivity extends AppCompatActivity {
    private QuizRepository quizRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        long quizId = getIntent().getLongExtra("quiz_id", -1);

        if (quizId == -1) {
            finish();
            return;
        }

        quizRepository = new QuizRepository(this);
        quizRepository.getQuizById(quizId, quiz -> {
            Chip chipCategory = findViewById(R.id.chipCategory);
            TextView txtViewTitle = findViewById(R.id.txtViewTitle);
            TextView txtViewDescription = findViewById(R.id.txtViewDescription);
            TextView txtQuestionsCount = findViewById(R.id.txtViewQuestionsCount);
            TextView txtEstimatedTime = findViewById(R.id.txtEstimatedTime);

            chipCategory.setText(quiz.category);
            txtViewTitle.setText(quiz.title);
            txtViewDescription.setText(quiz.description);
            txtQuestionsCount.setText(quiz.questionCount + " question(s)");
            txtEstimatedTime.setText((quiz.avgTime / 60) + " min");

            // Buttons
            findViewById(R.id.btnTakeQuiz).setOnClickListener(v -> {
                Intent intent = new Intent(this, TakeQuizActivity.class);
                intent.putExtra("quiz_id", quizId);
                intent.putExtra("quiz_title", quiz.title);
                startActivity(intent);
            });

            findViewById(R.id.btnShare).setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, quiz.title);
                intent.putExtra(Intent.EXTRA_TEXT, "Check out this quiz: " + quiz.title
                        + "\n" + quiz.description);
                startActivity(Intent.createChooser(intent, "Share quiz"));
            });

            ImageButton btnMore = findViewById(R.id.btnMore);
            btnMore.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(this, btnMore);
                popup.getMenu().add(0, 1, 0, "Delete quiz");
                popup.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == 1) {
                        new MaterialAlertDialogBuilder(this)
                                .setTitle("Delete quiz")
                                .setMessage("Are you sure you want to delete \"" + quiz.title + "\"?")
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Delete", (dialog, which) -> {
                                    quizRepository.deleteQuiz(quiz);
                                    Intent intent = new Intent(this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(intent);
                                    finish();
                                })
                                .show();
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        });

        quizRepository.getQuizWithQuestions(quizId, questions -> {
            android.util.Log.d("QuizDetail", "Questions size: " + questions.size());
            LinearLayout layoutQuestions = findViewById(R.id.layoutQuestions);
            int previewCount = Math.min(questions.size(), 3);

            for (int i = 0; i < previewCount; i++) {
                View item = getLayoutInflater().inflate(R.layout.item_question_preview, layoutQuestions, false);

                TextView txtIndex = item.findViewById(R.id.txtIndex);
                TextView txtQuestion = item.findViewById(R.id.txtQuestion);

                txtIndex.setText(String.valueOf(i + 1));
                txtQuestion.setText(questions.get(i).title);
                layoutQuestions.addView(item);
            }

            if(questions.size() > 3) {
                TextView txtMore = new TextView(this);
                txtMore.setText("+ " + (questions.size() - 3) + " more questions");
                txtMore.setTextSize(13);
                layoutQuestions.addView(txtMore);
            }
        });

        // Back btn
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}