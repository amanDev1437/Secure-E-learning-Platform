import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

export default function ExamPage() {
  const { examId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [exam, setExam] = useState(null);
  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(0);
  const [result, setResult] = useState(null);

  useEffect(() => {
    apiFetch(`/exams/${examId}`).then((payload) => {
      setExam(payload);
      setTimeLeft(payload.durationMinutes * 60);
    });
  }, [examId]);

  useEffect(() => {
    if (!timeLeft || result || !user?.roles?.includes("ROLE_STUDENT")) {
      return undefined;
    }

    const timer = setInterval(() => {
      setTimeLeft((current) => {
        if (current <= 1) {
          clearInterval(timer);
          return 0;
        }
        return current - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [timeLeft, result, user]);

  const timeText = useMemo(() => {
    const minutes = String(Math.floor(timeLeft / 60)).padStart(2, "0");
    const seconds = String(timeLeft % 60).padStart(2, "0");
    return `${minutes}:${seconds}`;
  }, [timeLeft]);

  const submitExam = async () => {
    const payload = {
      examId: Number(examId),
      answers: Object.entries(answers).map(([questionId, selectedOption]) => ({
        questionId: Number(questionId),
        selectedOption
      }))
    };
    const response = await apiFetch("/exams/submit", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    setResult(response);
  };

  useEffect(() => {
    if (timeLeft === 0 && exam && user?.roles?.includes("ROLE_STUDENT") && !result) {
      submitExam();
    }
  }, [timeLeft, exam, result, user]);

  if (!exam) {
    return <div>Loading exam...</div>;
  }

  if (!user?.roles?.includes("ROLE_STUDENT")) {
    return (
      <div className="panel-card">
        <h3>{exam.title}</h3>
        <p>This view previews the exam structure for instructors and admins.</p>
      </div>
    );
  }

  if (result) {
    return (
      <div className="panel-card">
        <h3>Exam submitted</h3>
        <p>Score: {result.score}</p>
        <p>Percentage: {result.percentage}%</p>
        <p>Status: {result.passed ? "Passed" : "Needs improvement"}</p>
        <button className="btn btn-primary" onClick={() => navigate("/reports")}>Go to reports</button>
      </div>
    );
  }

  return (
    <div className="d-grid gap-4">
      <section className="exam-header">
        <div>
          <h2>{exam.title}</h2>
          <p className="mb-0 text-secondary">Timed, randomized assessment with automatic evaluation.</p>
        </div>
        <div className="timer-pill">{timeText}</div>
      </section>

      {exam.questions.map((question, index) => (
        <section key={question.id} className="panel-card">
          <h5>{index + 1}. {question.questionText}</h5>
          <div className="d-grid gap-2 mt-3">
            {["A", "B", "C", "D"].map((optionKey) => (
              <label className="answer-option" key={optionKey}>
                <input
                  type="radio"
                  name={`question-${question.id}`}
                  checked={answers[question.id] === optionKey}
                  onChange={() => setAnswers({ ...answers, [question.id]: optionKey })}
                />
                <span>{question[`option${optionKey}`]}</span>
              </label>
            ))}
          </div>
        </section>
      ))}

      <button className="btn btn-success btn-lg" onClick={submitExam}>Submit exam</button>
    </div>
  );
}
