package com.mgrigorakis.quizcreator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mgrigorakis.quizcreator.database.entity.QuizEntity;
import com.mgrigorakis.quizcreator.database.repository.QuizRepository;
import com.mgrigorakis.quizcreator.models.Quiz;
import com.mgrigorakis.quizcreator.adapters.QuizAdapter;
import com.mgrigorakis.quizcreator.R;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private QuizAdapter quizAdapter;

    private QuizRepository quizRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerViewQuizzes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        quizRepository = new QuizRepository(this);
        quizRepository.seedIfEmpty(this); // Seed
        quizRepository.getAllQuizzes(quizEntities -> {
            // Convert entity -> model
            List<Quiz> quizzes = new ArrayList<>();
            for(QuizEntity quizEntity: quizEntities) {
                int avgTime = quizEntity.questionCount * 60;
                Quiz quiz = new Quiz(quizEntity.title, quizEntity.category, quizEntity.description, quizEntity.questionCount, avgTime);
                quiz.setId(quizEntity.id);
                quizzes.add(quiz);
            }

            quizAdapter = new QuizAdapter(quizzes);
            recyclerView.setAdapter(quizAdapter);

            TextView textViewQuizzesCount = findViewById(R.id.txtQuizzesCount);
            textViewQuizzesCount.setText(quizzes.size() + " quizzes");
        });

        // Create quiz btn
        findViewById(R.id.btnNewQuiz).setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateQuizActivity.class);
            startActivity(intent);
        });
    }
}