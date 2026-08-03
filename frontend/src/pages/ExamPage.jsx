import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

function optionText(question, selectedOption) {
  return selectedOption ? question[`option${selectedOption}`] : "Not answered";
}

export default function ExamPage() {
  const { examId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [exam, setExam] = useState(null);
  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(0);
  const [result, setResult] = useState(null);
  const [submitting, setSubmitting] = useState(false);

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
    if (submitting || result) {
      return;
    }
    setSubmitting(true);
    const payload = {
      examId: Number(examId),
      answers: Object.entries(answers).map(([questionId, selectedOption]) => ({
        questionId: Number(questionId),
        selectedOption
      }))
    };
    try {
      const response = await apiFetch("/exams/submit", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      setResult(response);
    } finally {
      setSubmitting(false);
    }
  };

  useEffect(() => {
    if (timeLeft === 0 && exam && user?.roles?.includes("ROLE_STUDENT") && !result) {
      submitExam();
    }
  }, [timeLeft, exam, result, user]);

  if (!exam) {
    return <div className="panel-card">Loading exam...</div>;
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
    const feedbackItems = result.feedback?.length
      ? result.feedback
      : exam.questions.map((question) => ({
          questionId: question.id,
          questionText: question.questionText,
          selectedAnswer: optionText(question, answers[question.id]),
          correctAnswer: "Available in instructor review",
          correct: false,
          marks: question.marks
        }));
    return (
      <div className="feedback-shell">
        <h2>Question Feedback</h2>
        <div className="feedback-list">
          {feedbackItems.map((feedback, index) => {
            return (
              <article className={`feedback-item ${feedback.correct ? "correct" : ""}`} key={feedback.questionId}>
                <span className="feedback-icon">{feedback.correct ? "v" : "x"}</span>
                <div>
                  <h3>Question {index + 1}</h3>
                  <p>Your answer: <strong>{feedback.selectedAnswer}</strong></p>
                  {!feedback.correct && <p>Correct answer: {feedback.correctAnswer}</p>}
                </div>
                <div className="feedback-points">{feedback.correct ? feedback.marks : 0} / {feedback.marks}pts</div>
              </article>
            );
          })}
        </div>
        <div className="d-flex justify-content-between align-items-center gap-3 mt-4">
          <strong>Score: {Math.round(result.percentage)}%</strong>
          <button className="btn btn-primary" onClick={() => navigate("/reports")}>View History</button>
        </div>
      </div>
    );
  }

  const answeredCount = Object.keys(answers).length;

  return (
    <div className="exam-page">
      <section className="exam-header">
        <div>
          <h1>{exam.title}</h1>
          <p className="mb-0 small text-secondary">Answer all questions below</p>
        </div>
        <div className="timer-pill"><span aria-hidden="true">o</span>{timeText}</div>
      </section>

      {exam.questions.map((question, index) => (
        <section key={question.id} className="panel-card question-card">
          <div className="question-topline">
            <span>{index + 1}. {question.questionText}</span>
            <span className="points-pill">{question.marks}pts</span>
          </div>
          <div className="answer-list">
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

      <div className="exam-bottom-bar">
        <span className="small text-secondary">{answeredCount} of {exam.questions.length} answered</span>
        <button className="btn btn-primary px-5" disabled={submitting} onClick={submitExam}>
          {submitting ? "Submitting..." : "Submit Assessment"}
        </button>
      </div>
    </div>
  );
}
